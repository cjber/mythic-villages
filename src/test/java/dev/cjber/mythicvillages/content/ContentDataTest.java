package dev.cjber.mythicvillages.content;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.cjber.mythicvillages.culture.Culture;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ContentDataTest {
  private static InputStream resource(String path) {
    InputStream stream = ContentDataTest.class.getResourceAsStream(path);
    assertNotNull(stream, "missing resource " + path);
    return stream;
  }

  private static JsonObject json(String path) throws IOException {
    try (InputStream stream = resource(path)) {
      return JsonParser.parseString(new String(stream.readAllBytes(), StandardCharsets.UTF_8))
          .getAsJsonObject();
    }
  }

  @Test
  void everyCultureHasLocalisationModelsAndTextures() throws IOException {
    JsonObject lang = json("/assets/mythicvillages/lang/en_us.json");
    for (Culture culture : Culture.values()) {
      for (String itemId :
          List.of(
              culture.currencyItem(),
              culture.weaponItem(),
              culture.trophyItem(),
              culture.creatureId() + "_spawn_egg")) {
        assertTrue(lang.has("item.mythicvillages." + itemId), "missing name for item " + itemId);
        json("/assets/mythicvillages/models/item/" + itemId + ".json");
        resource("/assets/mythicvillages/textures/item/" + itemId + ".png").close();
      }
      assertTrue(
          lang.has("block.mythicvillages." + culture.stallId()),
          "missing block name for " + culture.stallId());
      assertTrue(
          lang.has("item.mythicvillages." + culture.stallId()),
          "missing item name for " + culture.stallId());
      json("/assets/mythicvillages/blockstates/" + culture.stallId() + ".json");
      json("/assets/mythicvillages/models/block/" + culture.stallId() + ".json");
      json("/assets/mythicvillages/models/item/" + culture.stallId() + ".json");
      resource("/assets/mythicvillages/textures/block/" + culture.stallId() + ".png").close();
      assertTrue(
          lang.has("entity.mythicvillages." + culture.creatureId()),
          "missing creature name for " + culture.creatureId());
      assertTrue(
          lang.has("entity.minecraft.villager." + culture.id()),
          "missing merchant name for " + culture.id());
      resource("/assets/mythicvillages/textures/entity/" + culture.creatureId() + ".png").close();
      resource(
              "/assets/mythicvillages/textures/entity/villager/profession/" + culture.id() + ".png")
          .close();
    }
    assertTrue(lang.has("itemGroup.mythicvillages"), "missing creative tab name");
  }

  @Test
  void everyCultureHasTwoVillageLayoutsInItsTemplatePool() throws IOException {
    for (Culture culture : Culture.values()) {
      JsonObject pool =
          json(
              "/data/mythicvillages/worldgen/template_pool/"
                  + culture.villageStructureId()
                  + "/start.json");
      JsonArray elements = pool.getAsJsonArray("elements");
      assertNotNull(elements, "template pool has no elements");
      assertEquals(2, elements.size(), culture + " should have two village layouts");
      Set<String> locations = new java.util.HashSet<>();
      for (JsonElement element : elements) {
        String location =
            element.getAsJsonObject().getAsJsonObject("element").get("location").getAsString();
        locations.add(location);
        String path = location.substring(location.indexOf(':') + 1);
        try (InputStream stream = resource("/data/mythicvillages/structure/" + path + ".nbt")) {
          byte[] bytes = stream.readAllBytes();
          assertTrue(bytes.length > 100, "empty village template " + path);
          assertEquals(0x1f, bytes[0] & 0xff, "village template is not gzipped: " + path);
          assertEquals(0x8b, bytes[1] & 0xff, "village template is not gzipped: " + path);
        }
      }
      assertEquals(
          Set.of(
              "mythicvillages:" + culture.villageStructureId() + "/start",
              "mythicvillages:" + culture.villageStructureId() + "/variant_2"),
          locations,
          culture + " template pool does not reference both layouts");
    }
  }

  @Test
  void everyCultureHasAChestLootTableAndItemRecipes() throws IOException {
    for (Culture culture : Culture.values()) {
      JsonObject loot = json("/data/mythicvillages/loot_table/chests/" + culture.id() + ".json");
      assertEquals("minecraft:chest", loot.get("type").getAsString());
      JsonArray pools = loot.getAsJsonArray("pools");
      assertTrue(pools != null && !pools.isEmpty(), culture + " has no loot pools");
      JsonArray entries = pools.get(0).getAsJsonObject().getAsJsonArray("entries");
      assertTrue(entries != null && entries.size() >= 4, culture + " loot table is too sparse");
      for (JsonElement entry : entries) {
        String name = entry.getAsJsonObject().get("name").getAsString();
        assertTrue(
            name.startsWith("minecraft:") || name.startsWith("mythicvillages:"),
            "loot entry is not a game item id: " + name);
      }

      JsonObject stallRecipe = json("/data/mythicvillages/recipe/" + culture.stallId() + ".json");
      assertEquals(
          "mythicvillages:" + culture.stallId(),
          stallRecipe.getAsJsonObject("result").get("id").getAsString());

      JsonObject weaponRecipe =
          json("/data/mythicvillages/recipe/" + culture.weaponItem() + ".json");
      assertEquals(
          "mythicvillages:" + culture.weaponItem(),
          weaponRecipe.getAsJsonObject("result").get("id").getAsString());
    }
  }

  @Test
  void advancementPathHasRootGuardiansAndTrophyChallenge() throws IOException {
    JsonObject root = json("/data/mythicvillages/advancement/root.json");
    assertNotNull(root.getAsJsonObject("criteria").get("started"));
    for (Culture culture : Culture.values()) {
      JsonObject guardian =
          json("/data/mythicvillages/advancement/guardians/" + culture.creatureId() + ".json");
      assertEquals("mythicvillages:root", guardian.get("parent").getAsString());
      JsonObject killed = guardian.getAsJsonObject("criteria").getAsJsonObject("killed");
      assertEquals("minecraft:player_killed_entity", killed.get("trigger").getAsString());
      String icon =
          guardian.getAsJsonObject("display").getAsJsonObject("icon").get("id").getAsString();
      assertEquals("mythicvillages:" + culture.trophyItem(), icon);
    }
    JsonObject trophies = json("/data/mythicvillages/advancement/trophies.json");
    assertEquals(4, trophies.getAsJsonObject("criteria").size());
    assertEquals(4, trophies.getAsJsonArray("requirements").size());

    JsonObject lang = json("/assets/mythicvillages/lang/en_us.json");
    assertTrue(lang.has("advancements.mythicvillages.root.title"));
    assertTrue(lang.has("advancements.mythicvillages.trophies.description"));
    for (Culture culture : Culture.values()) {
      String base = "advancements.mythicvillages.guardians." + culture.creatureId();
      assertTrue(lang.has(base + ".title"), "missing advancement title for " + culture);
      assertTrue(lang.has(base + ".description"), "missing advancement text for " + culture);
    }
  }

  @Test
  void villageBiomeTagsMatchTheReadme() throws IOException {
    Map<String, List<String>> expected =
        Map.of(
            "hellenic",
            List.of(
                "minecraft:plains",
                "minecraft:sunflower_plains",
                "minecraft:meadow",
                "minecraft:forest"),
            "norse",
            List.of(
                "minecraft:taiga",
                "minecraft:old_growth_pine_taiga",
                "minecraft:old_growth_spruce_taiga",
                "minecraft:snowy_plains"),
            "egyptian",
            List.of(
                "minecraft:desert",
                "minecraft:badlands",
                "minecraft:eroded_badlands",
                "minecraft:savanna"),
            "japanese",
            List.of(
                "minecraft:cherry_grove",
                "minecraft:birch_forest",
                "minecraft:old_growth_birch_forest",
                "minecraft:dark_forest"));
    for (Map.Entry<String, List<String>> entry : expected.entrySet()) {
      JsonObject tag =
          json(
              "/data/mythicvillages/tags/worldgen/biome/has_structure/"
                  + entry.getKey()
                  + "_village.json");
      Set<String> values = new java.util.HashSet<>();
      for (JsonElement value : tag.getAsJsonArray("values")) {
        values.add(value.getAsString());
      }
      for (String biome : entry.getValue()) {
        assertTrue(values.contains(biome), entry.getKey() + " village tag misses " + biome);
      }
    }
  }

  private static Set<String> tagValues(String path) throws IOException {
    Set<String> values = new java.util.HashSet<>();
    for (JsonElement value : json(path).getAsJsonArray("values")) {
      values.add(value.getAsString());
    }
    return values;
  }

  @Test
  void compatibilityTagsListEveryCultureItemAndGuardian() throws IOException {
    Set<String> coins = new java.util.HashSet<>();
    Set<String> weapons = new java.util.HashSet<>();
    Set<String> trophies = new java.util.HashSet<>();
    Set<String> guardians = new java.util.HashSet<>();
    for (Culture culture : Culture.values()) {
      coins.add("mythicvillages:" + culture.currencyItem());
      weapons.add("mythicvillages:" + culture.weaponItem());
      trophies.add("mythicvillages:" + culture.trophyItem());
      guardians.add("mythicvillages:" + culture.creatureId());
    }
    assertEquals(coins, tagValues("/data/mythicvillages/tags/item/coins.json"));
    assertEquals(weapons, tagValues("/data/mythicvillages/tags/item/weapons.json"));
    assertEquals(trophies, tagValues("/data/mythicvillages/tags/item/trophies.json"));
    assertEquals(guardians, tagValues("/data/mythicvillages/tags/entity_type/guardians.json"));
    Set<String> vanillaMelee = new java.util.HashSet<>();
    vanillaMelee.addAll(tagValues("/data/minecraft/tags/item/swords.json"));
    vanillaMelee.addAll(tagValues("/data/minecraft/tags/item/axes.json"));
    assertEquals(weapons, vanillaMelee);
  }

  @Test
  void villageStructureSetsUseTheConfigurablePlacementAndHaveMapTags() throws IOException {
    JsonObject lang = json("/assets/mythicvillages/lang/en_us.json");
    Set<String> all = new java.util.HashSet<>();
    for (Culture culture : Culture.values()) {
      String village = culture.villageStructureId();
      JsonObject placement =
          json("/data/mythicvillages/worldgen/structure_set/" + village + ".json")
              .getAsJsonObject("placement");
      assertEquals("mythicvillages:culture_spread", placement.get("type").getAsString());
      assertEquals(culture.id(), placement.get("culture").getAsString());
      assertTrue(placement.get("separation").getAsInt() < placement.get("spacing").getAsInt());
      assertEquals(
          Set.of("mythicvillages:" + village),
          tagValues("/data/mythicvillages/tags/worldgen/structure/on_" + village + "_maps.json"));
      assertTrue(lang.has("filled_map.mythicvillages." + village), "map name for " + village);
      all.add("mythicvillages:" + village);
    }
    assertEquals(all, tagValues("/data/mythicvillages/tags/worldgen/structure/villages.json"));
  }
}
