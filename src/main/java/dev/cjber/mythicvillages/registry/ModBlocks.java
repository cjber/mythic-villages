package dev.cjber.mythicvillages.registry;

import dev.cjber.mythicvillages.MythicVillages;
import dev.cjber.mythicvillages.culture.Culture;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** The merchant workstation blocks, one per culture. */
public final class ModBlocks {
  private static final Map<Culture, Block> STALLS = new EnumMap<>(Culture.class);

  private ModBlocks() {}

  public static void register() {
    for (Culture culture : Culture.values()) {
      Block block =
          Registry.register(
              BuiltInRegistries.BLOCK,
              MythicVillages.id(culture.stallId()),
              new Block(BlockBehaviour.Properties.of().strength(2.5f).sound(SoundType.WOOD)));
      STALLS.put(culture, block);
    }
  }

  public static Block stall(Culture culture) {
    return STALLS.get(culture);
  }
}
