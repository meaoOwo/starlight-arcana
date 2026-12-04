package com.starlightarcana.registry;

import com.starlightarcana.StarlightArcana;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 自定义粒子类型。
 *
 * <p>SimpleParticleType 只带一个“是否忽略视距限制”的开关，
 * 真正的行为写在客户端 StarlightParticle 里。
 */
public class ModParticles {

    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
            DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, StarlightArcana.MODID);

    /** 星辉火花：亮、快、短命，用在法术弹道上 */
    public static final RegistryObject<SimpleParticleType> STARLIGHT =
            PARTICLE_TYPES.register("starlight", () -> new SimpleParticleType(false));

    /** 星尘：暗、慢、飘，用在法阵外围 */
    public static final RegistryObject<SimpleParticleType> STARDUST =
            PARTICLE_TYPES.register("stardust", () -> new SimpleParticleType(false));
}
