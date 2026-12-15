package dev.cjber.mythicvillages.gametest;

import dev.cjber.mythicvillages.MythicVillages;
import dev.cjber.mythicvillages.culture.Culture;
import dev.cjber.mythicvillages.entity.AbstractMythicCreature;
import dev.cjber.mythicvillages.registry.ModBlocks;
import dev.cjber.mythicvillages.registry.ModEntities;
import dev.cjber.mythicvillages.registry.ModItems;
import dev.cjber.mythicvillages.registry.ModProfessions;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.phys.AABB;

/** Server-side game tests for every culture's village, trades, items and mythic creature. */
public final class VillageGameTest implements FabricGameTest {
  public VillageGameTest() {}

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "mythicvillages")
  public static void allCulturesHaveDistinctRegisteredContent(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    Set<Item> currencies = new HashSet<>();
    Set<Item> weapons = new HashSet<>();
    Set<Item> trophies = new HashSet<>();
    for (Culture culture : Culture.values()) {
      Item currency = ModItems.currency(culture);
      Item weapon = ModItems.weapon(culture);
      Item trophy = ModItems.trophy(culture);
      currencies.add(currency);
      weapons.add(weapon);
      trophies.add(trophy);
      for (Item item : List.of(currency, weapon, trophy, ModItems.spawnEgg(culture))) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
        assertTrue(
            id.getNamespace().equals("mythicvillages"),
            culture + " item is not in the mod namespace: " + id);
      }
      assertTrue(
          BuiltInRegistries.BLOCK
              .getKey(ModBlocks.stall(culture))
              .getPath()
              .equals(culture.stallId()),
          culture + " stall block is not registered");
      ResourceKey<PoiType> poiKey =
          ResourceKey.create(
              Registries.POINT_OF_INTEREST_TYPE, MythicVillages.id(culture.stallId()));
      assertTrue(
          level
              .registryAccess()
              .registryOrThrow(Registries.POINT_OF_INTEREST_TYPE)
              .containsKey(poiKey),
          culture + " stall has no point of interest type");
      VillagerProfession profession = ModProfessions.profession(culture);
      assertTrue(profession != null, culture + " has no merchant profession");
      assertTrue(
          BuiltInRegistries.VILLAGER_PROFESSION
              .getKey(profession)
              .equals(MythicVillages.id(culture.id())),
          culture + " profession is not registered under its culture id");

      Entity spawned = ModEntities.creature(culture).create(level);
      assertTrue(
          spawned instanceof AbstractMythicCreature creature && creature.culture() == culture,
          culture + " mythic creature has the wrong type");
      assertTrue(
          spawned instanceof LivingEntity living && living.getMaxHealth() >= 40.0f,
          culture + " mythic creature is too weak");
      assertTrue(
          ModItems.spawnEgg(culture).getType(new ItemStack(ModItems.spawnEgg(culture)))
              == ModEntities.creature(culture),
          culture + " spawn egg does not spawn its creature");

      List<MerchantOffer> noviceOffers = offersAtLevel(level, profession, 1);
      assertHasOffer(noviceOffers, currency, Items.EMERALD, culture + " does not buy its coin");
      assertHasOffer(noviceOffers, Items.EMERALD, weapon, culture + " does not sell its weapon");
      List<MerchantOffer> apprenticeOffers = offersAtLevel(level, profession, 2);
      assertHasOffer(apprenticeOffers, trophy, Items.EMERALD, culture + " does not buy its trophy");
      List<MerchantOffer> journeymanOffers = offersAtLevel(level, profession, 3);
      assertHasOffer(journeymanOffers, Items.EMERALD, trophy, culture + " does not sell its trophy");
    }
    assertTrue(currencies.size() == 4, "currencies are not unique per culture");
    assertTrue(weapons.size() == 4, "weapons are not unique per culture");
    assertTrue(trophies.size() == 4, "trophies are not unique per culture");
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "mythicvillages")
  public static void sphinxWeakensItsTarget(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    BlockPos pos = helper.absolutePos(new BlockPos(4, 2, 4));
    var sphinx = ModEntities.SPHINX.create(level);
    var target = EntityType.ZOMBIE.create(level);
    assertTrue(sphinx != null && target != null, "could not create test entities");
    sphinx.moveTo(pos.getX(), pos.getY(), pos.getZ());
    target.moveTo(pos.getX() + 1, pos.getY(), pos.getZ());
    target.setNoAi(true);
    level.addFreshEntity(sphinx);
    level.addFreshEntity(target);
    sphinx.doHurtTarget(target);
    assertTrue(
        target.hasEffect(MobEffects.WEAKNESS),
        "the Sphinx's hit did not apply weakness to its target");
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "mythicvillages")
  public static void mythicCreatureDropsItsCultureTrophy(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    for (Culture culture : Culture.values()) {
      verifyDrop(level, helper.absolutePos(new BlockPos(4, 2, 4)), culture);
    }
    helper.succeed();
  }

  private static void verifyDrop(ServerLevel level, BlockPos pos, Culture culture) {
    AbstractMythicCreature creature = ModEntities.creature(culture).create(level);
    assertTrue(creature != null, "could not create the " + culture + " creature");
    creature.moveTo(pos.getX(), pos.getY(), pos.getZ());
    level.addFreshEntity(creature);
    boolean hurt = creature.hurt(level.damageSources().generic(), 1000.0f);
    assertTrue(hurt && !creature.isAlive(), culture + " creature did not die from lethal damage");
    AABB box = new AABB(pos).inflate(6.0, 4.0, 6.0);
    boolean droppedTrophy = false;
    for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, box)) {
      if (item.getItem().is(ModItems.trophy(culture))) {
        droppedTrophy = true;
      }
    }
    assertTrue(droppedTrophy, culture + " creature did not drop its trophy");
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "mythicvillages")
  public static void hellenicVillageGenerates(GameTestHelper helper) {
    verifyVillage(helper, Culture.HELLENIC);
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "mythicvillages")
  public static void norseVillageGenerates(GameTestHelper helper) {
    verifyVillage(helper, Culture.NORSE);
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "mythicvillages")
  public static void egyptianVillageGenerates(GameTestHelper helper) {
    verifyVillage(helper, Culture.EGYPTIAN);
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "mythicvillages")
  public static void japaneseVillageGenerates(GameTestHelper helper) {
    verifyVillage(helper, Culture.JAPANESE);
  }

  private static void verifyVillage(GameTestHelper helper, Culture culture) {
    ServerLevel level = helper.getLevel();
    BlockPos origin = helper.absolutePos(new BlockPos(2, 1, 2));
    var source =
        level
            .getServer()
            .createCommandSourceStack()
            .withLevel(level)
            .withPosition(origin.getCenter())
            .withSuppressedOutput();
    level
        .getServer()
        .getCommands()
        .performPrefixedCommand(
            source,
            "place structure mythicvillages:"
                + culture.villageStructureId()
                + " "
                + origin.getX()
                + " "
                + origin.getY()
                + " "
                + origin.getZ());

    // The stall is at (8, 0, 8) in every template. Find the placed template origin
    // in case the jigsaw start piece snaps vertically to the terrain heightmap.
    BlockPos stall = null;
    for (int dx = -8; dx <= 8 && stall == null; dx++) {
      for (int dz = -8; dz <= 8 && stall == null; dz++) {
        for (int dy = -8; dy <= 8 && stall == null; dy++) {
          BlockPos candidate = origin.offset(dx, dy, dz);
          if (level.getBlockState(candidate).is(ModBlocks.stall(culture))) {
            stall = candidate;
          }
        }
      }
    }
    assertTrue(stall != null, culture + " village has no culture stall near " + origin);
    BlockPos placedOrigin = stall.offset(-8, 0, -8);
    assertTrue(
        placedOrigin.distSqr(origin) <= 16,
        culture + " village landed far from the requested origin: " + placedOrigin);
    // The foundation covers the full 17x17 footprint.
    assertTrue(
        !level.getBlockState(placedOrigin).isAir(),
        culture + " village has no foundation");
    // The roof of the north-west house is at (1, 5, 1).
    assertTrue(
        !level.getBlockState(placedOrigin.offset(1, 5, 1)).isAir(),
        culture + " village house has no roof");

    AABB box = new AABB(origin).inflate(20.0, 12.0, 20.0);
    List<Villager> villagers = level.getEntitiesOfClass(Villager.class, box);
    long cultureVillagers =
        villagers.stream()
            .filter(villager ->
                villager.getVillagerData().getProfession() == ModProfessions.profession(culture))
            .count();
    assertTrue(
        cultureVillagers >= 3,
        culture + " village has too few culture merchants: " + cultureVillagers);

    List<AbstractMythicCreature> creatures =
        level.getEntitiesOfClass(AbstractMythicCreature.class, box);
    long cultureCreatures =
        creatures.stream().filter(creature -> creature.culture() == culture).count();
    assertTrue(
        cultureCreatures == 1,
        culture + " village should have one guardian, found " + cultureCreatures);
    helper.succeed();
  }

  private static List<MerchantOffer> offersAtLevel(
      ServerLevel level, VillagerProfession profession, int professionLevel) {
    Villager villager = EntityType.VILLAGER.create(level);
    assertTrue(villager != null, "could not create a villager");
    villager.setVillagerData(
        villager.getVillagerData().setProfession(profession).setLevel(professionLevel));
    List<MerchantOffer> offers = villager.getOffers();
    assertTrue(!offers.isEmpty(), "merchant level " + professionLevel + " has no offers");
    return offers;
  }

  private static void assertHasOffer(
      List<MerchantOffer> offers, Item cost, Item result, String message) {
    boolean found =
        offers.stream()
            .anyMatch(offer -> offer.getCostA().is(cost) && offer.getResult().is(result));
    assertTrue(found, message);
  }

  private static void assertTrue(boolean condition, String message) {
    if (!condition) {
      throw new AssertionError(message);
    }
  }
}
