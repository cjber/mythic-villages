package dev.cjber.mythicvillages.config;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import dev.cjber.mythicvillages.MythicVillages;
import dev.cjber.mythicvillages.culture.Culture;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.Set;

/** Tunable settings from config/mythicvillages.json. Values outside their range are clamped. */
public final class ModConfig {
  public static final double HEALTH_MIN = 0.25;
  public static final double HEALTH_MAX = 4.0;
  public static final double DAMAGE_MIN = 0.25;
  public static final double DAMAGE_MAX = 4.0;
  public static final double SPACING_MIN = 0.5;
  public static final double SPACING_MAX = 4.0;
  public static final int LEASH_MIN = 8;
  public static final int LEASH_MAX = 64;
  public static final double DEFAULT_HEALTH_MULTIPLIER = 1.0;
  public static final double DEFAULT_DAMAGE_MULTIPLIER = 1.0;
  public static final double DEFAULT_COIN_DROP_CHANCE = 0.6;
  public static final double DEFAULT_SPACING_MULTIPLIER = 1.0;
  public static final int DEFAULT_LEASH_RADIUS = 24;
  public static final boolean DEFAULT_BOSS_BAR = true;
  private static final String HEALTH_KEY = "guardianHealthMultiplier";
  private static final String DAMAGE_KEY = "guardianDamageMultiplier";
  private static final String COIN_DROP_KEY = "coinDropChance";
  private static final String SPACING_KEY = "villageSpacingMultiplier";
  private static final String LEASH_KEY = "guardianLeashRadius";
  private static final String BOSS_BAR_KEY = "guardianBossBar";
  private static final String CULTURES_KEY = "cultures";

  private final double guardianHealthMultiplier;
  private final double guardianDamageMultiplier;
  private final double coinDropChance;
  private final double villageSpacingMultiplier;
  private final int guardianLeashRadius;
  private final boolean guardianBossBar;
  private final Set<Culture> enabledCultures;

  public ModConfig(
      double guardianHealthMultiplier,
      double guardianDamageMultiplier,
      double coinDropChance,
      double villageSpacingMultiplier,
      int guardianLeashRadius,
      boolean guardianBossBar,
      Set<Culture> enabledCultures) {
    this.guardianHealthMultiplier =
        clamp(guardianHealthMultiplier, HEALTH_MIN, HEALTH_MAX, DEFAULT_HEALTH_MULTIPLIER);
    this.guardianDamageMultiplier =
        clamp(guardianDamageMultiplier, DAMAGE_MIN, DAMAGE_MAX, DEFAULT_DAMAGE_MULTIPLIER);
    this.coinDropChance = clamp(coinDropChance, 0.0, 1.0, DEFAULT_COIN_DROP_CHANCE);
    this.villageSpacingMultiplier =
        clamp(villageSpacingMultiplier, SPACING_MIN, SPACING_MAX, DEFAULT_SPACING_MULTIPLIER);
    this.guardianLeashRadius = Math.max(LEASH_MIN, Math.min(LEASH_MAX, guardianLeashRadius));
    this.guardianBossBar = guardianBossBar;
    this.enabledCultures =
        enabledCultures.isEmpty() ? EnumSet.noneOf(Culture.class) : EnumSet.copyOf(enabledCultures);
  }

  public static ModConfig defaults() {
    return new ModConfig(
        DEFAULT_HEALTH_MULTIPLIER,
        DEFAULT_DAMAGE_MULTIPLIER,
        DEFAULT_COIN_DROP_CHANCE,
        DEFAULT_SPACING_MULTIPLIER,
        DEFAULT_LEASH_RADIUS,
        DEFAULT_BOSS_BAR,
        EnumSet.allOf(Culture.class));
  }

  /** Reads the settings from a JSON object, using defaults for missing or invalid fields. */
  public static ModConfig fromJson(JsonObject json) {
    Set<Culture> enabled = EnumSet.allOf(Culture.class);
    JsonElement cultures = json.get(CULTURES_KEY);
    if (cultures != null && cultures.isJsonObject()) {
      for (Culture culture : Culture.values()) {
        JsonElement flag = cultures.getAsJsonObject().get(culture.id());
        if (flag != null
            && flag.isJsonPrimitive()
            && flag.getAsJsonPrimitive().isBoolean()
            && !flag.getAsBoolean()) {
          enabled.remove(culture);
        }
      }
    }
    JsonElement bossBar = json.get(BOSS_BAR_KEY);
    boolean showBossBar =
        bossBar != null && bossBar.isJsonPrimitive() && bossBar.getAsJsonPrimitive().isBoolean()
            ? bossBar.getAsBoolean()
            : DEFAULT_BOSS_BAR;
    return new ModConfig(
        readNumber(json, HEALTH_KEY, DEFAULT_HEALTH_MULTIPLIER, HEALTH_MIN, HEALTH_MAX),
        readNumber(json, DAMAGE_KEY, DEFAULT_DAMAGE_MULTIPLIER, DAMAGE_MIN, DAMAGE_MAX),
        readNumber(json, COIN_DROP_KEY, DEFAULT_COIN_DROP_CHANCE, 0.0, 1.0),
        readNumber(json, SPACING_KEY, DEFAULT_SPACING_MULTIPLIER, SPACING_MIN, SPACING_MAX),
        (int) Math.round(readNumber(json, LEASH_KEY, DEFAULT_LEASH_RADIUS, LEASH_MIN, LEASH_MAX)),
        showBossBar,
        enabled);
  }

