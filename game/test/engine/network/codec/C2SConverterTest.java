package engine.network.codec;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import engine.network.codec.converters.c2s.ConnectRequestConverter;
import engine.network.codec.converters.c2s.DebugPingConverter;
import engine.network.codec.converters.c2s.DebugTelemetryRequestConverter;
import engine.network.codec.converters.c2s.DialogResponseConverter;
import engine.network.codec.converters.c2s.InitialWorldReadyConverter;
import engine.network.codec.converters.c2s.InputMessageConverter;
import engine.network.codec.converters.c2s.RegisterUdpConverter;
import engine.network.codec.converters.c2s.RequestEntitySpawnConverter;
import engine.network.codec.converters.c2s.SnapshotAckConverter;
import engine.network.codec.converters.c2s.SoundFinishedConverter;
import engine.network.messages.c2s.ConnectRequest;
import engine.network.messages.c2s.DebugPing;
import engine.network.messages.c2s.DebugTelemetryRequest;
import engine.network.messages.c2s.DialogResponseMessage;
import engine.network.messages.c2s.InitialWorldReady;
import engine.network.messages.c2s.InputMessage;
import engine.network.messages.c2s.RegisterUdp;
import engine.network.messages.c2s.RequestEntitySpawn;
import engine.network.messages.c2s.SnapshotAck;
import engine.network.messages.c2s.SoundFinishedMessage;
import engine.utils.Point;
import engine.utils.Vector2;
import feature.entities.CharacterClass;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Tests for c2s message converters. */
public class C2SConverterTest {

  private static final float DELTA = 1e-6f;
  private static final ConnectRequestConverter CONNECT_REQUEST_CONVERTER =
      new ConnectRequestConverter();
  private static final InputMessageConverter INPUT_MESSAGE_CONVERTER = new InputMessageConverter();
  private static final DialogResponseConverter DIALOG_RESPONSE_CONVERTER =
      new DialogResponseConverter();
  private static final RegisterUdpConverter REGISTER_UDP_CONVERTER = new RegisterUdpConverter();
  private static final RequestEntitySpawnConverter REQUEST_ENTITY_SPAWN_CONVERTER =
      new RequestEntitySpawnConverter();
  private static final SoundFinishedConverter SOUND_FINISHED_CONVERTER =
      new SoundFinishedConverter();
  private static final SnapshotAckConverter SNAPSHOT_ACK_CONVERTER = new SnapshotAckConverter();
  private static final DebugTelemetryRequestConverter DEBUG_TELEMETRY_REQUEST_CONVERTER =
      new DebugTelemetryRequestConverter();
  private static final DebugPingConverter DEBUG_PING_CONVERTER = new DebugPingConverter();
  private static final InitialWorldReadyConverter INITIAL_WORLD_READY_CONVERTER =
      new InitialWorldReadyConverter();

  /** Verifies connect request conversion with session data. */
  @Test
  public void testConnectRequestRoundTripWithSession() {
    byte[] token = new byte[] {1, 2, 3};
    ConnectRequest request =
        new ConnectRequest((short) 3, "Alice", 42, token, Optional.of(CharacterClass.HUNTER));

    engine.network.proto.c2s.ConnectRequest proto = CONNECT_REQUEST_CONVERTER.toProto(request);
    assertEquals(3, proto.getProtocolVersion());
    assertEquals("Alice", proto.getPlayerName());
    assertTrue(proto.hasSessionId());
    assertEquals(42, proto.getSessionId());
    assertTrue(proto.hasSessionToken());
    assertArrayEquals(token, proto.getSessionToken().toByteArray());
    assertTrue(proto.hasCharacterClassId());
    assertEquals(CharacterClass.HUNTER.ordinal(), proto.getCharacterClassId());

    ConnectRequest roundTrip = CONNECT_REQUEST_CONVERTER.fromProto(proto);
    assertEquals(request.protocolVersion(), roundTrip.protocolVersion());
    assertEquals(request.playerName(), roundTrip.playerName());
    assertEquals(request.sessionId(), roundTrip.sessionId());
    assertArrayEquals(request.sessionToken(), roundTrip.sessionToken());
    assertEquals(request.characterClass(), roundTrip.characterClass());
  }

