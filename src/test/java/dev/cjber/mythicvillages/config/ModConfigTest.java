package dev.cjber.mythicvillages.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.cjber.mythicvillages.culture.Culture;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ModConfigTest {
  @Test
  void defaultsGiveTheDocumentedBaseStats() {
    ModConfig config = ModConfig.defaults();
    assertEquals(1.0, config.guardianHealthMultiplier());
    assertEquals(1.0, config.guardianDamageMultiplier());
    assertEquals(0.6, config.coinDropChance());
    assertEquals(60.0f, config.scaledHealth(60.0f));
    assertEquals(8.0, config.scaledDamage(8.0));
  }

  @Test
  void parsesConfiguredValues() {
    JsonObject json =
        JsonParser.parseString(
                "{\"guardianHealthMultiplier\":2.0,\"guardianDamageMultiplier\":1.5,\"coinDropChance\":0.25}")
            .getAsJsonObject();
    ModConfig config = ModConfig.fromJson(json);
    assertEquals(2.0, config.guardianHealthMultiplier());
    assertEquals(1.5, config.guardianDamageMultiplier());
    assertEquals(0.25, config.coinDropChance());
    assertEquals(120.0f, config.scaledHealth(60.0f));
    assertEquals(12.0, config.scaledDamage(8.0));
  }

  @Test
  void clampsOutOfRangeValuesAndIgnoresWrongTypes() {
    JsonObject json =
        JsonParser.parseString(
                "{\"guardianHealthMultiplier\":99.0,\"guardianDamageMultiplier\":0.0,\"coinDropChance\":-1.0}")
            .getAsJsonObject();
    ModConfig config = ModConfig.fromJson(json);
    assertEquals(ModConfig.HEALTH_MAX, config.guardianHealthMultiplier());
    assertEquals(ModConfig.DAMAGE_MIN, config.guardianDamageMultiplier());
    assertEquals(0.0, config.coinDropChance());

    JsonObject wrongTypes =
        JsonParser.parseString(
                "{\"guardianHealthMultiplier\":\"high\",\"guardianDamageMultiplier\":true,\"coinDropChance\":null}")
            .getAsJsonObject();
    ModConfig fallback = ModConfig.fromJson(wrongTypes);
    assertEquals(ModConfig.DEFAULT_HEALTH_MULTIPLIER, fallback.guardianHealthMultiplier());
    assertEquals(ModConfig.DEFAULT_DAMAGE_MULTIPLIER, fallback.guardianDamageMultiplier());
    assertEquals(ModConfig.DEFAULT_COIN_DROP_CHANCE, fallback.coinDropChance());
  }

  @Test
  void loadWritesDefaultsThenRoundTrips(@TempDir Path directory) throws IOException {
    Path path = directory.resolve("config").resolve("mythicvillages.json");
    ModConfig created = ModConfig.load(path);
    assertTrue(Files.exists(path), "first load should write the default config file");
    assertEquals(ModConfig.DEFAULT_HEALTH_MULTIPLIER, created.guardianHealthMultiplier());

    String edited =
        Files.readString(path)
            .replace("\"guardianHealthMultiplier\": 1.0", "\"guardianHealthMultiplier\": 2.0");
    Files.writeString(path, edited);
    ModConfig loaded = ModConfig.load(path);
    assertEquals(2.0, loaded.guardianHealthMultiplier());
    assertEquals(ModConfig.DEFAULT_DAMAGE_MULTIPLIER, loaded.guardianDamageMultiplier());
  }

  @Test
  void brokenFileFallsBackToDefaults(@TempDir Path directory) throws IOException {
    Path path = directory.resolve("mythicvillages.json");
    Files.writeString(path, "{ not json");
    ModConfig config = ModConfig.load(path);
    assertEquals(ModConfig.DEFAULT_HEALTH_MULTIPLIER, config.guardianHealthMultiplier());
    assertEquals(ModConfig.DEFAULT_DAMAGE_MULTIPLIER, config.guardianDamageMultiplier());
    assertEquals(ModConfig.DEFAULT_COIN_DROP_CHANCE, config.coinDropChance());
  }

  @Test
  void newSettingsHaveDocumentedDefaults() {
    ModConfig config = ModConfig.defaults();
    assertEquals(1.0, config.villageSpacingMultiplier());
    assertEquals(24, config.guardianLeashRadius());
    assertTrue(config.guardianBossBar());
    for (Culture culture : Culture.values()) {
      assertTrue(config.cultureEnabled(culture));
    }
  }

  @Test
  void parsesSpacingLeashBossBarAndCultureSwitches() {
    JsonObject json =
        JsonParser.parseString(
                "{\"villageSpacingMultiplier\":2.0,\"guardianLeashRadius\":40,"
                    + "\"guardianBossBar\":false,\"cultures\":{\"norse\":false,\"japanese\":true}}")
            .getAsJsonObject();
    ModConfig config = ModConfig.fromJson(json);
    assertEquals(2.0, config.villageSpacingMultiplier());
    assertEquals(40, config.guardianLeashRadius());
    assertFalse(config.guardianBossBar());
    assertFalse(config.cultureEnabled(Culture.NORSE));
    assertTrue(config.cultureEnabled(Culture.JAPANESE));
    assertTrue(config.cultureEnabled(Culture.HELLENIC));
  }

  @Test
  void clampsSpacingAndLeashAndIgnoresBadCultureEntries() {
    JsonObject json =
        JsonParser.parseString(
                "{\"villageSpacingMultiplier\":99,\"guardianLeashRadius\":1,"
                    + "\"cultures\":{\"atlantean\":false,\"egyptian\":\"no\"}}")
            .getAsJsonObject();
    ModConfig config = ModConfig.fromJson(json);
    assertEquals(ModConfig.SPACING_MAX, config.villageSpacingMultiplier());
    assertEquals(ModConfig.LEASH_MIN, config.guardianLeashRadius());
    for (Culture culture : Culture.values()) {
      assertTrue(config.cultureEnabled(culture));
    }
  }

  @Test
  void scalesSpacingAndKeepsSeparationBelowIt() {
    ModConfig wide =
        ModConfig.fromJson(
            JsonParser.parseString("{\"villageSpacingMultiplier\":2.0}").getAsJsonObject());
    assertEquals(64, wide.scaledSpacing(32));
    assertEquals(24, wide.scaledSeparation(12, 64));
    ModConfig tight =
        ModConfig.fromJson(
            JsonParser.parseString("{\"villageSpacingMultiplier\":0.5}").getAsJsonObject());
    assertEquals(16, tight.scaledSpacing(32));
    assertEquals(6, tight.scaledSeparation(12, 16));
    assertEquals(32, ModConfig.defaults().scaledSpacing(32));
    assertEquals(12, ModConfig.defaults().scaledSeparation(12, 32));
    assertEquals(2, tight.scaledSpacing(2));
    assertEquals(1, tight.scaledSeparation(12, 2));
  }

  @Test
  void roundTripsTheNewSettings(@TempDir Path dir) throws IOException {
    Path file = dir.resolve("mythicvillages.json");
    Files.writeString(file, "{\"guardianLeashRadius\":50,\"cultures\":{\"egyptian\":false}}");
    ModConfig loaded = ModConfig.load(file);
    assertEquals(50, loaded.guardianLeashRadius());
    JsonObject rewritten = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
    ModConfig again = ModConfig.fromJson(rewritten);
    assertEquals(50, again.guardianLeashRadius());
    assertFalse(again.cultureEnabled(Culture.EGYPTIAN));
  }
}
