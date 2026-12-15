package dev.cjber.mythicvillages.gametest;

import dev.cjber.mythicvillages.MythicVillages;
import dev.cjber.mythicvillages.culture.Culture;
import dev.cjber.mythicvillages.entity.AbstractMythicCreature;
import dev.cjber.mythicvillages.registry.ModBlocks;
import dev.cjber.mythicvillages.registry.ModEntities;
import dev.cjber.mythicvillages.registry.ModItems;
import dev.cjber.mythicvillages.registry.ModProfessions;
import java.util.ArrayList;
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
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;

/** Server-side game tests for every culture's village, trades, items and mythic creature. */
public final class VillageGameTest implements FabricGameTest {
  public VillageGameTest() {}

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "mythicvillages_content")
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
      assertHasOffer(
          journeymanOffers, Items.EMERALD, trophy, culture + " does not sell its trophy");
    }
    assertTrue(currencies.size() == 4, "currencies are not unique per culture");
    assertTrue(weapons.size() == 4, "weapons are not unique per culture");
    assertTrue(trophies.size() == 4, "trophies are not unique per culture");
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "mythicvillages_sphinx")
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

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "mythicvillages_drops")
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

  @GameTest(
      template = FabricGameTest.EMPTY_STRUCTURE,
      batch = "mythicvillages_villages",
      timeoutTicks = 200)
  public static void allVillagesGenerate(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    var ruleSource =
        level.getServer().createCommandSourceStack().withLevel(level).withSuppressedOutput();
    for (String rule : new String[] {"gamerule doMobSpawning false", "time set noon"}) {
      level.getServer().getCommands().performPrefixedCommand(ruleSource, rule);
    }
    List<VillagePlacement> placements = new ArrayList<>();
    int index = 0;
    for (Culture culture : Culture.values()) {
      placements.add(verifyVillage(helper, culture, index * 48));
      index++;
    }
    helper
        .startSequence()
        .thenExecuteAfter(
            5,
            () -> {
              for (VillagePlacement placement : placements) {
                placeTemplate(helper, placement);
              }
            })
        .thenWaitUntil(() -> {
          for (VillagePlacement placement : placements) {
            verifyVillageContents(helper, placement);
          }
        })
        .thenSucceed();
  }

  private record VillagePlacement(Culture culture, BlockPos origin, AABB box) {}

  private static VillagePlacement verifyVillage(
      GameTestHelper helper, Culture culture, int offsetX) {
    ServerLevel level = helper.getLevel();
    BlockPos request = helper.absolutePos(new BlockPos(4 + offsetX, 2, 4));
    helper.assertTrue(
        level
            .registryAccess()
            .registryOrThrow(Registries.STRUCTURE)
            .containsKey(
                ResourceKey.create(
                    Registries.STRUCTURE, MythicVillages.id(culture.villageStructureId()))),
        culture + " village structure is not registered");

    // Place through the worldgen structure to prove its jigsaw data and template work.
    loadChunks(level, request);
    var source =
        level
            .getServer()
            .createCommandSourceStack()
            .withLevel(level)
            .withPosition(request.getCenter());
    level
        .getServer()
        .getCommands()
        .performPrefixedCommand(
            source,
            "place structure mythicvillages:"
                + culture.villageStructureId()
                + " "
                + request.getX()
                + " "
                + request.getY()
                + " "
                + request.getZ());
    BlockPos placedOrigin = findPlacedOrigin(level, culture, request);
    helper.assertTrue(
        placedOrigin != null, culture + " village structure did not generate near " + request);

    // Build a flat platform in the sky for a direct template placement so terrain
    // and vanilla mobs cannot affect the villager and guardian checks.
    int directX = (request.getX() >> 4) << 4;
    int directZ = ((request.getZ() + 40) >> 4) << 4;
    BlockPos origin = new BlockPos(directX, 100, directZ);
    loadChunks(level, origin);
    var platformSource =
        level
            .getServer()
            .createCommandSourceStack()
            .withLevel(level)
            .withPosition(origin.getCenter())
            .withSuppressedOutput();
    for (String command :
        new String[] {
          "fill "
              + (directX - 8)
              + " 100 "
              + (directZ - 8)
              + " "
              + (directX + 25)
              + " 100 "
              + (directZ + 25)
              + " minecraft:stone",
          "fill "
              + (directX - 8)
              + " 101 "
              + (directZ - 8)
              + " "
              + (directX + 25)
              + " 125 "
              + (directZ + 25)
              + " minecraft:air"
        }) {
      level.getServer().getCommands().performPrefixedCommand(platformSource, command);
    }
    AABB box = new AABB(origin).expandTowards(17.0, 11.0, 17.0).inflate(2.0);
    return new VillagePlacement(culture, origin, box);
  }

  private static void placeTemplate(GameTestHelper helper, VillagePlacement placement) {
    ServerLevel level = helper.getLevel();
    StructureTemplate template =
        level
            .getStructureManager()
            .get(MythicVillages.id(placement.culture().villageStructureId() + "/start"))
            .orElseThrow();
    boolean placed =
        template.placeInWorld(
            level,
            placement.origin(),
            placement.origin(),
            new StructurePlaceSettings().setMirror(Mirror.NONE).setRotation(Rotation.NONE),
            level.getRandom(),
            2);
    helper.assertTrue(placed, placement.culture() + " village template could not be placed");
  }

  private static void verifyVillageContents(GameTestHelper helper, VillagePlacement placement) {
    ServerLevel level = helper.getLevel();
    Culture culture = placement.culture();
    BlockPos origin = placement.origin();
    helper.assertTrue(
        level.getBlockState(origin.offset(8, 0, 8)).is(ModBlocks.stall(culture)),
        culture + " village has no culture stall at its plaza");
    helper.assertTrue(!level.getBlockState(origin).isAir(), culture + " village has no foundation");
    int roofBlocks = 0;
    for (int x = 0; x < 17; x++) {
      for (int z = 0; z < 17; z++) {
        if (!level.getBlockState(origin.offset(x, 5, z)).isAir()) {
          roofBlocks++;
        }
      }
    }
    helper.assertTrue(roofBlocks > 40, culture + " village has too few roof blocks: " + roofBlocks);
    List<Villager> villagers = level.getEntitiesOfClass(Villager.class, placement.box());
    long cultureVillagers =
        villagers.stream()
            .filter(villager ->
                villager.getVillagerData().getProfession() == ModProfessions.profession(culture))
            .count();
    helper.assertTrue(
        cultureVillagers == 3,
        culture + " village should have three merchants, found " + cultureVillagers);
    List<AbstractMythicCreature> creatures =
        level.getEntitiesOfClass(AbstractMythicCreature.class, placement.box());
    long cultureCreatures =
        creatures.stream().filter(creature -> creature.culture() == culture).count();
    helper.assertTrue(
        cultureCreatures == 1,
        culture + " village should have one guardian, found " + cultureCreatures);
  }

  private static void loadChunks(ServerLevel level, BlockPos pos) {
    int chunkX = pos.getX() >> 4;
    int chunkZ = pos.getZ() >> 4;
    for (int dz = -1; dz <= 1; dz++) {
      for (int dx = -1; dx <= 1; dx++) {
        level.setChunkForced(chunkX + dx, chunkZ + dz, true);
        level.getChunk(chunkX + dx, chunkZ + dz);
      }
    }
  }

  private static BlockPos findPlacedOrigin(ServerLevel level, Culture culture, BlockPos request) {
    for (int dx = -32; dx <= 32; dx++) {
      for (int dz = -32; dz <= 32; dz++) {
        for (int dy = -40; dy <= 20; dy++) {
          BlockPos candidate = request.offset(dx, dy, dz);
          if (level.getBlockState(candidate).is(ModBlocks.stall(culture))) {
            return candidate.offset(-8, 0, -8);
          }
        }
      }
    }
    return null;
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