  /** Verifies connect request conversion without session data. */
  @Test
  public void testConnectRequestRoundTripWithoutSession() {
    ConnectRequest request = new ConnectRequest((short) 1, "Bob");

    engine.network.proto.c2s.ConnectRequest proto = CONNECT_REQUEST_CONVERTER.toProto(request);
    assertEquals(1, proto.getProtocolVersion());
    assertEquals("Bob", proto.getPlayerName());
    assertFalse(proto.hasSessionId());
    assertFalse(proto.hasSessionToken());
    assertFalse(proto.hasCharacterClassId());

    ConnectRequest roundTrip = CONNECT_REQUEST_CONVERTER.fromProto(proto);
    assertEquals(0, roundTrip.sessionId());
    assertArrayEquals(new byte[0], roundTrip.sessionToken());
    assertTrue(roundTrip.characterClass().isEmpty());
  }

  /** Verifies move action conversion. */
  @Test
  public void testInputMessageMoveRoundTrip() {
    InputMessage message =
        new InputMessage(
            5,
            10,
            (short) 7,
            InputMessage.Action.MOVE,
            new InputMessage.Move(Vector2.of(1.5f, -2.0f)));

    engine.network.proto.c2s.InputMessage proto = INPUT_MESSAGE_CONVERTER.toProto(message);
    assertEquals(engine.network.proto.c2s.InputMessage.ActionCase.MOVE, proto.getActionCase());
    assertEquals(1.5f, proto.getMove().getDirection().getX(), DELTA);
    assertEquals(-2.0f, proto.getMove().getDirection().getY(), DELTA);

    InputMessage roundTrip = INPUT_MESSAGE_CONVERTER.fromProto(proto);
    assertEquals(InputMessage.Action.MOVE, roundTrip.action());
    assertTrue(roundTrip.lastSnapshotTick().isEmpty());
    InputMessage.Move move = roundTrip.payloadAs(InputMessage.Move.class);
    assertEquals(1.5f, move.direction().x(), DELTA);
    assertEquals(-2.0f, move.direction().y(), DELTA);
  }

  /** Verifies input messages carry piggybacked snapshot acknowledgements. */
  @Test
  public void testInputMessageCarriesLastSnapshotTick() {
    InputMessage message =
        new InputMessage(
            5,
            10,
            (short) 7,
            Optional.of(99),
            InputMessage.Action.MOVE,
            new InputMessage.Move(Vector2.of(1.5f, -2.0f)));

    engine.network.proto.c2s.InputMessage proto = INPUT_MESSAGE_CONVERTER.toProto(message);
    assertTrue(proto.hasLastSnapshotTick());
    assertEquals(99, proto.getLastSnapshotTick());

    InputMessage roundTrip = INPUT_MESSAGE_CONVERTER.fromProto(proto);
    assertEquals(Optional.of(99), roundTrip.lastSnapshotTick());
  }

  /** Verifies input messages without snapshot acknowledgement remain compatible. */
  @Test
  public void testInputMessageWithoutSnapshotTickRoundTrip() {
    InputMessage message =
        new InputMessage(
            5,
            10,
            (short) 7,
            InputMessage.Action.MOVE,
            new InputMessage.Move(Vector2.of(1.5f, -2.0f)));

    engine.network.proto.c2s.InputMessage proto = INPUT_MESSAGE_CONVERTER.toProto(message);
    assertFalse(proto.hasLastSnapshotTick());

    InputMessage roundTrip = INPUT_MESSAGE_CONVERTER.fromProto(proto);
    assertTrue(roundTrip.lastSnapshotTick().isEmpty());
  }

