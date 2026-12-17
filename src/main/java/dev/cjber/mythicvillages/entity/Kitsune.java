package dev.cjber.mythicvillages.entity;

import dev.cjber.mythicvillages.config.ModConfig;
import dev.cjber.mythicvillages.culture.Culture;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** The Japanese guardian: a fire-immune fox spirit that slips away when struck. */
public class Kitsune extends AbstractMythicCreature {
  public Kitsune(EntityType<? extends AbstractMythicCreature> entityType, Level level) {
    super(entityType, level);
  }

  public static AttributeSupplier.Builder createAttributes(ModConfig config) {
    return Monster.createMonsterAttributes()
        .add(Attributes.MAX_HEALTH, config.scaledHealth(40.0f))
        .add(Attributes.ATTACK_DAMAGE, config.scaledDamage(6.0))
        .add(Attributes.MOVEMENT_SPEED, 0.34)
        .add(Attributes.FOLLOW_RANGE, 24.0);
  }

  @Override
  public Culture culture() {
    return Culture.JAPANESE;
  }

  @Override
  public boolean hurt(DamageSource source, float amount) {
    boolean damaged = super.hurt(source, amount);
    if (damaged && !this.level().isClientSide && this.getRandom().nextFloat() < 0.35f) {
      double x = this.getX() + (this.getRandom().nextDouble() - 0.5) * 12.0;
      double z = this.getZ() + (this.getRandom().nextDouble() - 0.5) * 12.0;
      this.randomTeleport(x, this.getY(), z, true);
    }
    return damaged;
  }
}
