package engine.network.messages.s2c;

import engine.Entity;
import engine.components.DrawComponent;
import engine.components.PlayerComponent;
import engine.components.PositionComponent;
import engine.network.codec.Attributes;
import engine.network.codec.ShaderComponentCodec;
import engine.network.messages.NetworkMessage;
import engine.network.messages.c2s.RequestEntitySpawn;
import engine.utils.components.draw.DrawComponentFactory;
import engine.utils.components.draw.DrawInfoData;
import feature.components.CharacterClassComponent;
import feature.shader.ShaderComponent;
import java.util.Objects;
import java.util.Optional;

/**
 * Server→client: spawn entity.
 *
 * <p>Expected max size: small (<= 256 bytes).
 *
 * <p>This should be sent in response to a {@link RequestEntitySpawn} message and if a new entity is
 * created on the server that the client needs to know about.
 *
 * <p>For entities without a draw component, {@code positionComponent} and {@code drawInfo} can be
 * absent; their state travels in {@code attributes}.
 *
 * @see CharacterClassComponent CharacterClassComponent for mapping characterClassId to
 *     CharacterClass
 */
public final class EntitySpawnEvent implements NetworkMessage {

  private final int entityId;
  private final String entityName;
  private final PositionComponent positionComponent;
  private final DrawInfoData drawInfo;
  private final PlayerComponent playerComponent;
  private final byte characterClassId;
  private final ShaderComponentState shaderComponent;
  private final Attributes attributes;

  /**
   * Constructs a spawn event from an entity; its {@link PositionComponent} and {@link
   * DrawComponent} are optional.
   *
   * @param entity the entity to create the event from
   * @param attributes state written by the entity state syncs
   */
  public EntitySpawnEvent(Entity entity, Attributes attributes) {
    this(
        entity.id(),
        entity.name(),
        entity.fetch(PositionComponent.class).orElse(null),
        entity.fetch(DrawComponent.class).map(DrawComponentFactory::toDrawInfo).orElse(null),
        entity.fetch(PlayerComponent.class).orElse(null),
        entity
            .fetch(CharacterClassComponent.class)
            .map(ccc -> (byte) ccc.characterClass().ordinal())
            .orElse((byte) 0),
        ShaderComponentCodec.toState(entity.fetch(ShaderComponent.class).orElse(null)),
        attributes);
  }

  /**
   * Constructs a spawn event without attributes.
   *
   * @param entityId the entity id
   * @param positionComponent the entity position component, may be null for data-only entities
   * @param drawInfo the draw info, may be null for data-only entities
   * @param playerComponent the player component, may be null
   * @param characterClassId the character class id
   */
  public EntitySpawnEvent(
      int entityId,
      PositionComponent positionComponent,
      DrawInfoData drawInfo,
      PlayerComponent playerComponent,
      byte characterClassId) {
    this(
        entityId,
        null,
        positionComponent,
        drawInfo,
        playerComponent,
        characterClassId,
        null,
        Attributes.EMPTY);
  }

  /**
   * Constructs a spawn event.
   *
   * @param entityId the entity id
   * @param entityName the entity name, may be null
   * @param positionComponent the entity position component, may be null for data-only entities
   * @param drawInfo the draw info, may be null for data-only entities
   * @param playerComponent the player component, may be null
   * @param characterClassId the character class id
   * @param shaderComponent synchronized shader state, may be null
   * @param attributes state written by the entity state syncs
   */
  public EntitySpawnEvent(
      int entityId,
      String entityName,
      PositionComponent positionComponent,
      DrawInfoData drawInfo,
      PlayerComponent playerComponent,
      byte characterClassId,
      ShaderComponentState shaderComponent,
      Attributes attributes) {
    this.entityId = entityId;
    this.entityName = entityName;
    this.positionComponent = positionComponent;
    this.drawInfo = drawInfo;
    this.playerComponent = playerComponent;
    this.characterClassId = characterClassId;
    this.shaderComponent = shaderComponent;
    this.attributes = Objects.requireNonNull(attributes, "attributes");
  }

  /**
   * Creates a builder for {@link EntitySpawnEvent}.
   *
   * @return a new builder instance
   */
  public static Builder builder() {
    return new Builder();
  }

  /**
   * Gets the unique id of the entity.
   *
   * @return the entity id
   */
  public int entityId() {
    return entityId;
  }

  /**
   * Gets the entity name.
   *
   * @return the name, or empty if the event carries none
   */
  public Optional<String> entityName() {
    return Optional.ofNullable(entityName);
  }

