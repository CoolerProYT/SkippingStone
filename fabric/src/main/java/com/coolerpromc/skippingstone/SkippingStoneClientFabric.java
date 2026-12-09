package com.coolerpromc.skippingstone;

import com.coolerpromc.skippingstone.client.hud.PowerMeterHud;
import com.coolerpromc.skippingstone.client.particle.RippleParticle;
import com.coolerpromc.skippingstone.client.renderer.SkippingStoneRenderer;
import com.coolerpromc.skippingstone.entity.ModEntities;
import com.coolerpromc.skippingstone.entity.custom.SkippingStoneEntity;
import com.coolerpromc.skippingstone.particle.ModParticles;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;

public class SkippingStoneClientFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SkippingStoneClient.init();

        Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.SKIPPING_STONE.id(), (EntityRendererProvider<SkippingStoneEntity>) SkippingStoneRenderer::new);
        ParticleProviderRegistry.getInstance().register(ModParticles.RIPPLE.get(), RippleParticle.Provider::new);

        HudElementRegistry.replaceElement(VanillaHudElements.INFO_BAR, vanilla -> graphics -> PowerMeterHud.extractInfoBar(graphics, vanilla::extractRenderState));
        HudElementRegistry.replaceElement(VanillaHudElements.EXPERIENCE_LEVEL, vanilla -> graphics -> PowerMeterHud.extractHiddenWhileActive(graphics, vanilla::extractRenderState));
    }
}
