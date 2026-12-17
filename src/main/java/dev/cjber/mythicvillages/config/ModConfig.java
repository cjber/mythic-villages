package dev.cjber.mythicvillages.config;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import dev.cjber.mythicvillages.MythicVillages;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Tunable settings from config/mythicvillages.json. Values outside their range are clamped. */
public final class ModConfig {
  public static final double HEALTH_MIN = 0.25;
  public static final double HEALTH_MAX = 4.0;
  public static final double DAMAGE_MIN = 0.25;
  public static final double DAMAGE_MAX = 4.0;
  public static final double DEFAULT_HEALTH_MULTIPLIER = 1.0;
  public static final double DEFAULT_DAMAGE_MULTIPLIER = 1.0;
  public static final double DEFAULT_COIN_DROP_CHANCE = 0.6;
  private static final String HEALTH_KEY = "guardianHealthMultiplier";
  private static final String DAMAGE_KEY = "guardianDamageMultiplier";
  private static final String COIN_DROP_KEY = "coinDropChance";

  private final double guardianHealthMultiplier;
  private final double guardianDamageMultiplier;
  private final double coinDropChance;

  public ModConfig(
      double guardianHealthMultiplier, double guardianDamageMultiplier, double coinDropChance) {
    this.guardianHealthMultiplier =
        clamp(guardianHealthMultiplier, HEALTH_MIN, HEALTH_MAX, DEFAULT_HEALTH_MULTIPLIER);
    this.guardianDamageMultiplier =
        clamp(guardianDamageMultiplier, DAMAGE_MIN, DAMAGE_MAX, DEFAULT_DAMAGE_MULTIPLIER);
    this.coinDropChance = clamp(coinDropChance, 0.0, 1.0, DEFAULT_COIN_DROP_CHANCE);
  }

  public static ModConfig defaults() {
    return new ModConfig(
        DEFAULT_HEALTH_MULTIPLIER, DEFAULT_DAMAGE_MULTIPLIER, DEFAULT_COIN_DROP_CHANCE);
  }

  /** Reads the settings from a JSON object, using defaults for missing or invalid fields. */
  public static ModConfig fromJson(JsonObject json) {
    return new ModConfig(
        readNumber(json, HEALTH_KEY, DEFAULT_HEALTH_MULTIPLIER, HEALTH_MIN, HEALTH_MAX),
        readNumber(json, DAMAGE_KEY, DEFAULT_DAMAGE_MULTIPLIER, DAMAGE_MIN, DAMAGE_MAX),
        readNumber(json, COIN_DROP_KEY, DEFAULT_COIN_DROP_CHANCE, 0.0, 1.0));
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

  public float scaledHealth(float base) {
    return (float) (base * guardianHealthMultiplier);
  }

  public double scaledDamage(double base) {
    return base * guardianDamageMultiplier;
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
