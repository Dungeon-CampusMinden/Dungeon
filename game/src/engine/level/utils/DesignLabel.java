package engine.level.utils;

/**
 * Represents the different available visual design themes for a dungeon environment. These labels
 * can be used to define the aesthetic style of the dungeon.
 */
public enum DesignLabel {
  /**
   * The default dungeon design: brown brick walls and stone floors with random cracks, plus wall
   * decoration in levels whose atmosphere asks for it.
   */
  DEFAULT,

  /** The former default design with thin grey stone walls and a purple tiled floor. */
  OLD_DEFAULT,

  /** A fiery theme featuring lava, heat, and volcanic visuals. */
  FIRE,

  /** A lush forest theme with greenery, trees, and natural elements. */
  FOREST,

  /** An icy theme with snow, frost, and cold, wintry visuals. */
  ICE,

  /** An ancient temple theme with mystical or sacred architectural elements. */
  TEMPLE,

  /** A dark, ominous theme with shadows and eerie atmosphere. */
  DARK,

  /** A very colorful, whimsical theme featuring a rainbow palette. */
  RAINBOW,

  /** A damaged AI research facility with cool metal surfaces and restrained cyan accents. */
  SYSTEM_RECOVERY,

  /**
   * A word factory: warm grey tread plates on the floor, steel walls with an orange-black hazard
   * stripe along their face.
   */
  MORPH_CO,

  /** A kindergarten: light oak floorboards between cream plaster walls with a wooden skirting. */
  KITA,

  /** White floor tiles, walls and doors as in KITA. */
  KITA_TILES,

  /** A light blue carpet, walls and doors as in KITA. */
  KITA_CARPET,

  /** Pale green linoleum, walls and doors as in KITA. */
  KITA_LINOLEUM,

  /** Snowy outdoor ground: soft white snow inside a snow-capped wooden fence. */
  SNOW,

  /** Grey paving with snowy joints, fence and doors as in SNOW. */
  SNOW_PATH,

  /** Grey paving with snowy joints as in SNOW_PATH, walls and doors as in KITA. */
  KITA_GARDEN_DOOR;
}
