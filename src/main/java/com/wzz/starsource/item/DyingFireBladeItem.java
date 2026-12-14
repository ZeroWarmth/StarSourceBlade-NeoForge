package com.wzz.starsource.item;

import com.wzz.starsource.init.ModSlashArts;
import com.wzz.starsource.item.base.BaseBladeItem;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;

public class DyingFireBladeItem extends BaseBladeItem {
  public DyingFireBladeItem() {
    super(300, 17.0f, 20, ModSlashArts.DYING_FIRE.getId(), Rarity.UNCOMMON);
  }

  @Override
  public String getModelName() {
    return "base";
  }

  @Override
  public String getTextureName() {
    return "dying_fire";
  }

  public void appendHoverText(
      ItemStack stack, Item.TooltipContext worldIn, List<Component> tooltip, TooltipFlag flagIn) {
    super.appendHoverText(stack, worldIn, tooltip, flagIn);
    tooltip.add((Component) Component.translatable((String) "dying_fire_blade.text.1"));
  }
}
