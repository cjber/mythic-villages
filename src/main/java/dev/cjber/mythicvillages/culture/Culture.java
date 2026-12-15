package dev.cjber.mythicvillages.culture;

import dev.cjber.mythicvillages.MythicVillages;
import net.minecraft.resources.ResourceLocation;

/** One real-world inspired culture: its village, merchant, items and mythic creature. */
public enum Culture {
  HELLENIC("hellenic", "Hellenic", "drachma", "hoplite_spear", "minotaur_horn", "minotaur"),
  NORSE("norse", "Norse", "silver_arm_ring", "bearded_axe", "fenrir_fang", "fenrir"),
  EGYPTIAN("egyptian", "Egyptian", "scarab_talisman", "khopesh", "sphinx_riddle_stone", "sphinx"),
  JAPANESE("japanese", "Japanese", "koban", "katana", "kitsune_tail", "kitsune");

  private final String id;
  private final String displayName;
  private final String currencyItem;
  private final String weaponItem;
  private final String trophyItem;
  private final String creatureId;

  Culture(
      String id,
      String displayName,
      String currencyItem,
      String weaponItem,
      String trophyItem,
      String creatureId) {
    this.id = id;
    this.displayName = displayName;
    this.currencyItem = currencyItem;
    this.weaponItem = weaponItem;
    this.trophyItem = trophyItem;
    this.creatureId = creatureId;
  }

  public String id() {
    return id;
  }

  public String displayName() {
    return displayName;
  }

  public String currencyItem() {
    return currencyItem;
  }

  public String weaponItem() {
    return weaponItem;
  }

  public String trophyItem() {
    return trophyItem;
  }

  public String creatureId() {
    return creatureId;
  }

  public String stallId() {
    return id + "_stall";
  }

  public String villageStructureId() {
    return id + "_village";
  }

  public ResourceLocation itemId(String path) {
    return MythicVillages.id(path);
  }
}
