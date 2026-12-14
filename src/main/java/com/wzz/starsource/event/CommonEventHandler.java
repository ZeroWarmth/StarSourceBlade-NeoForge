package com.wzz.starsource.event;

import com.wzz.starsource.init.ModItems;
import com.wzz.starsource.item.BlessingStarsItem;
import com.wzz.starsource.util.ModUtils;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

public class CommonEventHandler {

  public static void onLivingHurt(LivingDeathEvent event) {
    LivingEntity living = event.getEntity();
    if (living instanceof ServerPlayer) {
      ServerPlayer serverPlayer = (ServerPlayer) living;
      if (serverPlayer.getOffhandItem().getItem() instanceof BlessingStarsItem) {
        serverPlayer.getOffhandItem().shrink(1);
        CommonEventHandler.revive(event, serverPlayer);
      } else if (serverPlayer.getMainHandItem().getItem() instanceof BlessingStarsItem) {
        serverPlayer.getMainHandItem().shrink(1);
        CommonEventHandler.revive(event, serverPlayer);
      }
    }
  }

  private static void revive(LivingDeathEvent event, ServerPlayer serverPlayer) {
    event.setCanceled(true);
    serverPlayer.setHealth(4.0f);
    ModUtils.playSound(SoundEvents.TOTEM_USE, event.getEntity());
    ModUtils.spawnParticles((Entity) event.getEntity(), ParticleTypes.HAPPY_VILLAGER, 10, 0.1f);
    serverPlayer
        .getInventory()
        .placeItemBackInInventory(new ItemStack((ItemLike) ModItems.STAR_SOURCE_INGOT.get()));
    com.wzz.starsource.ModMain.activate(serverPlayer);
  }
}
