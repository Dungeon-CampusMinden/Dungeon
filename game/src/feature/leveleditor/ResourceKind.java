package feature.leveleditor;

import feature.prefabs.PrefabPropertyType;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Kinds of files a level uses, e.g. the images shown by its prefabs. */
public enum ResourceKind {
  /** Images, named by their path, e.g. {@code images/custom/map.png}. */
  IMAGE("Image", "images/custom", List.of("png", "jpg", "jpeg")),
  /** Sounds, named by their file name without extension, e.g. {@code door} for a door sound. */
  SOUND("Sound", "sounds", List.of("wav"));

  private final String displayName;
  private final String folder;
  private final List<String> extensions;

  ResourceKind(String displayName, String folder, List<String> extensions) {
    this.displayName = displayName;
    this.folder = folder;
    this.extensions = extensions;
  }

  /**
   * Returns the kind of a file, by its extension.
   *
   * @param path internal path or file name
   * @return its kind, empty if a level can not use the file
   */
  public static Optional<ResourceKind> of(String path) {
    String extension = extension(path);
    for (ResourceKind kind : values()) {
      if (kind.extensions.contains(extension)) return Optional.of(kind);
    }
    return Optional.empty();
  }

  /**
   * Returns the kind of file a property names.
   *
   * @param type type of the property
   * @return the kind, empty if the property names no file
   */
  public static Optional<ResourceKind> of(PrefabPropertyType type) {
    return switch (type) {
      case IMAGE -> Optional.of(IMAGE);
      case SOUND -> Optional.of(SOUND);
      default -> Optional.empty();
    };
  }

  /**
   * Returns the lower-case extension of a file name.
   *
   * @param fileName file name or path
   * @return the extension without dot, empty if there is none
   */
  public static String extension(String fileName) {
    int slash = fileName.lastIndexOf('/');
    int dot = fileName.lastIndexOf('.');
    return dot <= slash ? "" : fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
  }

  /**
   * Returns the readable name of the kind.
   *
   * @return e.g. {@code Image}
   */
  public String displayName() {
    return displayName;
  }

  /**
   * Returns the folder the files of this kind are added to.
   *
   * @return internal path of the folder, e.g. {@code images/custom}
   */
  public String folder() {
    return folder;
  }

  /**
   * Returns the extensions of the files of this kind.
   *
   * @return lower-case extensions without dot
   */
  public List<String> extensions() {
    return extensions;
  }

  /**
   * Returns how a property names a file of this kind.
   *
   * @param path internal path of the file
   * @return the path for images, the file name without extension for sounds
   */
  public String value(String path) {
    if (this == IMAGE) return path;
    String fileName = path.substring(path.lastIndexOf('/') + 1);
    int dot = fileName.lastIndexOf('.');
    return dot < 0 ? fileName : fileName.substring(0, dot);
  }
}
