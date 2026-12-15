package dev.cjber.mythicvillages.client;

import dev.cjber.mythicvillages.MythicVillages;
import dev.cjber.mythicvillages.culture.Culture;
import dev.cjber.mythicvillages.entity.AbstractMythicCreature;
import dev.cjber.mythicvillages.registry.ModBlocks;
import java.util.List;
import java.util.Locale;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;

/**
 * Captures real in-game screenshots of every culture's village when the MYTHIC_SCREENSHOT
 * environment variable is set. Development aid only; it stays inactive otherwise.
 */
public final class ScreenshotMode {
  private static final int CULTURE_SPACING = 48;
  private static boolean enabled;
  private static int state;
  private static int ticks;
  private static int cultureIndex;
  private static int stage;
  private static int baseX;
  private static int baseY;
  private static int baseZ;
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
        // Wait for the title screen, then open the prepared flat demo world.
        if (ticks > 60 && client.screen != null && client.level == null) {
          client
              .createWorldOpenFlows()
              .openWorld(
                  "mythic-demo",
                  () -> {
                    MythicVillages.LOGGER.error("Screenshot world mythic-demo could not be opened");
                    client.stop();
                  });
          state = 1;
          ticks = 0;
        }
      }
      case 1 -> {
        if (client.player != null && client.level != null) {
          baseX = (int) Math.floor(client.player.getX()) - 8;
          baseY = (int) Math.floor(client.player.getY()) - 1;
          baseZ = (int) Math.floor(client.player.getZ()) - 8;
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
    } else if (stage == 3 && ticks >= 80) {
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
      int requestX = baseX + index * CULTURE_SPACING;
      int requestZ = baseZ;
      for (int dz = -1; dz <= 1; dz++) {
        for (int dx = -1; dx <= 1; dx++) {
          int chunkX = (requestX + 8) >> 4;
          int chunkZ = (requestZ + 8) >> 4;
          level.getChunk(chunkX + dx, chunkZ + dz);
        }
      }
      for (String command :
          new String[] {
            "gamemode spectator @a",
            "time set noon",
            "weather clear",
            "gamerule doDaylightCycle false",
            "gamerule doWeatherCycle false",
            "gamerule doMobSpawning false",
            "kill @e[type=!player]",
            "place structure mythicvillages:"
                + culture.villageStructureId()
                + " "
                + requestX
                + " "
                + baseY
                + " "
                + requestZ
          }) {
        runCommand(server, level, command);
      }
      BlockPos origin = findOrigin(level, culture, requestX, requestZ);
      if (origin == null) {
        MythicVillages.LOGGER.error("Culture {} village did not place", culture.id());
        return;
      }
      originX = origin.getX();
      originY = origin.getY();
      originZ = origin.getZ();
      String look =
          String.format(
              Locale.ROOT,
              "tp @a %.2f %.2f %.2f facing %.2f %.2f %.2f",
              originX + 23.0,
              originY + 12.0,
              originZ + 23.0,
              originX + 8.5,
              originY + 2.0,
              originZ + 8.5);
      runCommand(server, level, look);
    });
  }

  private static BlockPos findOrigin(
      ServerLevel level, Culture culture, int requestX, int requestZ) {
    Block stallBlock = ModBlocks.stall(culture);
    for (int dx = -16; dx <= 16; dx++) {
      for (int dz = -16; dz <= 16; dz++) {
        for (int dy = -16; dy <= 4; dy++) {
          BlockPos candidate = new BlockPos(requestX + dx, baseY + dy, requestZ + dz);
          if (level.getBlockState(candidate).is(stallBlock)) {
            return candidate.offset(-8, 0, -8);
          }
        }
      }
    }
    return null;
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
      double cameraX = creature.getX() + dirX / length * 5.0;
      double cameraY = creature.getY() + 2.2;
      double cameraZ = creature.getZ() + dirZ / length * 5.0;
      double lookY = creature.getY() + creature.getBbHeight() * 0.65;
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
