package dev.cjber.mythicvillages.entity;

import dev.cjber.mythicvillages.config.ModConfig;
import dev.cjber.mythicvillages.culture.Culture;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** The Hellenic guardian: a heavy, armored bull-headed brute. */
public class Minotaur extends AbstractMythicCreature {
  public Minotaur(EntityType<? extends AbstractMythicCreature> entityType, Level level) {
    super(entityType, level);
  }

  public static AttributeSupplier.Builder createAttributes(ModConfig config) {
    return Monster.createMonsterAttributes()
        .add(Attributes.MAX_HEALTH, config.scaledHealth(60.0f))
        .add(Attributes.ATTACK_DAMAGE, config.scaledDamage(8.0))
        .add(Attributes.MOVEMENT_SPEED, 0.25)
        .add(Attributes.ARMOR, 6.0)
        .add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
        .add(Attributes.FOLLOW_RANGE, 24.0);
  }

  @Override
  public Culture culture() {
    return Culture.HELLENIC;
  }
}
