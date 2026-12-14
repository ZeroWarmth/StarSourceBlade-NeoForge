package com.wzz.starsource.init;

import com.wzz.starsource.slasharts.AstralShadowSlashArts;
import com.wzz.starsource.slasharts.DyingFireSlashArts;
import com.wzz.starsource.slasharts.FrostMoonSlashArts;
import com.wzz.starsource.slasharts.SchrodingerSlashArts;
import com.wzz.starsource.slasharts.SparkSlashArts;
import com.wzz.starsource.slasharts.StarBurstSlashArts;
import com.wzz.starsource.slasharts.StarDragonSlashArts;
import com.wzz.starsource.slasharts.StarSourceSlashArts;
import com.wzz.starsource.slasharts.SuperAstralShadowSlashArts;
import com.wzz.starsource.slasharts.UltimateAstralShadowSlashArts;
import com.wzz.starsource.slasharts.UltimatelyAstralShadowSlashArts;
import mods.flammpfeil.slashblade.registry.ComboStateRegistry;
import mods.flammpfeil.slashblade.slasharts.SlashArts;
import net.neoforged.neoforge.registries.*;

public class ModSlashArts {
  public static final DeferredRegister<SlashArts> REGISTRY =
      DeferredRegister.create(SlashArts.REGISTRY_KEY, (String) "starsource");
  public static final DeferredHolder<SlashArts, SlashArts> STAR_SOURCE =
      REGISTRY.register(
          "starsource", () -> new StarSourceSlashArts(e -> ComboStateRegistry.NONE.getId()));
  public static final DeferredHolder<SlashArts, SlashArts> ASTRAL_SHADOW =
      REGISTRY.register(
          "astral_shadow", () -> new AstralShadowSlashArts(e -> ComboStateRegistry.NONE.getId()));
  public static final DeferredHolder<SlashArts, SlashArts> SPARK =
      REGISTRY.register("spark", () -> new SparkSlashArts(e -> ComboStateRegistry.NONE.getId()));
  public static final DeferredHolder<SlashArts, SlashArts> STAR_BURST =
      REGISTRY.register(
          "star_burst", () -> new StarBurstSlashArts(e -> ComboStateRegistry.NONE.getId()));
  public static final DeferredHolder<SlashArts, SlashArts> DYING_FIRE =
      REGISTRY.register(
          "dying_fire", () -> new DyingFireSlashArts(e -> ComboStateRegistry.NONE.getId()));
  public static final DeferredHolder<SlashArts, SlashArts> SUPER_ASTRAL_SHADOW =
      REGISTRY.register(
          "super_astral_shadow",
          () -> new SuperAstralShadowSlashArts(e -> ComboStateRegistry.NONE.getId()));
  public static final DeferredHolder<SlashArts, SlashArts> ULTIMATE_ASTRAL_SHADOW =
      REGISTRY.register(
          "ultimate_astral_shadow",
          () -> new UltimateAstralShadowSlashArts(e -> ComboStateRegistry.NONE.getId()));
  public static final DeferredHolder<SlashArts, SlashArts> ULTIMATELY_ASTRAL_SHADOW =
      REGISTRY.register(
          "ultimately_astral_shadow",
          () -> new UltimatelyAstralShadowSlashArts(e -> ComboStateRegistry.NONE.getId()));
  public static final DeferredHolder<SlashArts, SlashArts> FROST_MOON =
      REGISTRY.register(
          "frost_moon", () -> new FrostMoonSlashArts(e -> ComboStateRegistry.NONE.getId()));
  public static final DeferredHolder<SlashArts, SlashArts> SCHRODINGER =
      REGISTRY.register(
          "schrodinger", () -> new SchrodingerSlashArts(e -> ComboStateRegistry.NONE.getId()));
  public static final DeferredHolder<SlashArts, SlashArts> STAR_DRAGON =
      REGISTRY.register(
          "star_dragon", () -> new StarDragonSlashArts(e -> ComboStateRegistry.NONE.getId()));
}
