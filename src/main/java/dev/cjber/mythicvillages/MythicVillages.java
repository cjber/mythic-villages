package dev.cjber.mythicvillages;

import dev.cjber.mythicvillages.config.ModConfig;
import dev.cjber.mythicvillages.registry.ModBlocks;
import dev.cjber.mythicvillages.registry.ModEntities;
import dev.cjber.mythicvillages.registry.ModItems;
import dev.cjber.mythicvillages.registry.ModProfessions;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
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

  @Override
  public void onInitialize() {
    config =
        ModConfig.load(FabricLoader.getInstance().getConfigDir().resolve("mythicvillages.json"));
    ModBlocks.register();
    ModEntities.register();
    ModItems.register();
    ModProfessions.register();
    LOGGER.info("Mythic Villages loaded");
  }
}
