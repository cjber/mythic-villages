package dev.cjber.mythicvillages.client;

import dev.cjber.mythicvillages.MythicVillages;
import dev.cjber.mythicvillages.culture.Culture;
import dev.cjber.mythicvillages.entity.AbstractMythicCreature;
import java.util.List;
import java.util.Locale;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;

/**
 * Captures real in-game screenshots of every culture's village when the MYTHIC_SCREENSHOT
 * environment variable is set. Development aid only; it stays inactive otherwise.
 */
public final class ScreenshotMode {
  private static final int CULTURE_SPACING = 64;
  private static final int DEMO_Z = 192;
  private static final int LAYOUT_GAP = 24;
  private static final double EYE_HEIGHT = 1.62;

  private enum Kind {
    OVERVIEW,
    GUARDIAN,
    BOSS_BAR,
    CHEST
  }

  private record Shot(String name, String culture, Kind kind, int layout) {}

  /** Both layouts of each culture are built side by side; layout 0 is "start", 1 is "variant_2". */
  private static final List<Shot> SHOTS =
      List.of(
          new Shot("hellenic-layouts", "hellenic", Kind.OVERVIEW, 0),
          new Shot("hellenic-guardian", "hellenic", Kind.GUARDIAN, 0),
          new Shot("guardian-boss-bar", "hellenic", Kind.BOSS_BAR, 0),
          new Shot("norse-layouts", "norse", Kind.OVERVIEW, 0),
          new Shot("norse-guardian", "norse", Kind.GUARDIAN, 1),
          new Shot("norse-supply-chest", "norse", Kind.CHEST, 0),
          new Shot("egyptian-layouts", "egyptian", Kind.OVERVIEW, 0),
          new Shot("egyptian-guardian", "egyptian", Kind.GUARDIAN, 1),
          new Shot("japanese-guardian", "japanese", Kind.GUARDIAN, 0));

  private static boolean enabled;
  private static int state;
  private static int ticks;
  private static int shotIndex;
  private static int stage;
  private static String builtCulture = "";
  private static final int[] originX = new int[2];
  private static final int[] originZ = new int[2];
  private static int originY;

  private ScreenshotMode() {}

  public static void init() {
    enabled = System.getenv("MYTHIC_SCREENSHOT") != null;
    if (enabled) {
      ClientTickEvents.END_CLIENT_TICK.register(ScreenshotMode::tick);
    }
  }

  private static void tick(Minecraft client) {
    ticks++;
    switch (state) {
      case 0 -> {
        if (ticks == 30) {
          client.getWindow().setWindowed(1920, 1080);
        }
        // Wait for the title screen, then create a fresh flat demo world.
        if (ticks > 60
            && client.screen != null
            && client.getOverlay() == null
            && client.level == null) {
          try {
            client
                .createWorldOpenFlows()
                .createFreshLevel(
                    "mythic-demo",
                    new LevelSettings(
                        "mythic-demo",
                        GameType.CREATIVE,
                        false,
                        Difficulty.NORMAL,
                        true,
                        new GameRules(),
                        WorldDataConfiguration.DEFAULT),
                    new WorldOptions(4242L, false, false),
                    ScreenshotMode::flatDimensions,
                    null);
          } catch (RuntimeException exception) {
            MythicVillages.LOGGER.error("Screenshot world could not be created", exception);
            client.stop();
          }
          state = 1;
          ticks = 0;
        }
      }
      case 1 -> {
        if (client.player != null && client.level != null) {
          state = 2;
          ticks = 0;
          shotIndex = 0;
          stage = 0;
        }
      }
      case 2 -> tickScene(client);
      default -> {}
    }
  }

  private static WorldDimensions flatDimensions(RegistryAccess registryAccess) {
    return registryAccess
        .registryOrThrow(Registries.WORLD_PRESET)
        .getOrThrow(WorldPresets.FLAT)
        .createWorldDimensions();
  }