  /** Verifies cast skill action conversion. */
  @Test
  public void testInputMessageCastSkillRoundTrip() {
    InputMessage message =
        new InputMessage(
            1,
            2,
            (short) 3,
            InputMessage.Action.CAST_SKILL,
            new InputMessage.CastSkill(new Point(3.0f, 4.0f), true));

    engine.network.proto.c2s.InputMessage proto = INPUT_MESSAGE_CONVERTER.toProto(message);
    assertEquals(
        engine.network.proto.c2s.InputMessage.ActionCase.CAST_SKILL, proto.getActionCase());
    assertEquals(3.0f, proto.getCastSkill().getTarget().getX(), DELTA);
    assertEquals(4.0f, proto.getCastSkill().getTarget().getY(), DELTA);

    InputMessage roundTrip = INPUT_MESSAGE_CONVERTER.fromProto(proto);
    assertEquals(InputMessage.Action.CAST_SKILL, roundTrip.action());
    InputMessage.CastSkill castSkill = roundTrip.payloadAs(InputMessage.CastSkill.class);
    assertEquals(3.0f, castSkill.target().x(), DELTA);
    assertEquals(4.0f, castSkill.target().y(), DELTA);
    assertTrue(castSkill.mainSkill());
  }

  /** Verifies interact action conversion. */
  @Test
  public void testInputMessageInteractRoundTrip() {
    InputMessage message =
        new InputMessage(
            9,
            8,
            (short) 7,
            InputMessage.Action.INTERACT,
            new InputMessage.Interact(new Point(-1.0f, 2.5f)));

    engine.network.proto.c2s.InputMessage proto = INPUT_MESSAGE_CONVERTER.toProto(message);
    assertEquals(engine.network.proto.c2s.InputMessage.ActionCase.INTERACT, proto.getActionCase());
    assertEquals(-1.0f, proto.getInteract().getTarget().getX(), DELTA);
    assertEquals(2.5f, proto.getInteract().getTarget().getY(), DELTA);

    InputMessage roundTrip = INPUT_MESSAGE_CONVERTER.fromProto(proto);
    assertEquals(InputMessage.Action.INTERACT, roundTrip.action());
    InputMessage.Interact interact = roundTrip.payloadAs(InputMessage.Interact.class);
    assertEquals(-1.0f, interact.target().x(), DELTA);
    assertEquals(2.5f, interact.target().y(), DELTA);
  }

  /** Verifies next skill action conversion. */
  @Test
  public void testInputMessageNextSkillRoundTrip() {
    InputMessage message =
        new InputMessage(
            1,
            1,
            (short) 1,
            InputMessage.Action.NEXT_SKILL,
            new InputMessage.SkillChange(true, true));

    engine.network.proto.c2s.InputMessage proto = INPUT_MESSAGE_CONVERTER.toProto(message);
    assertEquals(
        engine.network.proto.c2s.InputMessage.ActionCase.SKILL_CHANGE, proto.getActionCase());
    assertTrue(proto.getSkillChange().getNextSkill());

    InputMessage roundTrip = INPUT_MESSAGE_CONVERTER.fromProto(proto);
    assertEquals(InputMessage.Action.NEXT_SKILL, roundTrip.action());
    InputMessage.SkillChange change = roundTrip.payloadAs(InputMessage.SkillChange.class);
    assertTrue(change.nextSkill());
    assertTrue(change.mainSkill());
  }

  /** Verifies previous skill action conversion. */
  @Test
  public void testInputMessagePrevSkillRoundTrip() {
    InputMessage message =
        new InputMessage(
            2,
            3,
            (short) 4,
            InputMessage.Action.PREV_SKILL,
            new InputMessage.SkillChange(false, true));

    engine.network.proto.c2s.InputMessage proto = INPUT_MESSAGE_CONVERTER.toProto(message);
    assertEquals(
        engine.network.proto.c2s.InputMessage.ActionCase.SKILL_CHANGE, proto.getActionCase());
    assertFalse(proto.getSkillChange().getNextSkill());

    InputMessage roundTrip = INPUT_MESSAGE_CONVERTER.fromProto(proto);
    assertEquals(InputMessage.Action.PREV_SKILL, roundTrip.action());
    InputMessage.SkillChange change = roundTrip.payloadAs(InputMessage.SkillChange.class);
    assertFalse(change.nextSkill());
  }

