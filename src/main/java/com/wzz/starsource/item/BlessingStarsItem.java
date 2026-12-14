package com.wzz.starsource.item;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;

public class BlessingStarsItem extends Item {
  public BlessingStarsItem() {
    super(new Item.Properties().rarity(Rarity.UNCOMMON).fireResistant());
  }

  public void appendHoverText(
      ItemStack p_41421_,
      Item.TooltipContext p_41422_,
      List<Component> p_41423_,
      TooltipFlag p_41424_) {
    super.appendHoverText(p_41421_, p_41422_, p_41423_, p_41424_);
    p_41423_.add((Component) Component.translatable((String) "blessing_stars.text.1"));
  }
}