  private static void tickScene(Minecraft client) {
    IntegratedServer server = client.getSingleplayerServer();
    if (server == null || client.player == null) {
      return;
    }
    if (shotIndex >= SHOTS.size()) {
      MythicVillages.LOGGER.info("Screenshots captured");
      client.stop();
      return;
    }
    Shot shot = SHOTS.get(shotIndex);
    Culture culture = Culture.valueOf(shot.culture.toUpperCase(Locale.ROOT));
    if (stage == 0) {
      if (ticks >= 10) {
        client.options.hideGui = shot.kind != Kind.BOSS_BAR;
        client.getTutorial().setStep(TutorialSteps.NONE);
        if (!shot.culture.equals(builtCulture)) {
          builtCulture = shot.culture;
          runSetup(
              server, culture, Culture.valueOf(shot.culture.toUpperCase(Locale.ROOT)).ordinal());
          stage = 1;
        } else {
          stage = 2;
        }
        ticks = 0;
      }
    } else if (stage == 1 && ticks >= 120) {
      stage = 2;
      ticks = 0;
    } else if (stage == 2) {
      runFrame(server, shot);
      stage = 3;
      ticks = 0;
    } else if (stage == 3 && ticks >= 90) {
      Screenshot.grab(
          client.gameDirectory, shot.name + ".png", client.getMainRenderTarget(), message -> {});
      stage = 4;
      ticks = 0;
    } else if (stage == 4 && ticks >= 10) {
      shotIndex++;
      stage = 0;
      ticks = 0;
    }
  }

  private static void runSetup(IntegratedServer server, Culture culture, int index) {
    server.execute(() -> {
      ServerLevel level = server.overworld();
      int cellX = -8 + index * CULTURE_SPACING;
      int cellZ = DEMO_Z;
      int groundY = findGround(level, cellX, cellZ);
      for (int dz = -2; dz <= 3; dz++) {
        for (int dx = -2; dx <= 6; dx++) {
          level.getChunk((cellX >> 4) + dx, (cellZ >> 4) + dz);
        }
      }
      int farX = cellX + LAYOUT_GAP + 21;
      for (String command :
          new String[] {
            "gamemode spectator @a",
            "difficulty normal",
            "time set noon",
            "weather clear",
            "gamerule doDaylightCycle false",
            "gamerule doWeatherCycle false",
            "gamerule doMobSpawning false",
            "kill @e[type=!player]",
            "fill "
                + (cellX - 4)
                + " "
                + (groundY + 1)
                + " "
                + (cellZ - 4)
                + " "
                + farX
                + " "
                + (groundY + 24)
                + " "
                + (cellZ + 21)
                + " minecraft:air",
            "fill "
                + (cellX - 4)
                + " "
                + groundY
                + " "
                + (cellZ - 4)
                + " "
                + farX
                + " "
                + groundY
                + " "
                + (cellZ + 21)
                + " minecraft:grass_block"
          }) {
        runCommand(server, level, command);
      }
      String[] layouts = {"start", "variant_2"};
      for (int layout = 0; layout < layouts.length; layout++) {
        StructureTemplate template =
            level
                .getStructureManager()
                .get(MythicVillages.id(culture.id() + "_village/" + layouts[layout]))
                .orElse(null);
        if (template == null) {
          MythicVillages.LOGGER.error("Missing template for {}", culture.id());
          return;
        }
        BlockPos origin = new BlockPos(cellX + layout * LAYOUT_GAP, groundY, cellZ);
        template.placeInWorld(
            level,
            origin,
            origin,
            new StructurePlaceSettings().setMirror(Mirror.NONE).setRotation(Rotation.NONE),
            level.getRandom(),
            2);
        originX[layout] = origin.getX();
        originZ[layout] = origin.getZ();
      }
      originY = groundY;
      AABB all = new AABB(cellX, groundY, cellZ, farX, groundY + 11, cellZ + 17).inflate(3.0);
      for (AbstractMythicCreature creature :
          level.getEntitiesOfClass(AbstractMythicCreature.class, all)) {
        creature.setNoAi(true);
        creature.setYRot(0.0f);
        creature.setYBodyRot(0.0f);
        creature.setYHeadRot(0.0f);
      }
    });
  }

  private static int findGround(ServerLevel level, int x, int z) {
    for (int y = 64; y >= level.getMinBuildHeight(); y--) {
      if (!level.getBlockState(new BlockPos(x, y, z)).isAir()) {
        return y;
      }
    }
    return 64;
  }

