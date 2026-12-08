package feature.entities.deco;

import engine.utils.Rectangle;
import engine.utils.Vector2;
import engine.utils.components.draw.DepthLayer;
import engine.utils.components.draw.animation.AnimationConfig;
import engine.utils.components.draw.animation.SpritesheetConfig;
import engine.utils.components.path.IPath;
import engine.utils.components.path.SimpleIPath;

/**
 * An enumeration of predefined decorative objects (Decos) that can be placed in the game world.
 *
 * <p>Each {@code Deco} entry defines its own sprite or spritesheet path, animation configuration,
 * and optional default collider and depth layer. Decorations are typically static or animated world
 * props such as trees, bushes, furniture, or architectural elements.
 *
 * <p>The configuration data provided by this enum is used by the {@link
 * feature.entities.deco.DecoFactory} to instantiate corresponding decorative entities.
 */
public enum Deco {
  /** Workbench in the Soulweaver room. */
  SoulweaverWorkbench(
      "spritesheets/FD_Dungeon_Free.png",
      new AnimationConfig(new SpritesheetConfig(192, 352, 1, 1, 32, 16)),
      new Rectangle(1.9f, 0.65f, 0.05f, 0.05f),
      DepthLayer.Player.depth()),
  /** Tabletop vase in the Soulweaver room. */
  SoulweaverTabletopVase(
      "objects/vase/vase.png",
      new AnimationConfig(new SpritesheetConfig(0, 32, 1, 1, 16, 16)),
      new Rectangle(0.6f, 0.4f, 0.2f, 0.05f),
      DepthLayer.Player.depth() + 1),
  /** Tabletop tools in the Soulweaver room. */
  SoulweaverTabletopTools(
      "items/rpg/pickaxe_crusty.png",
      new AnimationConfig().scaleX(0.6f),
      null,
      DepthLayer.Player.depth() + 1),
  /** Vase in the Soulweaver room. */
  SoulweaverVase(
      "objects/vase/vase.png",
      new AnimationConfig(new SpritesheetConfig(0, 32, 1, 1, 16, 16)),
      new Rectangle(0.6f, 0.4f, 0.2f, 0.05f),
      DepthLayer.Player.depth()),
  /** Crate in the Soulweaver room. */
  SoulweaverCrate(
      "objects/crate/basic.png",
      new AnimationConfig(),
      new Rectangle(0.8f, 0.55f, 0.1f, 0.05f),
      DepthLayer.Player.depth()),
  /** Kettle in the Soulweaver room. */
  SoulweaverKettle(
      "objects/magic_kettle/magic_kettle.png",
      new AnimationConfig(new SpritesheetConfig(0, 0, 1, 6, 20, 20)),
      new Rectangle(0.8f, 0.55f, 0.1f, 0.05f),
      DepthLayer.Player.depth()),
  /** Work marker north in the Soulweaver room. */
  SoulweaverWorkMarkerNorth(
      "rooms/soulweaver/art/work-marker-north.png",
      new AnimationConfig().scaleX(0.8f),
      null,
      DepthLayer.Ground.depth()),
  /** Work marker west in the Soulweaver room. */
  SoulweaverWorkMarkerWest(
      "rooms/soulweaver/art/work-marker-west.png",
      new AnimationConfig().scaleX(0.8f),
      null,
      DepthLayer.Ground.depth()),
  /** Work marker east in the Soulweaver room. */
  SoulweaverWorkMarkerEast(
      "rooms/soulweaver/art/work-marker-east.png",
      new AnimationConfig().scaleX(0.8f),
      null,
      DepthLayer.Ground.depth()),
  /** Pit in the Soulweaver room. */
  SoulweaverPit(
      "rooms/soulweaver/art/pit.png",
      new AnimationConfig().scaleX(5.0f).scaleY(3.0f),
      null,
      DepthLayer.Ground.depth()),
  /** Small crate in the Soulweaver room. */
  SoulweaverSmallCrate(
      "objects/crate/basic.png",
      new AnimationConfig().scaleX(0.9f),
      new Rectangle(.8f * .9f, .55f * .9f, .1f * .9f, .05f * .9f),
      DepthLayer.Player.depth()),
  /** Pump in the Soulweaver room. */
  SoulweaverPump(
      "rooms/soulweaver/art/pump.png",
      new AnimationConfig(new SpritesheetConfig(0, 0, 1, 1, 16, 32)).scaleX(1.5f),
      new Rectangle(.4f * 1.5f, .3f * 1.5f, .3f * 1.5f, .04f * 1.5f),
      DepthLayer.Player.depth()),
  /** Pipe in the Soulweaver room. */
  SoulweaverPipe(
      "rooms/soulweaver/art/broken-pipe.png",
      new AnimationConfig(new SpritesheetConfig(0, 0, 1, 1, 8, 24)).scaleX(0.65f),
      null,
      DepthLayer.Player.depth()),
  /** Gate header in the Soulweaver room. */
  SoulweaverGateHeader(
      "spritesheets/FD_Dungeon_Free.png",
      new AnimationConfig(new SpritesheetConfig(392, 326, 1, 1, 16, 4)).scaleX(0.25f),
      null,
      DepthLayer.ForegroundDeco.depth()),
  /** Rune plinth in the Soulweaver room. */
  SoulweaverRunePlinth(
      "spritesheets/FD_Dungeon_Free.png",
      new AnimationConfig(new SpritesheetConfig(272, 144, 1, 1, 16, 16)).scaleX(1.5f),
      new Rectangle(1.4f, 1.1f, 0.05f, 0.05f),
      DepthLayer.Player.depth()),
  /** Altar plinth in the Soulweaver room. */
  SoulweaverAltarPlinth(
      "spritesheets/FD_Dungeon_Free.png",
      new AnimationConfig(new SpritesheetConfig(272, 144, 1, 1, 16, 16)),
      new Rectangle(1f, 0.65f, 0f, 0.05f),
      DepthLayer.Player.depth()),
  /** Source bench in the Soulweaver room. */
  SoulweaverSourceBench(
      "spritesheets/FD_Dungeon_Free.png",
      new AnimationConfig(new SpritesheetConfig(192, 352, 1, 1, 32, 16)),
      new Rectangle(1.9f, 0.65f, 0.05f, 0.05f),
      DepthLayer.Player.depth()),
  /** Small plinth in the Soulweaver room. */
  SoulweaverSmallPlinth(
      "spritesheets/FD_Dungeon_Free.png",
      new AnimationConfig(new SpritesheetConfig(272, 144, 1, 1, 16, 16)).scaleX(0.8f),
      null,
      DepthLayer.Ground.depth()),
  /** Tablet in the Soulweaver room. */
  SoulweaverTablet(
      "items/rpg/item_scroll.png",
      new AnimationConfig().scaleX(0.55f),
      null,
      DepthLayer.Ground.depth() + 2),
  /** Drained vase in the Soulweaver room. */
  SoulweaverDrainedVase(
      "objects/vase/vase.png",
      new AnimationConfig(new SpritesheetConfig(0, 32, 1, 1, 16, 16)).scaleX(0.8f),
      null,
      DepthLayer.Ground.depth() + 2),
  /** Note in the Soulweaver room. */
  SoulweaverNote(
      "items/rpg/item_scroll.png",
      new AnimationConfig().scaleX(0.5f),
      null,
      DepthLayer.Ground.depth() + 2),
  /** Source plinth in the Soulweaver room. */
  SoulweaverSourcePlinth(
      "spritesheets/FD_Dungeon_Free.png",
      new AnimationConfig(new SpritesheetConfig(272, 144, 1, 1, 16, 16)).scaleX(1.6f),
      null,
      DepthLayer.Ground.depth()),
  /** Source crystal in the Soulweaver room. */
  SoulweaverSourceCrystal(
      "items/rpg/item_gem_amethyst.png",
      new AnimationConfig().scaleX(0.6f),
      null,
      DepthLayer.Ground.depth() + 2),
  /** Strength stone in the Soulweaver room. */
  SoulweaverStrengthStone(
      "objects/stone/stone.png",
      new AnimationConfig(new SpritesheetConfig(0, 32, 1, 1, 16, 16)).scaleX(1.1f),
      null,
      DepthLayer.Ground.depth() + 2),
  /** Source tools in the Soulweaver room. */
  SoulweaverSourceTools(
      "items/rpg/pickaxe_crusty.png",
      new AnimationConfig().scaleX(0.6f),
      null,
      DepthLayer.Ground.depth() + 2),
  /** Source kettle in the Soulweaver room. */
  SoulweaverSourceKettle(
      "objects/magic_kettle/magic_kettle.png",
      new AnimationConfig(new SpritesheetConfig(0, 0, 1, 6, 20, 20)),
      null,
      DepthLayer.Ground.depth() + 2),
  /** Cauldron in the Soulweaver room. */
  SoulweaverCauldron(
      "objects/cauldron/cauldron.png",
      new AnimationConfig().scaleX(1.2f),
      null,
      DepthLayer.Ground.depth() + 2),
  /** Seal book in the Soulweaver room. */
  SoulweaverSealBook(
      "items/rpg/item_book_brown.png",
      new AnimationConfig().scaleX(0.8f),
      null,
      DepthLayer.Ground.depth() + 2),
  /** Seal gem in the Soulweaver room. */
  SoulweaverSealGem(
      "items/rpg/item_gem_amethyst.png",
      new AnimationConfig().scaleX(0.5f),
      null,
      DepthLayer.Ground.depth() + 2),
  /** Heart plinth in the Soulweaver room. */
  SoulweaverHeartPlinth(
      "spritesheets/FD_Dungeon_Free.png",
      new AnimationConfig(new SpritesheetConfig(272, 144, 1, 1, 16, 16)).scaleX(2.0f),
      null,
      DepthLayer.Ground.depth()),
  /** Winch frame in the Soulweaver room. */
  SoulweaverWinchFrame(
      "rooms/soulweaver/art/winch-frame.png",
      new AnimationConfig(new SpritesheetConfig(0, 0, 1, 1, 48, 40)).scaleX(3.75f),
      new Rectangle(1.1f * 3.75f, .13f * 3.75f, .05f * 3.75f, .08f * 3.75f),
      DepthLayer.Player.depth()),

