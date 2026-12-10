package engine.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import java.util.List;

/**
 * The assets that ship with the game, as listed in the generated {@code internal_assets.txt}: a
 * classpath can not be listed. See {@link CustomAssets} for the assets added to a level.
 */
public final class GameAssets {

  private static final String ASSET_LIST = "internal_assets.txt";

  private static List<String> paths;

  private GameAssets() {}

  /**
   * Lists the internal paths of the game's assets.
   *
   * @return internal paths with forward slashes, e.g. {@code sounds/door.wav}; empty if the list is
   *     not available
   */
  public static List<String> paths() {
    if (paths != null) return paths;
    if (Gdx.files == null) return List.of();
    FileHandle list = Gdx.files.internal(ASSET_LIST);
    if (!list.exists()) return List.of();
    paths = list.readString().lines().map(String::strip).filter(path -> !path.isEmpty()).toList();
    return paths;
  }
}
