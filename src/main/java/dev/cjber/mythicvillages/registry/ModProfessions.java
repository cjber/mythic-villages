package dev.cjber.mythicvillages.registry;

import com.google.common.collect.ImmutableSet;
import dev.cjber.mythicvillages.MythicVillages;
import dev.cjber.mythicvillages.culture.Culture;
import dev.cjber.mythicvillages.trade.CultureMapTrade;
import java.util.EnumMap;
import java.util.Map;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.fabricmc.fabric.api.object.builder.v1.world.poi.PointOfInterestHelper;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;

/** Registers each culture's stall point of interest, merchant profession and trades. */
public final class ModProfessions {
  private static final Map<Culture, VillagerProfession> PROFESSIONS = new EnumMap<>(Culture.class);

  private ModProfessions() {}

  public static void register() {
    for (Culture culture : Culture.values()) {
      PointOfInterestHelper.register(
          MythicVillages.id(culture.stallId()), 1, 1, ModBlocks.stall(culture));
      ResourceKey<PoiType> poiKey =
          ResourceKey.create(
              Registries.POINT_OF_INTEREST_TYPE, MythicVillages.id(culture.stallId()));
      ResourceKey<VillagerProfession> professionKey =
          ResourceKey.create(Registries.VILLAGER_PROFESSION, MythicVillages.id(culture.id()));
      VillagerProfession profession =
          new VillagerProfession(
              culture.id(),
              holder -> holder.is(poiKey),
              holder -> holder.is(poiKey),
              ImmutableSet.of(),
              ImmutableSet.of(),
              SoundEvents.VILLAGER_WORK_CARTOGRAPHER);
      Registry.register(BuiltInRegistries.VILLAGER_PROFESSION, professionKey, profession);
      PROFESSIONS.put(culture, profession);
      registerTrades(culture, profession);
    }
    // Cartographers also chart all four cultures, as their vanilla maps chart other structures.
    TradeOfferHelper.registerVillagerOffers(
        VillagerProfession.CARTOGRAPHER,
        4,
        listings -> {
          for (Culture culture : Culture.values()) {
            listings.add(new CultureMapTrade(culture));
          }
        });
  }

  private static void registerTrades(Culture culture, VillagerProfession profession) {
    Item currency = ModItems.currency(culture);
    Item weapon = ModItems.weapon(culture);
    Item trophy = ModItems.trophy(culture);

    TradeOfferHelper.registerVillagerOffers(
        profession,
        1,
        listings -> {
          // The merchant buys local coin for emeralds and sells the culture's weapon.
          listings.add((trader, random) ->
              new MerchantOffer(
                  new ItemCost(currency, 4), new ItemStack(Items.EMERALD), 16, 2, 0.05f));
          listings.add((trader, random) ->
              new MerchantOffer(
                  new ItemCost(Items.EMERALD, 9), new ItemStack(weapon), 3, 5, 0.05f));
        });
    TradeOfferHelper.registerVillagerOffers(
        profession,
        2,
        listings -> {
          listings.add((trader, random) ->
              new MerchantOffer(
                  new ItemCost(trophy, 1), new ItemStack(Items.EMERALD, 6), 8, 5, 0.05f));
          // A merchant knows the road to the next culture's village.
          listings.add(new CultureMapTrade(CultureMapTrade.neighbour(culture)));
        });
    TradeOfferHelper.registerVillagerOffers(
        profession,
        3,
        listings ->
            listings.add((trader, random) ->
                new MerchantOffer(
                    new ItemCost(Items.EMERALD, 14), new ItemStack(trophy), 2, 10, 0.05f)));
  }

  public static VillagerProfession profession(Culture culture) {
    return PROFESSIONS.get(culture);
  }
}
