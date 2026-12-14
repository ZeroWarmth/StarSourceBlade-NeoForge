/*
 * Decompiled with CFR.
 */
package com.wzz.starsource.entity;

import java.util.List;
import java.util.Optional;
import mods.flammpfeil.slashblade.ability.StunManager;
import mods.flammpfeil.slashblade.entity.EntityAbstractSummonedSword;
import mods.flammpfeil.slashblade.entity.Projectile;
import mods.flammpfeil.slashblade.util.KnockBacks;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;

public class EntityTrackingStormSwords extends EntityAbstractSummonedSword {
  private static final EntityDataAccessor<Boolean> IT_FIRED =
      SynchedEntityData.defineId(EntityTrackingStormSwords.class, EntityDataSerializers.BOOLEAN);
  private static final EntityDataAccessor<Integer> TARGET_ID =
      SynchedEntityData.defineId(EntityTrackingStormSwords.class, EntityDataSerializers.INT);
  private static final double TRACKING_RANGE = 16.0;
  private static final double TRACKING_SPEED = 0.8;
  private static final int TRACKING_UPDATE_INTERVAL = 10;
  private static final double MAX_TRACKING_DISTANCE = 32.0;
  private int trackingUpdateCounter = 0;
  private LivingEntity cachedTarget = null;

