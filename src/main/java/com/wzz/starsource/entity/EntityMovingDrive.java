/*
 * Decompiled with CFR.
 */
package com.wzz.starsource.entity;

import com.wzz.starsource.init.ModEntities;
import mods.flammpfeil.slashblade.entity.EntityDrive;
import mods.flammpfeil.slashblade.entity.Projectile;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class EntityMovingDrive extends EntityDrive {
  private Vec3 direction;
  private float moveSpeed = 1.0f;
  private int maxLifetime = 60;

  public EntityMovingDrive(EntityType<? extends EntityDrive> entityType, Level world) {
    super((EntityType<? extends Projectile>) entityType, world);
    this.setNoGravity(true);
  }

  public EntityMovingDrive(Level world, Player player, float speed) {
    this(ModEntities.MOVING_DRIVE.get(), world);
    this.setOwner((Entity) player);
    this.moveSpeed = speed;
    this.setLifetime(this.maxLifetime);
    this.direction = player.getLookAngle().normalize();
    this.setDeltaMovement(this.direction.scale((double) this.moveSpeed));
  }

  @Override
  public void tick() {
    super.tick();
    if (!this.level().isClientSide()) {
      if (this.direction != null) {
        Vec3 motion = this.direction.scale((double) this.moveSpeed);
        this.setDeltaMovement(motion);
        this.move(MoverType.SELF, this.getDeltaMovement());
      }
      if (this.tickCount > this.maxLifetime) {
        this.discard();
      }
    }
  }

  public void setDirection(Vec3 direction) {
    this.direction = direction.normalize();
    this.setDeltaMovement(this.direction.scale((double) this.moveSpeed));
  }

  public void setMoveSpeed(float speed) {
    this.moveSpeed = speed;
    if (this.direction != null) {
      this.setDeltaMovement(this.direction.scale((double) this.moveSpeed));
    }
  }

  public void setMaxLifetime(int ticks) {
    this.maxLifetime = ticks;
    this.setLifetime(ticks);
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {
    super.defineSynchedData(builder);
  }
}
