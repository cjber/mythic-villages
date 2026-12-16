package dev.cjber.mythicvillages.entity;

import dev.cjber.mythicvillages.config.ModConfig;
import dev.cjber.mythicvillages.culture.Culture;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** The Egyptian guardian: its touch saps the strength of those who fail its riddle. */
public class Sphinx extends AbstractMythicCreature {
  public Sphinx(EntityType<? extends AbstractMythicCreature> entityType, Level level) {
    super(entityType, level);
  }

  public static AttributeSupplier.Builder createAttributes(ModConfig config) {
    return Monster.createMonsterAttributes()
        .add(Attributes.MAX_HEALTH, config.scaledHealth(50.0f))
        .add(Attributes.ATTACK_DAMAGE, config.scaledDamage(6.0))
        .add(Attributes.MOVEMENT_SPEED, 0.26)
        .add(Attributes.ARMOR, 4.0)
        .add(Attributes.FOLLOW_RANGE, 24.0);
  }

  @Override
  public Culture culture() {
    return Culture.EGYPTIAN;
  }

  @Override
  public boolean doHurtTarget(Entity target) {
    boolean hit = super.doHurtTarget(target);
    if (hit && target instanceof LivingEntity living) {
      living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0), this);
    }
    return hit;
  }
}
