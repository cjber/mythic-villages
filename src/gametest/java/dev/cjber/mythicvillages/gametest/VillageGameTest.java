package dev.cjber.mythicvillages.gametest;

import dev.cjber.mythicvillages.MythicVillages;
import dev.cjber.mythicvillages.culture.Culture;
import dev.cjber.mythicvillages.entity.AbstractMythicCreature;
import dev.cjber.mythicvillages.entity.Kitsune;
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
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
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
    loadChunks(level, pos, 1);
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
      timeoutTicks = 400)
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
      BlockPos request = helper.absolutePos(new BlockPos(4 + index * 120, 2, 4));
      verifyVillageDefinition(helper, culture, request);
      placements.add(new VillagePlacement(culture, request));
      index++;
    }
    helper
        .startSequence()
        .thenExecuteAfter(
            5,
            () -> {
              for (VillagePlacement placement : placements) {
                placeVillage(helper, placement);
              }
            })
        .thenWaitUntil(() -> {
          for (VillagePlacement placement : placements) {
            if (placement.stall == null) {
              placement.stall =
                  findPlacedStall(helper.getLevel(), placement.culture, placement.request);
              if (placement.stall != null) {
                freezeVillage(helper.getLevel(), placement.culture, placement.stall);
              }
            }
          }
          boolean allFound = placements.stream().allMatch(placement -> placement.stall != null);
          if (!allFound && helper.getTick() > 300) {
            throw new AssertionError("Village structures did not place");
          }
        })
        .thenExecute(() -> {
          for (VillagePlacement placement : placements) {
            verifyVillageContents(helper, placement);
          }
        })
        .thenSucceed();
  }

  private static final class VillagePlacement {
    final Culture culture;
    final BlockPos request;
    BlockPos stall;

    VillagePlacement(Culture culture, BlockPos request) {
      this.culture = culture;
      this.request = request;
    }
  }

  private static void verifyVillageDefinition(
      GameTestHelper helper, Culture culture, BlockPos request) {
    ServerLevel level = helper.getLevel();
    var structure =
        level
            .registryAccess()
            .registryOrThrow(Registries.STRUCTURE)
            .get(MythicVillages.id(culture.villageStructureId()));
    helper.assertTrue(structure != null, culture + " village structure is not registered");
    Set<String> structureBiomes = new HashSet<>();
    for (var holder : structure.biomes()) {
      holder.unwrapKey().ifPresent(key -> structureBiomes.add(key.location().toString()));
    }
    for (String biome : expectedBiomeIds(culture)) {
      helper.assertTrue(
          structureBiomes.contains(biome),
          culture + " village structure is not registered for biome " + biome);
    }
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
          template.getSize().getX() == 31
              && template.getSize().getY() >= 12
              && template.getSize().getZ() == 31,
          culture + " village template " + name + " has an unexpected size " + template.getSize());
    }
  }

  private static void placeVillage(GameTestHelper helper, VillagePlacement placement) {
    ServerLevel level = helper.getLevel();
    BlockPos request = placement.request;
    loadChunks(level, request, 4);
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
                + placement.culture.villageStructureId()
                + " "
                + request.getX()
                + " "
                + request.getY()
                + " "
                + request.getZ());
  }

  private static void freezeVillage(ServerLevel level, Culture culture, BlockPos origin) {
    AABB box = new AABB(origin).expandTowards(31.0, 18.0, 31.0).inflate(40.0, 8.0, 40.0);
    for (AbstractMythicCreature creature :
        level.getEntitiesOfClass(AbstractMythicCreature.class, box)) {
      if (creature.culture() == culture) {
        creature.setNoAi(true);
        creature.setDeltaMovement(0.0, 0.0, 0.0);
      }
    }
  }

  private static void verifyVillageContents(GameTestHelper helper, VillagePlacement placement) {
    ServerLevel level = helper.getLevel();
    Culture culture = placement.culture;
    BlockPos stall = placement.stall;
    helper.assertTrue(stall != null, culture + " village structure did not generate");
    helper.assertTrue(
        level.getBlockState(stall).is(ModBlocks.stall(culture)),
        culture + " village has no culture stall at its market place");
    helper.assertTrue(
        !level.getBlockState(stall.below()).isAir(), culture + " stall has no ground");

    Block signature =
        switch (culture) {
          case HELLENIC -> Blocks.QUARTZ_PILLAR;
          case NORSE -> Blocks.MOSS_BLOCK;
          case EGYPTIAN -> Blocks.MUD_BRICKS;
          case JAPANESE -> Blocks.DEEPSLATE_TILES;
        };
    int signatureBlocks = 0;
    for (int x = -48; x <= 48; x++) {
      for (int z = -48; z <= 48; z++) {
        for (int y = -10; y <= 14; y++) {
          if (level.getBlockState(stall.offset(x, y, z)).is(signature)) {
            signatureBlocks++;
          }
        }
      }
    }
    helper.assertTrue(
        signatureBlocks >= 20,
        culture + " start layout has too few " + signature + " blocks: " + signatureBlocks);

    Block path =
        switch (culture) {
          case HELLENIC -> Blocks.STONE_BRICKS;
          case NORSE -> Blocks.STONE_BRICKS;
          case EGYPTIAN -> Blocks.SANDSTONE;
          case JAPANESE -> Blocks.GRAVEL;
        };
    int pathBlocks = 0;
    for (int x = -48; x <= 48; x++) {
      for (int z = -48; z <= 48; z++) {
        for (int y = -4; y <= 8; y++) {
          if (level.getBlockState(stall.offset(x, y, z)).is(path)) {
            pathBlocks++;
          }
        }
      }
    }
    helper.assertTrue(
        pathBlocks > 80, culture + " generated village has too few path blocks: " + pathBlocks);

    AABB box = new AABB(stall).inflate(64.0, 20.0, 64.0);
    List<Villager> villagers = level.getEntitiesOfClass(Villager.class, box);
    long cultureVillagers =
        villagers.stream()
            .filter(villager ->
                villager.getVillagerData().getProfession() == ModProfessions.profession(culture))
            .count();
    helper.assertTrue(
        cultureVillagers >= 3,
        culture + " village should have three merchants, found " + cultureVillagers);
    List<AbstractMythicCreature> creatures =
        level.getEntitiesOfClass(AbstractMythicCreature.class, box);
    List<AbstractMythicCreature> cultureCreatures =
        creatures.stream().filter(creature -> creature.culture() == culture).toList();
    helper.assertTrue(
        cultureCreatures.size() == 1,
        culture + " village should have one guardian, found " + cultureCreatures.size());
    AbstractMythicCreature guardian = cultureCreatures.getFirst();
    BlockPos guardianPos = guardian.blockPosition();
    double horizontal =
        Math.hypot(guardianPos.getX() - stall.getX(), guardianPos.getZ() - stall.getZ());
    helper.assertTrue(
        horizontal <= 20.0
            && guardianPos.getY() >= stall.getY() - 3
            && guardianPos.getY() <= stall.getY() + 8
            && !level.getBlockState(guardianPos.below()).isAir(),
        culture + " guardian does not stand on its shrine plinth");

    ResourceKey<LootTable> lootKey =
        ResourceKey.create(Registries.LOOT_TABLE, MythicVillages.id("chests/" + culture.id()));
    int chests = 0;
    int minChunkX = (stall.getX() - 64) >> 4;
    int maxChunkX = (stall.getX() + 64) >> 4;
    int minChunkZ = (stall.getZ() - 64) >> 4;
    int maxChunkZ = (stall.getZ() + 64) >> 4;
    for (int cx = minChunkX; cx <= maxChunkX; cx++) {
      for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
        LevelChunk chunk = level.getChunk(cx, cz);
        for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
          if (blockEntity instanceof ChestBlockEntity chest
              && lootKey.equals(chest.getLootTable())) {
            chests++;
          }
        }
      }
    }
    helper.assertTrue(
        chests >= 2, culture + " village should have at least two supply chests, found " + chests);
  }

  private static List<String> expectedBiomeIds(Culture culture) {
    return switch (culture) {
      case HELLENIC ->
          List.of(
              "minecraft:plains",
              "minecraft:sunflower_plains",
              "minecraft:meadow",
              "minecraft:forest");
      case NORSE ->
          List.of(
              "minecraft:taiga",
              "minecraft:old_growth_pine_taiga",
              "minecraft:old_growth_spruce_taiga",
              "minecraft:snowy_plains");
      case EGYPTIAN ->
          List.of(
              "minecraft:desert",
              "minecraft:badlands",
              "minecraft:eroded_badlands",
              "minecraft:savanna");
      case JAPANESE ->
          List.of(
              "minecraft:cherry_grove",
              "minecraft:birch_forest",
              "minecraft:old_growth_birch_forest",
              "minecraft:dark_forest");
    };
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

  private static void loadChunks(ServerLevel level, BlockPos pos, int radius) {
    int chunkX = pos.getX() >> 4;
    int chunkZ = pos.getZ() >> 4;
    for (int dz = -radius; dz <= radius; dz++) {
      for (int dx = -radius; dx <= radius; dx++) {
        level.setChunkForced(chunkX + dx, chunkZ + dz, true);
        level.getChunk(chunkX + dx, chunkZ + dz);
      }
    }
  }

  private static BlockPos findPlacedStall(ServerLevel level, Culture culture, BlockPos request) {
    for (int dx = -64; dx <= 64; dx++) {
      for (int dz = -64; dz <= 64; dz++) {
        for (int dy = -30; dy <= 40; dy++) {
          BlockPos candidate = request.offset(dx, dy, dz);
          if (level.getBlockState(candidate).is(ModBlocks.stall(culture))) {
            return candidate;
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
