package dev.cjber.mythicvillages;

import dev.cjber.mythicvillages.config.ModConfig;
import dev.cjber.mythicvillages.registry.ModBlocks;
import dev.cjber.mythicvillages.registry.ModEntities;
import dev.cjber.mythicvillages.registry.ModItems;
import dev.cjber.mythicvillages.registry.ModProfessions;
import dev.cjber.mythicvillages.worldgen.CulturePlacement;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MythicVillages implements ModInitializer {
  public static final String MOD_ID = "mythicvillages";
  public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
  private static ModConfig config = ModConfig.defaults();

  public static ResourceLocation id(String path) {
    return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
  }

  public static ModConfig config() {
    return config;
  }

  /** Swaps the active settings; game tests use it to try a configuration. */
  public static void useConfig(ModConfig replacement) {
    config = replacement;
  }

  @Override
  public void onInitialize() {
    useConfig(
        ModConfig.load(FabricLoader.getInstance().getConfigDir().resolve("mythicvillages.json")));
    Registry.register(
        BuiltInRegistries.STRUCTURE_PLACEMENT, id("culture_spread"), CulturePlacement.TYPE);
    ModBlocks.register();
    ModEntities.register();
    ModItems.register();
    ModProfessions.register();
    LOGGER.info("Mythic Villages loaded");
  }
}