  public EntityTrackingStormSwords(EntityType<? extends Projectile> entityTypeIn, Level worldIn) {
    super(entityTypeIn, worldIn);
    this.setPierce((byte) 1);
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {
    super.defineSynchedData(builder);
    builder.define(IT_FIRED, false);
    builder.define(TARGET_ID, -1);
  }

  public void doFire() {
    this.getEntityData().set(IT_FIRED, true);
  }

  public boolean itFired() {
    return (Boolean) this.getEntityData().get(IT_FIRED);
  }

  public void setTarget(LivingEntity target) {
    if (target != null) {
      this.getEntityData().set(TARGET_ID, target.getId());
      this.cachedTarget = target;
    } else {
      this.getEntityData().set(TARGET_ID, -1);
      this.cachedTarget = null;
    }
  }

  public LivingEntity getTarget() {
    int targetId = (Integer) this.getEntityData().get(TARGET_ID);
    if (targetId == -1) {
      return null;
    }
    if (this.cachedTarget != null
        && this.cachedTarget.getId() == targetId
        && this.cachedTarget.isAlive()) {
      return this.cachedTarget;
    }
    Entity entity = this.level().getEntity(targetId);
    if (entity instanceof LivingEntity && entity.isAlive()) {
      this.cachedTarget = (LivingEntity) entity;
      return this.cachedTarget;
    }
    this.setTarget(null);
    return null;
  }

  @Override
  public void tick() {
    super.tick();
    this.handleFiredState();
  }

  private void handleFiredState() {
    LivingEntity target = this.getTarget();
    if (++this.trackingUpdateCounter >= 10) {
      this.trackingUpdateCounter = 0;
      target = this.findBestTarget();
      this.setTarget(target);
    }
    if (target != null && target.isAlive()) {
      double distanceToTarget = this.distanceTo((Entity) target);
      if (distanceToTarget > 32.0) {
        this.setTarget(null);
        this.performDefaultMovement();
        return;
      }
      Vec3 targetPos = target.position().add(0.0, (double) target.getEyeHeight() * 0.5, 0.0);
      Vec3 currentPos = this.position();
      Vec3 trackingDir = targetPos.subtract(currentPos).normalize();
      this.shoot(trackingDir.x, trackingDir.y, trackingDir.z, 2.4f, 0.5f);
      this.lookAt(
          EntityAnchorArgument.Anchor.FEET,
          target.position().add(0.0, (double) target.getEyeHeight() * 0.5, 0.0));
    } else {
      this.performDefaultMovement();
    }
    if (!this.level().isClientSide()) {
      this.hitCheck();
    }
  }

  private void performDefaultMovement() {
    Entity target = this.getVehicle();
    if (target != null) {
      this.stopRiding();
    }
    this.tickCount = 0;
    Vec3 dir = this.getViewVector(1.0f);
    if (target != null) {
      dir = target.position().subtract(this.position()).multiply(1.0, 0.0, 1.0).normalize();
    }
    this.shoot(dir.x, dir.y, dir.z, 3.0f, 1.0f);
  }

  private LivingEntity findBestTarget() {
    Entity shooter = this.getShooter();
    if (!(shooter instanceof Player)) {
      return null;
    }
    Player player = (Player) shooter;
    Vec3 searchPos = this.position();
    AABB searchArea =
        new AABB(searchPos.subtract(16.0, 16.0, 16.0), searchPos.add(16.0, 16.0, 16.0));
    List<LivingEntity> potentialTargets =
        this.level()
            .getEntitiesOfClass(
                LivingEntity.class, searchArea, entity -> this.isValidTarget(entity, player));
    if (potentialTargets.isEmpty()) {
      return null;
    }
    Optional<LivingEntity> closestTarget =
        potentialTargets.stream()
            .min(
                (e1, e2) ->
                    Double.compare(
                        this.distanceToSqr((Entity) e1), this.distanceToSqr((Entity) e2)));
    return closestTarget.orElse(null);
  }

  private boolean isValidTarget(LivingEntity entity, Player shooter) {
    if (entity == null || !entity.isAlive() || entity == shooter) {
      return false;
    }
    if (entity instanceof Monster) {
      return true;
    }
    if (entity instanceof Mob) {
      Mob mob = (Mob) entity;
      return mob.getTarget() == shooter || mob.isAggressive();
    }
    return !(entity instanceof Player);
  }

  private void hitCheck() {
    Vec3 positionVec = this.position();
    Vec3 dirVec = this.getViewVector(1.0f);
    EntityHitResult raytraceresult = null;
    EntityHitResult entityraytraceresult = this.getRayTrace(positionVec, dirVec);
    if (entityraytraceresult != null) {
      raytraceresult = entityraytraceresult;
    }
    if (raytraceresult != null && raytraceresult.getType() == HitResult.Type.ENTITY) {
      Entity entity = raytraceresult.getEntity();
      Entity entity1 = this.getShooter();
      if (entity instanceof Player
          && entity1 instanceof Player
          && !((Player) entity1).canHarmPlayer((Player) entity)) {
        raytraceresult = null;
      }
    }
    if (raytraceresult != null
        && raytraceresult.getType() == HitResult.Type.ENTITY
        && !EventHooks.onProjectileImpact(
            (net.minecraft.world.entity.projectile.Projectile) this, (HitResult) raytraceresult)) {
      this.onHit((HitResult) raytraceresult);
      this.resetAlreadyHits();
      this.hasImpulse = true;
    }
  }

  private void faceEntityStandby() {
    long cycle = 5 + this.tickCount;
    long tickOffset = 0L;
    if (this.level().isClientSide()) {
      tickOffset = 1L;
    }
    int ticks = (int) (((long) this.tickCount + tickOffset) % cycle);
    double rotParTick = 360.0 / (double) cycle;
    double offset = this.getDelay();
    double degYaw = ((double) ticks * rotParTick + offset) % 360.0;
    double yaw = Math.toRadians(degYaw);
    Vec3 dir = new Vec3(0.0, 0.0, 1.0);
    dir = dir.yRot((float) (-yaw));
    dir = dir.normalize().scale(4.0);
    if (this.getVehicle() != null) {
      dir = dir.add(this.getVehicle().position());
      dir = dir.add(0.0, (double) this.getVehicle().getEyeHeight() / 2.0, 0.0);
    }
    this.xRotO = this.getXRot();
    this.yRotO = this.getYRot();
    this.setPos(dir);
    this.setRot((float) (-degYaw) - 180.0f, 0.0f);
  }

  @Override
  protected void onHitEntity(EntityHitResult entityHitResult) {
    Entity targetEntity = entityHitResult.getEntity();
    if (targetEntity instanceof LivingEntity) {
      KnockBacks.toss.action.accept((LivingEntity) targetEntity);
      StunManager.setStun((LivingEntity) targetEntity);
      if (targetEntity == this.getTarget()) {
        this.setTarget(null);
      }
    }
    super.onHitEntity(entityHitResult);
  }

  @Override
  protected void onHitBlock(BlockHitResult blockraytraceresult) {
    this.burst();
  }
}
