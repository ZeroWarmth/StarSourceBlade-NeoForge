/*
 * Decompiled with CFR.
 */
package com.wzz.starsource.entity;

import java.util.ArrayList;
import java.util.List;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class EntitySuperDimension extends Entity {
  protected Entity thrower;
  protected ItemStack blade = ItemStack.EMPTY;
  protected List<Entity> alreadyHitEntity = new ArrayList<Entity>();
  protected float attackLevel = 0.0f;
  private static final EntityDataAccessor<Integer> LIFETIME =
      SynchedEntityData.defineId(EntitySuperDimension.class, EntityDataSerializers.INT);
  private static final EntityDataAccessor<Integer> THROWER_ENTITY_ID =
      SynchedEntityData.defineId(EntitySuperDimension.class, EntityDataSerializers.INT);
  private static final EntityDataAccessor<Integer> COLOR =
      SynchedEntityData.defineId(EntitySuperDimension.class, EntityDataSerializers.INT);

  public EntitySuperDimension(EntityType<?> entityType, Level level) {
    super(entityType, level);
    this.tickCount = 0;
    this.getPersistentData().putInt("seed", this.random.nextInt(50));
  }

  public EntitySuperDimension(
      EntityType<?> entityType,
      Level level,
      LivingEntity entityLiving,
      float attackLevel,
      boolean multiHit) {
    this(entityType, level, entityLiving, attackLevel);
  }

  public EntitySuperDimension(
      EntityType<?> entityType, Level level, LivingEntity entityLiving, float attackLevel) {
    this(entityType, level);
    this.attackLevel = attackLevel;
    this.thrower = entityLiving;
    this.blade = entityLiving.getMainHandItem();
    if (!this.blade.isEmpty() && !(this.blade.getItem() instanceof ItemSlashBlade)) {
      this.blade = ItemStack.EMPTY;
    }
    this.alreadyHitEntity.clear();
    this.alreadyHitEntity.add(this.thrower);
    if (this.thrower.getVehicle() != null) {
      this.alreadyHitEntity.add(this.thrower.getVehicle());
    }
    this.alreadyHitEntity.addAll(this.thrower.getPassengers());
    this.tickCount = 0;
    this.setBoundingBox(this.getBoundingBox().inflate(4.0));
  }

  protected void defineSynchedData(SynchedEntityData.Builder builder) {
    builder.define(LIFETIME, 20);
    builder.define(THROWER_ENTITY_ID, 0);
    builder.define(COLOR, 0x3333FF);
  }

  public int getLifeTime() {
    return (Integer) this.getEntityData().get(LIFETIME);
  }

  public void setLifeTime(int lifetime) {
    this.getEntityData().set(LIFETIME, lifetime);
  }

  public int getColor() {
    return (Integer) this.getEntityData().get(COLOR);
  }

  public void setColor(int value) {
    this.getEntityData().set(COLOR, value);
  }

  public int getThrowerEntityId() {
    return (Integer) this.getEntityData().get(THROWER_ENTITY_ID);
  }

  public void setThrowerEntityId(int entityid) {
    this.getEntityData().set(THROWER_ENTITY_ID, entityid);
  }

  public void tick() {
    super.tick();
    this.xOld = this.getX();
    this.yOld = this.getY();
    this.zOld = this.getZ();
    if (!this.level().isClientSide) {
      if (this.tickCount < 8 && this.tickCount % 2 == 0) {
        this.playSound(SoundEvents.WITHER_HURT, 0.2f, 0.5f + 0.25f * this.random.nextFloat());
      }
      for (Entity e :
          this.level().getEntitiesOfClass(Entity.class, this.getBoundingBox().inflate(10.0))) {
        if (e == null || e == this || e instanceof Player) continue;
        e.igniteForSeconds((float) 10);
        Entity owner = this.getThrower();
        if (owner instanceof LivingEntity) {
          LivingEntity living = (LivingEntity) owner;
          e.hurt(this.damageSources().mobAttack(living), 15.0f);
          continue;
        }
        e.hurt(this.damageSources().fellOutOfWorld(), 15.0f);
      }
    }
    if (this.tickCount >= this.getLifeTime()) {
      this.alreadyHitEntity.clear();
      this.alreadyHitEntity = null;
      this.discard();
    }
  }

  public RandomSource getRandom() {
    return this.random;
  }

  public void move(MoverType moverType, Vec3 movement) {}

  protected void handleNetherPortal() {}

  public boolean fireImmune() {
    return true;
  }

  public int getTeamColor() {
    float f1 = 0.5f;
    if (f1 < 0.0f) {
      f1 = 0.0f;
    }
    if (f1 > 1.0f) {
      f1 = 1.0f;
    }
    int i = super.getTeamColor();
    int j = i & 0xFF;
    int k = i >> 16 & 0xFF;
    if ((j += (int) (f1 * 15.0f * 16.0f)) > 240) {
      j = 240;
    }
    return j | k << 16;
  }

  protected void readAdditionalSaveData(CompoundTag compound) {}

  protected void addAdditionalSaveData(CompoundTag compound) {}

  public boolean shouldRenderAtSqrDistance(double distance) {
    return true;
  }

  public Entity getThrower() {
    int id;
    if (this.thrower == null && (id = this.getThrowerEntityId()) != 0) {
      this.thrower = this.level().getEntity(id);
    }
    return this.thrower;
  }

  public void setThrower(Entity entity) {
    if (entity != null) {
      this.setThrowerEntityId(entity.getId());
    }
    this.thrower = entity;
  }
}
