package feature.leveleditor.standalone;

import static feature.leveleditor.standalone.GameExporter.Target.MACOS;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Tests the export of a game as an app for macOS. */
class GameExporterTest {

  // Offsets in the fake launcher: signature, code directory and its first page hash.
  private static final int SIGNATURE = 64;
  private static final int DIRECTORY = SIGNATURE + 20;
  private static final int PAGES = 44 + 3 * 32;

  @TempDir Path dir;

  @Test
  void macAppIsNamedAfterTheGameAndSignedForItsFiles() throws Exception {
    Path app = dir.resolve("Editor.app/Contents");
    write(
        app.resolve("Info.plist"),
        "<key>CFBundleIdentifier</key>\n<string>id</string><string>Editor.icns of Editor</string>");
    write(app.resolve("app/Editor.cfg"), "-Duser.dir=$HOME/Library/Application Support/Editor\n");
    write(app.resolve("app/game.jar"), "game");
    write(app.resolve("app/" + GameExporter.CONTENT_JAR), "");
    write(app.resolve("runtime/Contents/Home/lib/jrt-fs.jar"), "jrt");
    // A link as in the download for Windows: a file, but sealed as a link.
    write(app.resolve("runtime/LICENSE"), "license");
    write(app.resolve("export/windows/Editor.exe"), "exe");
    write(
        app.resolve("_CodeSignature/CodeResources"),
        "<key>files</key><key>runtime/LICENSE</key><dict><key>symlink</key><string>legal/LICENSE"
            + "</string></dict><key>rules</key>x");
    Files.createDirectories(app.resolve("MacOS"));
    Files.write(app.resolve("MacOS/Editor"), launcher());
    EditorProjects projects = new EditorProjects(dir.resolve("data"));
    write(projects.levelFile("project"), "{}");
    GameExporter.Kit kit = new GameExporter.Kit(app.getParent(), "Editor", MACOS);

    List<Path> archives =
        GameExporter.export(kit, projects, "project", "Ca$h & Röll", List.of(MACOS), dir, s -> {});

    assertEquals(dir.resolve("Ca$h & Röll-macos-arm64.zip"), archives.getFirst());
    try (FileSystem zip =
        FileSystems.newFileSystem(archives.getFirst(), Map.of("enablePosixFileAttributes", true))) {
      String decomposed = "Ca$h & Ro\u0308ll";
      Path game = zip.getPath(decomposed + ".app/Contents");
      byte[] plist = Files.readAllBytes(game.resolve("Info.plist"));
      assertEquals(
          "<key>CFBundleIdentifier</key>\n<string>id.Ca-h-Roll-15f5ea33</string>"
              + "<string>Editor.icns of Ca$h &amp; Ro\u0308ll</string>",
          new String(plist));
      byte[] config = Files.readAllBytes(game.resolve("app/" + decomposed + ".cfg"));
      assertEquals(
          "-Duser.dir=$HOME/Library/Application Support/Ca\\$h & Ro\u0308ll\n", new String(config));
      assertTrue(Files.size(game.resolve("app/" + GameExporter.CONTENT_JAR)) > 0);
      assertFalse(Files.exists(game.resolve("export")));
      assertTrue(Files.exists(game.resolve("runtime/Contents/Home/lib/jrt-fs.jar")));
      assertEquals("legal/LICENSE", Files.readString(game.resolve("runtime/LICENSE")));

      Path launcher = game.resolve("MacOS/" + decomposed);
      assertTrue(executable(launcher));
      byte[] resources = Files.readAllBytes(game.resolve("_CodeSignature/CodeResources"));
      assertTrue(
          new String(resources)
              .contains(
                  "<key>app/Ca$h &amp; Ro\u0308ll.cfg</key>\n\t\t<dict><key>hash2</key><data>"
                      + Base64.getEncoder().encodeToString(sha256(config))));
      byte[] signed = Files.readAllBytes(launcher);
      int pages = DIRECTORY + PAGES;
      assertArrayEquals(sha256(plist), Arrays.copyOfRange(signed, pages - 32, pages));
      assertArrayEquals(sha256(resources), Arrays.copyOfRange(signed, pages - 96, pages - 64));
    }
  }

  // A Mach-O file with an ad-hoc signature: one code directory with three special slots.
  private static byte[] launcher() {
    ByteBuffer file = ByteBuffer.allocate(DIRECTORY + PAGES + 32).order(ByteOrder.LITTLE_ENDIAN);
    // Magic, one load command: LC_CODE_SIGNATURE, 16 bytes long, with the signature's offset.
    file.putInt(0, 0xFEEDFACF).putInt(16, 1).putInt(32, 0x1D).putInt(36, 16).putInt(40, SIGNATURE);
    // Super blob with one blob, the code directory, 20 bytes after its start.
    file.order(ByteOrder.BIG_ENDIAN).putInt(SIGNATURE + 8, 1).putInt(SIGNATURE + 16, 20);
    // Code directory: offset of the first page hash, number of special slots, SHA-256.
    file.putInt(DIRECTORY + 16, PAGES).putInt(DIRECTORY + 24, 3).put(DIRECTORY + 37, (byte) 2);
    return file.array();
  }

  private static boolean executable(Path file) throws Exception {
    return Files.getPosixFilePermissions(file).contains(PosixFilePermission.OWNER_EXECUTE);
  }

  private static byte[] sha256(byte[] data) throws Exception {
    return MessageDigest.getInstance("SHA-256").digest(data);
  }

  private static void write(Path file, String text) throws Exception {
    Files.createDirectories(file.getParent());
    Files.writeString(file, text);
  }
}
