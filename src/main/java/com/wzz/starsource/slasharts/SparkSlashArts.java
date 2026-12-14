/*
 * Decompiled with CFR.
 */
package com.wzz.starsource.slasharts;

import com.wzz.starsource.entity.EntitySuperDimension;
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

public class SparkSlashArts extends SlashArts {
  public SparkSlashArts(Function<LivingEntity, ResourceLocation> state) {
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
            EntitySuperDimension superDimension =
                new EntitySuperDimension(
                    (EntityType) ModEntities.SUPER_DIMENSION.get(),
                    world,
                    (LivingEntity) player,
                    10.0f);
            superDimension.setPos(player.getX(), player.getY(), player.getZ());
            superDimension.setLifeTime(200);
            world.addFreshEntity((Entity) superDimension);
          }
        });
    return super.doArts(type, user);
  }
}
