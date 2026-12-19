package feature.leveleditor.standalone;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Renews the ad-hoc signature of a macOS app after its files changed, without the tools of macOS.
 *
 * <p>jpackage signs the app ad hoc. The code directory in the signature of the launcher holds the
 * hashes of its own pages, of {@link #INFO_PLIST} and of {@link #CODE_RESOURCES}, which lists the
 * hashes of every other file of the app. An ad-hoc signature has no certificate, so a new {@link
 * #CODE_RESOURCES} and the two hashes written into the code directory make it valid again; the
 * launcher keeps its size and its pages.
 */
final class MacAppSignature {

  /** Path of the property list of an app. */
  static final String INFO_PLIST = "Contents/Info.plist";

  /** Directory of the launcher in an app. */
  static final String LAUNCHER_DIRECTORY = "Contents/MacOS/";

  private static final String CONTENTS = "Contents/";
  private static final String SIGNATURE_DIRECTORY = "Contents/_CodeSignature/";

  /** Path of the sealed resources in an app. */
  static final String CODE_RESOURCES = SIGNATURE_DIRECTORY + "CodeResources";

  private static final int MACH_O_64 = 0xFEEDFACF;
  private static final int MACH_HEADER_SIZE = 32;
  private static final int LC_CODE_SIGNATURE = 0x1D;
  private static final int CODE_DIRECTORY = 0;
  private static final int ALTERNATE_CODE_DIRECTORIES = 0x1000;
  private static final byte SHA_256 = 2;
  private static final int INFO_PLIST_SLOT = 1;
  private static final int CODE_RESOURCES_SLOT = 3;
  private static final Pattern SEALED_LINK =
      Pattern.compile(
          "<key>([^<]*)</key>\\s*<dict>\\s*<key>symlink</key>\\s*<string>([^<]*)</string>");

  private final String signed;
  // Targets of the links the signed app seals, by their path in the app.
  private final Map<String, String> sealedLinks = new HashMap<>();
  // Paths below Contents/ with the XML of their entry; files are SHA-1 hashes, files2 dictionaries.
  private final SortedMap<String, String> files = new TreeMap<>();
  private final SortedMap<String, String> files2 = new TreeMap<>();

  /**
   * Starts a new signature for a signed app.
   *
   * @param signed {@link #CODE_RESOURCES} of the signed app
   */
  MacAppSignature(String signed) {
    this.signed = signed;
    Matcher link = SEALED_LINK.matcher(signed);
    while (link.find()) {
      sealedLinks.put(CONTENTS + unxml(link.group(1)), unxml(link.group(2)));
    }
  }

  // The target of the link the signed app seals at a path, null if it seals no link there.
  String sealedLink(String path) {
    return sealedLinks.get(path);
  }

  // Seals a file of the app, e.g. Contents/app/game.jar, unless the signature leaves it out.
  void file(String path, byte[] data) {
    if (!sealed(path)) return;
    String resource = path.substring(CONTENTS.length());
    if (resource.startsWith("Resources/")) {
      files.put(resource, data(digest("SHA-1", data)));
    }
    files2.put(resource, "<key>hash2</key>" + data(digest("SHA-256", data)));
  }

  void link(String path, String target) {
    if (!sealed(path)) return;
    files2.put(
        path.substring(CONTENTS.length()),
        "<key>symlink</key><string>" + xml(target) + "</string>");
  }

  // As the rules of codesign: Info.plist and the launcher are hashed in the code directory.
  private static boolean sealed(String path) {
    return path.startsWith(CONTENTS)
        && !path.equals(INFO_PLIST)
        && !path.equals("Contents/PkgInfo")
        && !path.startsWith(LAUNCHER_DIRECTORY)
        && !path.startsWith(SIGNATURE_DIRECTORY);
  }

  /**
   * Writes the sealed resources of the files sealed so far, with the rules of the signed app.
   *
   * @return the new content of {@link #CODE_RESOURCES}
   * @throws IOException if the sealed resources of the signed app are not as codesign writes them
   */
  byte[] codeResources() throws IOException {
    int start = signed.indexOf("<key>files</key>");
    int rules = signed.indexOf("<key>rules</key>");
    if (start < 0 || rules < start) throw new IOException("Unexpected sealed resources of the app");
    StringBuilder xml = new StringBuilder(signed.substring(0, start));
    xml.append("<key>files</key>\n\t<dict>\n");
    files.forEach((path, hash) -> xml.append(key(path)).append("\t\t").append(hash).append('\n'));
    xml.append("\t</dict>\n\t<key>files2</key>\n\t<dict>\n");
    files2.forEach((path, entry) ->
        xml.append(key(path)).append("\t\t<dict>").append(entry).append("</dict>\n"));
    xml.append("\t</dict>\n\t").append(signed.substring(rules));
    return xml.toString().getBytes(StandardCharsets.UTF_8);
  }

  /**
   * Writes the hashes of a changed Info.plist and sealed resources into the signature of the
   * launcher.
   *
   * @param launcher the launcher of the app, changed in place
   * @param infoPlist content of {@link #INFO_PLIST}
   * @param codeResources content of {@link #CODE_RESOURCES}
   * @throws IOException if the launcher has no ad-hoc signature as jpackage writes it on Apple
   *     chips
   */
  static void sign(byte[] launcher, byte[] infoPlist, byte[] codeResources) throws IOException {
    ByteBuffer header = ByteBuffer.wrap(launcher).order(ByteOrder.LITTLE_ENDIAN);
    if (header.getInt(0) != MACH_O_64) throw new IOException("The launcher is no Mach-O file");
    int command = MACH_HEADER_SIZE;
    for (int left = header.getInt(16); left > 0; left--) {
      if (header.getInt(command) == LC_CODE_SIGNATURE) {
        signCodeDirectories(launcher, header.getInt(command + 8), infoPlist, codeResources);
        return;
      }
      command += header.getInt(command + 4);
    }
    throw new IOException("The launcher is not signed");
  }

  // The signature is a big-endian super blob: magic, length, count, then type and offset of each.
  private static void signCodeDirectories(
      byte[] launcher, int signature, byte[] infoPlist, byte[] codeResources) throws IOException {
    ByteBuffer blobs = ByteBuffer.wrap(launcher);
    for (int blob = 0; blob < blobs.getInt(signature + 8); blob++) {
      int type = blobs.getInt(signature + 12 + 8 * blob);
      if (type != CODE_DIRECTORY && (type & ~0xFFF) != ALTERNATE_CODE_DIRECTORIES) continue;
      int directory = signature + blobs.getInt(signature + 16 + 8 * blob);
      if (blobs.get(directory + 37) != SHA_256 || blobs.getInt(directory + 24) < 3) {
        throw new IOException("Unexpected signature of the launcher");
      }
      // Special slot n lies n hashes before the hash of the first page.
      int pages = directory + blobs.getInt(directory + 16);
      byte[] plistHash = digest("SHA-256", infoPlist);
      blobs.put(pages - INFO_PLIST_SLOT * plistHash.length, plistHash);
      byte[] resourcesHash = digest("SHA-256", codeResources);
      blobs.put(pages - CODE_RESOURCES_SLOT * resourcesHash.length, resourcesHash);
    }
  }

  // Escapes text for an XML property list.
  static String xml(String text) {
    return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
  }

  private static String unxml(String text) {
    return text.replace("&lt;", "<").replace("&gt;", ">").replace("&amp;", "&");
  }

  private static String key(String path) {
    return "\t\t<key>" + xml(path) + "</key>\n";
  }

  private static String data(byte[] hash) {
    return "<data>" + Base64.getEncoder().encodeToString(hash) + "</data>";
  }

  private static byte[] digest(String algorithm, byte[] data) {
    try {
      return MessageDigest.getInstance(algorithm).digest(data);
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException(e);
    }
  }
}