  /** A decoration. */
  BookshelfLarge(
      "spritesheets/FD_Dungeon_Free.png",
      new AnimationConfig(new SpritesheetConfig(0, 16 * 16, 1, 1, 32, 32)).scaleX(2),
      Vector2.of(2, 1)),
  /** Digital version of the large dungeon bookshelf used by the System Recovery archive. */
  DigitalArchiveShelf(
      "objects/tech/digital_archive_shelf_animated.png",
      new AnimationConfig(new SpritesheetConfig(0, 0, 1, 4, 128, 128))
          .framesPerSprite(8)
          .scaleX(2.35f),
      new Rectangle(2.2f, 1.55f, 0.08f, 0.55f)),

  // Laboratory and machine props from objects/tech. Standing props block their tiles; wall props
  // and floor markings block nothing.

  /** Lit cryo chamber of the laboratory. */
  LabCryoBox(
      "objects/tech/CryoBox.png",
      new AnimationConfig().scaleX(1.2f),
      new Rectangle(0.9f, 0.8f, 0.15f, 0.0f)),
  /** Dark, switched-off cryo chamber. */
  LabCryoBoxOff(
      "objects/tech/CryoBoxOFF.png",
      new AnimationConfig().scaleX(1.2f),
      new Rectangle(0.9f, 0.8f, 0.15f, 0.0f)),
  /** Row of three lockers, two tiles wide. */
  LabLockers(
      "objects/tech/Lockers_1.png",
      new AnimationConfig().scaleX(2.0f),
      new Rectangle(1.9f, 0.8f, 0.05f, 0.0f)),
  /** Single narrow locker. */
  LabLocker(
      "objects/tech/Locker.png",
      new AnimationConfig().scaleX(0.8f),
      new Rectangle(0.7f, 0.7f, 0.05f, 0.0f)),
  /** Laboratory desk with papers, two tiles wide. */
  LabDesk(
      "objects/tech/Desk_1.png",
      new AnimationConfig().scaleX(2.0f),
      new Rectangle(1.9f, 0.8f, 0.05f, 0.0f)),
  /** Tall glass device with a purple liquid. */
  LabDevice(
      "objects/tech/Laboratory_device.png",
      new AnimationConfig().scaleX(0.7f),
      new Rectangle(0.6f, 0.6f, 0.05f, 0.0f)),
  /** Large bio computer, three tiles wide. */
  LabBioComputer(
      "objects/tech/BioComputer.png",
      new AnimationConfig().scaleX(3.0f),
      new Rectangle(2.9f, 0.9f, 0.05f, 0.0f)),
  /** Super computer with many screens, two tiles wide. */
  LabSuperComputer(
      "objects/tech/super-computer.png",
      new AnimationConfig().scaleX(2.0f),
      new Rectangle(1.9f, 0.9f, 0.05f, 0.0f)),
  /** Tall machine with a glowing core. */
  LabMachine(
      "objects/tech/Machine_1.png",
      new AnimationConfig().scaleX(1.0f),
      new Rectangle(0.9f, 0.8f, 0.05f, 0.0f)),
  /** Machine with a round cyan scanner. */
  LabScannerMachine(
      "objects/tech/Machine_2.png",
      new AnimationConfig().scaleX(1.2f),
      new Rectangle(0.9f, 0.8f, 0.15f, 0.0f)),
  /** Glowing tech pillar. */
  LabPillar(
      "objects/tech/Pillars.png",
      new AnimationConfig().scaleX(1.0f),
      new Rectangle(0.9f, 0.8f, 0.05f, 0.0f)),
  /** Broken tech pillar. */
  LabPillarBroken(
      "objects/tech/Pillar_destroyed.png",
      new AnimationConfig().scaleX(1.1f),
      new Rectangle(0.9f, 0.8f, 0.1f, 0.0f)),
  /** Green barrel with a cyan band. */
  LabBarrel(
      "objects/tech/Green_Barrel.png",
      new AnimationConfig().scaleX(0.9f),
      new Rectangle(0.8f, 0.7f, 0.05f, 0.0f)),
  /** Red warning barrel. */
  LabRedBarrel(
      "objects/tech/Baril_1.png",
      new AnimationConfig().scaleX(0.7f),
      new Rectangle(0.6f, 0.6f, 0.05f, 0.0f)),
  /** Low machine with cyan vents. */
  LabSmallMachine(
      "objects/tech/Small_Machine_1.png",
      new AnimationConfig().scaleX(1.0f),
      new Rectangle(0.9f, 0.7f, 0.05f, 0.0f)),
  /** Server block with glowing slots. */
  LabServer(
      "objects/tech/Small_machine_3-1.png",
      new AnimationConfig().scaleX(1.0f),
      new Rectangle(0.9f, 0.8f, 0.05f, 0.0f)),
  /** Office chair; it does not block the way. */
  LabChair("objects/tech/Chair.png", new AnimationConfig().scaleX(0.6f), (Rectangle) null),
  /** Teleporter beam on the floor; it does not block the way. */
  LabTeleporter(
      "objects/tech/Teleportation.png", new AnimationConfig().scaleX(1.0f), (Rectangle) null),
  /** Flat pedestal on the floor; it does not block the way. */
  LabPedestal("objects/tech/Socle_1.png", new AnimationConfig().scaleX(1.0f), (Rectangle) null),
  /** Wall screen with a green arrow. */
  LabScreenArrow(
      "objects/tech/Screen_info_1.png", new AnimationConfig().scaleX(1.0f), (Rectangle) null),
  /** Wall screen with a red cross. */
  LabScreenCross(
      "objects/tech/Screen_info_2.png", new AnimationConfig().scaleX(1.0f), (Rectangle) null),
  /** Wall screen with a yellow question mark. */
  LabScreenQuestion(
      "objects/tech/Screen_info_3.png", new AnimationConfig().scaleX(1.0f), (Rectangle) null),
  /** Wall screen with a neutral face. */
  LabScreenFace(
      "objects/tech/Neutral_screen.png", new AnimationConfig().scaleX(1.0f), (Rectangle) null),
  /** Wall screen with a surprised face. */
  LabScreenSurprised(
      "objects/tech/Surprised_screen.png", new AnimationConfig().scaleX(1.0f), (Rectangle) null),
  /** Cyan neon tube for a wall. */
  LabNeon("objects/tech/Neon.png", new AnimationConfig().scaleX(1.5f), (Rectangle) null),
  /** Pipes along a wall. */
  LabWallPipes("objects/tech/Wall_pipes.png", new AnimationConfig().scaleX(2.5f), (Rectangle) null),
  /** Electric panel for a wall. */
  LabElectricPanel(
      "objects/tech/Wall_electric_pannel_1.png",
      new AnimationConfig().scaleX(1.4f),
      (Rectangle) null),
  /** Small device for a wall. */
  LabWallDevice(
      "objects/tech/Wall_device.png", new AnimationConfig().scaleX(1.0f), (Rectangle) null),
  /** Wide laboratory window for a wall. */
  LabWindow("objects/tech/Window_2.png", new AnimationConfig().scaleX(2.5f), (Rectangle) null),
  /** Small laboratory window for a wall. */
  LabWindowSmall("objects/tech/Window_1.png", new AnimationConfig().scaleX(1.5f), (Rectangle) null),
  /** Whiteboard with charts for a wall. */
  LabWhiteboard("objects/tech/Board_1.png", new AnimationConfig().scaleX(1.8f), (Rectangle) null),
  /** Board with a chart and notes for a wall. */
  LabChartBoard("objects/tech/Props_1.png", new AnimationConfig().scaleX(1.8f), (Rectangle) null),
  /** Cyan glyph strip for a wall. */
  LabGlyphs("objects/tech/Mark_1.png", new AnimationConfig().scaleX(2.0f), (Rectangle) null),
  /** A decoration. */
  Chains0("spritesheets/FD_Dungeon_Free.png", new SpritesheetConfig(17 * 16, 5 * 16)),
  /** A decoration. */
  Chains1("spritesheets/FD_Dungeon_Free.png", new SpritesheetConfig(18 * 16, 5 * 16)),
  /** A decoration. */
  Chains2("spritesheets/FD_Dungeon_Free.png", new SpritesheetConfig(19 * 16, 5 * 16)),
  /** A decoration. */
  Chains3("spritesheets/FD_Dungeon_Free.png", new SpritesheetConfig(20 * 16, 5 * 16)),
  /** A decoration. */
  Chains4("spritesheets/FD_Dungeon_Free.png", new SpritesheetConfig(16 * 16, 6 * 16)),
  /** A decoration. */
  Chains5("spritesheets/FD_Dungeon_Free.png", new SpritesheetConfig(17 * 16, 6 * 16)),
  /** A decoration. */
  Chains6("spritesheets/FD_Dungeon_Free.png", new SpritesheetConfig(18 * 16, 6 * 16)),
  /** A decoration. */
  Chains7("spritesheets/FD_Dungeon_Free.png", new SpritesheetConfig(19 * 16, 6 * 16)),
  /** A decoration. */
  Chains8("spritesheets/FD_Dungeon_Free.png", new SpritesheetConfig(20 * 16, 6 * 16)),

  /** A decoration. */
  FloorBarsSquare("spritesheets/FG_Cellar.png", new SpritesheetConfig(16 * 16, 4 * 16)),
  /** A decoration. */
  FloorBarsRound("spritesheets/FG_Cellar.png", new SpritesheetConfig(17 * 16, 4 * 16)),
  /** A decoration. */
  FloorBarsSmall("spritesheets/FG_Cellar.png", new SpritesheetConfig(18 * 16, 4 * 16)),

  /** A decoration. */
  WindowBarred("spritesheets/FG_Cellar.png", new SpritesheetConfig(16 * 16, 3 * 16)),

  /** A decoration. */
  TreeBig(
      "objects/nature/big_tree_tile.png",
      new AnimationConfig().scaleX(3).scaleY(0),
      new Rectangle(2.10f, 1.50f, 0.55f, 0.60f)),

  /** A decoration. */
  TreeBigChainL(
      "objects/nature/big_trees_sheet.png",
      new AnimationConfig(new SpritesheetConfig(0, 0, 1, 1, 40, 64)).scaleX((float) 40 / 16),
      new Rectangle(1.75f, 1.5f, 0.75f, 0.6f)),
  /** A decoration. */
  TreeBigChainM(
      "objects/nature/big_trees_sheet.png",
      new AnimationConfig(new SpritesheetConfig(40, 0, 1, 1, 32, 64)).scaleX(2),
      new Rectangle(2.00f, 1.50f, 0.00f, 0.60f)),
  /** A decoration. */
  TreeBigChainR(
      "objects/nature/big_trees_sheet.png",
      new AnimationConfig(new SpritesheetConfig(40 + 32, 0, 1, 1, 40, 64)).scaleX((float) 40 / 16),
      new Rectangle(2.20f, 1.50f, 0.00f, 0.60f)),

