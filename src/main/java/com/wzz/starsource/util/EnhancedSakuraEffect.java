/*
 * Decompiled with CFR.
 */
package com.wzz.starsource.util;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class EnhancedSakuraEffect {
  public static void createAdvancedTrail(LivingEntity entity) {
    if (entity.level().isClientSide) {
      return;
    }
    ServerLevel serverLevel = (ServerLevel) entity.level();
    Vec3 entityPos = entity.position().add(0.0, (double) entity.getEyeHeight() * 0.8, 0.0);
    Vec3 lookVec = entity.getLookAngle();
    Vec3 rightVec = lookVec.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
    Vec3 upVec = lookVec.cross(rightVec).normalize();
    EnhancedSakuraEffect.createSwordSlashEffect(serverLevel, entityPos, lookVec, rightVec, upVec);
  }

  private static void createSwordSlashEffect(
      ServerLevel level, Vec3 center, Vec3 forward, Vec3 right, Vec3 up) {
    int trailPoints = 15;
    double slashRadius = 2.0;
    double slashAngle = 2.5132741228718345;
    for (int i = 0; i < trailPoints; ++i) {
      double progress = (double) i / (double) (trailPoints - 1);
      double currentAngle = -slashAngle / 2.0 + slashAngle * progress;
      double x = Math.cos(currentAngle) * slashRadius;
      double y = Math.sin(currentAngle) * slashRadius * 0.7;
      Vec3 slashOffset = right.scale(x).add(up.scale(y)).add(forward.scale(0.5));
      Vec3 particlePos = center.add(slashOffset);
      for (int j = 0; j < 3; ++j) {
        double offsetX = (Math.random() - 0.5) * 0.15;
        double offsetY = (Math.random() - 0.5) * 0.15;
        double offsetZ = (Math.random() - 0.5) * 0.15;
        level.sendParticles(
            (ParticleOptions) ParticleTypes.ENCHANTED_HIT,
            particlePos.x + offsetX,
            particlePos.y + offsetY,
            particlePos.z + offsetZ,
            1,
            0.0,
            0.0,
            0.0,
            0.0);
      }
      if (i % 2 == 0) {
        level.sendParticles(
            (ParticleOptions) ParticleTypes.CHERRY_LEAVES,
            particlePos.x,
            particlePos.y,
            particlePos.z,
            2,
            0.1,
            0.1,
            0.1,
            0.02);
      }
      if (i % 4 != 0) continue;
      level.sendParticles(
          (ParticleOptions) ParticleTypes.DRAGON_BREATH,
          particlePos.x,
          particlePos.y,
          particlePos.z,
          1,
          0.05,
          0.05,
          0.05,
          0.01);
    }
    Vec3 centerPos = center.add(forward.scale(0.5));
    for (int i = 0; i < 8; ++i) {
      double angle = (double) i / 8.0 * Math.PI * 2.0;
      double distance = 1.0;
      Vec3 spreadPos =
          centerPos.add(
              right.scale(Math.cos(angle) * distance).add(up.scale(Math.sin(angle) * distance)));
      level.sendParticles(
          (ParticleOptions) ParticleTypes.CRIT,
          spreadPos.x,
          spreadPos.y,
          spreadPos.z,
          1,
          0.0,
          0.0,
          0.0,
          0.1);
    }
  }

  public static void createComboTrail(LivingEntity entity, int comboStage) {
    if (entity.level().isClientSide) {
      return;
    }
    ServerLevel serverLevel = (ServerLevel) entity.level();
    Vec3 entityPos = entity.position().add(-1.8, (double) entity.getEyeHeight() * 0.8, 0.0);
    Vec3 lookVec = entity.getLookAngle();
    Vec3 rightVec = lookVec.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
    Vec3 upVec = lookVec.cross(rightVec).normalize();
    switch (comboStage) {
      case 1:
        {
          EnhancedSakuraEffect.createHorizontalSlash(
              serverLevel, entityPos, lookVec, rightVec, upVec);
          break;
        }
      case 2:
        {
          EnhancedSakuraEffect.createVerticalSlash(
              serverLevel, entityPos, lookVec, rightVec, upVec);
          break;
        }
      case 3:
        {
          EnhancedSakuraEffect.createThrustAttack(serverLevel, entityPos, lookVec, rightVec, upVec);
          break;
        }
      default:
        {
          EnhancedSakuraEffect.createSwordSlashEffect(
              serverLevel, entityPos, lookVec, rightVec, upVec);
        }
    }
  }

  private static void createHorizontalSlash(
      ServerLevel level, Vec3 center, Vec3 forward, Vec3 right, Vec3 up) {
    for (int i = 0; i < 12; ++i) {
      double progress = (double) i / 11.0;
      double angle = -1.0471975511965976 + 2.0943951023931953 * progress;
      Vec3 pos =
          center
              .add(right.scale(Math.cos(angle) * 2.5))
              .add(up.scale(Math.sin(angle) * 0.3))
              .add(forward.scale(0.8));
      level.sendParticles(
          (ParticleOptions) ParticleTypes.SWEEP_ATTACK, pos.x, pos.y, pos.z, 1, 0.0, 0.0, 0.0, 0.0);
      if (i % 2 != 0) continue;
      level.sendParticles(
          (ParticleOptions) ParticleTypes.ENCHANTED_HIT,
          pos.x,
          pos.y,
          pos.z,
          2,
          0.1,
          0.1,
          0.1,
          0.0);
    }
  }

  private static void createVerticalSlash(
      ServerLevel level, Vec3 center, Vec3 forward, Vec3 right, Vec3 up) {
    for (int i = 0; i < 10; ++i) {
      double progress = (double) i / 9.0;
      double height = -1.5 + 3.0 * progress;
      Vec3 pos =
          center
              .add(up.scale(height))
              .add(forward.scale(1.2))
              .add(right.scale((Math.random() - 0.5) * 0.3));
      level.sendParticles(
          (ParticleOptions) ParticleTypes.ENCHANTED_HIT,
          pos.x,
          pos.y,
          pos.z,
          1,
          0.0,
          0.0,
          0.0,
          0.0);
      if (i % 3 != 0) continue;
      level.sendParticles(
          (ParticleOptions) ParticleTypes.CRIT, pos.x, pos.y, pos.z, 1, 0.0, 0.0, 0.0, 0.05);
    }
  }

  private static void createThrustAttack(
      ServerLevel level, Vec3 center, Vec3 forward, Vec3 right, Vec3 up) {
    for (int i = 0; i < 8; ++i) {
      double distance = (double) i * 0.4;
      Vec3 pos = center.add(forward.scale(distance));
      level.sendParticles(
          (ParticleOptions) ParticleTypes.ENCHANTED_HIT,
          pos.x,
          pos.y,
          pos.z,
          2,
          0.1,
          0.1,
          0.1,
          0.0);
      double spiralAngle = distance * 3.0;
      Vec3 spiralPos =
          pos.add(right.scale(Math.cos(spiralAngle) * 0.3))
              .add(up.scale(Math.sin(spiralAngle) * 0.3));
      level.sendParticles(
          (ParticleOptions) ParticleTypes.DRAGON_BREATH,
          spiralPos.x,
          spiralPos.y,
          spiralPos.z,
          1,
          0.0,
          0.0,
          0.0,
          0.0);
    }
  }
}
