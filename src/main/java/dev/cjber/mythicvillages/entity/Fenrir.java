package dev.cjber.mythicvillages.entity;

import dev.cjber.mythicvillages.config.ModConfig;
import dev.cjber.mythicvillages.culture.Culture;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** The Norse guardian: a swift, fire-immune wolf that hounds intruders. */
public class Fenrir extends AbstractMythicCreature {
  public Fenrir(EntityType<? extends AbstractMythicCreature> entityType, Level level) {
    super(entityType, level);
  }

  public static AttributeSupplier.Builder createAttributes(ModConfig config) {
    return Monster.createMonsterAttributes()
        .add(Attributes.MAX_HEALTH, config.scaledHealth(45.0f))
        .add(Attributes.ATTACK_DAMAGE, config.scaledDamage(7.0))
        .add(Attributes.MOVEMENT_SPEED, 0.36)
        .add(Attributes.FOLLOW_RANGE, 28.0);
  }

  @Override
  public Culture culture() {
    return Culture.NORSE;
  }
}
