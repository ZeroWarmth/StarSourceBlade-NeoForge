package com.wzz.starsource;

import com.wzz.starsource.init.*;
import com.wzz.starsource.item.base.BaseBladeItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod("starsource")
public class ModMain {
  public record Activation() implements CustomPacketPayload {
    public static final Type<Activation> ID =
        new Type<>(ResourceLocation.fromNamespaceAndPath("starsource", "activation"));

    public Type<Activation> type() {
      return ID;
    }
  }

  public static void activate(net.minecraft.server.level.ServerPlayer p) {
    net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(p, new Activation());
  }

  public ModMain(IEventBus bus) {
    ModEntities.REGISTRY.register(bus);
    ModSlashArts.REGISTRY.register(bus);
    ModItems.REGISTRY.register(bus);
    bus.addListener(
        (net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent e) ->
            e.registrar("1")
                .playToClient(
                    Activation.ID,
                    net.minecraft.network.codec.StreamCodec.unit(new Activation()),
                    (msg, ctx) -> ctx.enqueueWork(() -> ModEntityRenderers.activate())));
    bus.addListener(
        (net.neoforged.neoforge.event.ModifyDefaultComponentsEvent e) ->
            ModItems.REGISTRY
                .getEntries()
                .forEach(
                    h -> {
                      if (h.get() instanceof BaseBladeItem blade) e.modify(blade, blade::defaults);
                    }));
    NeoForge.EVENT_BUS.addListener(com.wzz.starsource.event.CommonEventHandler::onLivingHurt);
    var tabs = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "starsource");
    tabs.register(
        "starsource",
        () ->
            CreativeModeTab.builder()
                .title(Component.translatable("item_group.starsource.starsource"))
                .icon(() -> new ItemStack(ModItems.STAR_SOURCE_BLADE.get()))
                .displayItems(
                    (params, out) ->
                        ModItems.REGISTRY
                            .getEntries()
                            .forEach(
                                h -> {
                                  var stack = new ItemStack(h.get());
                                  if (h.get() instanceof BaseBladeItem)
                                    stack.enchant(
                                        params
                                            .holders()
                                            .lookupOrThrow(Registries.ENCHANTMENT)
                                            .getOrThrow(Enchantments.SHARPNESS),
                                        1);
                                  out.accept(stack);
                                }))
                .build());
    tabs.register(bus);
  }
}