  /** Verifies inventory drop action conversion. */
  @Test
  public void testInputMessageInventoryDropRoundTrip() {
    InputMessage message =
        new InputMessage(
            3, 4, (short) 5, InputMessage.Action.INV_DROP, new InputMessage.InventoryDrop(2));

    engine.network.proto.c2s.InputMessage proto = INPUT_MESSAGE_CONVERTER.toProto(message);
    assertEquals(engine.network.proto.c2s.InputMessage.ActionCase.INV_DROP, proto.getActionCase());
    assertEquals(2, proto.getInvDrop().getSlotIndex());

    InputMessage roundTrip = INPUT_MESSAGE_CONVERTER.fromProto(proto);
    assertEquals(InputMessage.Action.INV_DROP, roundTrip.action());
    InputMessage.InventoryDrop drop = roundTrip.payloadAs(InputMessage.InventoryDrop.class);
    assertEquals(2, drop.slotIndex());
  }

  /** Verifies inventory move action conversion. */
  @Test
  public void testInputMessageInventoryMoveRoundTrip() {
    InputMessage message =
        new InputMessage(
            3,
            4,
            (short) 5,
            InputMessage.Action.INV_MOVE,
            new InputMessage.InventoryMove(12, 1, 34, 4));

    engine.network.proto.c2s.InputMessage proto = INPUT_MESSAGE_CONVERTER.toProto(message);
    assertEquals(engine.network.proto.c2s.InputMessage.ActionCase.INV_MOVE, proto.getActionCase());
    assertEquals(12, proto.getInvMove().getFromEntityId());
    assertEquals(1, proto.getInvMove().getFromSlot());
    assertEquals(34, proto.getInvMove().getToEntityId());
    assertEquals(4, proto.getInvMove().getToSlot());

    InputMessage roundTrip = INPUT_MESSAGE_CONVERTER.fromProto(proto);
    assertEquals(InputMessage.Action.INV_MOVE, roundTrip.action());
    assertEquals(message.payload(), roundTrip.payload());
  }

  /** Verifies inventory use action conversion. */
  @Test
  public void testInputMessageInventoryUseRoundTrip() {
    InputMessage message =
        new InputMessage(
            3, 4, (short) 5, InputMessage.Action.INV_USE, new InputMessage.InventoryUse(7));

    engine.network.proto.c2s.InputMessage proto = INPUT_MESSAGE_CONVERTER.toProto(message);
    assertEquals(engine.network.proto.c2s.InputMessage.ActionCase.INV_USE, proto.getActionCase());
    assertEquals(7, proto.getInvUse().getSlotIndex());

    InputMessage roundTrip = INPUT_MESSAGE_CONVERTER.fromProto(proto);
    assertEquals(InputMessage.Action.INV_USE, roundTrip.action());
    InputMessage.InventoryUse use = roundTrip.payloadAs(InputMessage.InventoryUse.class);
    assertEquals(7, use.slotIndex());
  }

  /** Verifies toggle inventory action conversion. */
  @Test
  public void testInputMessageToggleInventoryRoundTrip() {
    InputMessage message =
        new InputMessage(
            1,
            1,
            (short) 1,
            InputMessage.Action.TOGGLE_INVENTORY,
            new InputMessage.ToggleInventory());

    engine.network.proto.c2s.InputMessage proto = INPUT_MESSAGE_CONVERTER.toProto(message);
    assertEquals(
        engine.network.proto.c2s.InputMessage.ActionCase.TOGGLE_INVENTORY, proto.getActionCase());

    InputMessage roundTrip = INPUT_MESSAGE_CONVERTER.fromProto(proto);
    assertEquals(InputMessage.Action.TOGGLE_INVENTORY, roundTrip.action());
    roundTrip.payloadAs(InputMessage.ToggleInventory.class);
  }

