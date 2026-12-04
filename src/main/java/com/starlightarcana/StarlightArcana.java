package com.starlightarcana;

import com.mojang.logging.LogUtils;
import com.starlightarcana.registry.ModAttributes;
import com.starlightarcana.registry.ModEntities;
import com.starlightarcana.registry.ModItems;
import com.starlightarcana.registry.ModParticles;
import com.starlightarcana.registry.ModSchools;
import com.starlightarcana.registry.ModSpells;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/**
 * Starlight Arcana — an addon for Iron's Spells 'n Spellbooks (1.20.1 / Forge).
 *
 * <p>Everything registers through one mod event bus. Order does not matter for the
 * deferred registers themselves, because Forge fires one RegisterEvent per registry and
 * SchoolType only resolves its attribute suppliers lazily.
 */
@Mod(StarlightArcana.MODID)
public class StarlightArcana {

    public static final String MODID = "starlight_arcana";
    public static final Logger LOGGER = LogUtils.getLogger();

    public StarlightArcana() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModAttributes.ATTRIBUTES.register(modBus);
        ModSchools.SCHOOLS.register(modBus);
        ModSpells.SPELLS.register(modBus);
        ModEntities.ENTITIES.register(modBus);
        ModParticles.PARTICLE_TYPES.register(modBus);
        ModItems.ITEMS.register(modBus);

        LOGGER.info("[Starlight Arcana] loaded");
    }
}
