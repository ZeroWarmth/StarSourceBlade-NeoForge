/*
 * Decompiled with CFR.
 */
package com.wzz.starsource.slasharts;

import com.wzz.starsource.util.EnhancedSakuraEffect;
import com.wzz.starsource.util.ModUtils;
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

public class StarBurstSlashArts extends SlashArts {
  public StarBurstSlashArts(Function<LivingEntity, ResourceLocation> state) {
    super(state);
  }

  @Override
  public ResourceLocation doArts(SlashArts.ArtsType type, LivingEntity user) {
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
            for (int i = 0; i < 3; ++i) {
              EnhancedSakuraEffect.createComboTrail((LivingEntity) player, i);
            }
            for (Entity entity : ModUtils.findEntitiesAlongRay((Entity) player, 3.0, 2.5)) {
              LivingEntity living;
              if (!(entity instanceof LivingEntity) || (living = (LivingEntity) entity) == player)
                continue;
              living.hurt(living.damageSources().playerAttack(player), 40.0f);
            }
          }
        });
    return super.doArts(type, user);
  }
}
