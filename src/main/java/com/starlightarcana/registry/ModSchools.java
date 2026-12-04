package com.starlightarcana.registry;

import com.starlightarcana.StarlightArcana;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * A custom school: Starlight.
 *
 * <p>SchoolType's 7-argument constructor (verified against irons_spellbooks 1.20.1-3.16.4) is:
 * (id, focus item tag, display name, power attribute supplier, resistance attribute supplier,
 *  default cast sound supplier, damage type key).
 *
 * <p>We borrow {@link DamageTypes#MAGIC} so no datapack damage type is needed for v0.1.
 * If you want school-specific damage/resistance later, add
 * data/starlight_arcana/damage_type/starlight_magic.json and switch this key to it.
 */
public class ModSchools {

    public static final DeferredRegister<SchoolType> SCHOOLS =
            DeferredRegister.create(SchoolRegistry.SCHOOL_REGISTRY_KEY, StarlightArcana.MODID);

    public static final ResourceLocation STARLIGHT_ID =
            new ResourceLocation(StarlightArcana.MODID, "starlight");

    public static final RegistryObject<SchoolType> STARLIGHT =
            SCHOOLS.register("starlight", ModSchools::createStarlight);

    private static SchoolType createStarlight() {
        return new SchoolType(
                STARLIGHT_ID,
                TagKey.create(Registries.ITEM, new ResourceLocation(StarlightArcana.MODID, "starlight_focus")),
                Component.translatable("school.starlight_arcana.starlight"),
                ModAttributes.STARLIGHT_SPELL_POWER,
                ModAttributes.STARLIGHT_SPELL_RESISTANCE,
                () -> SoundEvents.AMETHYST_BLOCK_CHIME,
                DamageTypes.MAGIC
        );
    }
}