  /** A decoration. */
  TreeMedium(
      "objects/nature/medium_tree.png",
      new AnimationConfig().scaleX(2),
      new Rectangle(0.8f, 1.2f, 0.6f, 0.2f)),
  /** A decoration. */
  TreeSmall(
      "objects/nature/small_arbust.png",
      new AnimationConfig(),
      new Rectangle(0.5f, 0.8f, 0.25f, 0.2f)),
  /** A decoration. */
  StumpSmall(
      "objects/nature/stump.png", new AnimationConfig(), new Rectangle(0.50f, 0.65f, 0.30f, 0.30f)),
  /** A decoration. */
  Reeds("objects/nature/reeds.png", new AnimationConfig()),

  /** A decoration. */
  Bush1("objects/nature/bushes_sheet.png", new SpritesheetConfig(0, 0)),
  /** A decoration. */
  Bush2("objects/nature/bushes_sheet.png", new SpritesheetConfig(16, 0)),
  /** A decoration. */
  Bush3("objects/nature/bushes_sheet.png", new SpritesheetConfig(0, 16)),
  /** A decoration. */
  Bush4("objects/nature/bushes_sheet.png", new SpritesheetConfig(16, 16)),
  /** A decoration. */
  ChairRed(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(6, 41, 1, 1, 11, 22)).scaleX(0.8f),
      new Rectangle(1.00f, 1.05f, -0.1f, 0.00f)),
  /** A decoration. */
  ChairYellow(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(19, 41, 1, 1, 11, 22)).scaleX(0.8f),
      new Rectangle(1.00f, 1.05f, -0.1f, 0.00f)),
  /** A decoration. */
  ChairGreen(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(32, 41, 1, 1, 11, 22)).scaleX(0.8f),
      new Rectangle(1.00f, 1.05f, -0.1f, 0.00f)),
  /** A decoration. */
  ChairBlue(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(45, 41, 1, 1, 11, 22)).scaleX(0.8f),
      new Rectangle(1.00f, 1.05f, -0.1f, 0.00f)),
  /** A decoration. */
  ChairWhite(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(58, 41, 1, 1, 11, 22)).scaleX(0.8f),
      new Rectangle(1.00f, 1.05f, -0.1f, 0.00f)),
  /** A decoration. */
  ChairGrey(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(71, 41, 1, 1, 11, 22)).scaleX(0.8f),
      new Rectangle(1.00f, 1.05f, -0.1f, 0.00f)),
  /** A decoration. */
  TableShort(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(85, 47, 1, 1, 26, 16)).scaleX(1.3f),
      new Rectangle(2.30f, 1.30f, -0.10f, 0.00f)),
  /** A decoration. */
  TableLong(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(115, 47, 1, 1, 40, 16)).scaleX(1.3f),
      new Rectangle(3.45f, 1.30f, -0.10f, 0.00f)),
  /** A decoration. */
  CouchWhite(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(119, 65, 1, 1, 33, 16)).scaleX(1.2f),
      new Rectangle(2.60f, 1.10f, -0.05f, 0.00f)),
  /** A decoration. */
  CouchBlue(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(120, 83, 1, 1, 33, 16)).scaleX(1.2f),
      new Rectangle(2.60f, 1.10f, -0.05f, 0.00f)),
  /** A decoration. */
  CouchGreen(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(120, 102, 1, 1, 33, 16)).scaleX(1.2f),
      new Rectangle(2.60f, 1.10f, -0.05f, 0.00f)),
  /** A decoration. */
  CouchOrange(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(120, 121, 1, 1, 33, 16)).scaleX(1.2f),
      new Rectangle(2.60f, 1.10f, -0.05f, 0.00f)),
  /** A decoration. */
  PottedTree(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(170, 65, 1, 1, 14, 19)).scaleX(1.2f),
      new Rectangle(1.20f, 0.85f, 0.00f, 0.00f)),
  /** A decoration. */
  TrashCanGreen(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(116, 143, 1, 1, 9, 14)).scaleX(0.7f),
      new Rectangle(0.90f, 0.85f, -0.10f, 0.00f)),
  /** A decoration. */
  TrashCanRed(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(126, 143, 1, 1, 9, 14)).scaleX(0.7f),
      new Rectangle(0.90f, 0.85f, -0.10f, 0.00f)),
  /** A decoration. */
  TrashCanBlue(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(136, 143, 1, 1, 9, 14)).scaleX(0.7f),
      new Rectangle(0.90f, 0.85f, -0.10f, 0.00f)),
  /** A decoration. */
  WaterDispenser(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(147, 140, 1, 1, 9, 17)).scaleX(0.7f),
      new Rectangle(0.90f, 0.85f, -0.10f, 0.00f)),
  /** A decoration. */
  SnackDispenser(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(159, 123, 1, 1, 24, 34)).scaleX(1.7f),
      new Rectangle(1.90f, 1.40f, -0.10f, 0.00f)),
  /** A decoration. */
  BookShelf(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(184, 126, 1, 1, 24, 31)).scaleX(1.7f),
      new Rectangle(1.90f, 1.40f, -0.10f, 0.00f)),
  /** A decoration. */
  FolderRed(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(211, 119, 1, 1, 11, 8)).scaleX(0.6f),
      new Rectangle(0.85f, 0.70f, 0.00f, 0.00f)),
  /** A decoration. */
  FolderBlue(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(211, 129, 1, 1, 11, 8)).scaleX(0.6f),
      new Rectangle(0.85f, 0.70f, 0.00f, 0.00f)),
  /** A decoration. */
  FolderGreen(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(211, 140, 1, 1, 11, 8)).scaleX(0.6f),
      new Rectangle(0.85f, 0.70f, 0.00f, 0.00f)),
  /** A decoration. */
  SheetBlank(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(211, 151, 1, 1, 10, 6)).scaleX(0.5f),
      new Rectangle(0.95f, 0.50f, -0.05f, 0.00f)),
  /** A decoration. */
  Clock(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(159, 108, 1, 1, 19, 6)).scaleX(0.5f),
      new Rectangle(1.60f, 0.50f, 0.00f, 0.00f)),
  /** A decoration. */
  SheetWritten1(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(183, 107, 1, 1, 6, 8)).scaleX(0.5f),
      new Rectangle(0.50f, 0.70f, 0.00f, 0.00f)),
  /** A decoration. */
  SheetWritten2(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(192, 107, 1, 1, 6, 9)).scaleX(0.5f),
      new Rectangle(0.50f, 0.75f, 0.00f, 0.00f)),
  /** A decoration. */
  Printer(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(200, 107, 1, 1, 9, 9)).scaleX(0.65f),
      new Rectangle(0.65f, 0.65f, 0.00f, 0.00f)),
  /** A decoration. */
  PCThick(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(233, 106, 1, 1, 15, 19)).scaleX(1.0f),
      new Rectangle(1.00f, 1.05f, 0.00f, 0.00f)),
  /** A decoration. */
  PCFlat(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(233, 128, 1, 1, 13, 23)).scaleX(1.0f),
      new Rectangle(1.00f, 1.45f, 0.00f, 0.00f)),
  /** A decoration. */
  CoffeeMachine(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(159, 91, 1, 1, 7, 11)).scaleX(0.55f),
      new Rectangle(0.55f, 0.65f, 0.00f, 0.00f)),
  /** A decoration. */
  Cup(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(169, 95, 1, 1, 8, 7)).scaleX(0.55f),
      new Rectangle(0.65f, 0.55f, 0.00f, 0.00f)),
  /** A decoration. */
  FlagIndia(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(179, 94, 1, 1, 12, 9)).scaleX(0.75f),
      new Rectangle(1.00f, 0.75f, 0.00f, 0.00f)),
  /** A decoration. */
  FlagUK(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(193, 94, 1, 1, 12, 9)).scaleX(0.75f),
      new Rectangle(1.00f, 0.75f, 0.00f, 0.00f)),
  /** A decoration. */
  FlagUSA(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(207, 94, 1, 1, 12, 9)).scaleX(0.75f),
      new Rectangle(1.00f, 0.75f, 0.00f, 0.00f)),
  /** A decoration. */
  Painting1(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(222, 94, 1, 1, 6, 8)).scaleX(0.5f),
      new Rectangle(0.50f, 0.65f, 0.00f, 0.00f)),
  /** A decoration. */
  Painting2(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(230, 94, 1, 1, 6, 8)).scaleX(0.5f),
      new Rectangle(0.50f, 0.65f, 0.00f, 0.00f)),
  /** A decoration. */
  Painting3(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(239, 94, 1, 1, 11, 8)).scaleX(0.5f),
      new Rectangle(0.70f, 0.50f, 0.00f, 0.00f)),
  /** A decoration. */
  Board(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(234, 81, 1, 1, 17, 11)).scaleX(0.9f),
      new Rectangle(1.40f, 0.90f, 0.00f, 0.00f)),
  /** A decoration. */
  Stickies(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(217, 107, 1, 1, 6, 8)).scaleX(0.5f),
      new Rectangle(0.50f, 0.65f, 0.00f, 0.00f)),
  /** A decoration. */
  ThinWallHorizontal(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(171, 44, 1, 1, 79, 17)).scaleX(1.3f),
      new Rectangle(6.05f, 0.50f, 0.00f, 0.00f)),
  /** A decoration. */
  ThinWallVertical(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(207, 63, 1, 1, 4, 27)).scaleX(0.37f),
      new Rectangle(0.40f, 1.45f, 0.00f, 0.00f)),
  /** A decoration. */
  Furniture(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(3, 68, 1, 1, 73, 24)).scaleX(2.15f)),
  /** A decoration. */
  WallWhite(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(84, 70, 1, 1, 26, 20)).scaleX(1.55f),
      new Rectangle(2.05f, 1.55f, 0.00f, 0.00f)),
  /** A decoration. */
  Desk1(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(188, 63, 1, 1, 17, 19)).scaleX(1.4f),
      new Rectangle(1.40f, 1.40f, 0.00f, 0.00f)),
  /** A decoration. */
  Desk2(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(213, 63, 1, 1, 17, 19)).scaleX(1.4f),
      new Rectangle(1.40f, 1.40f, 0.00f, 0.00f)),
  /** A decoration. */
  Window1(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(59, 96, 1, 1, 26, 21)).scaleX(1.55f),
      new Rectangle(1.95f, 1.55f, 0.00f, 0.00f)),
  /** A decoration. */
  Window2(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(88, 96, 1, 1, 26, 21)).scaleX(1.55f),
      new Rectangle(1.95f, 1.55f, 0.00f, 0.00f)),
  /** A decoration. */
  Elevator(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(98, 120, 1, 1, 16, 31)).scaleX(1.25f),
      new Rectangle(1.25f, 2.40f, 0.00f, 0.00f)),
  /** A decoration. */
  Cat(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(65, 129, 1, 1, 16, 14)).scaleX(1.1f),
      new Rectangle(0.95f, 0.65f, 0.15f, 0.00f)),
  /** A decoration. */
  Dog(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(59, 147, 1, 1, 24, 11)).scaleX(0.9f),
      new Rectangle(1.55f, 0.70f, 0.20f, 0.00f)),
  /** A decoration. */
  Sky(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(0, 0, 1, 1, 256, 38)).scaleX(2.7f)),
  /** A decoration. */
  BossAtDesk(
      "office/boss.png",
      new AnimationConfig(new SpritesheetConfig(13, 13, 1, 1, 51, 48)).scaleX(2.30f),
      new Rectangle(2.45f, 1.87f, 0.00f, 0.00f)),
  /** A decoration. */
  Worker1(
      "office/worker1.png",
      new AnimationConfig(new SpritesheetConfig(13, 13, 1, 1, 51, 48)).scaleX(2.30f),
      new Rectangle(1.80f, 1.70f, 0.00f, 0.00f)),
  /** A decoration. */
  Worker2(
      "office/worker2.png",
      new AnimationConfig(new SpritesheetConfig(13, 13, 1, 1, 51, 48)).scaleX(2.30f),
      new Rectangle(1.80f, 1.70f, 0.00f, 0.00f)),
  /** A decoration. */
  Worker3(
      "office/worker4.png",
      new AnimationConfig(new SpritesheetConfig(13, 13, 1, 1, 51, 48)).scaleX(2.30f),
      new Rectangle(1.80f, 1.70f, 0.00f, 0.00f)),
  /** A decoration. */
  Cabinet(
      "office/cabinet.png",
      new AnimationConfig(new SpritesheetConfig(18, 6, 1, 1, 25, 43)).scaleX(1.40f),
      new Rectangle(1.40f, 1.35f, 0.00f, 0.00f)),
  /** A decoration. */
  Chair(
      "office/Chair.png",
      new AnimationConfig(new SpritesheetConfig(2, 0, 1, 1, 12, 16)).scaleX(0.55f),
      new Rectangle(0.55f, 0.45f, 0.00f, 0.00f)),
  /** A decoration. */
  CoffeeMaker(
      "office/coffee-maker.png",
      new AnimationConfig(new SpritesheetConfig(1, 8, 1, 1, 62, 43)).scaleX(2.35f),
      new Rectangle(3.35f, 1.20f, 0.00f, 0.00f)),
  /** A decoration. */
  Desk(
      "office/desk.png",
      new AnimationConfig(new SpritesheetConfig(13, 3, 1, 1, 38, 26)).scaleX(1.40f),
      new Rectangle(2.05f, 1.20f, 0.00f, 0.00f)),
  /** A decoration. */
  DeskWithPC1(
      "office/desk-with-pc.png",
      new AnimationConfig(new SpritesheetConfig(13, 13, 1, 1, 38, 35)).scaleX(1.95f),
      new Rectangle(2.15f, 1.30f, 0.00f, 0.00f)),
  /** A decoration. */
  WallCorner(
      "office/office-partitions-1.png",
      new AnimationConfig(new SpritesheetConfig(0, 4, 1, 1, 64, 60)).scaleX(3.20f),
      new Rectangle(3.40f, 2.20f, 0.00f, 0.00f)),
  /** A decoration. */
  WallVertical(
      "office/office-partitions-2.png",
      new AnimationConfig(new SpritesheetConfig(30, 4, 1, 1, 3, 60)).scaleX(0.16f),
      new Rectangle(0.15f, 2.15f, 0.00f, 0.00f)),
  /** A decoration. */
  PCOn(
      "office/PC1.png",
      new AnimationConfig(new SpritesheetConfig(4, 4, 1, 1, 25, 22)).scaleX(1.20f),
      new Rectangle(1.40f, 0.90f, 0.00f, 0.00f)),
  /** A decoration. */
  PCOff(
      "office/PC2.png",
      new AnimationConfig(new SpritesheetConfig(4, 4, 1, 1, 25, 22)).scaleX(1.20f),
      new Rectangle(1.40f, 0.90f, 0.00f, 0.00f)),
  /** A decoration. */
  Plant(
      "office/plant.png",
      new AnimationConfig(new SpritesheetConfig(9, 9, 1, 1, 11, 23)).scaleX(0.50f),
      new Rectangle(0.50f, 0.50f, 0.00f, 0.00f)),
  /** A decoration. */
  Printer1(
      "office/printer.png",
      new AnimationConfig(new SpritesheetConfig(2, 2, 1, 1, 29, 30)).scaleX(1.40f),
      new Rectangle(1.40f, 1.00f, 0.00f, 0.00f)),
  /** A decoration. */
  Printer2(
      "office/printer.png",
      new AnimationConfig(new SpritesheetConfig(34, 2, 1, 1, 29, 30)).scaleX(1.40f),
      new Rectangle(1.40f, 1.00f, 0.00f, 0.00f)),
  /** A decoration. */
  StampingTable(
      "office/stamping-table.png",
      new AnimationConfig(new SpritesheetConfig(5, 3, 1, 1, 46, 26)).scaleX(1.50f),
      new Rectangle(2.65f, 1.20f, 0.00f, 0.00f)),
  /** A decoration. */
  WritingTable(
      "office/writing-table.png",
      new AnimationConfig(new SpritesheetConfig(13, 13, 1, 1, 38, 36)).scaleX(2.10f),
      new Rectangle(2.25f, 1.80f, 0.00f, 0.00f)),
  /** A decoration. */
  TrashBin(
      "office/Trash.png",
      new AnimationConfig(new SpritesheetConfig(3, 3, 1, 1, 9, 10)).scaleX(0.60f),
      new Rectangle(0.60f, 0.50f, 0.00f, 0.00f)),
  /** A decoration. */
  WaterCooler(
      "office/water-cooler.png",
      new AnimationConfig(new SpritesheetConfig(0, 4, 1, 1, 14, 27)).scaleX(0.70f),
      new Rectangle(0.70f, 0.70f, 0.00f, 0.00f)),
  /** A decoration. */
  Sink(
      "office/sink.png",
      new AnimationConfig(new SpritesheetConfig(15, 22, 1, 1, 34, 26)).scaleX(1.50f),
      new Rectangle(2.00f, 1.10f, 0.00f, 0.00f)),

  /** A decoration. */
  LogBig(
      "objects/nature/big_log.png",
      new AnimationConfig().scaleX(2),
      new Rectangle(1.65f, 1.20f, 0.20f, 0.20f)),

  /** A decoration. */
  Phone("office/phone.png", new AnimationConfig().scaleX(0.5f), new Rectangle(0.5f, 0.5f, 0, 0)),

  /** The stone of the push puzzles, also the default look of the pushable stone prefab. */
  PushStone(
      "objects/push-stone.png",
      new AnimationConfig(),
      new Rectangle(0.9f, 0.9f, 0.05f, 0.05f),
      DepthLayer.Normal.depth()),

  /** Decorated Christmas tree in a pot in the Christmas Kita. */
  KitaChristmasTree(
      "rooms/christmasKita/deco/christmas_tree.png",
      new AnimationConfig().scaleX(2.3f),
      new Rectangle(1.00f, 0.80f, 0.65f, 0.10f)),
  /** Decorated Christmas tree in a pot with its fairy lights on in the Christmas Kita. */
  KitaChristmasTreeLit(
      "rooms/christmasKita/deco/christmas_tree_lit.png",
      new AnimationConfig().scaleX(2.3f),
      new Rectangle(1.00f, 0.80f, 0.65f, 0.10f)),
  /** Orange sofa with cushions and a blanket in the Christmas Kita. */
  KitaSofa(
      "rooms/christmasKita/deco/sofa.png",
      new AnimationConfig().scaleX(1.7f),
      new Rectangle(2.78f, 0.70f, 0.05f, 0.00f)),
  /** Roll of checkered wrapping paper, partly unrolled on the floor of the Christmas Kita. */
  KitaWrappingPaper(
      "rooms/christmasKita/deco/wrapping_paper.png",
      new AnimationConfig().scaleX(0.4f),
      (Rectangle) null),
  /** Red gift with a white ribbon in the Christmas Kita. */
  KitaGiftRed(
      "rooms/christmasKita/deco/gift_red.png",
      new AnimationConfig().scaleX(0.9f),
      new Rectangle(0.70f, 0.50f, 0.10f, 0.00f)),
  /** Green gift with a red ribbon in the Christmas Kita. */
  KitaGiftGreen(
      "rooms/christmasKita/deco/gift_green.png",
      new AnimationConfig().scaleX(0.75f),
      new Rectangle(0.55f, 0.50f, 0.10f, 0.00f)),
  /** Blue gift with a golden ribbon in the Christmas Kita. */
  KitaGiftBlue(
      "rooms/christmasKita/deco/gift_blue.png",
      new AnimationConfig().scaleX(0.95f),
      new Rectangle(0.75f, 0.50f, 0.10f, 0.00f)),
  /** Opened gift box with torn wrapping paper in the Christmas Kita. */
  KitaGiftOpen(
      "rooms/christmasKita/deco/gift_open.png",
      new AnimationConfig().scaleX(0.9f),
      (Rectangle) null),
  /** Memory box with picture cards, lying on a table in the Christmas Kita. */
  KitaMemoryBox(
      "rooms/christmasKita/deco/memory_box.png",
      new AnimationConfig().scaleX(0.625f),
      (Rectangle) null,
      DepthLayer.Player.depth() + 1),
  /**
   * River of blue cloths with a bridge of cardboard boxes and a sled, flat on the floor in the
   * Christmas Kita.
   */
  KitaCardboardBridge(
      "rooms/christmasKita/deco/cardboard_bridge.png",
      new AnimationConfig().scaleX(2.1875f),
      null,
      DepthLayer.Ground.depth()),
  /** Fridolin's rhyme note with crayon writing in the Christmas Kita. */
  KitaRhymeNote(
      "rooms/christmasKita/deco/rhyme_note.png",
      new AnimationConfig().scaleX(0.6875f),
      (Rectangle) null),
  /** Advent calendar with 24 little pockets, hung on the wall in the Christmas Kita. */
  KitaAdventCalendar(
      "rooms/christmasKita/deco/advent_calendar.png",
      new AnimationConfig().scaleX(0.773f),
      (Rectangle) null),
  /** Tiny elf door with a wreath, hung on the wall in the Christmas Kita. */
  KitaElfDoor(
      "rooms/christmasKita/deco/elf_door.png",
      new AnimationConfig().scaleX(0.562f),
      (Rectangle) null),
  /** Open elf door with warm light inside, hung on the wall in the Christmas Kita. */
  KitaElfDoorOpen(
      "rooms/christmasKita/deco/elf_door_open.png",
      new AnimationConfig().scaleX(0.562f),
      (Rectangle) null),
  /** Photo wall with children's photos under bunting in the Christmas Kita. */
  KitaPhotoWall(
      "rooms/christmasKita/deco/photo_wall.png",
      new AnimationConfig().scaleX(0.958f),
      (Rectangle) null),
  /** Empty wooden picture frame on a side wall in the Christmas Kita. */
  KitaPictureFrame(
      "rooms/christmasKita/deco/picture_frame.png",
      new AnimationConfig().scaleX(0.33f),
      (Rectangle) null),
  /** Engraved brass sign above the picture frame on a side wall in the Christmas Kita. */
  KitaBrassSign(
      "rooms/christmasKita/deco/brass_sign.png",
      new AnimationConfig().scaleX(0.33f),
      (Rectangle) null),
  /** Pinboard with children's drawings and notes in the Christmas Kita. */
  KitaPinboard(
      "rooms/christmasKita/deco/pinboard.png",
      new AnimationConfig().scaleX(1.00f),
      (Rectangle) null),
  /** Easel with a children's drawing of a wall of building blocks in the Christmas Kita. */
  KitaDrawingBoard(
      "rooms/christmasKita/deco/drawing_board.png",
      new AnimationConfig().scaleX(1.1f),
      new Rectangle(1.00f, 0.40f, 0.05f, 0.00f)),
  /** Round table with a ludo board and dice in the Christmas Kita. */
  KitaBoardGameTable(
      "rooms/christmasKita/deco/board_game_table.png",
      new AnimationConfig().scaleX(1.136f),
      new Rectangle(1.08f, 0.51f, 0.10f, 0.00f)),
  /** Play table with building bricks and a box of sorted bricks in the Christmas Kita. */
  KitaLegoTable(
      "rooms/christmasKita/deco/lego_table.png",
      new AnimationConfig().scaleX(1.188f),
      new Rectangle(1.17f, 0.53f, 0.10f, 0.00f)),
  /** Low children's table with drawings and crayons in the Christmas Kita. */
  KitaTable(
      "rooms/christmasKita/deco/kita_table.png",
      new AnimationConfig().scaleX(1.333f),
      new Rectangle(1.70f, 0.60f, 0.15f, 0.00f)),
  /** Red chair at children's size seen from the side, facing right, in the Christmas Kita. */
  KitaChairRed(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(6, 41, 1, 1, 11, 22)).scaleX(0.5f),
      new Rectangle(0.40f, 0.40f, 0.05f, 0.00f)),
  /** Yellow chair at children's size seen from the side, facing right, in the Christmas Kita. */
  KitaChairYellow(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(19, 41, 1, 1, 11, 22)).scaleX(0.5f),
      new Rectangle(0.40f, 0.40f, 0.05f, 0.00f)),
  /** Green chair at children's size seen from the side, facing right, in the Christmas Kita. */
  KitaChairGreen(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(32, 41, 1, 1, 11, 22)).scaleX(0.5f),
      new Rectangle(0.40f, 0.40f, 0.05f, 0.00f)),
  /** Blue chair at children's size seen from the side, facing right, in the Christmas Kita. */
  KitaChairBlue(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(45, 41, 1, 1, 11, 22)).scaleX(0.5f),
      new Rectangle(0.40f, 0.40f, 0.05f, 0.00f)),
  /** White chair at children's size seen from the side, facing right, in the Christmas Kita. */
  KitaChairWhite(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(58, 41, 1, 1, 11, 22)).scaleX(0.5f),
      new Rectangle(0.40f, 0.40f, 0.05f, 0.00f)),
  /** {@link #KitaChairBlue} facing left, for the right side of a table. */
  KitaChairBlueFacingLeft(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(45, 41, 1, 1, 11, 22)).scaleX(0.5f).mirrored(true),
      new Rectangle(0.40f, 0.40f, 0.05f, 0.00f)),
  /** {@link #KitaChairGreen} facing left, for the right side of a table. */
  KitaChairGreenFacingLeft(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(32, 41, 1, 1, 11, 22)).scaleX(0.5f).mirrored(true),
      new Rectangle(0.40f, 0.40f, 0.05f, 0.00f)),
  /** {@link #KitaChairWhite} facing left, for the right side of a table. */
  KitaChairWhiteFacingLeft(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(58, 41, 1, 1, 11, 22)).scaleX(0.5f).mirrored(true),
      new Rectangle(0.40f, 0.40f, 0.05f, 0.00f)),
  /** Red chair at children's size seen from behind, facing north, in the Christmas Kita. */
  KitaChairBackRed(
      "rooms/christmasKita/deco/chair_back_red.png",
      new AnimationConfig().scaleX(0.625f),
      new Rectangle(0.50f, 0.32f, 0.06f, 0.00f)),
  /** Yellow chair at children's size seen from behind, facing north, in the Christmas Kita. */
  KitaChairBackYellow(
      "rooms/christmasKita/deco/chair_back_yellow.png",
      new AnimationConfig().scaleX(0.625f),
      new Rectangle(0.50f, 0.32f, 0.06f, 0.00f)),
  /** Green chair at children's size seen from behind, facing north, in the Christmas Kita. */
  KitaChairBackGreen(
      "rooms/christmasKita/deco/chair_back_green.png",
      new AnimationConfig().scaleX(0.625f),
      new Rectangle(0.50f, 0.32f, 0.06f, 0.00f)),
  /** Blue chair at children's size seen from behind, facing north, in the Christmas Kita. */
  KitaChairBackBlue(
      "rooms/christmasKita/deco/chair_back_blue.png",
      new AnimationConfig().scaleX(0.625f),
      new Rectangle(0.50f, 0.32f, 0.06f, 0.00f)),
  /** Writing table at children's size that holds the rhyme book in the Christmas Kita. */
  KitaWritingTable(
      "office/writing-table.png",
      new AnimationConfig(new SpritesheetConfig(13, 13, 1, 1, 38, 36)).scaleX(1.3f),
      new Rectangle(1.29f, 0.65f, 0.04f, 0.00f)),
  /** Clothes rack on wheels with capes and a wizard hat in the Christmas Kita. */
  KitaClothesRack(
      "rooms/christmasKita/deco/clothes_rack.png",
      new AnimationConfig().scaleX(1.188f),
      new Rectangle(1.01f, 0.60f, 0.09f, 0.00f)),
  /** Small wooden stage with red curtains and a garland of stars in the Christmas Kita. */
  KitaStage(
      "rooms/christmasKita/deco/stage.png",
      new AnimationConfig().scaleX(2.8f),
      new Rectangle(3.30f, 0.50f, 0.05f, 0.00f)),
  /** Three wooden podiums of different heights in the Christmas Kita. */
  KitaPodiums(
      "rooms/christmasKita/deco/podiums.png",
      new AnimationConfig().scaleX(1.4f),
      new Rectangle(2.10f, 0.60f, 0.04f, 0.00f)),
  /** Two wooden boxes, one with sticks and one with pine cones in the Christmas Kita. */
  KitaNatureBoxes(
      "rooms/christmasKita/deco/nature_boxes.png",
      new AnimationConfig().scaleX(1.35f),
      new Rectangle(1.90f, 0.70f, 0.04f, 0.00f)),
  /** Low children's bookshelf with picture books facing forward in the Christmas Kita. */
  KitaBookshelf(
      "rooms/christmasKita/deco/kids_bookshelf.png",
      new AnimationConfig().scaleX(1.3f),
      new Rectangle(1.30f, 0.65f, 0.00f, 0.00f)),
  /** Children's play kitchen with sink and stove in the Christmas Kita. */
  KitaKitchenette(
      "rooms/christmasKita/deco/kitchenette.png",
      new AnimationConfig().scaleX(1.3f),
      new Rectangle(1.60f, 0.70f, 0.00f, 0.00f)),
  /** Wooden sandbox with snow, a bucket and a shovel in the Christmas Kita. */
  KitaSandbox(
      "rooms/christmasKita/deco/sandbox.png",
      new AnimationConfig().scaleX(2.2f),
      new Rectangle(1.80f, 1.40f, 0.20f, 0.20f)),
  /** Snowman with a carrot nose and a red scarf in the Christmas Kita. */
  KitaSnowman(
      "rooms/christmasKita/deco/snowman.png",
      new AnimationConfig().scaleX(1.2f),
      new Rectangle(0.80f, 0.50f, 0.20f, 0.00f)),
  /** Red wooden sled in the Christmas Kita. */
  KitaSled(
      "rooms/christmasKita/deco/sled.png",
      new AnimationConfig().scaleX(0.9f),
      new Rectangle(0.80f, 0.45f, 0.05f, 0.00f)),
  /** Big fir tree covered in snow in the Christmas Kita. */
  KitaSnowyTreeBig(
      "rooms/christmasKita/deco/snowy_tree_big.png",
      new AnimationConfig().scaleX(3f),
      new Rectangle(1.20f, 0.90f, 0.90f, 0.10f)),
  /** Bare deciduous tree with snow on its branches in the Christmas Kita. */
  KitaSnowyTreeMedium(
      "rooms/christmasKita/deco/snowy_tree_medium.png",
      new AnimationConfig().scaleX(2f),
      new Rectangle(0.80f, 1.00f, 0.60f, 0.10f)),
  /** Small bush covered in snow in the Christmas Kita. */
  KitaSnowyBush(
      "rooms/christmasKita/deco/snowy_bush.png",
      new AnimationConfig().scaleX(1f),
      new Rectangle(0.70f, 0.40f, 0.15f, 0.00f)),
  /**
   * Wooden frame of a door in a north or south wall: lintel and two posts on the neighbouring wall
   * tiles, so the opening keeps the full tile width. The frame is wider than the door tile and is
   * shifted left by half the excess so it sits centred on the door.
   */
  KitaDoorFrame(
      "rooms/christmasKita/deco/door_frame.png",
      new AnimationConfig().scaleX(1.25f),
      (Rectangle) null),
  /**
   * Wooden frame of a door in a side wall, three tiles high and placed one tile below the door: the
   * end face of the wall above, the free door tile and the top of the wall below, each edged in
   * wood.
   */
  KitaDoorFrameSide(
      "rooms/christmasKita/deco/door_frame_side.png",
      new AnimationConfig().scaleX(1f),
      (Rectangle) null),
  /** Empty wooden sign for the motto of a group room, hung on the wall in the Christmas Kita. */
  KitaMottoSign(
      "rooms/christmasKita/deco/motto_sign.png",
      new AnimationConfig().scaleX(1f),
      (Rectangle) null),
  /** Small brass hook that holds one wooden word on the wall in the Christmas Kita. */
  KitaWordHook(
      "rooms/christmasKita/deco/word_hook.png",
      new AnimationConfig().scaleX(0.4f),
      null,
      DepthLayer.Ground.depth()),
  /** Wooden word LERNEN hanging on the motto sign in the Christmas Kita. */
  KitaWordLernen(
      "rooms/christmasKita/items/word_lernen.png",
      new AnimationConfig().scaleX(0.55f),
      null,
      DepthLayer.Ground.depth()),
  /** Wooden word MIT hanging on the motto sign in the Christmas Kita. */
  KitaWordMit(
      "rooms/christmasKita/items/word_mit.png",
      new AnimationConfig().scaleX(0.55f),
      null,
      DepthLayer.Ground.depth()),
  /** Wooden word FREUDE hanging on the motto sign in the Christmas Kita. */
  KitaWordFreude(
      "rooms/christmasKita/items/word_freude.png",
      new AnimationConfig().scaleX(0.55f),
      null,
      DepthLayer.Ground.depth()),
  /** Yellow house phone with a coiled cord, hung on the wall in the Christmas Kita. */
  KitaWallPhone(
      "rooms/christmasKita/deco/wall_phone.png",
      new AnimationConfig().scaleX(0.50f),
      (Rectangle) null),
  /** Yellow sticky note with a few scribbled lines, stuck to the wall in the Christmas Kita. */
  KitaStickyNote(
      "rooms/christmasKita/deco/sticky_note.png",
      new AnimationConfig().scaleX(0.50f),
      (Rectangle) null),
  /**
   * Letter pinned to the wall in the Christmas Kita, with a drawing of two children building a hut.
   */
  KitaHutLetter(
      "rooms/christmasKita/deco/letter_hut.png",
      new AnimationConfig().scaleX(0.65f),
      (Rectangle) null),
  /** Children's scribble of a dance with four figures, pinned to the wall in the Christmas Kita. */
  KitaDanceScribble(
      "rooms/christmasKita/deco/dance_scribble.png",
      new AnimationConfig().scaleX(0.90f),
      (Rectangle) null),
  /** Morning circle in the Christmas Kita: round rug with seat cushions, flat on the floor. */
  KitaMorningCircle(
      "rooms/christmasKita/deco/morning_circle.png",
      new AnimationConfig().scaleX(4.375f),
      (Rectangle) null),
  /**
   * Blank sheet lying on a table or cart in the Christmas Kita, drawn above it without a shadow.
   */
  KitaSheetOnTable(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(211, 151, 1, 1, 10, 6)).scaleX(0.5f),
      (Rectangle) null,
      DepthLayer.Player.depth() + 1),
  /**
   * Written note lying on a table or cart in the Christmas Kita, drawn above it without a shadow.
   */
  KitaNoteOnTable(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(183, 107, 1, 1, 6, 8)).scaleX(0.5f),
      (Rectangle) null,
      DepthLayer.Player.depth() + 1),
  /** Blank sheet lying flat in the snow of the Christmas Kita garden, without a shadow. */
  KitaSheetInSnow(
      "spritesheets/PixelOfficeAssets.png",
      new AnimationConfig(new SpritesheetConfig(211, 151, 1, 1, 10, 6)).scaleX(0.5f),
      (Rectangle) null,
      DepthLayer.Ground.depth() + 2),
  /** Cork notice board with notes and flyers, hung on the wall in the Christmas Kita. */
  KitaNoticeBoard(
      "rooms/christmasKita/deco/notice_board.png",
      new AnimationConfig().scaleX(0.75f),
      (Rectangle) null),
  /** Strip of coat hooks with children's jackets on a side wall in the Christmas Kita. */
  KitaCoatRackSide(
      "rooms/christmasKita/deco/coat_rack_side.png",
      new AnimationConfig().scaleX(0.94f),
      (Rectangle) null),
  /** Rail with hooks and hand towels, hung on the wall in the Christmas Kita. */
  KitaTowelHooks(
      "rooms/christmasKita/deco/towel_hooks.png",
      new AnimationConfig().scaleX(0.62f),
      (Rectangle) null),
  /** Wall shelf with the children's toothbrush cups in the Christmas Kita. */
  KitaToothbrushShelf(
      "rooms/christmasKita/deco/toothbrush_shelf.png",
      new AnimationConfig().scaleX(0.56f),
      (Rectangle) null),
  /** Small square mirror, hung on the wall in the Christmas Kita. */
  KitaMirrorSquare(
      "rooms/christmasKita/deco/mirror_square.png",
      new AnimationConfig().scaleX(0.60f),
      (Rectangle) null),
  /** Paper towel dispenser, hung on the wall in the Christmas Kita. */
  KitaPaperTowelDispenser(
      "rooms/christmasKita/deco/paper_towel_dispenser.png",
      new AnimationConfig().scaleX(0.60f),
      (Rectangle) null),
  /** Colourful wall clock in the Christmas Kita. */
  KitaWallClock(
      "rooms/christmasKita/deco/wall_clock.png",
      new AnimationConfig().scaleX(0.60f),
      (Rectangle) null),
  /** Wall calendar with pictures in the Christmas Kita. */
  KitaWallCalendar(
      "rooms/christmasKita/deco/wall_calendar.png",
      new AnimationConfig().scaleX(0.75f),
      (Rectangle) null),
  /** Framed certificate, hung on the wall in the Christmas Kita. */
  KitaCertificate(
      "rooms/christmasKita/deco/certificate.png",
      new AnimationConfig().scaleX(0.75f),
      (Rectangle) null),
  /** Wall shelf with binders in the Christmas Kita. */
  KitaOfficeWallShelf(
      "rooms/christmasKita/deco/office_wall_shelf.png",
      new AnimationConfig().scaleX(0.62f),
      (Rectangle) null),
  /** Bunting and a string of children's drawings, hung on the wall in the Christmas Kita. */
  KitaDrawingsGarland(
      "rooms/christmasKita/deco/drawings_garland.png",
      new AnimationConfig().scaleX(0.50f),
      (Rectangle) null),
  /** Children's crayon drawings pinned to the wall in the Christmas Kita. */
  KitaDrawingsPinned(
      "rooms/christmasKita/deco/drawings_pinned.png",
      new AnimationConfig().scaleX(0.88f),
      (Rectangle) null),
  /** Garland of paper stars, hung on the wall in the Christmas Kita. */
  KitaStarGarland(
      "rooms/christmasKita/deco/star_garland.png",
      new AnimationConfig().scaleX(0.31f),
      (Rectangle) null),
  /** Poster with the alphabet in colourful letters in the Christmas Kita. */
  KitaAlphabetPoster(
      "rooms/christmasKita/deco/alphabet_poster.png",
      new AnimationConfig().scaleX(0.75f),
      (Rectangle) null),
  /** Poster with the children's handprints in the Christmas Kita. */
  KitaHandprintsPoster(
      "rooms/christmasKita/deco/handprints_poster.png",
      new AnimationConfig().scaleX(0.75f),
      (Rectangle) null),
  /** Weather chart with sun, clouds and snow in the Christmas Kita. */
  KitaWeatherPoster(
      "rooms/christmasKita/deco/weather_poster.png",
      new AnimationConfig().scaleX(0.75f),
      (Rectangle) null),
  /** Birthday calendar shaped like a train in the Christmas Kita. */
  KitaBirthdayTrainPoster(
      "rooms/christmasKita/deco/birthday_train_poster.png",
      new AnimationConfig().scaleX(0.75f),
      (Rectangle) null),
  /** Children's painting of a house and the sun in the Christmas Kita. */
  KitaPaintingHouse(
      "rooms/christmasKita/deco/painting_house.png",
      new AnimationConfig().scaleX(0.81f),
      (Rectangle) null),
  /** Children's painting of a snowman in the Christmas Kita. */
  KitaPaintingSnowman(
      "rooms/christmasKita/deco/painting_snowman.png",
      new AnimationConfig().scaleX(0.62f),
      (Rectangle) null),
  /** Framed photo of a kindergarten group in the Christmas Kita. */
  KitaGroupPhoto(
      "rooms/christmasKita/deco/group_photo.png",
      new AnimationConfig().scaleX(0.81f),
      (Rectangle) null),
  /** Whiteboard with drawings, hung on the wall in the Christmas Kita. */
  KitaWhiteboard(
      "rooms/christmasKita/deco/whiteboard.png",
      new AnimationConfig().scaleX(0.62f),
      (Rectangle) null),
  /** Wall board with toy hammers and wrenches in the Christmas Kita. */
  KitaToolRack(
      "rooms/christmasKita/deco/tool_rack.png",
      new AnimationConfig().scaleX(0.68f),
      (Rectangle) null),
  /** Brown doormat at the entrance of the Christmas Kita. */
  KitaDoormat(
      "rooms/christmasKita/deco/doormat.png",
      new AnimationConfig().scaleX(0.75f),
      (Rectangle) null),
  /** Oval rainbow play rug in the Christmas Kita. */
  KitaPlayRug(
      "rooms/christmasKita/deco/play_rug.png",
      new AnimationConfig().scaleX(1.50f),
      (Rectangle) null),
  /** Soft play mat made of colourful squares in the Christmas Kita. */
  KitaPlayMat(
      "rooms/christmasKita/deco/play_mat.png",
      new AnimationConfig().scaleX(1.44f),
      (Rectangle) null),
  /** Narrow wardrobe bench along a side wall with boots below in the Christmas Kita. */
  KitaShoeBenchSide(
      "rooms/christmasKita/deco/shoe_bench_side.png",
      new AnimationConfig().scaleX(0.75f),
      new Rectangle(0.60f, 1.48f, 0.08f, 0.00f)),
  /** Pair of red rubber boots in the Christmas Kita. */
  KitaBootsRed(
      "rooms/christmasKita/deco/boots_red.png",
      new AnimationConfig().scaleX(0.55f),
      new Rectangle(0.47f, 0.30f, 0.04f, 0.00f)),
  /** Pair of yellow rubber boots in the Christmas Kita. */
  KitaBootsYellow(
      "rooms/christmasKita/deco/boots_yellow.png",
      new AnimationConfig().scaleX(0.55f),
      new Rectangle(0.47f, 0.30f, 0.04f, 0.00f)),
  /** Child-size toilet seen from the front in the Christmas Kita. */
  KitaToilet(
      "rooms/christmasKita/deco/toilet.png",
      new AnimationConfig().scaleX(0.75f),
      new Rectangle(0.64f, 0.56f, 0.06f, 0.00f)),
  /** Green partition panel between two toilets in the Christmas Kita. */
  KitaToiletPartition(
      "rooms/christmasKita/deco/toilet_partition.png",
      new AnimationConfig().scaleX(0.333f),
      new Rectangle(0.27f, 0.30f, 0.03f, 0.00f)),
  /** Striped bath mat flat on the floor in front of a toilet in the Christmas Kita. */
  KitaBathMat(
      "rooms/christmasKita/deco/bath_mat.png",
      new AnimationConfig().scaleX(0.55f),
      null,
      DepthLayer.Ground.depth()),
  /** Two washbasins at children's height with mirrors in the Christmas Kita. */
  KitaWashbasins(
      "rooms/christmasKita/deco/washbasins.png",
      new AnimationConfig().scaleX(1.74f),
      new Rectangle(1.53f, 0.60f, 0.14f, 0.00f)),
  /** Low double washbasin at children's height in the Christmas Kita. */
  KitaKidsSink(
      "rooms/christmasKita/deco/kids_sink.png",
      new AnimationConfig().scaleX(1.20f),
      new Rectangle(1.27f, 0.54f, 0.11f, 0.00f)),
  /** Changing table with drawers in the Christmas Kita. */
  KitaChangingTable(
      "rooms/christmasKita/deco/changing_table.png",
      new AnimationConfig().scaleX(1.40f),
      new Rectangle(1.19f, 0.60f, 0.10f, 0.00f)),
  /** Small trash bin in the Christmas Kita. */
  KitaTrashBin(
      "rooms/christmasKita/deco/trash_bin.png",
      new AnimationConfig().scaleX(0.55f),
      new Rectangle(0.47f, 0.30f, 0.04f, 0.00f)),
  /** Small wooden step stool in the Christmas Kita. */
  KitaStepStool(
      "rooms/christmasKita/deco/step_stool.png",
      new AnimationConfig().scaleX(0.45f),
      new Rectangle(0.47f, 0.20f, 0.04f, 0.00f)),
  /** Office shelf with colourful binders in the Christmas Kita. */
  KitaBinderShelf(
      "rooms/christmasKita/deco/binder_shelf.png",
      new AnimationConfig().scaleX(1.60f),
      new Rectangle(1.36f, 0.60f, 0.12f, 0.00f)),
  /** Archive shelf with labelled storage boxes in the Christmas Kita. */
  KitaArchiveShelf(
      "rooms/christmasKita/deco/archive_shelf.png",
      new AnimationConfig().scaleX(1.45f),
      new Rectangle(1.27f, 0.60f, 0.11f, 0.00f)),
  /** Two cardboard archive boxes side by side in the Christmas Kita. */
  KitaArchiveBoxes(
      "rooms/christmasKita/deco/archive_boxes.png",
      new AnimationConfig().scaleX(0.95f),
      new Rectangle(1.36f, 0.43f, 0.12f, 0.00f)),
  /** Beige filing cabinet with drawers in the Christmas Kita. */
  KitaFilingCabinet(
      "rooms/christmasKita/deco/filing_cabinet.png",
      new AnimationConfig().scaleX(1.00f),
      new Rectangle(0.85f, 0.60f, 0.08f, 0.00f)),
  /** Office printer on a small table in the Christmas Kita. */
  KitaPrinter(
      "rooms/christmasKita/deco/printer.png",
      new AnimationConfig().scaleX(1.20f),
      new Rectangle(1.02f, 0.48f, 0.09f, 0.00f)),
  /** Coffee machine with mugs on a small table in the Christmas Kita. */
  KitaCoffeeMachine(
      "rooms/christmasKita/deco/coffee_machine.png",
      new AnimationConfig().scaleX(0.90f),
      new Rectangle(0.77f, 0.60f, 0.07f, 0.00f)),
  /** Small retro arcade cabinet with a glowing screen, hidden in the office of the Kita. */
  KitaArcadeMachine(
      "rooms/christmasKita/deco/arcade_machine.png",
      new AnimationConfig().scaleX(0.85f),
      new Rectangle(0.75f, 0.48f, 0.05f, 0.00f)),
  /** Green potted plant in the Christmas Kita. */
  KitaOfficePlant(
      "rooms/christmasKita/deco/office_plant.png",
      new AnimationConfig().scaleX(0.95f),
      new Rectangle(0.81f, 0.50f, 0.07f, 0.00f)),
  /** Metal storage shelf with plastic bins in the Christmas Kita. */
  KitaStorageShelf(
      "rooms/christmasKita/deco/storage_shelf.png",
      new AnimationConfig().scaleX(1.3f),
      new Rectangle(1.10f, 0.60f, 0.10f, 0.00f)),
  /** Stacked boxes of Christmas decorations in the Christmas Kita. */
  KitaDecorationBoxes(
      "rooms/christmasKita/deco/decoration_boxes.png",
      new AnimationConfig().scaleX(1.30f),
      new Rectangle(1.10f, 0.60f, 0.10f, 0.00f)),
  /** Stack of cardboard boxes in the Christmas Kita. */
  KitaBoxStack(
      "rooms/christmasKita/deco/box_stack.png",
      new AnimationConfig().scaleX(1.40f),
      new Rectangle(1.19f, 0.60f, 0.10f, 0.00f)),
  /** Open wooden costume trunk with colourful clothes in the Christmas Kita. */
  KitaCostumeTrunk(
      "rooms/christmasKita/deco/costume_trunk.png",
      new AnimationConfig().scaleX(1.45f),
      new Rectangle(1.27f, 0.58f, 0.11f, 0.00f)),
  /** Small puppet theatre with a red curtain in the Christmas Kita. */
  KitaPuppetTheater(
      "rooms/christmasKita/deco/puppet_theater.png",
      new AnimationConfig().scaleX(1.50f),
      new Rectangle(1.27f, 0.60f, 0.11f, 0.00f)),
  /** Tall standing mirror with a wooden frame in the Christmas Kita. */
  KitaStandingMirror(
      "rooms/christmasKita/deco/standing_mirror.png",
      new AnimationConfig().scaleX(0.85f),
      new Rectangle(0.72f, 0.51f, 0.06f, 0.00f)),
  /** Wooden crate with dress-up hats in the Christmas Kita. */
  KitaHatCrate(
      "rooms/christmasKita/deco/hat_crate.png",
      new AnimationConfig().scaleX(1.12f),
      new Rectangle(0.99f, 0.47f, 0.07f, 0.00f)),
  /** Wooden cupboard with fairy lights hanging out of it in the Christmas Kita. */
  KitaLightsCupboard(
      "rooms/christmasKita/deco/lights_cupboard.png",
      new AnimationConfig().scaleX(1.667f),
      new Rectangle(1.42f, 1.60f, 0.12f, 0.00f)),
  /** Stack of children's chairs in the Christmas Kita. */
  KitaChairStack(
      "rooms/christmasKita/deco/chair_stack.png",
      new AnimationConfig().scaleX(0.55f),
      new Rectangle(0.47f, 0.50f, 0.04f, 0.00f)),
  /** Low toy shelf with colourful baskets in the Christmas Kita. */
  KitaToyShelf(
      "rooms/christmasKita/deco/toy_shelf.png",
      new AnimationConfig().scaleX(1.20f),
      new Rectangle(1.27f, 0.54f, 0.11f, 0.00f)),
  /** Wooden doll house in the Christmas Kita. */
  KitaDollHouse(
      "rooms/christmasKita/deco/doll_house.png",
      new AnimationConfig().scaleX(1.083f),
      new Rectangle(0.92f, 0.56f, 0.08f, 0.00f)),
  /** Cubby shelf with name tags and children's bags in the Christmas Kita. */
  KitaCubbies(
      "rooms/christmasKita/deco/cubbies.png",
      new AnimationConfig().scaleX(1.64f),
      new Rectangle(1.44f, 0.60f, 0.13f, 0.00f)),
  /** Wooden rocking horse in the Christmas Kita. */
  KitaRockingHorse(
      "rooms/christmasKita/deco/rocking_horse.png",
      new AnimationConfig().scaleX(1.11f),
      new Rectangle(1.10f, 0.45f, 0.10f, 0.00f)),
  /** Red beanbag in the Christmas Kita. */
  KitaBeanbag(
      "rooms/christmasKita/deco/beanbag.png",
      new AnimationConfig().scaleX(0.88f),
      new Rectangle(0.89f, 0.37f, 0.06f, 0.00f)),
  /** Pile of teddy bears and stuffed animals in the Christmas Kita. */
  KitaStuffedAnimals(
      "rooms/christmasKita/deco/stuffed_animals.png",
      new AnimationConfig().scaleX(1.00f),
      new Rectangle(0.88f, 0.34f, 0.06f, 0.00f)),
  /** Shelf with colourful cups and plates in the Christmas Kita. */
  KitaDishShelf(
      "rooms/christmasKita/deco/dish_shelf.png",
      new AnimationConfig().scaleX(1.40f),
      new Rectangle(1.27f, 0.56f, 0.11f, 0.00f)),
  /** Children's tipi tent with cushions in the Christmas Kita. */
  KitaTipi(
      "rooms/christmasKita/deco/tipi.png",
      new AnimationConfig().scaleX(1.70f),
      new Rectangle(1.44f, 0.60f, 0.13f, 0.00f)),
  /** Colourful foam building blocks in the Christmas Kita. */
  KitaFoamBlocks(
      "rooms/christmasKita/deco/foam_blocks.png",
      new AnimationConfig().scaleX(1.06f),
      new Rectangle(0.99f, 0.50f, 0.07f, 0.00f)),
  /** Painting easel with a child's painting in the Christmas Kita. */
  KitaEasel(
      "rooms/christmasKita/deco/easel.png",
      new AnimationConfig().scaleX(1.00f),
      new Rectangle(0.88f, 0.45f, 0.06f, 0.00f)),
  /** Basket full of balls in the Christmas Kita. */
  KitaBallBasket(
      "rooms/christmasKita/deco/ball_basket.png",
      new AnimationConfig().scaleX(0.81f),
      new Rectangle(0.77f, 0.35f, 0.05f, 0.00f)),
  /** Children's workbench with toy tools in the Christmas Kita. */
  KitaWorkbench(
      "rooms/christmasKita/deco/workbench.png",
      new AnimationConfig().scaleX(1.45f),
      new Rectangle(1.27f, 0.60f, 0.11f, 0.00f)),
  /** Pile of wooden blocks and planks in the Christmas Kita. */
  KitaWoodPile(
      "rooms/christmasKita/deco/wood_pile.png",
      new AnimationConfig().scaleX(1.50f),
      new Rectangle(1.27f, 0.60f, 0.11f, 0.00f)),
  /** Open cardboard boxes with craft material in the Christmas Kita. */
  KitaCraftBoxes(
      "rooms/christmasKita/deco/craft_boxes.png",
      new AnimationConfig().scaleX(1.40f),
      new Rectangle(1.27f, 0.60f, 0.11f, 0.00f)),
  /** Shelf with colourful wooden building blocks in the Christmas Kita. */
  KitaBlockShelf(
      "rooms/christmasKita/deco/block_shelf.png",
      new AnimationConfig().scaleX(1.06f),
      new Rectangle(0.99f, 0.45f, 0.07f, 0.00f)),
  /** Plastic bin full of toy bricks in the Christmas Kita. */
  KitaBrickBin(
      "rooms/christmasKita/deco/brick_bin.png",
      new AnimationConfig().scaleX(1.042f),
      new Rectangle(1.06f, 0.47f, 0.09f, 0.00f)),
  /** Play rug with a printed road and loose toy blocks, flat on the floor of the Christmas Kita. */
  KitaBlockRug(
      "rooms/christmasKita/deco/block_rug.png",
      new AnimationConfig().scaleX(1.9375f),
      (Rectangle) null),
  /** Half-built castle of colourful toy blocks in the building corner of the Christmas Kita. */
  KitaBlockCastle(
      "rooms/christmasKita/deco/block_castle.png",
      new AnimationConfig().scaleX(1.25f),
      new Rectangle(1.125f, 0.45f, 0.0625f, 0.00f)),
  /** Rolling cart with craft supplies in the Christmas Kita. */
  KitaCraftCart(
      "rooms/christmasKita/deco/craft_cart.png",
      new AnimationConfig().scaleX(0.95f),
      new Rectangle(0.81f, 0.52f, 0.07f, 0.00f)),
  /** Wooden shoe bench with small shoes below in the Christmas Kita. */
  KitaShoeBench(
      "rooms/christmasKita/deco/shoe_bench.png",
      new AnimationConfig().scaleX(0.69f),
      new Rectangle(0.99f, 0.41f, 0.07f, 0.00f)),
  /** Red children's slide covered in snow in the Christmas Kita. */
  KitaSlide(
      "rooms/christmasKita/deco/slide.png",
      new AnimationConfig().scaleX(1.25f),
      new Rectangle(1.10f, 0.60f, 0.08f, 0.00f)),
  /** Wooden swing set covered in snow in the Christmas Kita. */
  KitaSwingSet(
      "rooms/christmasKita/deco/swing_set.png",
      new AnimationConfig().scaleX(1.824f),
      new Rectangle(1.95f, 0.60f, 0.17f, 0.00f)),
  /** Spring rider shaped like a horse in the Christmas Kita. */
  KitaSpringRider(
      "rooms/christmasKita/deco/spring_rider.png",
      new AnimationConfig().scaleX(1.10f),
      new Rectangle(0.94f, 0.48f, 0.08f, 0.00f)),
  /** Small wooden playhouse covered in snow in the Christmas Kita. */
  KitaPlayhouse(
      "rooms/christmasKita/deco/playhouse.png",
      new AnimationConfig().scaleX(1.875f),
      new Rectangle(1.59f, 0.60f, 0.14f, 0.00f)),
  /** Birdhouse on a pole covered in snow in the Christmas Kita. */
  KitaBirdhouse(
      "rooms/christmasKita/deco/birdhouse.png",
      new AnimationConfig().scaleX(0.60f),
      new Rectangle(0.51f, 0.51f, 0.04f, 0.00f)),
  /** Wooden seesaw with yellow seats covered in snow in the Christmas Kita. */
  KitaSeesaw(
      "rooms/christmasKita/deco/seesaw.png",
      new AnimationConfig().scaleX(1.125f),
      new Rectangle(2.02f, 0.51f, 0.18f, 0.00f)),
  /** Red children's tricycle in the Christmas Kita. */
  KitaTricycle(
      "rooms/christmasKita/deco/tricycle.png",
      new AnimationConfig().scaleX(0.65f),
      new Rectangle(0.64f, 0.29f, 0.06f, 0.00f)),
  /** Wooden climbing frame covered in snow in the Christmas Kita. */
  KitaClimbingFrame(
      "rooms/christmasKita/deco/climbing_frame.png",
      new AnimationConfig().scaleX(1.941f),
      new Rectangle(1.70f, 0.60f, 0.15f, 0.00f)),
  /** Small wheelbarrow full of snow in the Christmas Kita. */
  KitaWheelbarrow(
      "rooms/christmasKita/deco/wheelbarrow.png",
      new AnimationConfig().scaleX(0.60f),
      new Rectangle(0.64f, 0.27f, 0.06f, 0.00f)),
  /** Red ride-on toy car in the Christmas Kita. */
  KitaBobbyCar(
      "rooms/christmasKita/deco/bobby_car.png",
      new AnimationConfig().scaleX(0.611f),
      new Rectangle(0.71f, 0.28f, 0.06f, 0.00f)),
  /** Wooden garden bench covered in snow in the Christmas Kita. */
  KitaGardenBench(
      "rooms/christmasKita/deco/garden_bench.png",
      new AnimationConfig().scaleX(0.94f),
      new Rectangle(1.43f, 0.56f, 0.10f, 0.00f)),
  ;

  private IPath path;
  private AnimationConfig config;
  private Rectangle defaultCollider = null;
  private int defaultDepth;

  Deco(String path, AnimationConfig config) {
    this.path = new SimpleIPath(path);
    this.config = config;
  }

  Deco(String path, SpritesheetConfig config) {
    this(path, config, (Rectangle) null);
  }

  Deco(String path, SpritesheetConfig config, int defaultDepth) {
    this(path, config, (Rectangle) null, defaultDepth);
  }

  Deco(String path, SpritesheetConfig config, Vector2 defaultCollider) {
    this(path, config, new Rectangle(defaultCollider), DepthLayer.Player.depth());
  }

  Deco(String path, SpritesheetConfig config, Vector2 defaultCollider, int defaultDepth) {
    this(path, config, new Rectangle(defaultCollider), defaultDepth);
  }

  Deco(String path, SpritesheetConfig config, Rectangle defaultCollider) {
    this(
        path,
        config,
        defaultCollider,
        defaultCollider == null ? DepthLayer.BackgroundDeco.depth() : DepthLayer.Player.depth());
  }

  Deco(String path, SpritesheetConfig config, Rectangle defaultCollider, int defaultDepth) {
    this(path, new AnimationConfig(config), defaultCollider, defaultDepth);
  }

  Deco(String path, AnimationConfig config, Vector2 defaultColliderSize) {
    this(path, config, new Rectangle(defaultColliderSize));
  }

  Deco(String path, AnimationConfig config, Rectangle defaultCollider) {
    this(
        path,
        config,
        defaultCollider,
        defaultCollider == null ? DepthLayer.BackgroundDeco.depth() : DepthLayer.Player.depth());
  }

  Deco(String path, AnimationConfig config, Rectangle defaultCollider, int defaultDepth) {
    this.path = new SimpleIPath(path);
    this.config = config;
    this.defaultCollider = defaultCollider;
    this.defaultDepth = defaultDepth;
  }

  /**
   * Returns the {@link IPath} representing the file path to the sprite or spritesheet used by this
   * decoration.
   *
   * @return the {@link IPath} to the decoration’s sprite or spritesheet
   */
  public IPath path() {
    return path;
  }

  /**
   * Returns the {@link AnimationConfig} associated with this decoration.
   *
   * <p>This configuration defines how the sprite or spritesheet is rendered and scaled.
   *
   * @return the {@link AnimationConfig} of this decoration
   */
  public AnimationConfig config() {
    return config;
  }

  /**
   * Returns the default collider for this decoration, if any.
   *
   * <p>The collider defines the solid area occupied by the object and is used for player or
   * environment collision. If the decoration is purely visual, this may return {@code null}.
   *
   * @return the {@link Rectangle} representing the default collider, or {@code null} if none exists
   */
  public Rectangle defaultCollider() {
    return defaultCollider;
  }

  /**
   * Returns the default rendering depth for this decoration.
   *
   * <p>The depth determines the draw order relative to other entities (e.g., background, player,
   * foreground).
   *
   * @return the default rendering depth value
   */
  public int defaultDepth() {
    return defaultDepth;
  }
}
