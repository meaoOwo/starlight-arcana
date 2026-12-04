package com.starlightarcana.spell;

import com.starlightarcana.entity.StarlightCircleEntity;
import com.starlightarcana.registry.ModParticles;
import com.starlightarcana.registry.ModSchools;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.Utils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * 星界之帷 — 瞬发自身增益，脚下升起法阵，外圈飘一圈星尘。
 */
public class AstralVeilSpell extends AbstractSpell {

    private final DefaultConfig defaultConfig = new DefaultConfig()
            .setMinRarity(SpellRarity.UNCOMMON)
            .setSchoolResource(ModSchools.STARLIGHT_ID)
            .setMaxLevel(8)
            .setCooldownSeconds(25.0D)
            .build();

    public AstralVeilSpell() {
        this.baseManaCost = 30;
        this.manaCostPerLevel = 8;
        this.baseSpellPower = 1;
        this.spellPowerPerLevel = 1;
        this.castTime = 0;
    }

    @Override
    public ResourceLocation getSpellResource() {
        return new ResourceLocation(com.starlightarcana.StarlightArcana.MODID, "astral_veil");
    }

    @Override
    public DefaultConfig getDefaultConfig() {
        return defaultConfig;
    }

    @Override
    public CastType getCastType() {
        return CastType.INSTANT;
    }

    @Override
    public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
        return List.of(
                Component.translatable("ui.starlight_arcana.duration", Utils.timeFromTicks(getDuration(spellLevel), 1)),
                Component.translatable("ui.starlight_arcana.absorption", getSpellPower(spellLevel, caster))
        );
    }

    private int getDuration(int spellLevel) {
        return 100 + 40 * spellLevel;
    }

    @Override
    public void onCast(Level level, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
        int duration = getDuration(spellLevel);
        entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, duration, 1));
        entity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, duration, 0, false, true, true));

        if (level instanceof ServerLevel serverLevel) {
            // 脚下一圈法阵
            serverLevel.addFreshEntity(
                    new StarlightCircleEntity(level, entity.getX(), entity.getY() + 0.01D, entity.getZ()));

            // 外围一圈星尘，慢慢飘散
            final int points = 48;
            for (int i = 0; i < points; i++) {
                double angle = i / (double) points * Math.PI * 2.0D;
                double radius = 2.6D;
                serverLevel.sendParticles(ModParticles.STARDUST.get(),
                        entity.getX() + Math.cos(angle) * radius,
                        entity.getY() + 0.1D,
                        entity.getZ() + Math.sin(angle) * radius,
                        1, 0.0D, 0.04D, 0.0D, 0.0D);
            }

            // 身体周围上浮的亮光
            serverLevel.sendParticles(ModParticles.STARLIGHT.get(),
                    entity.getX(), entity.getY() + entity.getBbHeight() * 0.5D, entity.getZ(),
                    16, 0.4D, 0.6D, 0.4D, 0.03D);
        }

        super.onCast(level, spellLevel, entity, castSource, playerMagicData);
    }
}
