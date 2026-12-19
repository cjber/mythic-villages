package dev.cjber.mythicvillages.client;

import dev.cjber.mythicvillages.MythicVillages;
import dev.cjber.mythicvillages.client.render.FenrirModel;
import dev.cjber.mythicvillages.client.render.KitsuneModel;
import dev.cjber.mythicvillages.client.render.MinotaurModel;
import dev.cjber.mythicvillages.client.render.MythicMobRenderer;
import dev.cjber.mythicvillages.client.render.SphinxModel;
import dev.cjber.mythicvillages.entity.Fenrir;
import dev.cjber.mythicvillages.entity.Kitsune;
import dev.cjber.mythicvillages.entity.Minotaur;
import dev.cjber.mythicvillages.entity.Sphinx;
import dev.cjber.mythicvillages.registry.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.resources.ResourceLocation;

public final class MythicVillagesClient implements ClientModInitializer {
  @Override
  public void onInitializeClient() {
    ScreenshotMode.init();
    EntityRendererRegistry.register(
        ModEntities.MINOTAUR,
        context ->
            new MythicMobRenderer<>(
                context, new MinotaurModel<Minotaur>(), 0.9f, texture("minotaur")));
    EntityRendererRegistry.register(
        ModEntities.FENRIR,
        context ->
            new MythicMobRenderer<>(context, new FenrirModel<Fenrir>(), 0.8f, texture("fenrir")));
    EntityRendererRegistry.register(
        ModEntities.SPHINX,
        context ->
            new MythicMobRenderer<>(context, new SphinxModel<Sphinx>(), 0.9f, texture("sphinx")));
    EntityRendererRegistry.register(
        ModEntities.KITSUNE,
        context ->
            new MythicMobRenderer<>(
                context, new KitsuneModel<Kitsune>(), 0.6f, texture("kitsune")));
  }

  private static ResourceLocation texture(String name) {
    return MythicVillages.id("textures/entity/" + name + ".png");
  }
}
