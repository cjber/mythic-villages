package dev.cjber.mythicvillages.client;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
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
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.AABB;

/**
 * Captures real in-game screenshots of every culture's village and guardian when the
 * MYTHIC_SCREENSHOT environment variable is set. Development aid only; it stays inactive otherwise.
 */
public final class ScreenshotMode {
  private static final double EYE_HEIGHT = 1.62;
  private static final String[] COMMON_COMMANDS = {
    "gamemode spectator @a",
    "difficulty normal",
    "time set noon",
    "weather clear",
    "gamerule doDaylightCycle false",
    "gamerule doWeatherCycle false",
    "gamerule doMobSpawning false"
  };

  private enum Kind {
    VILLAGE,
    GUARDIAN
  }

  private record Shot(String name, String culture, Kind kind) {}

  /** One village shot per culture and two close ups of its guardians. */
  private static final List<Shot> SHOTS =
      List.of(
          new Shot("hellenic-village", "hellenic", Kind.VILLAGE),
          new Shot("minotaur-guardian", "hellenic", Kind.GUARDIAN),
          new Shot("norse-village", "norse", Kind.VILLAGE),
          new Shot("egyptian-village", "egyptian", Kind.VILLAGE),
          new Shot("japanese-village", "japanese", Kind.VILLAGE),
          new Shot("kitsune-guardian", "japanese", Kind.GUARDIAN));

