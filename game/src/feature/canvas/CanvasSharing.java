package feature.canvas;

/**
 * What of its nodes a canvas shares between the players who have it open, see {@link CanvasSync}.
 */
public enum CanvasSharing {

  /** Everything: where the nodes are, which exist and their props. For a canvas of free nodes. */
  NODES,

  /**
   * The props only. For a canvas that places its nodes itself, e.g. for the size of the window:
   * each player keeps their own layout and which nodes can be moved, and the nodes carry what the
   * players do in their props. A canvas whose nodes have no props shares who drags which node.
   */
  PROPS,

  /** Nothing. Every player has their own nodes, kept in the {@link CanvasStore}. */
  NONE
}
