package feature.puzzle;

import engine.Entity;
import engine.network.EntityStateSync;
import engine.network.codec.Attributes;
import engine.utils.components.path.SimpleIPath;
import feature.components.ItemComponent;

/**
 * Carries what identifies a puzzle-piece world item, so a client generates the piece's texture
 * before it builds the item's draw component.
 */
public final class PuzzleNetworkSync implements EntityStateSync {

  /** The deterministic puzzle ID. */
  public static final Attributes.Key<String> PUZZLE_ID =
      Attributes.Key.of("puzzlePiece.puzzleId", String.class);

  /** The source image path. */
  public static final Attributes.Key<String> IMAGE_PATH =
      Attributes.Key.of("puzzlePiece.imagePath", String.class);

  /** The piece count. */
  public static final Attributes.Key<Integer> PIECE_COUNT =
      Attributes.Key.of("puzzlePiece.pieceCount", Integer.class);

  /** The deterministic slicing seed. */
  public static final Attributes.Key<Long> SEED = Attributes.Key.of("puzzlePiece.seed", Long.class);

  /** The compatible puzzle-family identifier. */
  public static final Attributes.Key<String> PIECE_FAMILY_ID =
      Attributes.Key.of("puzzlePiece.pieceFamilyId", String.class);

  static {
    PuzzlePieceItem.ensureRegistration();
  }

  @Override
  public void write(Entity entity, Attributes.Builder state) {
    ItemComponent component = entity.fetch(ItemComponent.class).orElse(null);
    if (component == null || !(component.item() instanceof PuzzlePieceItem piece)) return;
    state
        .put(PUZZLE_ID, piece.puzzleId())
        .put(IMAGE_PATH, piece.imagePath().pathString())
        .put(PIECE_COUNT, piece.pieceCount())
        .put(SEED, piece.seed())
        .put(PIECE_FAMILY_ID, piece.pieceFamilyId());
  }

  @Override
  public void apply(Entity entity, Attributes state) {}

  /** Registers the generated fragment textures of a puzzle piece. */
  @Override
  public void prepare(Attributes state) {
    String puzzleId = state.find(PUZZLE_ID).orElse(null);
    if (puzzleId == null) return;
    Puzzle puzzle =
        PuzzleMaker.ensurePuzzle(
            puzzleId,
            new SimpleIPath(state.require(IMAGE_PATH)),
            state.require(PIECE_COUNT),
            state.require(SEED),
            state.find(PIECE_FAMILY_ID).orElse(puzzleId));
    PuzzleTextureGenerator.ensureRegistered(puzzle);
  }
}