  private static boolean enabled;
  private static int state;
  private static int ticks;
  private static int shotIndex;
  private static int stage;
  private static String builtCulture = "";
  private static int originX;
  private static int originY;
  private static int originZ;
  private static int startRotation;
  private static volatile boolean serverReady;
  private static volatile String serverError = "";
  private static boolean stopping;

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
          client.options.renderDistance().set(8);
          client.options.simulationDistance().set(8);
        }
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
                    ScreenshotMode::normalDimensions,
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
          client.options.hideGui = true;
          state = 2;
          ticks = 0;
          shotIndex = 0;
          stage = 0;
          builtCulture = "";
        }
      }
      case 2 -> tickScene(client);
      default -> {}
    }
  }

  private static WorldDimensions normalDimensions(RegistryAccess registryAccess) {
    return WorldPresets.createNormalWorldDimensions(registryAccess);
  }

  private static void tickScene(Minecraft client) {
    IntegratedServer server = client.getSingleplayerServer();
    if (server == null || client.player == null) {
      return;
    }
    if (shotIndex >= SHOTS.size()) {
      if (!stopping) {
        stopping = true;
        MythicVillages.LOGGER.info("Screenshots captured");
        Runtime.getRuntime().halt(0);
      }
      return;
    }
    Shot shot = SHOTS.get(shotIndex);
    if (stage == 0) {
      if (ticks >= 10) {
        if (!shot.culture.equals(builtCulture)) {
          builtCulture = shot.culture;
          startServerTask(server, () -> prepareCulture(server, shot.culture));
          stage = 1;
        } else {
          stage = 2;
        }
        ticks = 0;
      }
    } else if (stage == 1) {
      if (checkServerTask()) {
        stage = 2;
        ticks = 0;
      }
    } else if (stage == 2) {
      startServerTask(server, () -> frameShot(server, shot));
      stage = 3;
      ticks = 0;
    } else if (stage == 3) {
      if (checkServerTask()) {
        stage = 4;
        ticks = 0;
      }
    } else if (stage == 4 && ticks >= 125) {
      Screenshot.grab(
          client.gameDirectory, shot.name + ".png", client.getMainRenderTarget(), message -> {});
      stage = 5;
      ticks = 0;
    } else if (stage == 5 && ticks >= 20) {
      shotIndex++;
      stage = 0;
      ticks = 0;
    }
  }

  private static void startServerTask(IntegratedServer server, Runnable task) {
    serverReady = false;
    serverError = "";
    server.execute(() -> {
      try {
        task.run();
        serverReady = true;
      } catch (RuntimeException | AssertionError exception) {
        serverError = exception.toString();
        MythicVillages.LOGGER.error("Screenshot task failed", exception);
        serverReady = true;
      }
    });
  }

  private static boolean checkServerTask() {
    if (!serverReady) {
      return false;
    }
    if (!serverError.isEmpty()) {
      MythicVillages.LOGGER.error("Screenshot task error: {}", serverError);
      Minecraft.getInstance().stop();
    }
    return true;
  }

  private static void prepareCulture(IntegratedServer server, String cultureId) {
    ServerLevel level = server.overworld();
    Culture culture = Culture.valueOf(cultureId.toUpperCase(Locale.ROOT));
    ResourceKey<Biome> biomeKey = biomeFor(culture);
    BlockPos site = findSite(level, biomeKey);
    MythicVillages.LOGGER.info(
        "Screenshot site for {} at {}, {}, {} in {}",
        cultureId,
        site.getX(),
        site.getY(),
        site.getZ(),
        biomeKey.location());
    int chunkX = site.getX() >> 4;
    int chunkZ = site.getZ() >> 4;
    for (int dz = -5; dz <= 5; dz++) {
      for (int dx = -5; dx <= 5; dx++) {
        level.getChunk(chunkX + dx, chunkZ + dz);
      }
    }
    clearVegetation(level, site);
    for (String command : COMMON_COMMANDS) {
      runCommand(server, level, command);
    }
    runCommand(server, level, "kill @e[type=!player]");
    int placeX = site.getX();
    int placeZ = site.getZ();
    int placeY = site.getY();
    runCommandStrict(
        server,
        level,
        "place structure mythicvillages:"
            + culture.villageStructureId()
            + " "
            + placeX
            + " "
            + placeY
            + " "
            + placeZ);
    VillageLocation placed = findVillage(level, culture, placeX, placeY, placeZ);
    if (placed == null) {
      throw new IllegalStateException("No placed village found for " + cultureId);
    }
    originX = placed.origin().getX();
    originY = placed.origin().getY();
    originZ = placed.origin().getZ();
    startRotation = placed.rotation();
    MythicVillages.LOGGER.info(
        "Placed {} village origin at {}, {}, {}", cultureId, originX, originY, originZ);
    AABB box =
        new AABB(originX - 32, originY - 4, originZ - 32, originX + 64, originY + 32, originZ + 64);
    for (AbstractMythicCreature creature :
        level.getEntitiesOfClass(AbstractMythicCreature.class, box)) {
      if (creature.culture() == culture) {
        creature.setNoAi(true);
        creature.setDeltaMovement(0.0, 0.0, 0.0);
        creature.setYRot(0.0f);
        creature.setYBodyRot(0.0f);
        creature.setYHeadRot(0.0f);
      }
    }
    for (Villager villager : level.getEntitiesOfClass(Villager.class, box)) {
      villager.setNoAi(true);
      villager.setDeltaMovement(0.0, 0.0, 0.0);
    }
  }

  private static ResourceKey<Biome> biomeFor(Culture culture) {
    return switch (culture) {
      case HELLENIC -> Biomes.PLAINS;
      case NORSE -> Biomes.TAIGA;
      case EGYPTIAN -> Biomes.DESERT;
      case JAPANESE -> Biomes.CHERRY_GROVE;
    };
  }

  private static BlockPos findSite(ServerLevel level, ResourceKey<Biome> biomeKey) {
    var found =
        level.findClosestBiome3d(
            holder -> holder.is(biomeKey), new BlockPos(0, 64, 0), 8000, 64, 64);
    if (found == null) {
      throw new IllegalStateException("Could not find biome " + biomeKey.location());
    }
    BlockPos start = found.getFirst();
    ChunkGenerator generator = level.getChunkSource().getGenerator();
    var randomState = level.getChunkSource().randomState();
    var biomeSource = generator.getBiomeSource();
    var sampler = randomState.sampler();
    BlockPos best = null;
    int bestScore = Integer.MAX_VALUE;
    for (int dz = -320; dz <= 320; dz += 32) {
      for (int dx = -320; dx <= 320; dx += 32) {
        int cornerX = Math.floorDiv(start.getX() + dx, 16) * 16;
        int cornerZ = Math.floorDiv(start.getZ() + dz, 16) * 16;
        Holder<Biome> biome =
            biomeSource.getNoiseBiome(
                QuartPos.fromBlock(cornerX + 8),
                QuartPos.fromBlock(64),
                QuartPos.fromBlock(cornerZ + 8),
                sampler);
        if (!biome.is(biomeKey)) {
          continue;
        }
        int min = Integer.MAX_VALUE;
        int max = Integer.MIN_VALUE;
        int sum = 0;
        int count = 0;
        for (int sz = -32; sz <= 32; sz += 16) {
          for (int sx = -32; sx <= 32; sx += 16) {
            int height =
                generator.getFirstFreeHeight(
                    cornerX + sx,
                    cornerZ + sz,
                    Heightmap.Types.WORLD_SURFACE_WG,
                    level,
                    randomState);
            min = Math.min(min, height);
            max = Math.max(max, height);
            sum += height;
            count++;
          }
        }
        int average = sum / count;
        int score = (max - min) * 300 + Math.abs(average - 72) + (Math.abs(dx) + Math.abs(dz)) / 16;
        if (min <= 62) {
          score += 1_000_000;
        }
        if (score < bestScore) {
          bestScore = score;
          best = new BlockPos(cornerX, average, cornerZ);
        }
      }
    }
    if (best == null) {
      throw new IllegalStateException("No buildable site found for biome " + biomeKey.location());
    }
    return best;
  }

  private static void clearVegetation(ServerLevel level, BlockPos site) {
    int radius = 46;
    int topY = Math.min(level.getMaxBuildHeight() - 1, site.getY() + 36);
    int bottomY = Math.max(level.getMinBuildHeight(), site.getY() - 12);
    for (int x = site.getX() - radius; x <= site.getX() + radius; x++) {
      for (int z = site.getZ() - radius; z <= site.getZ() + radius; z++) {
        int groundY = bottomY;
        for (int y = topY; y >= bottomY; y--) {
          if (isGround(level.getBlockState(new BlockPos(x, y, z)))) {
            groundY = y;
            break;
          }
        }
        for (int y = groundY + 1; y <= topY; y++) {
          BlockPos pos = new BlockPos(x, y, z);
          if (!level.getBlockState(pos).isAir()) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
          }
        }
      }
    }
  }

  private static boolean isGround(BlockState state) {
    Block block = state.getBlock();
    return state.is(BlockTags.DIRT)
        || state.is(BlockTags.SAND)
        || state.is(BlockTags.BASE_STONE_OVERWORLD)
        || block == Blocks.SANDSTONE
        || block == Blocks.RED_SANDSTONE
        || block == Blocks.TERRACOTTA
        || block == Blocks.SNOW_BLOCK
        || block == Blocks.CLAY
        || block == Blocks.GRAVEL;
  }

  private record VillageLocation(BlockPos origin, int rotation) {}

  private static VillageLocation findVillage(
      ServerLevel level, Culture culture, int placeX, int placeY, int placeZ) {
    int[] signature = signatureBlock(culture);
    Block path = pathBlock(culture);
    for (int dz = -64; dz <= 64; dz++) {
      for (int dx = -64; dx <= 64; dx++) {
        for (int dy = -20; dy <= 30; dy++) {
          int x = placeX + dx;
          int y = placeY + dy;
          int z = placeZ + dz;
          if (!level.getBlockState(new BlockPos(x, y, z)).is(ModBlocks.stall(culture))) {
            continue;
          }
          for (int rotation = 0; rotation < 4; rotation++) {
            int[] stallLocal = rotateBlock(11, 21, rotation);
            int ox = x - stallLocal[0];
            int oy = y - 1;
            int oz = z - stallLocal[1];
            int[] sigLocal = rotateBlock(signature[0], signature[2], rotation);
            if (!level
                .getBlockState(new BlockPos(ox + sigLocal[0], oy + signature[1], oz + sigLocal[1]))
                .is(Blocks.GOLD_BLOCK)) {
              continue;
            }
            int[] plazaLocal = rotateBlock(15, 15, rotation);
            if (!level
                .getBlockState(new BlockPos(ox + plazaLocal[0], oy, oz + plazaLocal[1]))
                .is(path)) {
              continue;
            }
            return new VillageLocation(new BlockPos(ox, oy, oz), rotation);
          }
        }
      }
    }
    return null;
  }

  private static int[] signatureBlock(Culture culture) {
    return switch (culture) {
      case HELLENIC -> new int[] {15, 11, 9};
      case NORSE -> new int[] {15, 1, 13};
      case EGYPTIAN -> new int[] {15, 14, 5};
      case JAPANESE -> new int[] {15, 14, 6};
    };
  }

  private static Block pathBlock(Culture culture) {
    return switch (culture) {
      case HELLENIC -> Blocks.STONE_BRICKS;
      case NORSE -> Blocks.STONE_BRICKS;
      case EGYPTIAN -> Blocks.SANDSTONE;
      case JAPANESE -> Blocks.GRAVEL;
    };
  }

  private static int[] rotateBlock(int x, int z, int rotation) {
    return switch (rotation) {
      case 1 -> new int[] {30 - z, x};
      case 2 -> new int[] {30 - x, 30 - z};
      case 3 -> new int[] {z, 30 - x};
      default -> new int[] {x, z};
    };
  }

  private static double[] rotateOffset(double dx, double dz, int rotation) {
    return switch (rotation) {
      case 1 -> new double[] {-dz, dx};
      case 2 -> new double[] {-dx, -dz};
      case 3 -> new double[] {dz, -dx};
      default -> new double[] {dx, dz};
    };
  }

  private static void frameShot(IntegratedServer server, Shot shot) {
    ServerLevel level = server.overworld();
    if (shot.kind == Kind.GUARDIAN) {
      runCommand(server, level, "kill @e[type=minecraft:villager]");
      frameGuardian(server, level, shot.culture);
    } else {
      frameVillage(server, level);
    }
  }

  private static void frameVillage(MinecraftServer server, ServerLevel level) {
    double centerX = originX + 15.5;
    double centerZ = originZ + 15.5;
    double[] offset = rotateOffset(5.0, 32.0, startRotation);
    double[] targetOffset = rotateOffset(0.0, -1.0, startRotation);
    loadArea(level, originX + 15.5, originZ + 15.5, 3);
    loadArea(level, centerX + offset[0] / 2.0, centerZ + offset[1] / 2.0, 5);
    runCommand(
        server,
        level,
        look(
            centerX + offset[0],
            originY + 25.0,
            centerZ + offset[1],
            centerX + targetOffset[0],
            originY + 4.5,
            centerZ + targetOffset[1]));
  }

  private static void loadArea(ServerLevel level, double centerX, double centerZ, int radius) {
    int chunkX = ((int) Math.floor(centerX)) >> 4;
    int chunkZ = ((int) Math.floor(centerZ)) >> 4;
    for (int dz = -radius; dz <= radius; dz++) {
      for (int dx = -radius; dx <= radius; dx++) {
        level.getChunk(chunkX + dx, chunkZ + dz);
      }
    }
  }

  private static void frameGuardian(MinecraftServer server, ServerLevel level, String cultureId) {
    Culture culture = Culture.valueOf(cultureId.toUpperCase(Locale.ROOT));
    AABB box =
        new AABB(originX - 32, originY - 4, originZ - 32, originX + 64, originY + 32, originZ + 64);
    AbstractMythicCreature guardian = null;
    for (AbstractMythicCreature creature :
        level.getEntitiesOfClass(AbstractMythicCreature.class, box)) {
      if (creature.culture() == culture) {
        guardian = creature;
        break;
      }
    }
    if (guardian == null) {
      throw new IllegalStateException("No guardian found for " + cultureId);
    }
    double height = guardian.getBbHeight();
    double distance =
        switch (culture) {
          case HELLENIC -> 4.0;
          case NORSE -> 5.0;
          case EGYPTIAN -> 3.2;
          case JAPANESE -> 2.8;
        };
    double[] direction = rotateOffset(0.0, distance, startRotation);
    float yaw = (float) Math.toDegrees(Math.atan2(-direction[0], direction[1]));
    guardian.setNoAi(true);
    guardian.setDeltaMovement(0.0, 0.0, 0.0);
    guardian.setYRot(yaw);
    guardian.setYBodyRot(yaw);
    guardian.setYHeadRot(yaw);
    double eyeY = guardian.getY() + height * 0.48;
    runCommand(
        server,
        level,
        look(
            guardian.getX() + direction[0],
            eyeY,
            guardian.getZ() + direction[1],
            guardian.getX(),
            guardian.getY() + height * 0.55,
            guardian.getZ()));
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

  private static void runCommand(MinecraftServer server, ServerLevel level, String command) {
    try {
      runCommandStrict(server, level, command);
    } catch (IllegalStateException ignored) {
      // Setup commands may already be in the requested state.
    }
  }

  private static void runCommandStrict(MinecraftServer server, ServerLevel level, String command) {
    try {
      server
          .getCommands()
          .getDispatcher()
          .execute(
              command, server.createCommandSourceStack().withLevel(level).withSuppressedOutput());
    } catch (CommandSyntaxException exception) {
      throw new IllegalStateException("Command failed: " + command, exception);
    }
  }
}
