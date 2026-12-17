package dev.cjber.mythicvillages.trade;

import dev.cjber.mythicvillages.MythicVillages;
import dev.cjber.mythicvillages.culture.Culture;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

/** Sells an explorer map to the nearest village of one culture for emeralds and a compass. */
public final class CultureMapTrade implements VillagerTrades.ItemListing {
  public static final int SEARCH_RADIUS = 100;
  private static final int EMERALD_COST = 10;
  private static final int MAX_USES = 12;
  private static final int VILLAGER_XP = 5;

  private final Culture destination;

  public CultureMapTrade(Culture destination) {
    this.destination = destination;
  }

  public static TagKey<Structure> mapTag(Culture culture) {
    return TagKey.create(
        Registries.STRUCTURE, MythicVillages.id("on_" + culture.villageStructureId() + "_maps"));
  }

  /** The culture a merchant of this culture points players to: the next one in the ring. */
  public static Culture neighbour(Culture culture) {
    Culture[] all = Culture.values();
    return all[(culture.ordinal() + 1) % all.length];
  }

  @Override
  public MerchantOffer getOffer(Entity trader, RandomSource random) {
    if (!(trader.level() instanceof ServerLevel level)) {
      return null;
    }
    BlockPos target =
        level.findNearestMapStructure(
            mapTag(destination), trader.blockPosition(), SEARCH_RADIUS, true);
    return target == null ? null : buildOffer(level, destination, target);
  }

  /** The offer for a map that points at {@code target}. */
  public static MerchantOffer buildOffer(ServerLevel level, Culture destination, BlockPos target) {
    ItemStack map = MapItem.create(level, target.getX(), target.getZ(), (byte) 2, true, true);
    MapItem.renderBiomePreviewMap(level, map);
    MapItemSavedData.addTargetDecoration(map, target, "+", MapDecorationTypes.RED_X);
    map.set(
        DataComponents.ITEM_NAME,
        Component.translatable("filled_map.mythicvillages." + destination.villageStructureId()));
    return new MerchantOffer(
        new ItemCost(Items.EMERALD, EMERALD_COST),
        Optional.of(new ItemCost(Items.COMPASS)),
        map,
        MAX_USES,
        VILLAGER_XP,
        0.2f);
  }
}
