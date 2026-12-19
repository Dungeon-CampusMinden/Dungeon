package feature.leveleditor.standalone;

import engine.utils.CustomAssets;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.zip.Deflater;
import java.util.zip.GZIPOutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Exports a project of the standalone level editor as a game for Windows, Linux and macOS.
 *
 * <p>An exported game is a copy of the editor's own application image: the jars from its app
 * directory, the launcher and Java runtime of the target system, and a {@link #CONTENT_JAR} that
 * replaces the empty one of the editor. It holds the level ({@link
 * DungeonLevelEditor#CONTENT_LEVEL}), the custom assets and their list ({@link
 * CustomAssets#ASSET_LIST}), which makes the application start as the game. The launcher and its
 * configuration are renamed after the game.
 *
 * <p>The launcher and runtime of the other systems come from the export kit of the editor, the
 * images of those systems without the editor's jars in {@code export/<system>/} of its image
 * ({@code Contents/export/<system>/} in the app on macOS). An exported app for macOS gets the data
 * folder of the game in its configuration and the name and a bundle ID of the game in its {@code
 * Info.plist}; {@link MacAppSignature} renews its signature, so it opens after the download like
 * the editor.
 */
public final class GameExporter {

  /** Jar holding the content of an exported game; empty in the editor. */
  public static final String CONTENT_JAR = "content.jar";

  // Set by jpackage launchers: the path of the launcher.
  private static final String APP_PATH_PROPERTY = "jpackage.app-path";

  // Parent of the data folder set in the configuration of a macOS launcher.
  private static final String APPLICATION_SUPPORT = "Library/Application Support/";

  private GameExporter() {}

  /** Systems a game can be exported for, with the layout of their application images. */
  public enum Target {
    /** Windows, exported as a zip archive. */
    WINDOWS("windows", "Windows", "zip", "app"),
    /** Linux, exported as a tar.gz archive keeping the executable permissions. */
    LINUX("linux", "Linux", "tar.gz", "lib/app"),
    /** macOS on Apple chips, exported as a zip archive of the app keeping permissions and links. */
    MACOS("macos-arm64", "macOS", "zip", "Contents/app");

    private final String id;
    private final String displayName;
    private final String extension;
    private final String appDirectory;

    Target(String id, String displayName, String extension, String appDirectory) {
      this.id = id;
      this.displayName = displayName;
      this.extension = extension;
      this.appDirectory = appDirectory;
    }

    /**
     * Returns the target of the running system.
     *
     * @return Windows on Windows, macOS on macOS, otherwise Linux
     */
    public static Target current() {
      String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
      if (os.contains("win")) return WINDOWS;
      if (os.contains("mac")) return MACOS;
      return LINUX;
    }

    /**
     * Returns the readable name of the system.
     *
     * @return e.g. {@code Windows}
     */
    public String displayName() {
      return displayName;
    }

    private String launcher(String name) {
      return switch (this) {
        case WINDOWS -> name + ".exe";
        case LINUX -> "bin/" + name;
        case MACOS -> MacAppSignature.LAUNCHER_DIRECTORY + name;
      };
    }

    // Inside the app on macOS: files next to Contents would break its signature.
    private String exportDirectory() {
      return this == MACOS ? "Contents/export" : "export";
    }

    private String config(String name) {
      return appDirectory + "/" + name + ".cfg";
    }

    private boolean executable(String path) {
      return path.startsWith("bin/")
          || path.startsWith("lib/runtime/bin/")
          || path.equals("lib/runtime/lib/jspawnhelper")
          || path.endsWith(".so")
          || path.startsWith(MacAppSignature.LAUNCHER_DIRECTORY)
          || path.startsWith("Contents/runtime/Contents/Home/bin/")
          || path.equals("Contents/runtime/Contents/Home/lib/jspawnhelper");
    }
  }

  /**
   * The application image of the running editor, the source of every export.
   *
   * @param root root directory of the image
   * @param name name of the editor's launcher
   * @param target system of the image
   */
  public record Kit(Path root, String name, Target target) {

    private Path appDirectory() {
      return root.resolve(target.appDirectory);
    }

    /**
     * Returns the image an export for a system starts from.
     *
     * @param system system of the export
     * @return the image root, empty if the kit has no image of the system
     */
    public Optional<Path> image(Target system) {
      Path image =
          system == target ? root : root.resolve(target.exportDirectory()).resolve(system.id);
      return Files.isRegularFile(image.resolve(system.launcher(name)))
          ? Optional.of(image)
          : Optional.empty();
    }
  }

  /**
   * Finds the application image of the running editor.
   *
   * @return the kit, empty if the editor does not run from a jpackage image (e.g. from Gradle)
   */
  public static Optional<Kit> kit() {
    String appPath = System.getProperty(APP_PATH_PROPERTY);
    if (appPath == null || appPath.isBlank()) return Optional.empty();
    Path launcher = Path.of(appPath).toAbsolutePath();
    Target target = Target.current();
    String fileName = launcher.getFileName().toString();
    String name = target == Target.WINDOWS ? fileName.replaceFirst("(?i)\\.exe$", "") : fileName;
    Path root =
        switch (target) {
          case WINDOWS -> launcher.getParent();
          case LINUX -> launcher.getParent().getParent();
          case MACOS -> launcher.getParent().getParent().getParent();
        };
    Kit kit = new Kit(root, name, target);
    return Files.isRegularFile(kit.appDirectory().resolve(CONTENT_JAR))
        ? Optional.of(kit)
        : Optional.empty();
  }

  /**
   * Exports a project.
   *
   * @param kit the image of the editor
   * @param projects the projects
   * @param project the project to export
   * @param gameName name of the game, used for the launcher and the archive
   * @param targets systems to export for
   * @param destination directory to write the archives to
   * @param progress receives short descriptions of the steps
   * @return the written archives
   * @throws IOException if a file can not be read or written
   */
  public static List<Path> export(
      Kit kit,
      EditorProjects projects,
      String project,
      String gameName,
      List<Target> targets,
      Path destination,
      Consumer<String> progress)
      throws IOException {
    String name = EditorProjects.fileName(gameName);
    progress.accept("Packing the level");
    byte[] content = contentJar(projects, project);
    Files.createDirectories(destination);
    List<Path> archives = new ArrayList<>();
    for (Target target : targets) {
      Path image =
          kit.image(target)
              .orElseThrow(
                  () -> new IOException("This editor has no runtime for " + target.displayName()));
      progress.accept("Exporting for " + target.displayName());
      Path archive = destination.resolve(name + "-" + target.id + "." + target.extension);
      Path temporary = archive.resolveSibling(archive.getFileName() + ".tmp");
      try {
        if (target == Target.MACOS) {
          writeApp(kit, image, name, content, temporary);
        } else {
          try (Archive output = target == Target.WINDOWS ? zip(temporary) : tar(temporary)) {
            writeImage(kit, image, target, name, content, output);
          }
        }
      } catch (IOException | RuntimeException e) {
        Files.deleteIfExists(temporary);
        throw e;
      }
      Files.move(temporary, archive, StandardCopyOption.REPLACE_EXISTING);
      archives.add(archive);
    }
    return archives;
  }

  // The level and the custom assets, under the paths the game reads them from.
  private static byte[] contentJar(EditorProjects projects, String project) throws IOException {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    Path assets = projects.assets(project);
    List<String> assetPaths = new ArrayList<>();
    try (ZipOutputStream jar = new ZipOutputStream(bytes)) {
      put(jar, DungeonLevelEditor.CONTENT_LEVEL, Files.readAllBytes(projects.levelFile(project)));
      if (Files.isDirectory(assets)) {
        for (Path file : files(assets)) {
          String path = relative(assets, file);
          assetPaths.add(path);
          put(jar, path, Files.readAllBytes(file));
        }
      }
      put(
          jar,
          CustomAssets.ASSET_LIST,
          String.join("\n", assetPaths).getBytes(StandardCharsets.UTF_8));
    }
    return bytes.toByteArray();
  }

  private static void put(ZipOutputStream zip, String path, byte[] data) throws IOException {
    zip.putNextEntry(new ZipEntry(path));
    zip.write(data);
    zip.closeEntry();
  }

  private static void writeImage(
      Kit kit, Path image, Target target, String name, byte[] content, Archive output)
      throws IOException {
    String launcher = target.launcher(kit.name());
    String config = target.config(kit.name());
    for (Path file : files(image)) {
      String path = relative(image, file);
      if (path.startsWith("export/") || path.endsWith(".jar")) continue;
      String renamed =
          path.equals(launcher)
              ? target.launcher(name)
              : path.equals(config) ? target.config(name) : path;
      output.add(name + "/" + renamed, file, target.executable(renamed));
    }
    // The jars run on every system; only the content differs from the editor's.
    String appDirectory = name + "/" + target.appDirectory + "/";
    for (Path jar : jars(kit)) {
      output.add(appDirectory + jar.getFileName(), jar, false);
    }
    output.add(appDirectory + CONTENT_JAR, content, false);
  }

  private static List<Path> jars(Kit kit) throws IOException {
    return files(kit.appDirectory()).stream()
        .filter(jar -> jar.getFileName().toString().endsWith(".jar"))
        .filter(jar -> !jar.getFileName().toString().equals(CONTENT_JAR))
        .toList();
  }

  // Like writeImage, but the app keeps its links, and its signature covers the changed files.
  private static void writeApp(Kit kit, Path image, String gameName, byte[] content, Path archive)
      throws IOException {
    // macOS looks for the launcher named in the Info.plist in decomposed form, and the signature
    // only seals it as the launcher if the file has the same form.
    String name = Normalizer.normalize(gameName, Normalizer.Form.NFD);
    Target mac = Target.MACOS;
    String launcher = mac.launcher(kit.name());
    String config = mac.config(kit.name());
    String app = name + ".app/";
    String appDirectory = mac.appDirectory + "/";
    MacAppSignature signature =
        new MacAppSignature(Files.readString(image.resolve(MacAppSignature.CODE_RESOURCES)));
    try (UnixZip zip = new UnixZip(archive)) {
      for (Path file : files(image)) {
        String path = relative(image, file);
        if (path.startsWith(mac.exportDirectory() + "/")
            || (path.startsWith(appDirectory) && path.endsWith(".jar"))
            || path.equals(launcher)
            || path.equals(MacAppSignature.INFO_PLIST)
            || path.equals(MacAppSignature.CODE_RESOURCES)) continue;
        // From the signature, as the download for Windows has files for the links of the kit.
        String linkTarget = signature.sealedLink(path);
        if (linkTarget != null) {
          signature.link(path, linkTarget);
          zip.link(app + path, linkTarget);
          continue;
        }
        byte[] data = Files.readAllBytes(file);
        if (path.equals(config)) {
          // The launcher sets the data folder of the app, which takes the name of the game; it
          // reads an unescaped $ as the start of an environment variable.
          path = mac.config(name);
          data =
              new String(data, StandardCharsets.UTF_8)
                  .replace(
                      APPLICATION_SUPPORT + kit.name(),
                      APPLICATION_SUPPORT + name.replace("$", "\\$"))
                  .getBytes(StandardCharsets.UTF_8);
        }
        signature.file(path, data);
        zip.file(app + path, data, mac.executable(path));
      }
      for (Path jar : jars(kit)) {
        byte[] data = Files.readAllBytes(jar);
        signature.file(appDirectory + jar.getFileName(), data);
        zip.file(app + appDirectory + jar.getFileName(), data, false);
      }
      signature.file(appDirectory + CONTENT_JAR, content);
      zip.file(app + appDirectory + CONTENT_JAR, content, false);
      writeSignedLauncher(kit, image, name, signature, zip);
    }
  }

  // The launcher signs the Info.plist and the sealed resources of all other files of the app.
  private static void writeSignedLauncher(
      Kit kit, Path image, String name, MacAppSignature signature, UnixZip zip) throws IOException {
    // A bundle ID of the game's own, so macOS does not take it for the editor or another game; the
    // hash tells apart names that differ only in other characters than Latin letters and digits.
    String readable =
        name.replaceAll("\\p{M}", "").replaceAll("[^A-Za-z0-9]+", "-").replaceAll("^-|-$", "");
    String hash = HexFormat.of().toHexDigits(name.hashCode());
    // The name of the game for every mention of the editor but its icon file: bundle name,
    // launcher and the request for the microphone, shown in the Dock, menu bar and dialogs.
    byte[] infoPlist =
        Files.readString(image.resolve(MacAppSignature.INFO_PLIST))
            .replaceAll(
                Pattern.quote(kit.name()) + "(?!\\.icns)",
                Matcher.quoteReplacement(MacAppSignature.xml(name)))
            .replaceFirst(
                "<key>CFBundleIdentifier</key>\\s*<string>[^<]*",
                "$0." + (readable.isEmpty() ? hash : readable + "-" + hash))
            .getBytes(StandardCharsets.UTF_8);
    byte[] codeResources = signature.codeResources();
    byte[] launcher = Files.readAllBytes(image.resolve(Target.MACOS.launcher(kit.name())));
    MacAppSignature.sign(launcher, infoPlist, codeResources);
    String app = name + ".app/";
    zip.file(app + MacAppSignature.INFO_PLIST, infoPlist, false);
    zip.file(app + MacAppSignature.CODE_RESOURCES, codeResources, false);
    zip.file(app + Target.MACOS.launcher(name), launcher, true);
  }

  private static List<Path> files(Path directory) throws IOException {
    try (Stream<Path> files = Files.walk(directory)) {
      return files.filter(Files::isRegularFile).sorted(Comparator.naturalOrder()).toList();
    }
  }

  private static String relative(Path root, Path file) {
    return root.relativize(file).toString().replace('\\', '/');
  }

  // An archive the files of an exported game are written to.
  private interface Archive extends AutoCloseable {
    void add(String path, byte[] data, boolean executable) throws IOException;

    void add(String path, Path file, boolean executable) throws IOException;

    @Override
    void close() throws IOException;
  }

  private static Archive zip(Path file) throws IOException {
    ZipOutputStream zip =
        new ZipOutputStream(new BufferedOutputStream(Files.newOutputStream(file)));
    // Most of the size are jars, which are compressed already.
    zip.setLevel(Deflater.BEST_SPEED);
    return new Archive() {
      @Override
      public void add(String path, byte[] data, boolean executable) throws IOException {
        put(zip, path, data);
      }

      @Override
      public void add(String path, Path file, boolean executable) throws IOException {
        zip.putNextEntry(new ZipEntry(path));
        Files.copy(file, zip);
        zip.closeEntry();
      }

      @Override
      public void close() throws IOException {
        zip.close();
      }
    };
  }

  // A minimal ustar writer: zip archives lose the executable permissions on Linux.
  private static Archive tar(Path file) throws IOException {
    OutputStream tar =
        new GZIPOutputStream(new BufferedOutputStream(Files.newOutputStream(file)), 1 << 16);
    return new Archive() {
      @Override
      public void add(String path, byte[] data, boolean executable) throws IOException {
        tar.write(tarHeader(path, data.length, executable ? 0755 : 0644));
        tar.write(data);
        pad(data.length);
      }

      @Override
      public void add(String path, Path file, boolean executable) throws IOException {
        long size = Files.size(file);
        tar.write(tarHeader(path, size, executable ? 0755 : 0644));
        Files.copy(file, tar);
        pad(size);
      }

      private void pad(long size) throws IOException {
        tar.write(new byte[(int) ((512 - size % 512) % 512)]);
      }

      @Override
      public void close() throws IOException {
        tar.write(new byte[1024]);
        tar.close();
      }
    };
  }

  private static byte[] tarHeader(String path, long size, int mode) throws IOException {
    byte[] header = new byte[512];
    byte[] name = path.getBytes(StandardCharsets.UTF_8);
    String prefix = "";
    if (name.length > 100) {
      // ustar splits long paths at a slash into a prefix and a name.
      int split = -1;
      for (int slash = path.indexOf('/'); slash > 0; slash = path.indexOf('/', slash + 1)) {
        if (utf8(path.substring(slash + 1)) <= 100 && utf8(path.substring(0, slash)) <= 155) {
          split = slash;
          break;
        }
      }
      if (split < 0) throw new IOException("Path too long for the archive: " + path);
      prefix = path.substring(0, split);
      name = path.substring(split + 1).getBytes(StandardCharsets.UTF_8);
    }
    System.arraycopy(name, 0, header, 0, name.length);
    octal(header, 100, 8, mode);
    octal(header, 108, 8, 0);
    octal(header, 116, 8, 0);
    octal(header, 124, 12, size);
    octal(header, 136, 12, System.currentTimeMillis() / 1000);
    header[156] = '0';
    byte[] magic = "ustar\u000000".getBytes(StandardCharsets.US_ASCII);
    System.arraycopy(magic, 0, header, 257, magic.length);
    byte[] prefixBytes = prefix.getBytes(StandardCharsets.UTF_8);
    System.arraycopy(prefixBytes, 0, header, 345, prefixBytes.length);
    for (int i = 148; i < 156; i++) header[i] = ' ';
    long checksum = 0;
    for (byte value : header) checksum += value & 0xff;
    octal(header, 148, 7, checksum);
    return header;
  }

  private static int utf8(String text) {
    return text.getBytes(StandardCharsets.UTF_8).length;
  }

  // Writes a zero-padded octal number followed by a NUL byte.
  private static void octal(byte[] header, int offset, int length, long value) {
    String digits = Long.toOctalString(value);
    String padded = "0".repeat(Math.max(0, length - 1 - digits.length())) + digits;
    byte[] bytes = padded.getBytes(StandardCharsets.US_ASCII);
    System.arraycopy(bytes, 0, header, offset, length - 1);
    header[offset + length - 1] = 0;
  }
}
