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
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.util.zip.Deflater;
import java.util.zip.GZIPOutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Exports a project of the standalone level editor as a game for Windows and Linux.
 *
 * <p>An exported game is a copy of the editor's own application image: the jars from its app
 * directory, the launcher and Java runtime of the target system, and a {@link #CONTENT_JAR} that
 * replaces the empty one of the editor. It holds the level ({@link
 * DungeonLevelEditor#CONTENT_LEVEL}), the custom assets and their list ({@link
 * CustomAssets#ASSET_LIST}), which makes the application start as the game. The launcher and its
 * configuration are renamed after the game.
 *
 * <p>The launcher and runtime of the other system come from the export kit of the editor, the image
 * of that system without jars in {@code export/<system>/} of the editor's image.
 */
public final class GameExporter {

  /** Jar holding the content of an exported game; empty in the editor. */
  public static final String CONTENT_JAR = "content.jar";

  // Set by jpackage launchers: the path of the launcher.
  private static final String APP_PATH_PROPERTY = "jpackage.app-path";

  private GameExporter() {}

  /** Systems a game can be exported for, with the layout of their application images. */
  public enum Target {
    /** Windows, exported as a zip archive. */
    WINDOWS("windows", "zip", "app"),
    /** Linux, exported as a tar.gz archive keeping the executable permissions. */
    LINUX("linux", "tar.gz", "lib/app");

    private final String id;
    private final String extension;
    private final String appDirectory;

    Target(String id, String extension, String appDirectory) {
      this.id = id;
      this.extension = extension;
      this.appDirectory = appDirectory;
    }

    /**
     * Returns the target of the running system.
     *
     * @return Windows on Windows, otherwise Linux
     */
    public static Target current() {
      return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win")
          ? WINDOWS
          : LINUX;
    }

    /**
     * Returns the readable name of the system.
     *
     * @return e.g. {@code Windows}
     */
    public String displayName() {
      return id.substring(0, 1).toUpperCase(Locale.ROOT) + id.substring(1);
    }

    private String launcher(String name) {
      return this == WINDOWS ? name + ".exe" : "bin/" + name;
    }

    private String config(String name) {
      return appDirectory + "/" + name + ".cfg";
    }

    private boolean executable(String path) {
      return path.startsWith("bin/")
          || path.startsWith("lib/runtime/bin/")
          || path.equals("lib/runtime/lib/jspawnhelper")
          || path.endsWith(".so");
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
      Path image = system == target ? root : root.resolve("export").resolve(system.id);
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
    Path root = target == Target.WINDOWS ? launcher.getParent() : launcher.getParent().getParent();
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
      try (Archive output = target == Target.WINDOWS ? zip(temporary) : tar(temporary)) {
        writeImage(kit, image, target, name, content, output);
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
    for (Path jar : files(kit.appDirectory())) {
      String fileName = jar.getFileName().toString();
      if (!fileName.endsWith(".jar") || fileName.equals(CONTENT_JAR)) continue;
      output.add(appDirectory + fileName, jar, false);
    }
    output.add(appDirectory + CONTENT_JAR, content, false);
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
