package escaperoom.foundation.multiplayer.bootstrap;

import engine.network.codec.Attributes;
import engine.network.messages.s2c.EntitySpawnEvent;

/** Exact data-only spawn marker that carries the Foundation room-input identity. */
public final class BootstrapMarker {
  /** Reserved marker attribute. */
  public static final Attributes.Key<String> KEY =
      Attributes.Key.of("foundation.bootstrap", String.class);

  private BootstrapMarker() {}

  /**
   * Returns whether an event carries the reserved Foundation bootstrap attribute.
   *
   * @param event candidate spawn event
   * @return true when the reserved key is present
   */
  public static boolean isMarker(final EntitySpawnEvent event) {
    return event != null && event.attributes().find(KEY).isPresent();
  }

  /**
   * Strictly decodes one correctly shaped Foundation bootstrap marker.
   *
   * @param event exact marker event
   * @return validated canonical complete DEER-project identity
   */
  public static String decode(final EntitySpawnEvent event) {
    if (event == null
        || event.positionComponent() != null
        || event.drawInfo() != null
        || event.playerComponent() != null
        || event.shaderComponent() != null
        || event.characterClassId() != 0
        || event.attributes().names().size() != 1
        || event.attributes().find(KEY).isEmpty()) {
      throw new IllegalArgumentException("invalid Foundation bootstrap marker shape");
    }
    return requireRoomInputSha256(event.attributes().require(KEY));
  }

  static String requireRoomInputSha256(final String roomInputSha256) {
    if (roomInputSha256 == null || !roomInputSha256.matches("[0-9a-f]{64}")) {
      throw new IllegalArgumentException(
          "Foundation room input identity must be lowercase SHA-256");
    }
    return roomInputSha256;
  }
}
