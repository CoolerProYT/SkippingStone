package com.coolerpromc.skippingstone;

import com.coolerpromc.skippingstone.client.hud.PowerMeterHud;
import com.coolerpromc.skippingstone.client.particle.RippleParticle;
import com.coolerpromc.skippingstone.client.renderer.SkippingStoneRenderer;
import com.coolerpromc.skippingstone.entity.ModEntities;
import com.coolerpromc.skippingstone.entity.custom.SkippingStoneEntity;
import com.coolerpromc.skippingstone.particle.ModParticles;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(value = Constants.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = Constants.MODID, value = Dist.CLIENT)
public class SkippingStoneClientNeoForge {
    public SkippingStoneClientNeoForge(IEventBus eventBus) {
        SkippingStoneClient.init();
    }

    @SubscribeEvent
    public static void onRegister(RegisterEvent event) {
        event.register(ClientRegistries.ENTITY_RENDERER, ModEntities.SKIPPING_STONE.id(),
            () -> (EntityRendererProvider<SkippingStoneEntity>) SkippingStoneRenderer::new);
        event.register(ClientRegistries.PARTICLE_PROVIDER, ModParticles.RIPPLE.id(),
            () -> ParticleResources.instantiateSpriteParticleRegistration(ModParticles.RIPPLE.get(), RippleParticle.Provider::new));
    }

    @SubscribeEvent
    public static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
        event.wrapLayer(VanillaGuiLayers.CONTEXTUAL_INFO_BAR_BACKGROUND, vanilla -> graphics -> PowerMeterHud.extractInfoBar(graphics, vanilla::render));
        event.wrapLayer(VanillaGuiLayers.CONTEXTUAL_INFO_BAR, vanilla -> graphics -> PowerMeterHud.extractHiddenWhileActive(graphics, vanilla::render));
        event.wrapLayer(VanillaGuiLayers.EXPERIENCE_LEVEL, vanilla -> graphics -> PowerMeterHud.extractHiddenWhileActive(graphics, vanilla::render));
    }
}