  /** Verifies custom action conversion. */
  @Test
  public void testInputMessageCustomRoundTrip() {
    byte[] payload = new byte[] {4, 5, 6};
    InputMessage message =
        new InputMessage(
            10,
            20,
            (short) 30,
            InputMessage.Action.CUSTOM,
            new InputMessage.Custom("escapeRoom:hint_log.open", payload, 2));

    engine.network.proto.c2s.InputMessage proto = INPUT_MESSAGE_CONVERTER.toProto(message);
    assertEquals(engine.network.proto.c2s.InputMessage.ActionCase.CUSTOM, proto.getActionCase());
    assertEquals("escapeRoom:hint_log.open", proto.getCustom().getCommandId());
    assertArrayEquals(payload, proto.getCustom().getPayload().toByteArray());
    assertEquals(2, proto.getCustom().getSchemaVersion());

    InputMessage roundTrip = INPUT_MESSAGE_CONVERTER.fromProto(proto);
    assertEquals(InputMessage.Action.CUSTOM, roundTrip.action());
    InputMessage.Custom custom = roundTrip.payloadAs(InputMessage.Custom.class);
    assertEquals("escapeRoom:hint_log.open", custom.commandId());
    assertArrayEquals(payload, custom.payload());
    assertEquals(2, custom.schemaVersion());
  }

  /** Verifies fallback defaults for custom action metadata. */
  @Test
  public void testInputMessageCustomFromProtoDefaults() {
    engine.network.proto.c2s.InputMessage proto =
        engine.network.proto.c2s.InputMessage.newBuilder()
            .setSessionId(3)
            .setClientTick(4)
            .setSequence(5)
            .setCustom(
                engine.network.proto.c2s.CustomAction.newBuilder()
                    .setCommandId("escapeRoom:hint_log.open")
                    .build())
            .build();

    InputMessage roundTrip = INPUT_MESSAGE_CONVERTER.fromProto(proto);
    assertEquals(InputMessage.Action.CUSTOM, roundTrip.action());
    InputMessage.Custom custom = roundTrip.payloadAs(InputMessage.Custom.class);
    assertEquals("escapeRoom:hint_log.open", custom.commandId());
    assertArrayEquals(new byte[0], custom.payload());
    assertEquals(1, custom.schemaVersion());
  }

  /** Ensures input message actions are required. */
  @Test
  public void testInputMessageActionRequired() {
    engine.network.proto.c2s.InputMessage proto =
        engine.network.proto.c2s.InputMessage.newBuilder()
            .setSessionId(1)
            .setClientTick(2)
            .setSequence(3)
            .build();

    assertThrows(IllegalArgumentException.class, () -> INPUT_MESSAGE_CONVERTER.fromProto(proto));
  }

  /** Verifies dialog response conversion with custom data and closed callback. */
  @Test
  public void testDialogResponseClosedRoundTrip() {
    DialogResponseMessage message =
        new DialogResponseMessage(
            "dialog-1", null, new DialogResponseMessage.StringValue("payload"));

    engine.network.proto.c2s.DialogResponseMessage proto =
        DIALOG_RESPONSE_CONVERTER.toProto(message);
    assertEquals("dialog-1", proto.getDialogId());
    assertEquals("CLOSED", proto.getCallbackKey());
    assertEquals("payload", proto.getPayload().getStringValue());

    DialogResponseMessage roundTrip = DIALOG_RESPONSE_CONVERTER.fromProto(proto);
    assertEquals("dialog-1", roundTrip.dialogId());
    assertNull(roundTrip.callbackKey());
    DialogResponseMessage.StringValue payload =
        roundTrip.payloadAs(DialogResponseMessage.StringValue.class);
    assertEquals("payload", payload.value());
  }

