package com.wzz.starsource.item;

import com.wzz.starsource.init.ModSlashArts;
import com.wzz.starsource.item.base.BaseBladeItem;
import com.wzz.starsource.util.EnhancedSakuraEffect;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;

public class StarBurstBladeItem extends BaseBladeItem {
  public StarBurstBladeItem() {
    super(320, 25.0f, 20, ModSlashArts.STAR_BURST.getId(), Rarity.UNCOMMON);
  }

  @Override
  public String getModelName() {
    return "base";
  }

  @Override
  public String getTextureName() {
    return "star_burst";
  }

  public void appendHoverText(
      ItemStack stack, Item.TooltipContext worldIn, List<Component> tooltip, TooltipFlag flagIn) {
    super.appendHoverText(stack, worldIn, tooltip, flagIn);
    tooltip.add((Component) Component.translatable((String) "star_burst.text.1"));
  }

  @Override
  public InteractionResultHolder<ItemStack> use(
      net.minecraft.world.level.Level worldIn, Player playerIn, InteractionHand handIn) {
    EnhancedSakuraEffect.createAdvancedTrail((LivingEntity) playerIn);
    return super.use(worldIn, playerIn, handIn);
  }
}
