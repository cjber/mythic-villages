package dev.cjber.mythicvillages.registry;

import dev.cjber.mythicvillages.MythicVillages;
import dev.cjber.mythicvillages.config.ModConfig;
import dev.cjber.mythicvillages.culture.Culture;
import dev.cjber.mythicvillages.entity.AbstractMythicCreature;
import dev.cjber.mythicvillages.entity.Fenrir;
import dev.cjber.mythicvillages.entity.Kitsune;
import dev.cjber.mythicvillages.entity.Minotaur;
import dev.cjber.mythicvillages.entity.Sphinx;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/** Registers the four mythic creatures and their attributes. */
public final class ModEntities {
  public static final EntityType<Minotaur> MINOTAUR =
      Registry.register(
          BuiltInRegistries.ENTITY_TYPE,
          MythicVillages.id("minotaur"),
          EntityType.Builder.of(Minotaur::new, MobCategory.MONSTER)
              .sized(1.3f, 2.6f)
              .clientTrackingRange(8)
              .build(MythicVillages.id("minotaur").toString()));

  public static final EntityType<Fenrir> FENRIR =
      Registry.register(
          BuiltInRegistries.ENTITY_TYPE,
          MythicVillages.id("fenrir"),
          EntityType.Builder.of(Fenrir::new, MobCategory.MONSTER)
              .sized(1.3f, 1.7f)
              .fireImmune()
              .clientTrackingRange(8)
              .build(MythicVillages.id("fenrir").toString()));

  public static final EntityType<Sphinx> SPHINX =
      Registry.register(
          BuiltInRegistries.ENTITY_TYPE,
          MythicVillages.id("sphinx"),
          EntityType.Builder.of(Sphinx::new, MobCategory.MONSTER)
              .sized(1.6f, 1.9f)
              .clientTrackingRange(8)
              .build(MythicVillages.id("sphinx").toString()));

  public static final EntityType<Kitsune> KITSUNE =
      Registry.register(
          BuiltInRegistries.ENTITY_TYPE,
          MythicVillages.id("kitsune"),
          EntityType.Builder.of(Kitsune::new, MobCategory.MONSTER)
              .sized(0.9f, 1.2f)
              .fireImmune()
              .clientTrackingRange(8)
              .build(MythicVillages.id("kitsune").toString()));

  private ModEntities() {}

  public static void register() {
    ModConfig config = MythicVillages.config();
    FabricDefaultAttributeRegistry.register(MINOTAUR, Minotaur.createAttributes(config));
    FabricDefaultAttributeRegistry.register(FENRIR, Fenrir.createAttributes(config));
    FabricDefaultAttributeRegistry.register(SPHINX, Sphinx.createAttributes(config));
    FabricDefaultAttributeRegistry.register(KITSUNE, Kitsune.createAttributes(config));
  }

  public static EntityType<? extends AbstractMythicCreature> creature(Culture culture) {
    return switch (culture) {
      case HELLENIC -> MINOTAUR;
      case NORSE -> FENRIR;
      case EGYPTIAN -> SPHINX;
      case JAPANESE -> KITSUNE;
    };
  }
}
