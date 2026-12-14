/*
 * Decompiled with CFR.
 */
package com.wzz.starsource.slasharts;

import com.wzz.starsource.entity.EntityMovingDrive;
import java.util.Optional;
import java.util.function.Function;
import mods.flammpfeil.slashblade.capability.slashblade.BladeStateAccess;
import mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState;
import mods.flammpfeil.slashblade.slasharts.SlashArts;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class StarSourceSlashArts extends SlashArts {
  public StarSourceSlashArts(Function<LivingEntity, ResourceLocation> state) {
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
            int count = 5 + Math.min(state.getKillCount() / 50, 10);
            for (int i = 0; i < count; ++i) {
              if (world.isClientSide()) continue;
              EntityMovingDrive drive = new EntityMovingDrive(world, player, 1.5f);
              drive.setPos(player.xOld, player.yOld + 1.0, player.zOld);
              float angle = (float) ((double) i * Math.PI * 2.0 / (double) count);
              Vec3 offset = new Vec3(Math.cos(angle) * 0.2, 0.0, Math.sin(angle) * 0.2);
              Vec3 direction = player.getLookAngle().add(offset).normalize();
              drive.setDirection(direction);
              drive.setDamage(10.0);
              drive.setColor(0x3355FF);
              drive.setMaxLifetime(80);
              world.addFreshEntity((Entity) drive);
            }
          }
        });
    return super.doArts(type, user);
  }
}
