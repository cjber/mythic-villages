package dev.cjber.mythicvillages.entity;

import dev.cjber.mythicvillages.MythicVillages;
import dev.cjber.mythicvillages.culture.Culture;
import dev.cjber.mythicvillages.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Shared behaviour for the four culture guardians: hostile village protectors that stay near the
 * place they were spawned and show a boss bar to players close by.
 */
public abstract class AbstractMythicCreature extends Monster {
  /** Players this close to a guardian see its boss bar. */
  public static final double BOSS_BAR_RANGE = 32.0;

  private static final String HOME_KEY = "Home";

  private final ServerBossEvent bossBar;
  private BlockPos home;

  protected AbstractMythicCreature(
      EntityType<? extends AbstractMythicCreature> entityType, Level level) {
    super(entityType, level);
    this.bossBar =
        new ServerBossEvent(
            Component.empty(), BossEvent.BossBarColor.WHITE, BossEvent.BossBarOverlay.PROGRESS);
  }

  public abstract Culture culture();

  public ServerBossEvent bossBar() {
    return bossBar;
  }

  /** The point the guardian protects; null until it first ticks. */
  public BlockPos home() {
    return home;
  }

  @Override
  protected void registerGoals() {
    this.goalSelector.addGoal(0, new FloatGoal(this));
    this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
    this.goalSelector.addGoal(4, new MoveTowardsRestrictionGoal(this, 1.0));
    this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
    this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0f));
    this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    // A player who leaves the guardian's ground is no longer a target.
    this.targetSelector.addGoal(
        1,
        new NearestAttackableTargetGoal<>(
            this,
            Player.class,
            10,
            true,
            false,
            player -> isWithinRestriction(player.blockPosition())));
  }

  @Override
  public void aiStep() {
    super.aiStep();
    if (this.level() instanceof ServerLevel level && this.isAlive()) {
      if (home == null) {
        home = this.blockPosition();
      }
      if (!this.hasRestriction()) {
        this.restrictTo(home, MythicVillages.config().guardianLeashRadius());
      }
      updateBossBar(level);
    }
  }

  private void updateBossBar(ServerLevel level) {
    boolean enabled = MythicVillages.config().guardianBossBar();
    bossBar.setVisible(enabled);
    bossBar.setName(this.getDisplayName());
    bossBar.setColor(bossBarColor());
    bossBar.setProgress(Math.max(0.0f, Math.min(1.0f, this.getHealth() / this.getMaxHealth())));
    if (this.tickCount % 10 != 0) {
      return;
    }
    for (ServerPlayer player : level.players()) {
      boolean near = player.distanceToSqr(this) <= BOSS_BAR_RANGE * BOSS_BAR_RANGE;
      if (near && !bossBar.getPlayers().contains(player)) {
        bossBar.addPlayer(player);
      } else if (!near && bossBar.getPlayers().contains(player)) {
        bossBar.removePlayer(player);
      }
    }
  }

  private BossEvent.BossBarColor bossBarColor() {
    return switch (culture()) {
      case HELLENIC -> BossEvent.BossBarColor.BLUE;
      case NORSE -> BossEvent.BossBarColor.WHITE;
      case EGYPTIAN -> BossEvent.BossBarColor.YELLOW;
      case JAPANESE -> BossEvent.BossBarColor.RED;
    };
  }

  @Override
  public void remove(RemovalReason reason) {
    bossBar.removeAllPlayers();
    super.remove(reason);
  }

  @Override
  public void addAdditionalSaveData(CompoundTag tag) {
    super.addAdditionalSaveData(tag);
    if (home != null) {
      tag.putIntArray(HOME_KEY, new int[] {home.getX(), home.getY(), home.getZ()});
    }
  }

  @Override
  public void readAdditionalSaveData(CompoundTag tag) {
    super.readAdditionalSaveData(tag);
    int[] saved = tag.getIntArray(HOME_KEY);
    if (saved.length == 3) {
      home = new BlockPos(saved[0], saved[1], saved[2]);
    }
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