  public static ModConfig load(Path path) {
    if (Files.exists(path)) {
      try {
        String text = Files.readString(path, StandardCharsets.UTF_8);
        JsonElement root = JsonParser.parseString(text);
        if (root.isJsonObject()) {
          return fromJson(root.getAsJsonObject());
        }
        MythicVillages.LOGGER.warn("Config {} is not a JSON object; using defaults", path);
      } catch (IOException | JsonParseException | IllegalStateException exception) {
        MythicVillages.LOGGER.warn("Could not read config {}; using defaults", path, exception);
      }
      return defaults();
    }
    ModConfig config = defaults();
    try {
      config.save(path);
    } catch (IOException exception) {
      MythicVillages.LOGGER.warn("Could not write default config {}", path, exception);
    }
    return config;
  }

  public void save(Path path) throws IOException {
    Path parent = path.getParent();
    if (parent != null) {
      Files.createDirectories(parent);
    }
    String json = new GsonBuilder().setPrettyPrinting().create().toJson(toJson()) + "\n";
    Files.writeString(path, json, StandardCharsets.UTF_8);
  }

  public JsonObject toJson() {
    JsonObject json = new JsonObject();
    json.addProperty(HEALTH_KEY, guardianHealthMultiplier);
    json.addProperty(DAMAGE_KEY, guardianDamageMultiplier);
    json.addProperty(COIN_DROP_KEY, coinDropChance);
    json.addProperty(SPACING_KEY, villageSpacingMultiplier);
    json.addProperty(LEASH_KEY, guardianLeashRadius);
    json.addProperty(BOSS_BAR_KEY, guardianBossBar);
    JsonObject cultures = new JsonObject();
    for (Culture culture : Culture.values()) {
      cultures.addProperty(culture.id(), enabledCultures.contains(culture));
    }
    json.add(CULTURES_KEY, cultures);
    return json;
  }

  public double guardianHealthMultiplier() {
    return guardianHealthMultiplier;
  }

  public double guardianDamageMultiplier() {
    return guardianDamageMultiplier;
  }

  public double coinDropChance() {
    return coinDropChance;
  }

  public double villageSpacingMultiplier() {
    return villageSpacingMultiplier;
  }

  public int guardianLeashRadius() {
    return guardianLeashRadius;
  }

  public boolean guardianBossBar() {
    return guardianBossBar;
  }

  public boolean cultureEnabled(Culture culture) {
    return enabledCultures.contains(culture);
  }

  public float scaledHealth(float base) {
    return (float) (base * guardianHealthMultiplier);
  }

  public double scaledDamage(double base) {
    return base * guardianDamageMultiplier;
  }

  /** The distance between village cells in chunks after applying the spacing multiplier. */
  public int scaledSpacing(int baseSpacing) {
    return Math.max(2, (int) Math.round(baseSpacing * villageSpacingMultiplier));
  }

  /** The minimum gap between villages in chunks, always smaller than the scaled spacing. */
  public int scaledSeparation(int baseSeparation, int scaledSpacing) {
    int scaled = (int) Math.round(baseSeparation * villageSpacingMultiplier);
    return Math.max(0, Math.min(scaled, scaledSpacing - 1));
  }

  private static double readNumber(
      JsonObject json, String key, double fallback, double min, double max) {
    JsonElement element = json.get(key);
    if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
      return fallback;
    }
    try {
      double value = element.getAsDouble();
      if (!Double.isFinite(value)) {
        return fallback;
      }
      return Math.max(min, Math.min(max, value));
    } catch (NumberFormatException exception) {
      return fallback;
    }
  }

  private static double clamp(double value, double min, double max, double fallback) {
    if (!Double.isFinite(value)) {
      return fallback;
    }
    return Math.max(min, Math.min(max, value));
  }
}
