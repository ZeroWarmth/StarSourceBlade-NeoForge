/*
 * Decompiled with CFR.
 */
package com.wzz.starsource.util;

import com.wzz.starsource.entity.ArcSword;
import com.wzz.starsource.init.ModEntities;
import java.awt.Color;
import java.util.Random;
import mods.flammpfeil.slashblade.RegistryEvents;
import mods.flammpfeil.slashblade.entity.EntityAbstractSummonedSword;
import mods.flammpfeil.slashblade.entity.EntityStormSwords;
import mods.flammpfeil.slashblade.entity.Projectile;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class StormSwordSpawner {
  public static void createSpiralSwordArray(Player player, Level world, int count) {
    Vec3 playerLook = player.getLookAngle();
    Vec3 playerPos = player.position().add(0.0, (double) player.getEyeHeight(), 0.0);
    Vec3 right = playerLook.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
    Vec3 up = right.cross(playerLook).normalize();
    double baseSpirals = 1.5;
    double maxSpirals = 4.0;
    double spiralTurns = Math.min(maxSpirals, baseSpirals + (double) count * 0.1);
    double baseRadius = 0.8;
    double maxRadiusGrowth = Math.min((double) count * 0.08, 2.5);
    double baseHeight = 0.05;
    double heightIncrement = Math.min(baseHeight + (double) count * 0.005, 0.15);
    double forwardDistance = 1.5 + Math.min((double) count * 0.1, 1.0);
    for (int i = 0; i < count; ++i) {
      double progress = (double) i / (double) count;
      double angle = progress * Math.PI * 2.0 * spiralTurns;
      double radius = baseRadius + progress * maxRadiusGrowth;
      double height = progress * (double) count * heightIncrement;
      double angleNoise = (double) (i % 3 - 1) * 0.1;
      double radiusNoise = (double) (i % 5 - 2) * 0.05;
      Vec3 offset =
          right
              .scale(Math.cos(angle + angleNoise) * (radius + radiusNoise))
              .add(up.scale(Math.sin(angle + angleNoise) * (radius + radiusNoise)))
              .add(playerLook.scale(forwardDistance))
              .add(0.0, height, 0.0);
      Vec3 spawnPos = playerPos.add(offset);
      EntityStormSwords sword =
          new EntityStormSwords(
              (EntityType<? extends Projectile>) RegistryEvents.StormSwords, world);
      sword.setOwner((Entity) player);
      sword.setDamage(10.0);
      sword.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
      sword.setDelay(i * 1);
      float colorProgress = (float) progress;
      int red = (int) (75.0f + colorProgress * 100.0f);
      int green = (int) (139.0f - colorProgress * 80.0f);
      int blue = (int) (255.0f - colorProgress * 100.0f);
      int color = red << 16 | green << 8 | blue;
      sword.setColor(color);
      Vec3 centerDir = playerLook.scale(0.8);
      Vec3 inwardDir = offset.normalize().scale(-0.1);
      Vec3 shootDir = centerDir.add(inwardDir).normalize();
      sword.shoot(shootDir.x, shootDir.y, shootDir.z, 4.0f, 0.2f);
      world.addFreshEntity((Entity) sword);
    }
  }

  private static void createRandomStormSwordField(Player player, Level world, int count) {
    if (world.isClientSide()) {
      return;
    }
    Random random = new Random();
    Vec3 playerPos = player.position();
    for (int i = 0; i < count; ++i) {
      double angle = random.nextDouble() * 6.0 * Math.PI;
      double distance = Math.abs(random.nextGaussian() * 8.0) + 3.0;
      distance = Math.min(distance, 25.0);
      double baseX = Math.sin(angle) * distance;
      double baseZ = Math.cos(angle) * distance;
      double baseY = Math.cos(angle * 0.5) * (distance * 0.3);
      double spreadRange = 8.0;
      double finalX = playerPos.x + baseX + (random.nextDouble() - 0.5) * spreadRange;
      double finalY = playerPos.y + baseY + (random.nextDouble() - 0.5) * spreadRange * 0.5;
      double finalZ = playerPos.z + baseZ + (random.nextDouble() - 0.5) * spreadRange;
      finalY = Math.max(playerPos.y - 5.0, Math.min(playerPos.y + 15.0, finalY));
      EntityStormSwords sword =
          new EntityStormSwords(
              (EntityType<? extends Projectile>) RegistryEvents.StormSwords, world);
      sword.setOwner((Entity) player);
      float baseDamage = 8.0f;
      float distanceMultiplier = Math.max(0.5f, 2.0f - (float) (distance / 15.0));
      sword.setDamage(baseDamage * distanceMultiplier);
      sword.setPos(finalX, finalY, finalZ);
      int baseDelay = 10;
      int randomDelay = random.nextInt(100);
      sword.setDelay(baseDelay + randomDelay);
      int[] preferredColors =
          new int[] {
            0xFF4444, 0x44FF44, 0x4444FF, 0xFFFF44, 0xFF44FF, 0x44FFFF, 0xFF8844, 0x88FF44,
            0x4488FF, 0xFF4488, 0x88FF88, 0xFF8888
          };
      int color = preferredColors[random.nextInt(preferredColors.length)];
      sword.setColor(color);
      Vec3 targetPos =
          playerPos.add(
              (random.nextDouble() - 0.5) * 6.0,
              (random.nextDouble() - 0.5) * 3.0,
              (random.nextDouble() - 0.5) * 6.0);
      Vec3 shootDirection = targetPos.subtract(sword.position()).normalize();
      float baseSpeed = 2.5f;
      float speedVariation = 0.5f + random.nextFloat() * 1.5f;
      float finalSpeed = baseSpeed * speedVariation;
      sword.shoot(shootDirection.x, shootDirection.y, shootDirection.z, finalSpeed, 0.8f);
      world.addFreshEntity((Entity) sword);
    }
  }

  private static void createChaoticStormSwordField(Player player, Level world, int count) {
    if (world.isClientSide()) {
      return;
    }
    Random random = new Random();
    Vec3 playerPos = player.position();
    for (int i = 0; i < count; ++i) {
      double phi = random.nextDouble() * 2.0 * Math.PI;
      double theta = Math.acos(1.0 - 2.0 * random.nextDouble());
      double radius = 5.0 + random.nextDouble() * 20.0;
      double x = playerPos.x + radius * Math.sin(theta) * Math.cos(phi);
      double y = playerPos.y + radius * Math.cos(theta);
      double z = playerPos.z + radius * Math.sin(theta) * Math.sin(phi);
      x += random.nextGaussian() * 3.0;
      y += random.nextGaussian() * 2.0;
      y = Math.max(playerPos.y - 10.0, Math.min(playerPos.y + 20.0, y));
      EntityStormSwords sword =
          new EntityStormSwords(
              (EntityType<? extends Projectile>) RegistryEvents.StormSwords, world);
      sword.setOwner((Entity) player);
      sword.setDamage(6.0f + random.nextFloat() * 8.0f);
      sword.setPos(x, y, z += random.nextGaussian() * 3.0);
      sword.setDelay(random.nextInt(200));
      int color =
          Color.HSBtoRGB(
              random.nextFloat(),
              0.7f + random.nextFloat() * 0.3f,
              0.8f + random.nextFloat() * 0.2f);
      sword.setColor(color);
      Vec3 targetArea =
          playerPos.add(
              random.nextGaussian() * 8.0,
              random.nextGaussian() * 4.0,
              random.nextGaussian() * 8.0);
      Vec3 direction = targetArea.subtract(sword.position()).normalize();
      float speed = 1.5f + random.nextFloat() * 3.0f;
      sword.shoot(direction.x, direction.y, direction.z, speed, 1.2f);
      world.addFreshEntity((Entity) sword);
    }
  }

  private static void createWaveStormSwordField(Player player, Level world, int swordsPerWave) {
    if (world.isClientSide()) {
      return;
    }
    int totalWaves = 5;
    Random random = new Random();
    Vec3 playerPos = player.position();
    for (int wave = 0; wave < totalWaves; ++wave) {
      for (int i = 0; i < swordsPerWave; ++i) {
        double waveRadius = 8.0 + (double) wave * 4.0;
        double angle = random.nextDouble() * 2.0 * Math.PI;
        double distance = waveRadius + random.nextGaussian() * 2.0;
        double x = playerPos.x + Math.sin(angle) * distance;
        double z = playerPos.z + Math.cos(angle) * distance;
        double y = playerPos.y + (random.nextDouble() - 0.5) * 8.0;
        EntityStormSwords sword =
            new EntityStormSwords(
                (EntityType<? extends Projectile>) RegistryEvents.StormSwords, world);
        sword.setOwner((Entity) player);
        sword.setDamage(10.0f - (float) wave * 1.0f);
        sword.setPos(x, y, z);
        int waveDelay = wave * 40;
        int individualDelay = random.nextInt(20);
        sword.setDelay(waveDelay + individualDelay);
        int[] waveColors = new int[] {0xFF4444, 0x44FF44, 0x4444FF, 0xFFFF44, 0xFF44FF};
        int baseColor = waveColors[wave];
        int colorVariation = random.nextInt(0x444444);
        sword.setColor(baseColor + colorVariation);
        Vec3 shootDir = playerPos.subtract(sword.position()).normalize();
        sword.shoot(shootDir.x, shootDir.y, shootDir.z, 3.5f, 0.5f);
        world.addFreshEntity((Entity) sword);
      }
    }
  }

  public static void executeStormSwordAttack(
      Player player, Level world, int attackType, int count) {
    switch (attackType) {
      case 2:
        {
          StormSwordSpawner.createChaoticStormSwordField(player, world, count);
          break;
        }
      case 3:
        {
          StormSwordSpawner.createWaveStormSwordField(player, world, count);
          break;
        }
      default:
        {
          StormSwordSpawner.createRandomStormSwordField(player, world, count);
        }
    }
  }

  private static void createBlizzardIceSwordWave(Player player, Level world, int count) {
    if (world.isClientSide()) {
      return;
    }
    Vec3 playerPos = player.position();
    Vec3 playerLook = player.getLookAngle();
    Random random = new Random();
    for (int i = 0; i < count; ++i) {
      float progress = (float) i / (float) (count - 1);
      int color = StormSwordSpawner.getWhiteToBlueGradient(progress);
      double angle = random.nextDouble() * 6.0 * Math.PI;
      double distance = Math.abs(random.nextGaussian() * 12.0) + 8.0;
      distance = Math.min(distance, 40.0);
      double x = playerPos.x + Math.sin(angle) * distance + random.nextGaussian() * 8.0;
      double z = playerPos.z + Math.cos(angle) * distance + random.nextGaussian() * 8.0;
      double y =
          playerPos.y + Math.cos(angle * 0.3) * (distance * 0.2) + random.nextGaussian() * 4.0;
      y = Math.max(playerPos.y - 8.0, Math.min(playerPos.y + 20.0, y));
      EntityStormSwords sword =
          new EntityStormSwords(
              (EntityType<? extends Projectile>) RegistryEvents.StormSwords, world);
      sword.setOwner((Entity) player);
      sword.setDamage(8.0f + progress * 8.0f);
      sword.setPos(x, y, z);
      int randomDelay = random.nextInt(120);
      sword.setDelay(randomDelay);
      sword.setColor(color);
      Vec3 roughDirection =
          playerLook
              .add(
                  random.nextDouble() - 0.5,
                  (random.nextDouble() - 0.5) * 0.6,
                  random.nextDouble() - 0.5)
              .normalize();
      float speed = 2.5f + random.nextFloat() * 3.0f;
      sword.shoot(roughDirection.x, roughDirection.y, roughDirection.z, speed, 0.8f);
      world.addFreshEntity((Entity) sword);
    }
  }

  private static int getWhiteToBlueGradient(float progress) {
    if (progress <= 0.5f) {
      float localProgress = progress * 2.0f;
      int red = (int) (255.0f - localProgress * 82.0f);
      int green = (int) (255.0f - localProgress * 39.0f);
      int blue = (int) (255.0f - localProgress * 25.0f);
      return red << 16 | green << 8 | blue;
    }
    float localProgress = (progress - 0.5f) * 2.0f;
    int red = (int) (173.0f - localProgress * 148.0f);
    int green = (int) (216.0f - localProgress * 191.0f);
    int blue = (int) (230.0f - localProgress * 118.0f);
    return red << 16 | green << 8 | blue;
  }

  private static void createArcIceSwordWave(Player player, Level world, int count) {
    if (world.isClientSide()) {
      return;
    }
    Vec3 playerPos = player.position().add(0.0, (double) player.getEyeHeight(), 0.0);
    Vec3 playerLook = player.getLookAngle();
    Vec3 right = playerLook.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
    Vec3 up = right.cross(playerLook).normalize();
    double arcRadius = 4.0;
    double arcAngle = 2.5132741228718345;
    for (int i = 0; i < count; ++i) {
      float progress = (float) i / (float) (count - 1);
      double angle = -arcAngle / 2.0 + arcAngle * (double) progress;
      double x = Math.cos(angle) * arcRadius;
      double z = Math.sin(angle) * arcRadius;
      Vec3 spawnPos =
          playerPos
              .add(playerLook.scale(-3.0))
              .add(right.scale(x))
              .add(up.scale(z * 0.3))
              .add(0.0, 1.0, 0.0);
      ArcSword sword =
          new ArcSword((EntityType<? extends Projectile>) ModEntities.arcType(), world);
      sword.setOwner((Entity) player);
      sword.setDamage(9.0);
      sword.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
      int centerIndex = count / 2;
      int distanceFromCenter = Math.abs(i - centerIndex);
      sword.setDelay(8 + (centerIndex - distanceFromCenter) * 2);
      sword.setColor(StormSwordSpawner.getWhiteToBlueGradient(progress));
      Vec3 convergencePoint = playerPos.add(playerLook.scale(20.0));
      Vec3 shootDirection = convergencePoint.subtract(spawnPos).normalize();
      ((EntityAbstractSummonedSword) sword)
          .shoot(shootDirection.x, shootDirection.y, shootDirection.z, 4.2f, 0.1f);
      world.addFreshEntity((Entity) sword);
    }
  }

  public static void executeIceSwordWave(Player player, Level world, int waveType, int count) {
    switch (waveType) {
      case 1:
        {
          StormSwordSpawner.createBlizzardIceSwordWave(player, world, count);
          break;
        }
      case 2:
        {
          StormSwordSpawner.createArcIceSwordWave(player, world, count);
          break;
        }
      default:
        {
          StormSwordSpawner.createBlizzardIceSwordWave(player, world, count);
        }
    }
  }
}
