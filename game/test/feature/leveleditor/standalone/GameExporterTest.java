package feature.leveleditor.standalone;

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
    write(app.resolve("Info.plist"), "<key>CFBundleName</key><string>Editor</string>");
    write(app.resolve("app/Editor.cfg"), "-Duser.dir=$HOME/Library/Application Support/Editor\n");
    write(app.resolve("app/game.jar"), "game");
    write(app.resolve("app/" + GameExporter.CONTENT_JAR), "");
    write(app.resolve("runtime/Contents/Home/bin/java"), "java");
    write(app.resolve("export/windows/Editor.exe"), "exe");
    write(app.resolve("_CodeSignature/CodeResources"), "<key>files</key><key>rules</key>x");
    Files.createDirectories(app.resolve("MacOS"));
    Files.write(app.resolve("MacOS/Editor"), launcher());
    EditorProjects projects = new EditorProjects(dir.resolve("data"));
    write(projects.levelFile("project"), "{}");
    GameExporter.Kit kit =
        new GameExporter.Kit(app.getParent(), "Editor", GameExporter.Target.MACOS);

    List<Path> archives =
        GameExporter.export(
            kit,
            projects,
            "project",
            "Rock & Roll",
            List.of(GameExporter.Target.MACOS),
            dir,
            s -> {});

    assertEquals(dir.resolve("Rock & Roll-macos-arm64.zip"), archives.getFirst());
    try (FileSystem zip =
        FileSystems.newFileSystem(archives.getFirst(), Map.of("enablePosixFileAttributes", true))) {
      Path game = zip.getPath("Rock & Roll.app/Contents");
      byte[] plist = Files.readAllBytes(game.resolve("Info.plist"));
      assertEquals("<key>CFBundleName</key><string>Rock &amp; Roll</string>", new String(plist));
      byte[] config = Files.readAllBytes(game.resolve("app/Rock & Roll.cfg"));
      assertEquals(
          "-Duser.dir=$HOME/Library/Application Support/Rock & Roll\n", new String(config));
      assertTrue(Files.size(game.resolve("app/" + GameExporter.CONTENT_JAR)) > 0);
      assertFalse(Files.exists(game.resolve("export")));
      assertTrue(executable(game.resolve("runtime/Contents/Home/bin/java")));
      assertFalse(executable(game.resolve("app/game.jar")));

      Path launcher = game.resolve("MacOS/Rock & Roll");
      assertTrue(executable(launcher));
      byte[] resources = Files.readAllBytes(game.resolve("_CodeSignature/CodeResources"));
      assertTrue(
          new String(resources)
              .contains(
                  "<key>app/Rock &amp; Roll.cfg</key>\n\t\t<dict><key>hash2</key><data>"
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
    file.putInt(0, 0xFEEDFACF).putInt(16, 1).putInt(32, 0x1D).putInt(36, 16).putInt(40, SIGNATURE);
    file.order(ByteOrder.BIG_ENDIAN).putInt(SIGNATURE + 8, 1).putInt(SIGNATURE + 16, 20);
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
