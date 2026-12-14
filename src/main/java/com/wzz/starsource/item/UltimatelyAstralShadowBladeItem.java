package com.wzz.starsource.item;

import com.wzz.starsource.init.ModSlashArts;
import com.wzz.starsource.item.base.BaseBladeItem;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public class UltimatelyAstralShadowBladeItem extends BaseBladeItem {
  public UltimatelyAstralShadowBladeItem() {
    super(350, 15.0f, 20, ModSlashArts.ULTIMATELY_ASTRAL_SHADOW.getId());
  }

  @Override
  public String getModelName() {
    return "base";
  }

  @Override
  public String getTextureName() {
    return "ultimately_astral_shadow";
  }

  public void appendHoverText(
      ItemStack stack, Item.TooltipContext worldIn, List<Component> tooltip, TooltipFlag flagIn) {
    super.appendHoverText(stack, worldIn, tooltip, flagIn);
    tooltip.add((Component) Component.translatable((String) "super_astral_shadow_blade.text.1"));
  }
}
