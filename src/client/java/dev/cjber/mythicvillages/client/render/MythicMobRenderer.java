package dev.cjber.mythicvillages.client.render;

import dev.cjber.mythicvillages.entity.AbstractMythicCreature;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Renders a culture's mythic creature with its own texture. */
public class MythicMobRenderer<T extends AbstractMythicCreature, M extends EntityModel<T>>
    extends MobRenderer<T, M> {
  private final ResourceLocation texture;

  public MythicMobRenderer(
      EntityRendererProvider.Context context,
      M model,
      float shadowRadius,
      ResourceLocation texture) {
    super(context, model, shadowRadius);
    this.texture = texture;
  }

  @Override
  public ResourceLocation getTextureLocation(T entity) {
    return texture;
  }
}
