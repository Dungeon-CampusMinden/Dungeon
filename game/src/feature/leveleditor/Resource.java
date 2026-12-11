package feature.leveleditor;

import engine.level.elements.ILevel;
import engine.utils.CustomAssets;
import engine.utils.GameAssets;
import feature.prefabs.Prefab;
import feature.prefabs.PrefabInstance;
import feature.prefabs.PrefabProperty;
import feature.prefabs.PrefabRegistry;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * A file a level can use, e.g. an image shown by a prefab: one of the game's assets, or one added
 * to the project of the standalone level editor, see {@link CustomAssets}.
 *
 * @param kind kind of the file
 * @param path internal path, e.g. {@code images/custom/map.png}
 * @param custom whether the file was added to the project
 */
public record Resource(ResourceKind kind, String path, boolean custom) {

  private static List<Resource> game;

  /**
   * Lists the files added to the project, by kind and name.
   *
   * @return the files of the custom asset directory; empty outside the standalone editor
   */
  public static List<Resource> customFiles() {
    return of(CustomAssets.paths(), true)
        .sorted(
            Comparator.comparing(Resource::kind)
                .thenComparing(Resource::name, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Resource::fileName))
        .toList();
  }

  /**
   * Lists the game's files, by path.
   *
   * @return the images and sounds of the game
   */
  public static List<Resource> gameFiles() {
    if (game == null || game.isEmpty()) {
      game = of(GameAssets.paths(), false).sorted(Comparator.comparing(Resource::path)).toList();
    }
    return game;
  }

  private static Stream<Resource> of(List<String> paths, boolean custom) {
    return paths.stream()
        .flatMap(
            path -> ResourceKind.of(path).map(kind -> new Resource(kind, path, custom)).stream());
  }

  /**
   * Finds the file a property names, the project's before the game's.
   *
   * @param kind kind of the file
   * @param value value of the property, see {@link ResourceKind#value(String)}
   * @return the file, empty if there is none
   */
  public static Optional<Resource> find(ResourceKind kind, String value) {
    return Stream.concat(customFiles().stream(), gameFiles().stream())
        .filter(resource -> resource.kind == kind && resource.value().equals(value))
        .findFirst();
  }

  /**
   * Returns the file name.
   *
   * @return e.g. {@code map.png}
   */
  public String fileName() {
    return path.substring(path.lastIndexOf('/') + 1);
  }

  /**
   * Returns the file name without extension.
   *
   * @return e.g. {@code map}
   */
  public String name() {
    String fileName = fileName();
    int dot = fileName.lastIndexOf('.');
    return dot < 0 ? fileName : fileName.substring(0, dot);
  }

  /**
   * Returns the folder of the file.
   *
   * @return its internal path, e.g. {@code items/rpg}; empty for a file at the top
   */
  public String folder() {
    int slash = path.lastIndexOf('/');
    return slash < 0 ? "" : path.substring(0, slash);
  }

  /**
   * Returns how properties name the file.
   *
   * @return the property value, see {@link ResourceKind#value(String)}
   */
  public String value() {
    return kind.value(path);
  }

  /**
   * Lists the prefabs of a level that use the file in one of their properties.
   *
   * @param level the level
   * @return names of the prefab instances
   */
  public List<String> users(ILevel level) {
    return level.prefabs().stream()
        .filter(instance -> !naming(instance).isEmpty())
        .map(PrefabInstance::name)
        .toList();
  }

  /**
   * Makes the properties of a level that name the file name another one, e.g. after the file was
   * renamed.
   *
   * @param level the level, changed in place
   * @param value the new property value, see {@link ResourceKind#value(String)}
   * @return names of the changed prefab instances
   */
  public List<String> renameIn(ILevel level, String value) {
    List<String> changed = new ArrayList<>();
    List<PrefabInstance> prefabs = level.prefabs();
    for (int index = 0; index < prefabs.size(); index++) {
      PrefabInstance instance = prefabs.get(index);
      List<PrefabProperty<String>> properties = naming(instance);
      if (properties.isEmpty()) continue;
      for (PrefabProperty<String> property : properties) instance = property.set(instance, value);
      prefabs.set(index, instance);
      changed.add(instance.name());
    }
    return changed;
  }

  // The properties of an instance that name this file.
  @SuppressWarnings("unchecked")
  private List<PrefabProperty<String>> naming(PrefabInstance instance) {
    Optional<Prefab> prefab = PrefabRegistry.find(instance.type());
    if (prefab.isEmpty()) return List.of();
    List<PrefabProperty<String>> naming = new ArrayList<>();
    for (PrefabProperty<?> property : prefab.get().properties()) {
      if (ResourceKind.of(property.type()).orElse(null) != kind) continue;
      PrefabProperty<String> text = (PrefabProperty<String>) property;
      try {
        if (text.get(instance).equals(value())) naming.add(text);
      } catch (RuntimeException e) {
        // An invalid value names no file.
      }
    }
    return naming;
  }
}
