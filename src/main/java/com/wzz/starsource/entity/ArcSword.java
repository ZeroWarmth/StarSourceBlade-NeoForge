package com.wzz.starsource.entity;

import mods.flammpfeil.slashblade.entity.EntityStormSwords;
import mods.flammpfeil.slashblade.entity.Projectile;
import net.minecraft.network.syncher.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** Only used for Schrodinger. Server simulation stays entirely with Resharped. */
public final class ArcSword extends EntityStormSwords {
  private static final EntityDataAccessor<Vector3f> LAUNCH =
      SynchedEntityData.defineId(ArcSword.class, EntityDataSerializers.VECTOR3);
  private boolean syncedLaunch;

  public ArcSword(EntityType<? extends Projectile> type, Level world) {
    super(type, world);
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.Builder b) {
    super.defineSynchedData(b);
    b.define(LAUNCH, new Vector3f());
  }

  @Override
  public void shoot(double x, double y, double z, float speed, float spread) {
    super.shoot(x, y, z, speed, spread);
    if (!level().isClientSide() && tickCount == 0) {
      Vec3 v = getDeltaMovement();
      entityData.set(LAUNCH, new Vector3f((float) v.x, (float) v.y, (float) v.z));
    }
  }

  @Override
  public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
    super.onSyncedDataUpdated(key);
    if (key == LAUNCH && level().isClientSide() && tickCount == 0 && !syncedLaunch) {
      Vector3f v = entityData.get(LAUNCH);
      if (v.lengthSquared() < 0.001f) return;
      syncedLaunch = true;
      setDeltaMovement(v.x, v.y, v.z);
      setYRot((float) Math.toDegrees(Math.atan2(v.x, v.z)));
      setXRot((float) Math.toDegrees(Math.atan2(v.y, Math.hypot(v.x, v.z))));
      setOldPosAndRot();
    }
  }

  private boolean openingFlight() {
    return syncedLaunch
        && tickCount < 8
        && getHitEntity() == null
        && !isInWater()
        && !isPassenger();
  }

  @Override
  public void lerpMotion(double x, double y, double z) {
    // Vanilla motion packets clip a component to 3.9; the original fan uses 4.2.
    if (openingFlight()
        && Math.max(Math.abs(x), Math.max(Math.abs(y), Math.abs(z))) >= 3.8998
        && getDeltaMovement().dot(new Vec3(x, y, z)) > 0) return;
    super.lerpMotion(x, y, z);
  }

  @Override
  public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps) {
    if (openingFlight()) {
      Vec3 delta = new Vec3(x, y, z).subtract(position());
      if (delta.lengthSqr() < 144 && delta.dot(getDeltaMovement()) < 0) return;
    }
    super.lerpTo(x, y, z, yaw, pitch, steps);
  }
}
