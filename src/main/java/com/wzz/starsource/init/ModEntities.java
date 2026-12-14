package com.wzz.starsource.init;

import com.wzz.starsource.entity.ArcSword;
import com.wzz.starsource.entity.EntityDyingDimension;
import com.wzz.starsource.entity.EntityMovingDrive;
import com.wzz.starsource.entity.EntitySuperDimension;
import com.wzz.starsource.entity.EntityTrackingStormSwords;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.*;

public class ModEntities {
  public static EntityType<EntityTrackingStormSwords> trackingType() {
    return TRACKING_STORM_SWORDS.get();
  }

  public static final DeferredRegister<EntityType<?>> REGISTRY =
      DeferredRegister.create(Registries.ENTITY_TYPE, (String) "starsource");
  public static final DeferredHolder<EntityType<?>, EntityType<EntityMovingDrive>> MOVING_DRIVE =
      REGISTRY.register(
          "moving_drive",
          () ->
              EntityType.Builder.<EntityMovingDrive>of(
                      EntityMovingDrive::new, (MobCategory) MobCategory.MISC)
                  .sized(0.5f, 0.5f)
                  .clientTrackingRange(4)
                  .updateInterval(20)
                  .build("moving_drive"));
  public static final DeferredHolder<EntityType<?>, EntityType<EntitySuperDimension>>
      SUPER_DIMENSION =
          REGISTRY.register(
              "super_dimension",
              () ->
                  EntityType.Builder.<EntitySuperDimension>of(
                          EntitySuperDimension::new, (MobCategory) MobCategory.MISC)
                      .sized(4.0f, 4.0f)
                      .build("super_dimension"));
  public static final DeferredHolder<EntityType<?>, EntityType<EntityDyingDimension>>
      DYING_DIMENSION =
          REGISTRY.register(
              "dying_dimension",
              () ->
                  EntityType.Builder.<EntityDyingDimension>of(
                          EntityDyingDimension::new, (MobCategory) MobCategory.MISC)
                      .sized(2.0f, 2.0f)
                      .build("dying_dimension"));
  public static final DeferredHolder<EntityType<?>, EntityType<EntityTrackingStormSwords>>
      TRACKING_STORM_SWORDS =
          REGISTRY.register(
              "tracking_storm_swords",
              () ->
                  EntityType.Builder.<EntityTrackingStormSwords>of(
                          EntityTrackingStormSwords::new, (MobCategory) MobCategory.MISC)
                      .sized(0.5f, 0.5f)
                      .clientTrackingRange(4)
                      .updateInterval(20)
                      .build("tracking_storm_swords"));

  public static final DeferredHolder<EntityType<?>, EntityType<ArcSword>> ARC =
      REGISTRY.register(
          "arc_sword",
          () ->
              EntityType.Builder.<ArcSword>of(ArcSword::new, MobCategory.MISC)
                  .sized(.5f, .5f)
                  .clientTrackingRange(4)
                  .updateInterval(20)
                  .noSave()
                  .build("starsource:arc_sword"));

  public static EntityType<ArcSword> arcType() {
    return ARC.get();
  }
}
