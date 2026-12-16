package dev.cjber.mythicvillages.entity;

import dev.cjber.mythicvillages.MythicVillages;
import dev.cjber.mythicvillages.culture.Culture;
import dev.cjber.mythicvillages.registry.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Shared behaviour for the four culture guardians: hostile, persistent village protectors. */
public abstract class AbstractMythicCreature extends Monster {
  protected AbstractMythicCreature(
      EntityType<? extends AbstractMythicCreature> entityType, Level level) {
    super(entityType, level);
  }

  public abstract Culture culture();

  @Override
  protected void registerGoals() {
    this.goalSelector.addGoal(0, new FloatGoal(this));
    this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
    this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
    this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0f));
    this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
  }

  @Override
  protected void dropCustomDeathLoot(
      ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
    super.dropCustomDeathLoot(level, damageSource, recentlyHit);
    Culture culture = culture();
    this.spawnAtLocation(new ItemStack(ModItems.trophy(culture)));
    if (this.random.nextFloat() < MythicVillages.config().coinDropChance()) {
      this.spawnAtLocation(new ItemStack(ModItems.currency(culture), 1 + this.random.nextInt(3)));
    }
  }

  @Override
  public boolean removeWhenFarAway(double distanceToClosestPlayer) {
    return false;
  }
}