  /** Verifies dialog response conversion with a list of ints, the payload of a placement. */
  @Test
  public void testDialogResponseIntListRoundTrip() {
    DialogResponseMessage message =
        new DialogResponseMessage(
            "dialog-1", "onConfirm", new DialogResponseMessage.IntList(new int[] {2, -1}));

    engine.network.proto.c2s.DialogResponseMessage proto =
        DIALOG_RESPONSE_CONVERTER.toProto(message);
    assertEquals(List.of(2, -1), proto.getPayload().getIntList().getValuesList());

    DialogResponseMessage roundTrip = DIALOG_RESPONSE_CONVERTER.fromProto(proto);
    assertArrayEquals(
        new int[] {2, -1}, roundTrip.payloadAs(DialogResponseMessage.IntList.class).values());
  }

  /** Verifies dialog response conversion without custom data. */
  @Test
  public void testDialogResponseRoundTrip() {
    DialogResponseMessage message = new DialogResponseMessage("dialog-2", "onConfirm", null);

    engine.network.proto.c2s.DialogResponseMessage proto =
        DIALOG_RESPONSE_CONVERTER.toProto(message);
    assertEquals("dialog-2", proto.getDialogId());
    assertEquals("onConfirm", proto.getCallbackKey());
    assertFalse(proto.hasPayload());

    DialogResponseMessage roundTrip = DIALOG_RESPONSE_CONVERTER.fromProto(proto);
    assertEquals("dialog-2", roundTrip.dialogId());
    assertEquals("onConfirm", roundTrip.callbackKey());
    assertNull(roundTrip.payload());
  }

  /** Verifies custom payload codec roundtrip via CUSTOM_VALUE. */
  @Test
  public void testDialogResponseCustomPayloadRoundTrip() {
    CustomValueCodecRegistry registry = CustomValueCodecRegistry.global();
    if (registry.byTypeId("C2SConverterTestPayload").isEmpty()) {
      registry.register(
          new CustomValueCodec<TestPayload>() {
            @Override
            public String typeId() {
              return "C2SConverterTestPayload";
            }

            @Override
            public Class<TestPayload> type() {
              return TestPayload.class;
            }

            @Override
            public byte[] encode(TestPayload value) {
              return (value.label() + "|" + value.count()).getBytes(StandardCharsets.UTF_8);
            }

            @Override
            public TestPayload decode(byte[] data) {
              String[] parts = new String(data, StandardCharsets.UTF_8).split("\\|");
              return new TestPayload(parts[0], Integer.parseInt(parts[1]));
            }

            @Override
            public boolean clientMaySend() {
              return true;
            }
          });
    }

    DialogResponseMessage message =
        new DialogResponseMessage("dialog-custom", "onCustom", new TestPayload("hello", 17));

    engine.network.proto.c2s.DialogResponseMessage proto =
        DIALOG_RESPONSE_CONVERTER.toProto(message);
    assertEquals("C2SConverterTestPayload", proto.getPayload().getCustomValue().getTypeId());

    DialogResponseMessage roundTrip = DIALOG_RESPONSE_CONVERTER.fromProto(proto);
    TestPayload payload = roundTrip.payloadAs(TestPayload.class);
    assertEquals("hello", payload.label());
    assertEquals(17, payload.count());
  }

  /** Verifies custom codec decode fallback to {@link DialogResponseMessage.CustomPayload}. */
  @Test
  public void testDialogResponseCustomPayloadWrapperRoundTrip() {
    CustomValueCodecRegistry registry = CustomValueCodecRegistry.global();
    if (registry.byTypeId("C2SConverterTestData").isEmpty()) {
      registry.register(
          new CustomValueCodec<TestData>() {
            @Override
            public String typeId() {
              return "C2SConverterTestData";
            }

            @Override
            public Class<TestData> type() {
              return TestData.class;
            }

            @Override
            public byte[] encode(TestData value) {
              return (value.label() + "|" + value.count()).getBytes(StandardCharsets.UTF_8);
            }

            @Override
            public TestData decode(byte[] data) {
              String[] parts = new String(data, StandardCharsets.UTF_8).split("\\|");
              return new TestData(parts[0], Integer.parseInt(parts[1]));
            }

            @Override
            public boolean clientMaySend() {
              return true;
            }
          });
    }

    engine.network.proto.c2s.DialogResponseMessage proto =
        engine.network.proto.c2s.DialogResponseMessage.newBuilder()
            .setDialogId("dialog-wrapper")
            .setCallbackKey("onWrapper")
            .setPayload(
                engine.network.proto.common.Value.newBuilder()
                    .setCustomValue(
                        engine.network.proto.common.CustomValue.newBuilder()
                            .setTypeId("C2SConverterTestData")
                            .setData(
                                com.google.protobuf.ByteString.copyFrom(
                                    "wrapped|99".getBytes(StandardCharsets.UTF_8)))))
            .build();

    DialogResponseMessage roundTrip = DIALOG_RESPONSE_CONVERTER.fromProto(proto);
    DialogResponseMessage.CustomPayload wrapped =
        roundTrip.payloadAs(DialogResponseMessage.CustomPayload.class);
    assertTrue(wrapped.value() instanceof TestData);
    TestData value = (TestData) wrapped.value();
    assertEquals("wrapped", value.label());
    assertEquals(99, value.count());
  }

