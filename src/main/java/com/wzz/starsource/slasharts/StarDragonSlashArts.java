/*
 * Decompiled with CFR.
 */
package com.wzz.starsource.slasharts;

import com.wzz.starsource.util.ModUtils;
import com.wzz.starsource.util.StormSwordSpawner;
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

public class StarDragonSlashArts extends SlashArts {
  public StarDragonSlashArts(Function<LivingEntity, ResourceLocation> state) {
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
            int count = 20 + Math.min(state.getKillCount() / 50, 10);
            for (int i = 0; i < count; ++i) {
              if (world.isClientSide()) continue;
              StormSwordSpawner.executeIceSwordWave(player, world, 1, 10);
              StormSwordSpawner.executeStormSwordAttack(player, world, 1, 10);
              StormSwordSpawner.executeStormSwordAttack(player, world, 2, 10);
            }
            for (Entity entity : ModUtils.findEntitiesAlongRay((Entity) player, 7.0, 2.5)) {
              LivingEntity living;
              if (!(entity instanceof LivingEntity) || (living = (LivingEntity) entity) == player)
                continue;
              living.setDeltaMovement(0.0, 0.5, 0.0);
              living.hurt(living.damageSources().playerAttack(player), 50.0f);
            }
            ModUtils.moveTo((LivingEntity) player, 3.0);
          }
        });
    return super.doArts(type, user);
  }
}
