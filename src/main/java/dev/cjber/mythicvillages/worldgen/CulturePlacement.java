package dev.cjber.mythicvillages.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.cjber.mythicvillages.MythicVillages;
import dev.cjber.mythicvillages.culture.Culture;
import java.util.Optional;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;

/**
 * Random-spread placement for one culture's village. It reads the spacing multiplier and the
 * per-culture switch from the mod config, so a pack can thin out or turn off a culture without
 * editing the data pack. It stays a random-spread placement so that /locate and explorer maps keep
 * finding villages.
 */
public final class CulturePlacement extends RandomSpreadStructurePlacement {
  private static final Codec<Culture> CULTURE_CODEC =
      Codec.STRING.comapFlatMap(
          id -> {
            Culture culture = Culture.byId(id);
            return culture == null
                ? DataResult.error(() -> "Unknown culture " + id)
                : DataResult.success(culture);
          },
          Culture::id);

  public static final MapCodec<CulturePlacement> CODEC =
      RecordCodecBuilder.mapCodec(instance ->
          instance
              .group(
                  CULTURE_CODEC.fieldOf("culture").forGetter(CulturePlacement::culture),
                  Codec.intRange(2, 4096)
                      .fieldOf("spacing")
                      .forGetter(CulturePlacement::baseSpacing),
                  Codec.intRange(0, 4095)
                      .fieldOf("separation")
                      .forGetter(CulturePlacement::baseSeparation),
                  Codec.INT.fieldOf("salt").forGetter(CulturePlacement::baseSalt))
              .apply(instance, CulturePlacement::create));

  public static final StructurePlacementType<CulturePlacement> TYPE = () -> CODEC;

  private final Culture culture;
  private final int baseSpacing;
  private final int baseSeparation;
  private final int baseSalt;

  private CulturePlacement(
      Culture culture,
      int baseSpacing,
      int baseSeparation,
      int baseSalt,
      int spacing,
      int separation) {
    super(
        Vec3i.ZERO,
        StructurePlacement.FrequencyReductionMethod.DEFAULT,
        1.0f,
        baseSalt,
        Optional.empty(),
        spacing,
        separation,
        RandomSpreadType.LINEAR);
    this.culture = culture;
    this.baseSpacing = baseSpacing;
    this.baseSeparation = baseSeparation;
    this.baseSalt = baseSalt;
  }

  private static CulturePlacement create(Culture culture, int spacing, int separation, int salt) {
    int scaledSpacing = MythicVillages.config().scaledSpacing(spacing);
    int scaledSeparation = MythicVillages.config().scaledSeparation(separation, scaledSpacing);
    return new CulturePlacement(
        culture, spacing, separation, salt, scaledSpacing, scaledSeparation);
  }

  public Culture culture() {
    return culture;
  }

  private int baseSpacing() {
    return baseSpacing;
  }

  private int baseSeparation() {
    return baseSeparation;
  }

  private int baseSalt() {
    return baseSalt;
  }

  @Override
  protected boolean isPlacementChunk(ChunkGeneratorStructureState state, int chunkX, int chunkZ) {
    return MythicVillages.config().cultureEnabled(culture)
        && super.isPlacementChunk(state, chunkX, chunkZ);
  }

  @Override
  public StructurePlacementType<?> type() {
    return TYPE;
  }
}
