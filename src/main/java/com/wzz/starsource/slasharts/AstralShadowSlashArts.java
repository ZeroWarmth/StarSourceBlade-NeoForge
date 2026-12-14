/*
 * Decompiled with CFR.
 */
package com.wzz.starsource.slasharts;

import com.wzz.starsource.entity.EntityTrackingStormSwords;
import com.wzz.starsource.init.ModEntities;
import java.util.Optional;
import java.util.Random;
import java.util.function.Function;
import mods.flammpfeil.slashblade.RegistryEvents;
import mods.flammpfeil.slashblade.capability.slashblade.BladeStateAccess;
import mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState;
import mods.flammpfeil.slashblade.entity.EntityStormSwords;
import mods.flammpfeil.slashblade.entity.Projectile;
import mods.flammpfeil.slashblade.slasharts.SlashArts;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class AstralShadowSlashArts extends SlashArts {
  public AstralShadowSlashArts(Function<LivingEntity, ResourceLocation> state) {
    super(state);
  }

  @Override
  public ResourceLocation doArts(SlashArts.ArtsType type, LivingEntity user) {
    Level world = user.level();
    ItemStack stack = user.getMainHandItem();
    int b = new Random().nextInt(2);
    Optional<ISlashBladeState> stateOpt = BladeStateAccess.of(stack);
    stateOpt.ifPresent(
        state -> {
          int cost = 10;
          if (state.getProudSoulCount() >= 10) {
            state.setProudSoulCount(state.getProudSoulCount() - 10);
          } else {
            stack.hurtAndBreak(10, user, EquipmentSlot.MAINHAND);
          }
          if (user instanceof Player) {
            Player player = (Player) user;
            int count = 10 + Math.min(state.getKillCount() / 50, 10);
            if (!world.isClientSide()) {
              for (int i = 0; i < count; ++i) {
                if (b == 0) {
                  float magicDamage = 10.0f;
                  EntityStormSwords entityStormSwords =
                      new EntityStormSwords(
                          (EntityType<? extends Projectile>) RegistryEvents.StormSwords, world);
                  entityStormSwords.setOwner((Entity) player);
                  entityStormSwords.setDamage(magicDamage);
                  Vec3 playerLook = player.getLookAngle();
                  float horizontalSpread = 30.0f;
                  float verticalSpread = 15.0f;
                  float horizontalStep = count > 1 ? horizontalSpread / (float) (count - 1) : 0.0f;
                  float verticalStep = count > 1 ? verticalSpread / (float) (count - 1) : 0.0f;
                  float currentHorizontalAngle =
                      -horizontalSpread / 2.0f + horizontalStep * (float) i;
                  float currentVerticalAngle = -verticalSpread / 2.0f + verticalStep * (float) i;
                  Vec3 direction =
                      AstralShadowSlashArts.calculate3DDirection(
                          playerLook, currentHorizontalAngle, currentVerticalAngle);
                  Vec3 spawnPos = player.position().add(direction.scale(1.5));
                  entityStormSwords.setPos(spawnPos.x, spawnPos.y + 1.0, spawnPos.z);
                  entityStormSwords.setDelay(i * 2);
                  int color = new Random().nextInt();
                  entityStormSwords.setColor(color);
                  entityStormSwords.shoot(direction.x, direction.y, direction.z, 3.0f, 1.0f);
                  world.addFreshEntity((Entity) entityStormSwords);
                  continue;
                }
                AstralShadowSlashArts.createAdvanced3DSwordArray(player, world, count);
              }
              EntityTrackingStormSwords entityStormSwords =
                  new EntityTrackingStormSwords(
                      (EntityType<? extends Projectile>) ModEntities.trackingType(), world);
              entityStormSwords.setOwner((Entity) player);
              entityStormSwords.setDamage(20.0);
              Vec3 spawnPos = player.position();
              entityStormSwords.setPos(spawnPos.x, spawnPos.y + 1.0, spawnPos.z);
              entityStormSwords.doFire();
              world.addFreshEntity((Entity) entityStormSwords);
            }
          }
        });
    return super.doArts(type, user);
  }

  private static void createAdvanced3DSwordArray(Player player, Level world, int count) {
    Vec3 playerLook = player.getLookAngle();
    Vec3 playerPos = player.position().add(0.0, (double) player.getEyeHeight(), 0.0);
    float baseFanAngle = 45.0f;
    float maxFanAngle = 150.0f;
    float fanAngle = Math.min(maxFanAngle, baseFanAngle + (float) count * 3.0f);
    float baseFanRadius = 2.0f;
    float fanRadius = baseFanRadius + Math.min((float) count * 0.15f, 3.0f);
    int layerCount = Math.max(1, count / 12);
    int swordsPerLayer = Math.max(1, count / layerCount);
    for (int i = 0; i < count; ++i) {
      int currentLayer = i / swordsPerLayer;
      int indexInLayer = i % swordsPerLayer;
      int actualSwordsInLayer = Math.min(swordsPerLayer, count - currentLayer * swordsPerLayer);
      float layerAngleOffset = (float) currentLayer * 15.0f;
      float currentFanAngle = fanAngle + (float) currentLayer * 10.0f;
      float angle =
          -currentFanAngle / 2.0f
              + currentFanAngle
                  / (float) Math.max(1, actualSwordsInLayer - 1)
                  * (float) indexInLayer
              + layerAngleOffset;
      Vec3 right = playerLook.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
      float currentRadius = fanRadius + (float) currentLayer * 0.8f;
      Vec3 offsetDir =
          playerLook
              .scale(Math.cos(Math.toRadians(angle)))
              .add(right.scale(Math.sin(Math.toRadians(angle))));
      float verticalOffset =
          (float) Math.sin(Math.toRadians(angle * 2.0f)) * 0.5f + (float) currentLayer * 0.3f;
      Vec3 spawnPos =
          playerPos
              .add(offsetDir.scale((double) currentRadius))
              .add(0.0, (double) verticalOffset, 0.0);
      EntityStormSwords sword =
          new EntityStormSwords(
              (EntityType<? extends Projectile>) RegistryEvents.StormSwords, world);
      sword.setOwner((Entity) player);
      sword.setDamage(10.0);
      sword.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
      sword.setDelay(i * 2);
      int baseColor = 4951039;
      int colorVariation = currentLayer * 0x202020 + indexInLayer * 328965;
      sword.setColor(baseColor + colorVariation);
      Vec3 shootDir = playerLook.add(right.scale(Math.sin(Math.toRadians(angle)) * 0.3));
      sword.shoot(shootDir.x, shootDir.y, shootDir.z, 3.5f, 0.3f);
      world.addFreshEntity((Entity) sword);
    }
  }

  private static Vec3 calculate3DDirection(
      Vec3 baseLook, float horizontalOffset, float verticalOffset) {
    double baseYaw = Math.atan2(baseLook.z, baseLook.x);
    double basePitch = Math.asin(-baseLook.y);
    double newYaw = baseYaw + Math.toRadians(horizontalOffset);
    double newPitch = basePitch + Math.toRadians(verticalOffset);
    newPitch = Math.max(-1.5707963267948966, Math.min(1.5707963267948966, newPitch));
    double x = Math.cos(newPitch) * Math.cos(newYaw);
    double y = -Math.sin(newPitch);
    double z = Math.cos(newPitch) * Math.sin(newYaw);
    return new Vec3(x, y, z).normalize();
  }
}
