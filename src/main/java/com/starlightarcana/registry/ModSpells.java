package com.starlightarcana.registry;

import com.starlightarcana.StarlightArcana;
import com.starlightarcana.spell.AstralVeilSpell;
import com.starlightarcana.spell.CometStrikeSpell;
import com.starlightarcana.spell.StarblinkSpell;
import com.starlightarcana.spell.StarlightBoltSpell;
import com.starlightarcana.spell.StarlightNovaSpell;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * 本模组的法术注册表。
 * SpellRegistry.SPELL_REGISTRY_KEY 是铁魔法自己的注册键。
 */
public class ModSpells {

    public static final DeferredRegister<AbstractSpell> SPELLS =
            DeferredRegister.create(SpellRegistry.SPELL_REGISTRY_KEY, StarlightArcana.MODID);

    /** COMMON · LONG · 射线贯穿 */
    public static final RegistryObject<AbstractSpell> STARLIGHT_BOLT =
            SPELLS.register("starlight_bolt", StarlightBoltSpell::new);

    /** UNCOMMON · INSTANT · 自身增益 */
    public static final RegistryObject<AbstractSpell> ASTRAL_VEIL =
            SPELLS.register("astral_veil", AstralVeilSpell::new);

    /** RARE · INSTANT · 范围清场 + 击退 */
    public static final RegistryObject<AbstractSpell> STARLIGHT_NOVA =
            SPELLS.register("starlight_nova", StarlightNovaSpell::new);

    /** UNCOMMON · INSTANT · 短距瞬移 */
    public static final RegistryObject<AbstractSpell> STARBLINK =
            SPELLS.register("starblink", StarblinkSpell::new);

    /** EPIC · LONG · 远程落点打击 */
    public static final RegistryObject<AbstractSpell> COMET_STRIKE =
            SPELLS.register("comet_strike", CometStrikeSpell::new);
}
