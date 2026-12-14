package com.wzz.starsource.item.base;

import java.util.*;
import mods.flammpfeil.slashblade.capability.slashblade.*;
import mods.flammpfeil.slashblade.item.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.*;

public abstract class BaseBladeItem extends ItemSlashBlade {
  private static final ResourceLocation LEGACY_MODEL =
      ResourceLocation.fromNamespaceAndPath("starsource", "model/base.obj");
  private static final ResourceLocation AGITO_MODEL =
      ResourceLocation.fromNamespaceAndPath("slashblade", "model/named/agito.obj");
  final float damage;
  final int amp;
  final ResourceLocation art;

  public BaseBladeItem(int uses, float dmg, int a, ResourceLocation sa) {
    this(uses, dmg, a, sa, Rarity.COMMON);
  }

  public BaseBladeItem(int uses, float dmg, int a, ResourceLocation sa, Rarity rarity) {
    super(
        new ItemTierSlashBlade(uses, dmg),
        a,
        -2.4f,
        new Item.Properties().durability(uses).rarity(rarity));
    damage = dmg;
    amp = a;
    art = sa;
  }

  public abstract String getModelName();

  public abstract String getTextureName();

  public void defaults(net.minecraft.core.component.DataComponentPatch.Builder b) {
    var d = BladeStateData.DEFAULT;
    b.set(
        SlashBladeDataComponents.BLADE_STATE_DATA.get(),
        new BladeStateData(
            "",
            damage,
            0,
            0,
            0,
            false,
            false,
            art,
            true,
            false,
            d.comboRoot(),
            d.carryType(),
            d.effectColor(),
            false,
            d.adjust(),
            Optional.of(
                ResourceLocation.fromNamespaceAndPath(
                    "starsource", "model/" + getTextureName() + ".png")),
            Optional.of(
                "base".equals(getModelName())
                    ? AGITO_MODEL
                    : ResourceLocation.fromNamespaceAndPath(
                        "starsource", "model/" + getModelName() + ".obj")),
            List.of()));
    b.set(
        SlashBladeDataComponents.BLADE_RUNTIME_STATE.get(),
        new BladeRuntimeStateData(
            BladeRuntimeStateData.DEFAULT.comboSeq(), 0, -1, -1, false, 0, amp));
  }

  @Override
  public void inventoryTick(
      ItemStack stack,
      net.minecraft.world.level.Level level,
      net.minecraft.world.entity.Entity owner,
      int slot,
      boolean selected) {
    // R1-R3 could save a copy of the old model path in customized blade state.
    if (!level.isClientSide()
        && stack.getComponentsPatch().get(SlashBladeDataComponents.BLADE_STATE_DATA.get())
            != null) {
      BladeStateAccess.of(stack)
          .filter(state -> state.getModel().filter(LEGACY_MODEL::equals).isPresent())
          .ifPresent(state -> state.setModel(AGITO_MODEL));
    }
    // A bare command stack does not pass through recipe or tab initialization.
    if (!level.isClientSide() && !stack.isEnchanted() && stack.getComponentsPatch().isEmpty()) {
      var registry =
          level
              .registryAccess()
              .registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
      registry
          .getHolder(net.minecraft.world.item.enchantment.Enchantments.SHARPNESS)
          .ifPresent(e -> stack.enchant(e, 1));
    }
    super.inventoryTick(stack, level, owner, slot, selected);
  }

  public int getBarColor(ItemStack s) {
    return Mth.hsvToRgb(.6f, 1, .7f + .3f * (1f - (float) s.getDamageValue() / s.getMaxDamage()));
  }
}
