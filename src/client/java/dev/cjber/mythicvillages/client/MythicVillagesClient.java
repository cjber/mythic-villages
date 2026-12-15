package dev.cjber.mythicvillages.client;

import dev.cjber.mythicvillages.MythicVillages;
import dev.cjber.mythicvillages.client.render.MinotaurModel;
import dev.cjber.mythicvillages.client.render.MythicMobRenderer;
import dev.cjber.mythicvillages.client.render.MythicQuadrupedModel;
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
                context, new MinotaurModel<Minotaur>(), 0.8f, texture("minotaur")));
    EntityRendererRegistry.register(
        ModEntities.FENRIR,
        context ->
            new MythicMobRenderer<Fenrir, MythicQuadrupedModel<Fenrir>>(
                context,
                new MythicQuadrupedModel<>(MythicQuadrupedModel.Variant.FENRIR),
                0.7f,
                texture("fenrir")));
    EntityRendererRegistry.register(
        ModEntities.SPHINX,
        context ->
            new MythicMobRenderer<Sphinx, MythicQuadrupedModel<Sphinx>>(
                context,
                new MythicQuadrupedModel<>(MythicQuadrupedModel.Variant.SPHINX),
                0.9f,
                texture("sphinx")));
    EntityRendererRegistry.register(
        ModEntities.KITSUNE,
        context ->
            new MythicMobRenderer<Kitsune, MythicQuadrupedModel<Kitsune>>(
                context,
                new MythicQuadrupedModel<>(MythicQuadrupedModel.Variant.KITSUNE),
                0.5f,
                texture("kitsune")));
  }

  private static ResourceLocation texture(String name) {
    return MythicVillages.id("textures/entity/" + name + ".png");
  }
}
