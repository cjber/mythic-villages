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
  private static final int CULTURE_SPACING = 48;
  private static final int DEMO_Z = 192;
  private static boolean enabled;
  private static int state;
  private static int ticks;
  private static int cultureIndex;
  private static int stage;
  private static int originX;
  private static int originY;
  private static int originZ;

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
          cultureIndex = 0;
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
    Culture culture = Culture.values()[cultureIndex];
    if (stage == 0) {
      if (ticks == 40) {
        client.options.hideGui = true;
        runSetup(server, culture, cultureIndex);
        stage = 1;
        ticks = 0;
      }
    } else if (stage == 1 && ticks >= 120) {
      Screenshot.grab(
          client.gameDirectory,
          culture.id() + "-village.png",
          client.getMainRenderTarget(),
          message -> {});
      stage = 2;
      ticks = 0;
    } else if (stage == 2 && ticks >= 10) {
      runCloseUp(server, culture);
      stage = 3;
      ticks = 0;
    } else if (stage == 3 && ticks >= 30) {
      Screenshot.grab(
          client.gameDirectory,
          culture.id() + "-guardian.png",
          client.getMainRenderTarget(),
          message -> {});
      stage = 4;
      ticks = 0;
    } else if (stage == 4 && ticks >= 10) {
      cultureIndex++;
      stage = 0;
      ticks = 0;
      if (cultureIndex >= Culture.values().length) {
        MythicVillages.LOGGER.info("Screenshots captured");
        client.stop();
      }
    }
  }

  private static void runSetup(IntegratedServer server, Culture culture, int index) {
    server.execute(() -> {
      ServerLevel level = server.overworld();
      int cellX = -8 + index * CULTURE_SPACING;
      int cellZ = DEMO_Z;
      int groundY = findGround(level, cellX, cellZ);
      int chunkX = cellX >> 4;
      int chunkZ = cellZ >> 4;
      for (int dz = -1; dz <= 2; dz++) {
        for (int dx = -1; dx <= 2; dx++) {
          level.getChunk(chunkX + dx, chunkZ + dz);
        }
      }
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
                + (cellX + 21)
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
                + (cellX + 21)
                + " "
                + groundY
                + " "
                + (cellZ + 21)
                + " minecraft:grass_block"
          }) {
        runCommand(server, level, command);
      }
      StructureTemplate template =
          level
              .getStructureManager()
              .get(MythicVillages.id(culture.id() + "_village/start"))
              .orElse(null);
      if (template == null) {
        MythicVillages.LOGGER.error("Missing template for {}", culture.id());
        return;
      }
      BlockPos origin = new BlockPos(cellX, groundY, cellZ);
      boolean placed =
          template.placeInWorld(
              level,
              origin,
              origin,
              new StructurePlaceSettings().setMirror(Mirror.NONE).setRotation(Rotation.NONE),
              level.getRandom(),
              2);
      if (!placed) {
        MythicVillages.LOGGER.error("Could not place template for {}", culture.id());
        return;
      }
      originX = cellX;
      originY = groundY;
      originZ = cellZ;
      AABB creatureBox =
          new AABB(originX, originY, originZ, originX + 17, originY + 11, originZ + 17)
              .inflate(2.0);
      for (AbstractMythicCreature creature :
          level.getEntitiesOfClass(AbstractMythicCreature.class, creatureBox)) {
        creature.setNoAi(true);
        creature.setYRot(0.0f);
        creature.setYBodyRot(0.0f);
        creature.setYHeadRot(0.0f);
      }
      String look =
          String.format(
              Locale.ROOT,
              "tp @a %.2f %.2f %.2f facing %.2f %.2f %.2f",
              originX + 8.5,
              originY + 10.0,
              originZ + 25.0,
              originX + 8.5,
              originY + 2.5,
              originZ + 8.5);
      runCommand(server, level, look);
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

  private static void runCloseUp(IntegratedServer server, Culture culture) {
    server.execute(() -> {
      ServerLevel level = server.overworld();
      AABB box =
          new AABB(originX, originY, originZ, originX + 17, originY + 11, originZ + 17)
              .inflate(3.0);
      List<AbstractMythicCreature> creatures =
          level.getEntitiesOfClass(AbstractMythicCreature.class, box);
      if (creatures.isEmpty()) {
        MythicVillages.LOGGER.error("No guardian found for {}", culture.id());
        return;
      }
      AbstractMythicCreature creature = creatures.getFirst();
      double centerX = originX + 8.5;
      double centerZ = originZ + 8.5;
      double dirX = centerX - creature.getX();
      double dirZ = centerZ - creature.getZ();
      double length = Math.sqrt(dirX * dirX + dirZ * dirZ);
      if (length < 0.01) {
        dirX = 0.0;
        dirZ = 1.0;
        length = 1.0;
      }
      double cameraX = creature.getX() + dirX / length * 4.0;
      double cameraY = creature.getY() - 1.0;
      double cameraZ = creature.getZ() + dirZ / length * 4.0;
      double lookY = creature.getY() + creature.getBbHeight() * 0.55;
      String command =
          String.format(
              Locale.ROOT,
              "tp @a %.2f %.2f %.2f facing %.2f %.2f %.2f",
              cameraX,
              cameraY,
              cameraZ,
              creature.getX(),
              lookY,
              creature.getZ());
      runCommand(server, level, command);
    });
  }

  private static void runCommand(MinecraftServer server, ServerLevel level, String command) {
    server
        .getCommands()
        .performPrefixedCommand(
            server.createCommandSourceStack().withLevel(level).withSuppressedOutput(), command);
  }
}