  private static void runFrame(IntegratedServer server, Shot shot) {
    server.execute(() -> {
      ServerLevel level = server.overworld();
      switch (shot.kind) {
        case OVERVIEW -> {
          double centerX = (originX[0] + originX[1]) / 2.0 + 8.5;
          runCommand(
              server,
              level,
              look(
                  centerX,
                  originY + 19.0,
                  originZ[0] + 25.0,
                  centerX,
                  originY + 1.0,
                  originZ[0] + 8.5));
        }
        case CHEST -> {
          int ox = originX[shot.layout];
          int oz = originZ[shot.layout];
          runCommand(
              server,
              level,
              look(ox + 4.4, originY + 3.6, oz + 4.4, ox + 2.5, originY + 2.4, oz + 2.5));
        }
        case GUARDIAN, BOSS_BAR -> {
          runCommand(server, level, "kill @e[type=minecraft:villager]");
          if (shot.kind == Kind.BOSS_BAR) {
            // One guardian only, so a single bar shows; the other layout's stands within range.
            AABB other =
                new AABB(
                        originX[1 - shot.layout],
                        originY,
                        originZ[1 - shot.layout],
                        originX[1 - shot.layout] + 17,
                        originY + 11,
                        originZ[1 - shot.layout] + 17)
                    .inflate(3.0);
            level
                .getEntitiesOfClass(AbstractMythicCreature.class, other)
                .forEach(AbstractMythicCreature::discard);
          }
          AbstractMythicCreature creature = runCloseUp(server, level, shot);
          if (creature != null && shot.kind == Kind.BOSS_BAR) {
            // A wounded guardian, so the bar shows how it follows health.
            creature.setHealth(creature.getMaxHealth() * 0.6f);
          }
        }
      }
    });
  }

  /** Teleports the player so the camera (eye) sits at the first point, looking at the second. */
  private static String look(
      double x, double y, double z, double lookX, double lookY, double lookZ) {
    double dx = lookX - x;
    double dy = lookY - y;
    double dz = lookZ - z;
    double yaw = Math.toDegrees(Math.atan2(-dx, dz));
    double pitch = -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
    return String.format(
        Locale.ROOT, "tp @a %.2f %.2f %.2f %.2f %.2f", x, y - EYE_HEIGHT, z, yaw, pitch);
  }

  private static AbstractMythicCreature runCloseUp(
      IntegratedServer server, ServerLevel level, Shot shot) {
    int ox = originX[shot.layout];
    int oz = originZ[shot.layout];
    AABB box = new AABB(ox, originY, oz, ox + 17, originY + 11, oz + 17).inflate(3.0);
    List<AbstractMythicCreature> creatures =
        level.getEntitiesOfClass(AbstractMythicCreature.class, box);
    if (creatures.isEmpty()) {
      MythicVillages.LOGGER.error("No guardian found for {}", shot.name);
      return null;
    }
    AbstractMythicCreature creature = creatures.getFirst();
    double dirX = ox + 8.5 - creature.getX();
    double dirZ = oz + 8.5 - creature.getZ();
    double length = Math.sqrt(dirX * dirX + dirZ * dirZ);
    if (length < 0.01) {
      dirX = 0.0;
      dirZ = 1.0;
      length = 1.0;
    }
    // Quadruped models face away from the camera at the biped orientation, so turn them around.
    float yaw =
        (float) Math.toDegrees(Math.atan2(-dirX, dirZ))
            + (shot.culture.equals("hellenic") ? 0.0f : 180.0f);
    creature.setYRot(yaw);
    creature.setYBodyRot(yaw);
    creature.setYHeadRot(yaw);
    runCommand(
        server,
        level,
        look(
            creature.getX() + dirX / length * 3.4,
            creature.getY() + 1.0,
            creature.getZ() + dirZ / length * 3.4,
            creature.getX(),
            creature.getY() + creature.getBbHeight() * 0.55,
            creature.getZ()));
    return creature;
  }

  private static void runCommand(MinecraftServer server, ServerLevel level, String command) {
    server
        .getCommands()
        .performPrefixedCommand(
            server.createCommandSourceStack().withLevel(level).withSuppressedOutput(), command);
  }
}
