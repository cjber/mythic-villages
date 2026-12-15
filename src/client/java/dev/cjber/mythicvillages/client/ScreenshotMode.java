package dev.cjber.mythicvillages.client;

import dev.cjber.mythicvillages.MythicVillages;
import dev.cjber.mythicvillages.culture.Culture;
import java.util.Locale;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

/**
 * Captures real in-game screenshots of every culture's village when the MYTHIC_SCREENSHOT
 * environment variable is set. Development aid only; it stays inactive otherwise.
 */
public final class ScreenshotMode {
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
        runSetup(server, culture, client);
        stage = 1;
        ticks = 0;
      }
    } else if (stage == 1 && ticks >= 100) {
      Screenshot.grab(
          client.gameDirectory,
          culture.id() + "-village.png",
          client.getMainRenderTarget(),
          message -> {});
      stage = 2;
      ticks = 0;
    } else if (stage == 2 && ticks >= 10) {
      runCloseUp(server, culture, client);
      stage = 3;
      ticks = 0;
    } else if (stage == 3 && ticks >= 60) {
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

  private static void runSetup(IntegratedServer server, Culture culture, Minecraft client) {
    originX = (int) Math.floor(client.player.getX()) - 8;
    originY = (int) Math.floor(client.player.getY()) - 1;
    originZ = (int) Math.floor(client.player.getZ()) - 8;
    double camX = originX + 8.5;
    double camY = originY + 9.0;
    double camZ = originZ + 22.0;
    double lookX = originX + 8.5;
    double lookY = originY + 2.0;
    double lookZ = originZ + 7.0;
    String commands =
        String.join(
            "\n",
            "gamemode spectator @a",
            "time set noon",
            "weather clear",
            "gamerule doDaylightCycle false",
            "gamerule doWeatherCycle false",
            "gamerule doMobSpawning false",
            "kill @e[type=!player]",
            "fill "
                + (originX - 6)
                + " "
                + (originY - 3)
                + " "
                + (originZ - 6)
                + " "
                + (originX + 22)
                + " "
                + (originY - 1)
                + " "
                + (originZ + 22)
                + " minecraft:grass_block",
            "place structure mythicvillages:"
                + culture.villageStructureId()
                + " "
                + originX
                + " "
                + originY
                + " "
                + originZ,
            String.format(
                Locale.ROOT,
                "tp @a %.2f %.2f %.2f facing %.2f %.2f %.2f",
                camX,
                camY,
                camZ,
                lookX,
                lookY,
                lookZ));
    for (String command : commands.split("\n")) {
      execute(server, command);
    }
  }

  private static void runCloseUp(IntegratedServer server, Culture culture, Minecraft client) {
    if (client.player == null) {
      return;
    }
    // The creature stands on the shrine plinth at (8.5, 2, 3.5) in the template.
    String command =
        String.format(
            Locale.ROOT,
            "tp @a %.2f %.2f %.2f facing %.2f %.2f %.2f",
            originX + 4.0,
            originY + 3.4,
            originZ + 9.5,
            originX + 8.5,
            originY + 3.4,
            originZ + 3.5);
    execute(server, command);
  }

  private static void execute(MinecraftServer server, String command) {
    server.execute(() -> {
      ServerLevel level = server.overworld();
      server
          .getCommands()
          .performPrefixedCommand(
              server.createCommandSourceStack().withLevel(level).withSuppressedOutput(), command);
    });
  }
}
