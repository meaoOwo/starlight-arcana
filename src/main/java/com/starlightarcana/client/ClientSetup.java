package com.starlightarcana.client;

import com.starlightarcana.StarlightArcana;
import com.starlightarcana.client.particle.StarlightParticle;
import com.starlightarcana.client.render.StarlightCircleRenderer;
import com.starlightarcana.registry.ModEntities;
import com.starlightarcana.registry.ModParticles;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 所有纯客户端的东西都挂在这里。
 * value = Dist.CLIENT 保证服务端加载时不会碰到渲染类（否则会 NoClassDefFoundError）。
 */
@Mod.EventBusSubscriber(modid = StarlightArcana.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.STARLIGHT_CIRCLE.get(), StarlightCircleRenderer::new);
    }

    @SubscribeEvent
    public static void onRegisterParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.STARLIGHT.get(), StarlightParticle::brightProvider);
        event.registerSpriteSet(ModParticles.STARDUST.get(), StarlightParticle::dustProvider);
    }
}
