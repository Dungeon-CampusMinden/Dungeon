package feature.canvas;

import com.badlogic.gdx.graphics.Color;
import com.google.protobuf.InvalidProtocolBufferException;
import engine.network.codec.CustomValueCodec;

/** Transports a {@link CanvasLayout} through the dialog attribute channel as a protobuf message. */
public final class CanvasLayoutCodec implements CustomValueCodec<CanvasLayout> {

  /** Stable wire discriminator. */
  public static final String TYPE_ID = "canvas.layout";

  @Override
  public String typeId() {
    return TYPE_ID;
  }

  @Override
  public Class<CanvasLayout> type() {
    return CanvasLayout.class;
  }

  @Override
  public byte[] encode(CanvasLayout value) {
    CanvasOptions options = value.options();
    return engine.network.proto.common.CanvasLayout.newBuilder()
        .setTitle(value.title())
        .setAreaWidth(value.areaWidth())
        .setAreaHeight(value.areaHeight())
        .setOptions(
            engine.network.proto.common.CanvasOptions.newBuilder()
                .setMinZoom(options.minZoom())
                .setMaxZoom(options.maxZoom())
                .setInitialZoom(options.initialZoom())
                .setZoomSpeed(options.zoomSpeed())
                .setGridEnabled(options.gridEnabled())
                .setGridSize(options.gridSize())
                .setSnapToGrid(options.snapToGrid())
                .setPanButton(options.panButton())
                .setBackgroundColor(Color.rgba8888(options.backgroundColor()))
                .setGridColor(Color.rgba8888(options.gridColor()))
                .setSelectionColor(Color.rgba8888(options.selectionColor()))
                .setSelectionEnabled(options.selectionEnabled())
                .setMultiSelectEnabled(options.multiSelectEnabled())
                .setRubberBandEnabled(options.rubberBandEnabled())
                .setKeyboardShortcutsEnabled(options.keyboardShortcutsEnabled())
                .setNudgeStep(options.nudgeStep())
                .setPruneStaleOverrides(options.pruneStaleOverrides())
                .setPruneStaleTombstones(options.pruneStaleTombstones())
                .setSharing(
                    switch (options.sharing()) {
                      case NODES -> engine.network.proto.common.CanvasSharing.CANVAS_SHARING_NODES;
                      case PROPS -> engine.network.proto.common.CanvasSharing.CANVAS_SHARING_PROPS;
                      case NONE -> engine.network.proto.common.CanvasSharing.CANVAS_SHARING_NONE;
                    })
                .setCursors(options.cursors()))
        .setShowResetViewButton(value.showResetViewButton())
        .build()
        .toByteArray();
  }

  @Override
  public CanvasLayout decode(byte[] data) {
    try {
      engine.network.proto.common.CanvasLayout proto =
          engine.network.proto.common.CanvasLayout.parseFrom(data);
      engine.network.proto.common.CanvasOptions options = proto.getOptions();
      return new CanvasLayout(
          proto.getTitle(),
          proto.getAreaWidth(),
          proto.getAreaHeight(),
          new CanvasOptions()
              .zoom(options.getMinZoom(), options.getMaxZoom())
              .initialZoom(options.getInitialZoom())
              .zoomSpeed(options.getZoomSpeed())
              .grid(options.getGridSize(), options.getGridEnabled())
              .snapToGrid(options.getSnapToGrid())
              .panButton(options.getPanButton())
              .backgroundColor(new Color(options.getBackgroundColor()))
              .gridColor(new Color(options.getGridColor()))
              .selectionColor(new Color(options.getSelectionColor()))
              .selectionEnabled(options.getSelectionEnabled())
              .multiSelectEnabled(options.getMultiSelectEnabled())
              .rubberBandEnabled(options.getRubberBandEnabled())
              .keyboardShortcutsEnabled(options.getKeyboardShortcutsEnabled())
              .nudgeStep(options.getNudgeStep())
              .pruneStaleOverrides(options.getPruneStaleOverrides())
              .pruneStaleTombstones(options.getPruneStaleTombstones())
              .sharing(
                  switch (options.getSharing()) {
                    case CANVAS_SHARING_NODES -> CanvasSharing.NODES;
                    case CANVAS_SHARING_PROPS -> CanvasSharing.PROPS;
                    case CANVAS_SHARING_NONE -> CanvasSharing.NONE;
                    case CANVAS_SHARING_UNSPECIFIED, UNRECOGNIZED ->
                        throw new IllegalArgumentException("Canvas layout without sharing");
                  })
              .cursors(options.getCursors()),
          proto.getShowResetViewButton());
    } catch (InvalidProtocolBufferException | IllegalArgumentException e) {
      throw new IllegalStateException("Could not decode CanvasLayout", e);
    }
  }
}
