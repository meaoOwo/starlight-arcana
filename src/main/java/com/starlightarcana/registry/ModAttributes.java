package com.starlightarcana.registry;

import com.starlightarcana.StarlightArcana;
import io.redspace.ironsspellbooks.api.attribute.MagicRangedAttribute;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * The two attributes a spell school needs: spell power (offence) and spell resistance (defence).
 *
 * <p>MagicRangedAttribute extends vanilla RangedAttribute and implements IMagicAttribute, which is
 * what Iron's Spells uses to recognise an attribute as a magic one.
 */
@Mod.EventBusSubscriber(modid = StarlightArcana.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModAttributes {

    public static final DeferredRegister<Attribute> ATTRIBUTES =
            DeferredRegister.create(ForgeRegistries.ATTRIBUTES, StarlightArcana.MODID);

    public static final RegistryObject<Attribute> STARLIGHT_SPELL_POWER = ATTRIBUTES.register(
            "starlight_spell_power",
            () -> new MagicRangedAttribute("attribute.starlight_arcana.starlight_spell_power",
                    1.0D, 0.0D, 10.0D).setSyncable(true));

    public static final RegistryObject<Attribute> STARLIGHT_SPELL_RESISTANCE = ATTRIBUTES.register(
            "starlight_spell_resistance",
            () -> new MagicRangedAttribute("attribute.starlight_arcana.starlight_spell_resistance",
                    0.0D, -10.0D, 10.0D).setSyncable(true));

    /**
     * Without this every living entity lacks the attributes, so getAttributeValue() throws.
     */
    @SubscribeEvent
    public static void onEntityAttributeModification(EntityAttributeModificationEvent event) {
        event.getTypes().forEach(entityType -> {
            event.add(entityType, STARLIGHT_SPELL_POWER.get());
            event.add(entityType, STARLIGHT_SPELL_RESISTANCE.get());
        });
    }
}
