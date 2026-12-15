package dev.cjber.mythicvillages.registry;

import dev.cjber.mythicvillages.MythicVillages;
import dev.cjber.mythicvillages.culture.Culture;
import java.util.EnumMap;
import java.util.Map;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;

/** Registers the culture items, stall block items, spawn eggs and creative tab. */
public final class ModItems {
  private static final Map<Culture, CultureItems> ITEMS = new EnumMap<>(Culture.class);

  public record CultureItems(Item currency, Item weapon, Item trophy, SpawnEggItem spawnEgg) {}

  private ModItems() {}

  public static void register() {
    for (Culture culture : Culture.values()) {
      Item currency =
          Registry.register(
              BuiltInRegistries.ITEM,
              MythicVillages.id(culture.currencyItem()),
              new Item(new Item.Properties()));
      Item weapon =
          Registry.register(
              BuiltInRegistries.ITEM,
              MythicVillages.id(culture.weaponItem()),
              culture == Culture.NORSE
                  ? new AxeItem(
                      Tiers.IRON,
                      new Item.Properties()
                          .durability(Tiers.IRON.getUses())
                          .attributes(AxeItem.createAttributes(Tiers.IRON, 5.0f, -3.0f)))
                  : new SwordItem(
                      Tiers.IRON,
                      new Item.Properties()
                          .durability(Tiers.IRON.getUses())
                          .attributes(SwordItem.createAttributes(Tiers.IRON, 3, -2.4f))));
      Item trophy =
          Registry.register(
              BuiltInRegistries.ITEM,
              MythicVillages.id(culture.trophyItem()),
              new Item(new Item.Properties().fireResistant()));
      SpawnEggItem spawnEgg =
          Registry.register(
              BuiltInRegistries.ITEM,
              MythicVillages.id(culture.creatureId() + "_spawn_egg"),
              new SpawnEggItem(
                  ModEntities.creature(culture),
                  spawnEggColor(culture),
                  spawnEggSpot(culture),
                  new Item.Properties()));
      Registry.register(
          BuiltInRegistries.ITEM,
          MythicVillages.id(culture.stallId()),
          new BlockItem(ModBlocks.stall(culture), new Item.Properties()));
      ITEMS.put(culture, new CultureItems(currency, weapon, trophy, spawnEgg));
    }

    CreativeModeTab tab =
        Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            MythicVillages.id("items"),
            FabricItemGroup.builder()
                .title(Component.translatable("itemGroup.mythicvillages"))
                .icon(() -> new ItemStack(currency(Culture.HELLENIC)))
                .displayItems((parameters, output) -> {
                  for (Culture culture : Culture.values()) {
                    output.accept(currency(culture));
                    output.accept(weapon(culture));
                    output.accept(trophy(culture));
                    output.accept(spawnEgg(culture));
                    output.accept(ModBlocks.stall(culture));
                  }
                })
                .build());
    MythicVillages.LOGGER.debug("Registered creative tab {}", tab);
  }

  private static int spawnEggColor(Culture culture) {
    return switch (culture) {
      case HELLENIC -> 0x6E4836;
      case NORSE -> 0x585F6E;
      case EGYPTIAN -> 0xD6B46E;
      case JAPANESE -> 0xE8DED2;
    };
  }

  private static int spawnEggSpot(Culture culture) {
    return switch (culture) {
      case HELLENIC -> 0xE8C45A;
      case NORSE -> 0xCED8E2;
      case EGYPTIAN -> 0x368A7E;
      case JAPANESE -> 0xC44C3E;
    };
  }

  public static CultureItems items(Culture culture) {
    return ITEMS.get(culture);
  }

  public static Item currency(Culture culture) {
    return items(culture).currency();
  }

  public static Item weapon(Culture culture) {
    return items(culture).weapon();
  }

  public static Item trophy(Culture culture) {
    return items(culture).trophy();
  }

  public static SpawnEggItem spawnEgg(Culture culture) {
    return items(culture).spawnEgg();
  }
}
