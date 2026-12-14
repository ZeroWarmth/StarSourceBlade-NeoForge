/*
 * Decompiled with CFR.
 */
package com.wzz.starsource.slasharts;

import com.wzz.starsource.entity.EntityDyingDimension;
import com.wzz.starsource.init.ModEntities;
import java.util.Optional;
import java.util.function.Function;
import mods.flammpfeil.slashblade.capability.slashblade.BladeStateAccess;
import mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState;
import mods.flammpfeil.slashblade.slasharts.SlashArts;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class DyingFireSlashArts extends SlashArts {
  public DyingFireSlashArts(Function<LivingEntity, ResourceLocation> state) {
    super(state);
  }

  @Override
  public ResourceLocation doArts(SlashArts.ArtsType type, LivingEntity user) {
    Level world = user.level();
    ItemStack stack = user.getMainHandItem();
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
            EntityDyingDimension entityDyingDimension =
                new EntityDyingDimension(
                    (EntityType) ModEntities.DYING_DIMENSION.get(),
                    world,
                    (LivingEntity) player,
                    10.0f);
            entityDyingDimension.setPos(player.getX(), player.getY(), player.getZ());
            entityDyingDimension.setLifeTime(200);
            world.addFreshEntity((Entity) entityDyingDimension);
          }
        });
    return super.doArts(type, user);
  }
}
