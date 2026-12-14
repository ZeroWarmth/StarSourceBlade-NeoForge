package com.wzz.starsource.init;

import com.wzz.starsource.renderer.RenderDyingDimension;
import com.wzz.starsource.renderer.RenderSuperDimension;
import mods.flammpfeil.slashblade.client.renderer.SlashBladeTEISR;
import mods.flammpfeil.slashblade.client.renderer.entity.DriveRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.extensions.common.*;

@EventBusSubscriber(modid = "starsource", value = net.neoforged.api.distmarker.Dist.CLIENT)
public class ModEntityRenderers {
  public static void activate() {
    Minecraft.getInstance()
        .gameRenderer
        .displayItemActivation(new ItemStack(ModItems.BLESSING_STARS.get()));
  }

  static Item[] blades() {
    return ModItems.REGISTRY.getEntries().stream()
        .map(h -> h.get())
        .filter(i -> i instanceof com.wzz.starsource.item.base.BaseBladeItem)
        .toArray(Item[]::new);
  }

  @SubscribeEvent
  public static void bake(ModelEvent.ModifyBakingResult e) {
    for (Item i : blades()) mods.flammpfeil.slashblade.client.ClientHandler.bakeBlade(i, e);
  }

  @SubscribeEvent
  public static void extensions(RegisterClientExtensionsEvent e) {
    e.registerItem(
        new IClientItemExtensions() {
          final BlockEntityWithoutLevelRenderer renderer =
              new SlashBladeTEISR(
                  Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                  Minecraft.getInstance().getEntityModels());

          public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            return renderer;
          }
        },
        blades());
  }

  @SubscribeEvent
  public static void extra(EntityRenderersEvent.RegisterRenderers e) {
    e.registerEntityRenderer(
        ModEntities.TRACKING_STORM_SWORDS.get(),
        mods.flammpfeil.slashblade.client.renderer.entity.SummonedSwordRenderer::new);
  }

  @SubscribeEvent
  public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
    event.registerEntityRenderer(
        ModEntities.ARC.get(),
        mods.flammpfeil.slashblade.client.renderer.entity.SummonedSwordRenderer::new);
    event.registerEntityRenderer(ModEntities.MOVING_DRIVE.get(), DriveRenderer::new);
    event.registerEntityRenderer(ModEntities.SUPER_DIMENSION.get(), RenderSuperDimension::new);
    event.registerEntityRenderer(ModEntities.DYING_DIMENSION.get(), RenderDyingDimension::new);
  }
}
