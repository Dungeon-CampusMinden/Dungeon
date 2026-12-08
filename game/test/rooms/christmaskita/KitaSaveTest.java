package rooms.christmaskita;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Tests the run data file of the Christmas Kita. */
class KitaSaveTest {

  @TempDir Path dir;

  @Test
  void changingTheDecisionKeepsTheRunId() {
    Path file = dir.resolve("run.json");
    UUID runId = UUID.randomUUID();
    KitaSave.write(file, new KitaSave.RunData(runId, null));

    KitaSave.updateTrackingConsent(file, false);

    assertEquals(Optional.of(new KitaSave.RunData(runId, false)), KitaSave.read(file));
  }

  @Test
  void malformedFilesReadAsNoData() throws IOException {
    Path file = dir.resolve("run.json");
    Files.writeString(file, "{\"trackingConsent\": true}");
    assertTrue(KitaSave.read(file).isEmpty());
    Files.writeString(file, "{\"runId\": \"" + UUID.randomUUID() + "\"} trailing");
    assertTrue(KitaSave.read(file).isEmpty());
  }
}
