package com.starlightarcana.registry;

import com.starlightarcana.StarlightArcana;
import com.starlightarcana.entity.StarlightCircleEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, StarlightArcana.MODID);

    public static final RegistryObject<EntityType<StarlightCircleEntity>> STARLIGHT_CIRCLE =
            ENTITIES.register("starlight_circle", () -> EntityType.Builder
                    .<StarlightCircleEntity>of(StarlightCircleEntity::new, MobCategory.MISC)
                    .sized(0.1F, 0.1F)
                    .clientTrackingRange(10)
                    .updateInterval(5)
                    .build(new ResourceLocation(StarlightArcana.MODID, "starlight_circle").toString()));
}
