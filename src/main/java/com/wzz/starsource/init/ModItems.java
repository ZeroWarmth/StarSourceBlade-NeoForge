package com.wzz.starsource.init;

import com.wzz.starsource.item.AstralShadowBladeItem;
import com.wzz.starsource.item.BlessingStarsItem;
import com.wzz.starsource.item.DyingFireBladeItem;
import com.wzz.starsource.item.FrostMoonBladeItem;
import com.wzz.starsource.item.SchrodingerBladeItem;
import com.wzz.starsource.item.SparkBladeItem;
import com.wzz.starsource.item.StarBurstBladeItem;
import com.wzz.starsource.item.StarDragonBladeItem;
import com.wzz.starsource.item.StarSourceBladeItem;
import com.wzz.starsource.item.SuperAstralShadowBladeItem;
import com.wzz.starsource.item.UltimateAstralShadowBladeItem;
import com.wzz.starsource.item.UltimatelyAstralShadowBladeItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.*;

public class ModItems {
  public static final DeferredRegister<Item> REGISTRY =
      DeferredRegister.create(Registries.ITEM, (String) "starsource");
  public static final DeferredHolder<Item, Item> BLESSING_STARS =
      REGISTRY.register("blessing_stars", BlessingStarsItem::new);
  public static final DeferredHolder<Item, Item> STAR_SOURCE_INGOT =
      REGISTRY.register(
          "star_source_ingot", () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
  public static final DeferredHolder<Item, Item> STAR_SOURCE_BLADE =
      REGISTRY.register("star_source_blade", StarSourceBladeItem::new);
  public static final DeferredHolder<Item, Item> ASTRAL_SHADOW_BLADE =
      REGISTRY.register("astral_shadow_blade", AstralShadowBladeItem::new);
  public static final DeferredHolder<Item, Item> SPARK_BLADE =
      REGISTRY.register("spark_blade", SparkBladeItem::new);
  public static final DeferredHolder<Item, Item> STAR_BURST =
      REGISTRY.register("star_burst_blade", StarBurstBladeItem::new);
  public static final DeferredHolder<Item, Item> DYING_FIRE =
      REGISTRY.register("dying_fire_blade", DyingFireBladeItem::new);
  public static final DeferredHolder<Item, Item> SUPER_ASTRAL_SHADOW_BLADE =
      REGISTRY.register("super_astral_shadow_blade", SuperAstralShadowBladeItem::new);
  public static final DeferredHolder<Item, Item> ULTIMATE_ASTRAL_SHADOW_BLADE =
      REGISTRY.register("ultimate_astral_shadow_blade", UltimateAstralShadowBladeItem::new);
  public static final DeferredHolder<Item, Item> ULTIMATELY_ASTRAL_SHADOW_BLADE =
      REGISTRY.register("ultimately_astral_shadow_blade", UltimatelyAstralShadowBladeItem::new);
  public static final DeferredHolder<Item, Item> FROST_MOON_BLADE =
      REGISTRY.register("frost_moon_blade", FrostMoonBladeItem::new);
  public static final DeferredHolder<Item, Item> SCHRODINGER_BLADE =
      REGISTRY.register("schrodinger_blade", SchrodingerBladeItem::new);
  public static final DeferredHolder<Item, Item> STAR_DRAGON_BLADE =
      REGISTRY.register("star_dragon_blade", StarDragonBladeItem::new);
}