  /**
   * Gets the entity position component.
   *
   * @return the position component, or null for data-only entities
   */
  public PositionComponent positionComponent() {
    return positionComponent;
  }

  /**
   * Gets draw info for the entity.
   *
   * @return the draw info, or null for data-only entities
   */
  public DrawInfoData drawInfo() {
    return drawInfo;
  }

  /**
   * Gets player component info for hero entities.
   *
   * @return the player component, or null if not a player entity
   */
  public PlayerComponent playerComponent() {
    return playerComponent;
  }

  /**
   * Gets character class id for player entities.
   *
   * @return the character class id (0 if absent)
   */
  public byte characterClassId() {
    return characterClassId;
  }

  /**
   * Gets synchronized shader component state.
   *
   * @return shader component state, or null when absent
   */
  public ShaderComponentState shaderComponent() {
    return shaderComponent;
  }

  /**
   * Gets the state the entity state syncs wrote.
   *
   * @return the attributes, empty if there are none
   */
  public Attributes attributes() {
    return attributes;
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if (!(obj instanceof EntitySpawnEvent other)) {
      return false;
    }
    return entityId == other.entityId
        && Objects.equals(entityName, other.entityName)
        && characterClassId == other.characterClassId
        && Objects.equals(positionComponent, other.positionComponent)
        && Objects.equals(drawInfo, other.drawInfo)
        && Objects.equals(playerComponent, other.playerComponent)
        && Objects.equals(shaderComponent, other.shaderComponent)
        && Objects.equals(attributes, other.attributes);
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        entityId,
        entityName,
        positionComponent,
        drawInfo,
        playerComponent,
        characterClassId,
        shaderComponent,
        attributes);
  }

  @Override
  public String toString() {
    return "EntitySpawnEvent{"
        + "entityId="
        + entityId
        + ", entityName="
        + entityName
        + ", positionComponent="
        + positionComponent
        + ", drawInfo="
        + drawInfo
        + ", playerComponent="
        + playerComponent
        + ", characterClassId="
        + characterClassId
        + ", shaderComponent="
        + shaderComponent
        + ", attributes="
        + attributes
        + "}";
  }

  /** Builder for {@link EntitySpawnEvent}. */
  public static final class Builder {
    private int entityId;
    private String entityName;
    private PositionComponent positionComponent;
    private DrawInfoData drawInfo;
    private PlayerComponent playerComponent;
    private byte characterClassId;
    private ShaderComponentState shaderComponent;
    private Attributes attributes = Attributes.EMPTY;

    private Builder() {}

    /**
     * Sets the entity id.
     *
     * @param entityId the entity id
     * @return this builder
     */
    public Builder entityId(int entityId) {
      this.entityId = entityId;
      return this;
    }

    /**
     * Sets the entity name.
     *
     * @param entityName the entity name
     * @return this builder
     */
    public Builder entityName(String entityName) {
      this.entityName = entityName;
      return this;
    }

    /**
     * Sets the position component.
     *
     * @param positionComponent the position component
     * @return this builder
     */
    public Builder positionComponent(PositionComponent positionComponent) {
      this.positionComponent = positionComponent;
      return this;
    }

    /**
     * Sets draw info.
     *
     * @param drawInfo draw info
     * @return this builder
     */
    public Builder drawInfo(DrawInfoData drawInfo) {
      this.drawInfo = drawInfo;
      return this;
    }

    /**
     * Sets player component.
     *
     * @param playerComponent player component
     * @return this builder
     */
    public Builder playerComponent(PlayerComponent playerComponent) {
      this.playerComponent = playerComponent;
      return this;
    }

    /**
     * Sets character class id.
     *
     * @param characterClassId character class id
     * @return this builder
     */
    public Builder characterClassId(byte characterClassId) {
      this.characterClassId = characterClassId;
      return this;
    }

    /**
     * Sets synchronized shader component state.
     *
     * @param shaderComponent shader component state
     * @return this builder
     */
    public Builder shaderComponent(ShaderComponentState shaderComponent) {
      this.shaderComponent = shaderComponent;
      return this;
    }

    /**
     * Sets the state the entity state syncs wrote.
     *
     * @param attributes the attributes
     * @return this builder
     */
    public Builder attributes(Attributes attributes) {
      this.attributes = Objects.requireNonNull(attributes, "attributes");
      return this;
    }

    /**
     * Builds the event instance.
     *
     * @return a new {@link EntitySpawnEvent}
     */
    public EntitySpawnEvent build() {
      return new EntitySpawnEvent(
          entityId,
          entityName,
          positionComponent,
          drawInfo,
          playerComponent,
          characterClassId,
          shaderComponent,
          attributes);
    }
  }
}
