package com.wzz.starsource.item;

import com.wzz.starsource.init.ModSlashArts;
import com.wzz.starsource.item.base.BaseBladeItem;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public class StarSourceBladeItem extends BaseBladeItem {
  public StarSourceBladeItem() {
    super(200, 10.0f, 20, ModSlashArts.STAR_SOURCE.getId());
  }

  @Override
  public String getModelName() {
    return "base";
  }

  @Override
  public String getTextureName() {
    return "starsource";
  }

  public void appendHoverText(
      ItemStack stack, Item.TooltipContext worldIn, List<Component> tooltip, TooltipFlag flagIn) {
    super.appendHoverText(stack, worldIn, tooltip, flagIn);
    tooltip.add((Component) Component.translatable((String) "star_source_blade.text.1"));
  }
}