  /** A custom type whose codec does not allow clients to send it is rejected undecoded. */
  @Test
  public void testDialogResponseRejectsCustomTypeClientsMayNotSend() {
    CustomValueCodecRegistry registry = CustomValueCodecRegistry.global();
    if (registry.byTypeId("C2SConverterTestServerOnly").isEmpty()) {
      registry.register(
          new CustomValueCodec<ServerOnly>() {
            @Override
            public String typeId() {
              return "C2SConverterTestServerOnly";
            }

            @Override
            public Class<ServerOnly> type() {
              return ServerOnly.class;
            }

            @Override
            public byte[] encode(ServerOnly value) {
              return new byte[0];
            }

            @Override
            public ServerOnly decode(byte[] data) {
              throw new AssertionError("decoded a type clients may not send");
            }
          });
    }
    engine.network.proto.c2s.DialogResponseMessage proto =
        DIALOG_RESPONSE_CONVERTER.toProto(
            new DialogResponseMessage("dialog-1", "onConfirm", new ServerOnly()));

    assertThrows(IllegalArgumentException.class, () -> DIALOG_RESPONSE_CONVERTER.fromProto(proto));
  }

  /** Verifies UDP registration conversion. */
  @Test
  public void testRegisterUdpRoundTrip() {
    byte[] token = new byte[] {5, 6};
    RegisterUdp message = new RegisterUdp(12, token, (short) 4);

    engine.network.proto.c2s.RegisterUdp proto = REGISTER_UDP_CONVERTER.toProto(message);
    assertEquals(12, proto.getSessionId());
    assertArrayEquals(token, proto.getSessionToken().toByteArray());
    assertEquals(4, proto.getClientId());

    RegisterUdp roundTrip = REGISTER_UDP_CONVERTER.fromProto(proto);
    assertEquals(12, roundTrip.sessionId());
    assertArrayEquals(token, roundTrip.sessionToken());
    assertEquals(4, roundTrip.clientId());
  }

  /** Verifies entity spawn request conversion. */
  @Test
  public void testRequestEntitySpawnRoundTrip() {
    RequestEntitySpawn message = new RequestEntitySpawn(99);

    engine.network.proto.c2s.RequestEntitySpawn proto =
        REQUEST_ENTITY_SPAWN_CONVERTER.toProto(message);
    assertEquals(99, proto.getEntityId());

    RequestEntitySpawn roundTrip = REQUEST_ENTITY_SPAWN_CONVERTER.fromProto(proto);
    assertEquals(99, roundTrip.entityId());
  }

  /** Verifies sound finished message conversion. */
  @Test
  public void testSoundFinishedRoundTrip() {
    SoundFinishedMessage message = new SoundFinishedMessage(123L);

    engine.network.proto.c2s.SoundFinishedMessage proto = SOUND_FINISHED_CONVERTER.toProto(message);
    assertEquals(123L, proto.getSoundInstanceId());

    SoundFinishedMessage roundTrip = SOUND_FINISHED_CONVERTER.fromProto(proto);
    assertEquals(123L, roundTrip.soundInstanceId());
  }

