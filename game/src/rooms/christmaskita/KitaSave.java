package rooms.christmaskita;

import engine.utils.logging.DungeonLogger;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Optional;
import java.util.UUID;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * Run identity and tracking decision of the Christmas Kita room, next to the engine's savegame.
 *
 * <p>The engine's savegame keeps the progress but neither the tracking decision nor a run ID that
 * the room could read before the server starts. A continued run takes its run ID from here, so its
 * tracking events stay in one run; the decision survives every launch, so the main menu asks only
 * once. Old savegames without this file continue as a new run ID.
 */
final class KitaSave {
  private static final Path PATH = Path.of("christmaskita-run-save.json");
  private static final DungeonLogger LOGGER = DungeonLogger.getLogger(KitaSave.class);
  private static final JsonMapper JSON =
      JsonMapper.builder()
          .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
          .enable(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES)
          .build();

  private KitaSave() {}

  /**
   * Reads the run data.
   *
   * @return the valid run data, or empty for a missing or malformed file
   */
  static Optional<RunData> read() {
    return read(PATH);
  }

  static Optional<RunData> read(Path path) {
    if (!Files.isRegularFile(path)) return Optional.empty();
    try {
      return Optional.ofNullable(JSON.readValue(Files.readString(path), RunData.class));
    } catch (IOException | RuntimeException exception) {
      LOGGER.warn("Could not read Christmas Kita run data: {}", exception.getMessage());
      return Optional.empty();
    }
  }

  /**
   * Replaces the run data.
   *
   * @param data run data to write
   */
  static void write(RunData data) {
    write(PATH, data);
  }

  static void write(Path path, RunData data) {
    Path absolute = path.toAbsolutePath();
    Path temporary = absolute.resolveSibling(absolute.getFileName() + ".tmp");
    try {
      Files.writeString(temporary, JSON.writerWithDefaultPrettyPrinter().writeValueAsString(data));
      try {
        Files.move(
            temporary,
            absolute,
            StandardCopyOption.REPLACE_EXISTING,
            StandardCopyOption.ATOMIC_MOVE);
      } catch (AtomicMoveNotSupportedException ignored) {
        Files.move(temporary, absolute, StandardCopyOption.REPLACE_EXISTING);
      }
    } catch (IOException exception) {
      LOGGER.warn("Could not write Christmas Kita run data: {}", exception.getMessage());
    }
  }

  /**
   * Stores a tracking decision and keeps the run ID of the file.
   *
   * @param consent tracking decision
   */
  static void updateTrackingConsent(Boolean consent) {
    updateTrackingConsent(PATH, consent);
  }

  static void updateTrackingConsent(Path path, Boolean consent) {
    UUID runId = read(path).map(RunData::runId).orElseGet(UUID::randomUUID);
    write(path, new RunData(runId, consent));
  }

  /**
   * Run data of the room.
   *
   * @param runId run ID of the last started run
   * @param trackingConsent tracking decision, null while undecided
   */
  record RunData(UUID runId, Boolean trackingConsent) {

    /**
     * Validates the run data.
     *
     * @param runId run ID of the last started run
     * @param trackingConsent tracking decision, null while undecided
     */
    RunData {
      if (runId == null) throw new IllegalArgumentException("Missing run ID.");
    }
  }
}
