package rooms.lasthour.network;

import engine.Entity;
import engine.network.EntityStateSync;
import engine.network.codec.Attributes;
import feature.hud.AutoSaveIndicator;
import rooms.lasthour.level.LastHourLevel;
import rooms.lasthour.modules.computer.ComputerStateComponent;
import rooms.lasthour.modules.computer.ComputerStateComponentCodec;

/**
 * Shares the progress and virus state of the Last Hour computer with every client, and the revision
 * of the room's last autosave, which clients confirm with the {@link AutoSaveIndicator}.
 *
 * <p>The computer state travels as one value through {@link ComputerStateComponentCodec}, which the
 * room registers in every runtime. It changes rarely, so resending it whole costs little.
 */
public final class ComputerStateSync implements EntityStateSync {

  private static final Attributes.Key<ComputerStateComponent> COMPUTER =
      Attributes.Key.of("lastHour.computer", ComputerStateComponent.class);
  private static final Attributes.Key<Integer> SAVE_REVISION =
      Attributes.Key.of("lastHour.saveRevision", Integer.class);

  /** Claims the drawless entity that holds the computer state. */
  @Override
  public boolean claims(Entity entity) {
    return entity.isPresent(ComputerStateComponent.class);
  }

  @Override
  public void write(Entity entity, Attributes.Builder state) {
    entity
        .fetch(ComputerStateComponent.class)
        .ifPresent(computer ->
            state.put(COMPUTER, computer).put(SAVE_REVISION, LastHourLevel.saveRevision()));
  }

  @Override
  public void apply(Entity entity, Attributes state) {
    state
        .find(COMPUTER)
        .filter(computer ->
            entity.fetch(ComputerStateComponent.class).filter(computer::equals).isEmpty())
        .ifPresent(entity::add);
    state
        .find(SAVE_REVISION)
        .ifPresent(revision -> AutoSaveIndicator.acceptRevision(String.valueOf(revision)));
  }
}
