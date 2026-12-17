package dev.cjber.mythicvillages.gametest;

import dev.cjber.mythicvillages.MythicVillages;
import dev.cjber.mythicvillages.config.ModConfig;
import dev.cjber.mythicvillages.culture.Culture;
import dev.cjber.mythicvillages.entity.AbstractMythicCreature;
import dev.cjber.mythicvillages.entity.Kitsune;
import dev.cjber.mythicvillages.registry.ModBlocks;
import dev.cjber.mythicvillages.registry.ModEntities;
import dev.cjber.mythicvillages.registry.ModItems;
import dev.cjber.mythicvillages.registry.ModProfessions;
import dev.cjber.mythicvillages.trade.CultureMapTrade;
import dev.cjber.mythicvillages.worldgen.CulturePlacement;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.storage.loot.LootTable;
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
      assertTrue(spawned instanceof LivingEntity living, culture + " creature is not living");
      if (spawned instanceof LivingEntity living) {
        assertTrue(
            Math.abs(
                    living.getMaxHealth()
                        - MythicVillages.config().scaledHealth(baseHealth(culture)))
                < 0.001f,
            culture + " creature health does not use the config multiplier");
        assertTrue(
            Math.abs(
                    living.getAttributeValue(Attributes.ATTACK_DAMAGE)
                        - MythicVillages.config().scaledDamage(baseDamage(culture)))
                < 0.001,
            culture + " creature damage does not use the config multiplier");
      }
      assertTrue(
          ModItems.spawnEgg(culture).getType(new ItemStack(ModItems.spawnEgg(culture)))
              == ModEntities.creature(culture),
          culture + " spawn egg does not spawn its creature");

      List<MerchantOffer> noviceOffers = offersAtLevel(level, profession, 1);
      assertOffer(
          noviceOffers,
          currency,
          4,
          Items.EMERALD,
          1,
          culture + " does not buy four coin for an emerald");
      assertOffer(
          noviceOffers,
          Items.EMERALD,
          9,
          weapon,
          1,
          culture + " does not sell its weapon for nine emeralds");
      List<MerchantOffer> apprenticeOffers = offersAtLevel(level, profession, 2);
      assertOffer(
          apprenticeOffers,
          trophy,
          1,
          Items.EMERALD,
          6,
          culture + " does not buy its trophy for six emeralds");
      List<MerchantOffer> journeymanOffers = offersAtLevel(level, profession, 3);
      assertOffer(
          journeymanOffers,
          Items.EMERALD,
          14,
          trophy,
          1,
          culture + " does not sell its trophy for fourteen emeralds");

      ResourceLocation stallRecipe = MythicVillages.id(culture.stallId());
      ResourceLocation weaponRecipe = MythicVillages.id(culture.weaponItem());
      assertRecipe(level, stallRecipe, ModBlocks.stall(culture).asItem());
      assertRecipe(level, weaponRecipe, weapon);

      ResourceLocation lootTable = MythicVillages.id("chests/" + culture.id());
      assertTrue(
          level
              .getServer()
              .reloadableRegistries()
              .getKeys(Registries.LOOT_TABLE)
              .contains(lootTable),
          culture + " chest loot table is not loaded");
      assertTrue(
          level
                  .getServer()
                  .getAdvancements()
                  .get(MythicVillages.id("guardians/" + culture.creatureId()))
              != null,
          culture + " guardian advancement is not loaded");
    }
    assertTrue(currencies.size() == 4, "currencies are not unique per culture");
    assertTrue(weapons.size() == 4, "weapons are not unique per culture");
    assertTrue(trophies.size() == 4, "trophies are not unique per culture");

    CreativeModeTab tab = BuiltInRegistries.CREATIVE_MODE_TAB.get(MythicVillages.id("items"));
    assertTrue(tab != null, "creative tab is not registered");
    tab.buildContents(
        new CreativeModeTab.ItemDisplayParameters(
            FeatureFlags.VANILLA_SET, true, level.registryAccess()));
    Set<Item> displayed = new HashSet<>();
    for (ItemStack stack : tab.getDisplayItems()) {
      displayed.add(stack.getItem());
    }
    for (Culture culture : Culture.values()) {
      for (Item item :
          List.of(
              ModItems.currency(culture),
              ModItems.weapon(culture),
              ModItems.trophy(culture),
              ModItems.spawnEgg(culture),
              ModBlocks.stall(culture).asItem())) {
        assertTrue(displayed.contains(item), culture + " item missing from creative tab: " + item);
      }
    }
    assertTrue(
        level.getServer().getAdvancements().get(MythicVillages.id("root")) != null,
        "root advancement is not loaded");
    assertTrue(
        level.getServer().getAdvancements().get(MythicVillages.id("trophies")) != null,
        "trophy advancement is not loaded");
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "mythicvillages_traits")
  public static void guardianTraitsMatchTheReadme(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    BlockPos pos = helper.absolutePos(new BlockPos(4, 2, 4));
    for (Culture culture : Culture.values()) {
      AbstractMythicCreature creature = ModEntities.creature(culture).create(level);
      assertTrue(creature != null, "could not create the " + culture + " creature");
      creature.moveTo(pos.getX(), pos.getY(), pos.getZ());
      level.addFreshEntity(creature);
      if (culture == Culture.HELLENIC) {
        assertTrue(
            creature.getAttributeValue(Attributes.ARMOR) >= 6.0, "the Minotaur should be armored");
        assertTrue(creature.getMaxHealth() >= 60.0f, "the Minotaur should be tough");
      }
      if (culture == Culture.NORSE) {
        assertTrue(creature.fireImmune(), "Fenrir should be immune to fire");
        assertTrue(
            !creature.hurt(level.damageSources().onFire(), 4.0f),
            "Fenrir should take no damage from fire");
        assertTrue(
            creature.getAttributeValue(Attributes.MOVEMENT_SPEED) >= 0.35, "Fenrir should be fast");
      }
      if (culture == Culture.EGYPTIAN) {
        assertTrue(
            creature.getAttributeValue(Attributes.ARMOR) >= 4.0,
            "the Sphinx should have some armor");
      }
      if (culture == Culture.JAPANESE) {
        assertTrue(creature.fireImmune(), "the Kitsune should be immune to fire");
        assertTrue(
            !creature.hurt(level.damageSources().onFire(), 4.0f),
            "the Kitsune should take no damage from fire");
      }
    }
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "mythicvillages_kitsune")
  public static void kitsuneTeleportsWhenHurt(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    BlockPos pos = helper.absolutePos(new BlockPos(4, 2, 4));
    loadChunks(level, pos);
    Kitsune kitsune = ModEntities.KITSUNE.create(level);
    assertTrue(kitsune != null, "could not create a Kitsune");
    kitsune.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
    level.addFreshEntity(kitsune);
    boolean moved = false;
    double startX = kitsune.getX();
    double startZ = kitsune.getZ();
    for (int attempt = 0; attempt < 100 && !moved; attempt++) {
      kitsune.setHealth(kitsune.getMaxHealth());
      kitsune.invulnerableTime = 0;
      kitsune.hurt(level.damageSources().generic(), 1.0f);
      double dx = kitsune.getX() - startX;
      double dz = kitsune.getZ() - startZ;
      if (dx * dx + dz * dz > 1.0) {
        moved = true;
      }
    }
    assertTrue(moved, "the Kitsune did not teleport after repeated hits");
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

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "mythicvillages_coins")
  public static void mythicCreatureDropsCoins(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    BlockPos pos = helper.absolutePos(new BlockPos(4, 2, 4));
    Culture culture = Culture.HELLENIC;
    AABB box = new AABB(pos).inflate(6.0, 4.0, 6.0);
    for (int kill = 0; kill < 25; kill++) {
      AbstractMythicCreature creature = ModEntities.creature(culture).create(level);
      assertTrue(creature != null, "could not create the " + culture + " creature");
      creature.moveTo(pos.getX(), pos.getY(), pos.getZ());
      level.addFreshEntity(creature);
      creature.hurt(level.damageSources().generic(), 1000.0f);
    }
    int coins = 0;
    boolean countsMatch = true;
    for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, box)) {
      if (item.getItem().is(ModItems.currency(culture))) {
        coins += item.getItem().getCount();
        if (item.getItem().getCount() < 1 || item.getItem().getCount() > 3) {
          countsMatch = false;
        }
      }
    }
    assertTrue(coins > 0, culture + " creatures never dropped coins over 25 kills");
    assertTrue(countsMatch, "coin drops should be stacks of one to three");
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "mythicvillages_bossbar")
  public static void guardianBossBarTracksHealth(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    BlockPos pos = helper.absolutePos(new BlockPos(4, 2, 4));
    AbstractMythicCreature guardian = ModEntities.creature(Culture.EGYPTIAN).create(level);
    assertTrue(guardian != null, "could not create the guardian");
    guardian.moveTo(pos.getX(), pos.getY(), pos.getZ());
    level.addFreshEntity(guardian);
    guardian.aiStep();
    assertTrue(guardian.bossBar().getProgress() == 1.0f, "a fresh guardian has a full bar");
    assertTrue(guardian.bossBar().isVisible(), "the bar is shown by default");
    guardian.setHealth(guardian.getMaxHealth() / 2.0f);
    guardian.aiStep();
    assertTrue(
        Math.abs(guardian.bossBar().getProgress() - 0.5f) < 0.01f,
        "the bar follows the guardian's health");
    ModConfig original = MythicVillages.config();
    try {
      MythicVillages.useConfig(
          new ModConfig(
              1.0,
              1.0,
              0.6,
              1.0,
              ModConfig.DEFAULT_LEASH_RADIUS,
              false,
              EnumSet.allOf(Culture.class)));
      guardian.aiStep();
      assertTrue(!guardian.bossBar().isVisible(), "the guardianBossBar setting hides the bar");
    } finally {
      MythicVillages.useConfig(original);
    }
    guardian.discard();
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "mythicvillages_leash")
  public static void guardianKeepsAndRemembersItsHome(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    BlockPos pos = helper.absolutePos(new BlockPos(4, 2, 4));
    AbstractMythicCreature guardian = ModEntities.creature(Culture.NORSE).create(level);
    assertTrue(guardian != null, "could not create the guardian");
    guardian.moveTo(pos.getX(), pos.getY(), pos.getZ());
    level.addFreshEntity(guardian);
    guardian.aiStep();
    assertTrue(pos.equals(guardian.home()), "the guardian's home is where it first stood");
    assertTrue(guardian.hasRestriction(), "the guardian is restricted to its home");
    assertTrue(
        guardian.getRestrictRadius() == MythicVillages.config().guardianLeashRadius(),
        "the leash radius comes from the config");
    assertTrue(
        guardian.isWithinRestriction(pos.offset(2, 0, 2)), "ground near home is inside the leash");
    assertTrue(
        !guardian.isWithinRestriction(pos.offset(200, 0, 0)), "far ground is outside the leash");

    CompoundTag saved = guardian.saveWithoutId(new CompoundTag());
    guardian.discard();
    AbstractMythicCreature reloaded = ModEntities.creature(Culture.NORSE).create(level);
    assertTrue(reloaded != null, "could not create the reloaded guardian");
    reloaded.load(saved);
    assertTrue(pos.equals(reloaded.home()), "the home survives a save and load");
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "mythicvillages_placement")
  public static void configTogglesAndSpacesVillages(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    var state = level.getChunkSource().getGeneratorState();
    var sets = level.registryAccess().registryOrThrow(Registries.STRUCTURE_SET);
    for (Culture culture : Culture.values()) {
      var set = sets.get(MythicVillages.id(culture.villageStructureId()));
      assertTrue(set != null, culture + " has a structure set");
      var placement = set.placement();
      assertTrue(placement instanceof CulturePlacement, culture + " uses the culture placement");
      int enabled = 0;
      for (int x = 0; x < 96; x++) {
        for (int z = 0; z < 96; z++) {
          if (placement.isStructureChunk(state, x, z)) {
            enabled++;
          }
        }
      }
      assertTrue(enabled > 0, culture + " villages generate by default");

      ModConfig original = MythicVillages.config();
      try {
        EnumSet<Culture> others = EnumSet.allOf(Culture.class);
        others.remove(culture);
        MythicVillages.useConfig(new ModConfig(1.0, 1.0, 0.6, 1.0, 24, true, others));
        for (int x = 0; x < 96; x++) {
          for (int z = 0; z < 96; z++) {
            assertTrue(
                !placement.isStructureChunk(state, x, z),
                culture + " villages are switched off in the config");
          }
        }
      } finally {
        MythicVillages.useConfig(original);
      }
    }
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "mythicvillages_maps")
  public static void merchantsSellMapsToTheNextCulture(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    BlockPos target = helper.absolutePos(new BlockPos(40, 2, 40));
    var structures = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
    for (Culture culture : Culture.values()) {
      Culture next = CultureMapTrade.neighbour(culture);
      assertTrue(next != culture, "a merchant points to a different culture");
      var tag = structures.getTag(CultureMapTrade.mapTag(next));
      assertTrue(
          tag.isPresent() && tag.get().size() == 1, next + " has a map tag with its village");
      MerchantOffer offer = CultureMapTrade.buildOffer(level, next, target);
      assertTrue(offer.getResult().is(Items.FILLED_MAP), "the map trade sells a filled map");
      assertTrue(offer.getItemCostA().item().value() == Items.EMERALD, "the map costs emeralds");
      assertTrue(
          offer.getItemCostB().isPresent()
              && offer.getItemCostB().get().item().value() == Items.COMPASS,
          "the map also costs a compass");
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
      placements.add(verifyVillage(helper, culture, index * 48, index % 2));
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

  private record VillagePlacement(Culture culture, BlockPos origin, AABB box, int variant) {}

  private static VillagePlacement verifyVillage(
      GameTestHelper helper, Culture culture, int offsetX, int variant) {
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
    helper.assertTrue(
        level
            .registryAccess()
            .registryOrThrow(Registries.TEMPLATE_POOL)
            .containsKey(
                ResourceKey.create(
                    Registries.TEMPLATE_POOL,
                    MythicVillages.id(culture.villageStructureId() + "/start"))),
        culture + " village template pool is not registered");
    for (String name : List.of("start", "variant_2")) {
      StructureTemplate template =
          level
              .getStructureManager()
              .get(MythicVillages.id(culture.villageStructureId() + "/" + name))
              .orElse(null);
      helper.assertTrue(template != null, culture + " village template is missing: " + name);
      helper.assertTrue(
          template.getSize().getX() == 17
              && template.getSize().getY() == 11
              && template.getSize().getZ() == 17,
          culture + " village template " + name + " is not 17x11x17");
    }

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
    return new VillagePlacement(culture, origin, box, variant);
  }

  private static void placeTemplate(GameTestHelper helper, VillagePlacement placement) {
    ServerLevel level = helper.getLevel();
    String name = placement.variant() == 0 ? "start" : "variant_2";
    StructureTemplate template =
        level
            .getStructureManager()
            .get(MythicVillages.id(placement.culture().villageStructureId() + "/" + name))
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

    Block light = lightBlock(culture);
    for (int[] corner : new int[][] {{4, 4}, {12, 4}, {4, 12}, {12, 12}}) {
      helper.assertTrue(
          level.getBlockState(origin.offset(corner[0], 2, corner[1])).is(light),
          culture + " village has no lamp post at " + corner[0] + "," + corner[1]);
    }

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
    List<AbstractMythicCreature> cultureCreatures =
        creatures.stream().filter(creature -> creature.culture() == culture).toList();
    helper.assertTrue(
        cultureCreatures.size() == 1,
        culture + " village should have one guardian, found " + cultureCreatures.size());
    AbstractMythicCreature guardian = cultureCreatures.getFirst();
    int guardianZ = guardian.blockPosition().getZ() - origin.getZ();
    int variant = guardianZ < 8 ? 0 : 1;
    int shrineZ = variant == 0 ? 1 : 12;
    helper.assertTrue(
        guardian.blockPosition().getX() - origin.getX() == 8
            && guardian.blockPosition().getY() - origin.getY() == 2
            && guardianZ == shrineZ + 2,
        culture + " guardian does not stand on its shrine plinth");
    helper.assertTrue(
        !level.getBlockState(origin.offset(8, 5, shrineZ)).isAir(),
        culture + " shrine has no roof");

    int[][] houses;
    if (variant == 0) {
      houses = new int[][] {{1, 1, 1}, {11, 11, 0}};
    } else {
      houses = new int[][] {{11, 1, 1}, {1, 11, 0}};
    }
    ResourceKey<LootTable> lootKey =
        ResourceKey.create(Registries.LOOT_TABLE, MythicVillages.id("chests/" + culture.id()));
    for (int[] house : houses) {
      int ox = house[0];
      int oz = house[1];
      boolean doorSouth = house[2] == 1;
      int doorZ = doorSouth ? oz + 4 : oz;
      helper.assertTrue(
          !level.getBlockState(origin.offset(ox, 1, oz)).isAir(),
          culture + " house is missing its wall corner");
      helper.assertTrue(
          level.getBlockState(origin.offset(ox + 2, 1, doorZ)).isAir()
              && level.getBlockState(origin.offset(ox + 2, 2, doorZ)).isAir(),
          culture + " house has no doorway");
      int chestX = doorSouth ? ox + 1 : ox + 3;
      int chestZ = doorSouth ? oz + 1 : oz + 3;
      var blockEntity = level.getBlockEntity(origin.offset(chestX, 2, chestZ));
      helper.assertTrue(
          blockEntity instanceof ChestBlockEntity,
          culture + " house has no supply chest at " + chestX + "," + chestZ);
      ChestBlockEntity chest = (ChestBlockEntity) blockEntity;
      helper.assertTrue(
          lootKey.equals(chest.getLootTable()),
          culture + " chest does not use its culture loot table");
    }
  }

  private static float baseHealth(Culture culture) {
    return switch (culture) {
      case HELLENIC -> 60.0f;
      case NORSE -> 45.0f;
      case EGYPTIAN -> 50.0f;
      case JAPANESE -> 40.0f;
    };
  }

  private static double baseDamage(Culture culture) {
    return switch (culture) {
      case HELLENIC -> 8.0;
      case NORSE -> 7.0;
      case EGYPTIAN -> 6.0;
      case JAPANESE -> 6.0;
    };
  }

  private static Block lightBlock(Culture culture) {
    return switch (culture) {
      case HELLENIC -> Blocks.SEA_LANTERN;
      case NORSE -> Blocks.LANTERN;
      case EGYPTIAN -> Blocks.TORCH;
      case JAPANESE -> Blocks.LANTERN;
    };
  }

  private static void assertRecipe(ServerLevel level, ResourceLocation id, Item result) {
    var holder = level.getServer().getRecipeManager().byKey(id).orElse(null);
    assertTrue(holder != null, "missing recipe " + id);
    ItemStack stack = holder.value().getResultItem(level.registryAccess());
    assertTrue(stack.is(result), "recipe " + id + " does not make " + result);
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

  private static void assertOffer(
      List<MerchantOffer> offers,
      Item cost,
      int costCount,
      Item result,
      int resultCount,
      String message) {
    boolean found =
        offers.stream()
            .anyMatch(offer ->
                offer.getItemCostA().item().value() == cost
                    && offer.getItemCostA().count() == costCount
                    && offer.getResult().is(result)
                    && offer.getResult().getCount() == resultCount);
    assertTrue(found, message);
  }

  private static void assertTrue(boolean condition, String message) {
    if (!condition) {
      throw new AssertionError(message);
    }
  }
}