  /** Verifies snapshot ack conversion. */
  @Test
  public void testSnapshotAckRoundTrip() {
    SnapshotAck message = new SnapshotAck(123);

    engine.network.proto.c2s.SnapshotAck proto = SNAPSHOT_ACK_CONVERTER.toProto(message);
    assertEquals(123, proto.getServerTick());

    SnapshotAck roundTrip = SNAPSHOT_ACK_CONVERTER.fromProto(proto);
    assertEquals(123, roundTrip.serverTick());
    assertFalse(roundTrip.resyncRequested());

    SnapshotAck resync = SnapshotAck.requestResync(120, 100, 124);
    engine.network.proto.c2s.SnapshotAck resyncProto = SNAPSHOT_ACK_CONVERTER.toProto(resync);
    assertEquals(120, resyncProto.getServerTick());
    assertTrue(resyncProto.getResyncRequested());
    assertEquals(100, resyncProto.getMissingBaseTick());
    assertEquals(124, resyncProto.getDeltaTick());

    SnapshotAck resyncRoundTrip = SNAPSHOT_ACK_CONVERTER.fromProto(resyncProto);
    assertEquals(resync, resyncRoundTrip);
  }

  /** Verifies debug telemetry request conversion. */
  @Test
  public void testDebugTelemetryRequestRoundTrip() {
    DebugTelemetryRequest message =
        new DebugTelemetryRequest(77L, DebugTelemetryRequest.Mode.START_STREAM, 250);

    engine.network.proto.c2s.DebugTelemetryRequest proto =
        DEBUG_TELEMETRY_REQUEST_CONVERTER.toProto(message);
    assertEquals(77L, proto.getRequestId());
    assertEquals(
        engine.network.proto.c2s.DebugTelemetryRequestMode
            .DEBUG_TELEMETRY_REQUEST_MODE_START_STREAM,
        proto.getMode());
    assertEquals(250, proto.getIntervalMs());

    DebugTelemetryRequest roundTrip = DEBUG_TELEMETRY_REQUEST_CONVERTER.fromProto(proto);
    assertEquals(message.requestId(), roundTrip.requestId());
    assertEquals(message.mode(), roundTrip.mode());
    assertEquals(message.intervalMs(), roundTrip.intervalMs());
  }

  /** Verifies debug ping conversion. */
  @Test
  public void testDebugPingRoundTrip() {
    DebugPing message = new DebugPing(78L, 123_456L, 13.5f);

    engine.network.proto.c2s.DebugPing proto = DEBUG_PING_CONVERTER.toProto(message);
    assertEquals(78L, proto.getRequestId());
    assertEquals(123_456L, proto.getClientTimeNanos());
    assertEquals(13.5f, proto.getLatestRttMs());

    DebugPing roundTrip = DEBUG_PING_CONVERTER.fromProto(proto);
    assertEquals(message.requestId(), roundTrip.requestId());
    assertEquals(message.clientTimeNanos(), roundTrip.clientTimeNanos());
    assertEquals(message.latestRttMs(), roundTrip.latestRttMs());
  }

  /** Verifies initial world ready conversion. */
  @Test
  public void testInitialWorldReadyRoundTrip() {
    InitialWorldReady message = new InitialWorldReady(true, true);

    engine.network.proto.c2s.InitialWorldReady proto =
        INITIAL_WORLD_READY_CONVERTER.toProto(message);
    assertTrue(proto.getRoomPlayedBefore());

    InitialWorldReady roundTrip = INITIAL_WORLD_READY_CONVERTER.fromProto(proto);

    assertTrue(roundTrip.roomPlayedBefore());
    assertEquals(Optional.of(true), roundTrip.trackingConsent());
    assertEquals(message, roundTrip);
  }

  private record TestPayload(String label, int count) implements DialogResponseMessage.Payload {}

  private record TestData(String label, int count) implements Serializable {}

  private record ServerOnly() implements DialogResponseMessage.Payload {}
}
