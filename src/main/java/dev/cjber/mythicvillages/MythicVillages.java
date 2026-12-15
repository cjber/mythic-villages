package dev.cjber.mythicvillages;

import dev.cjber.mythicvillages.registry.ModBlocks;
import dev.cjber.mythicvillages.registry.ModEntities;
import dev.cjber.mythicvillages.registry.ModItems;
import dev.cjber.mythicvillages.registry.ModProfessions;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MythicVillages implements ModInitializer {
  public static final String MOD_ID = "mythicvillages";
  public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

  public static ResourceLocation id(String path) {
    return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
  }

  @Override
  public void onInitialize() {
    ModBlocks.register();
    ModEntities.register();
    ModItems.register();
    ModProfessions.register();
    LOGGER.info("Mythic Villages loaded");
  }
}
