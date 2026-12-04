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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 星陨 — 瞄准远处的地面，从天上砸一颗星下来。
 *
 * <p>视觉上分两段：先是从高空垂直落下的密集拖尾，再是落地时的环形冲击。
 * 伤害在落点半径内结算，给高等级多 0.4 格半径。
 */
public class CometStrikeSpell extends AbstractSpell {

    private final DefaultConfig defaultConfig = new DefaultConfig()
            .setMinRarity(SpellRarity.EPIC)
            .setSchoolResource(ModSchools.STARLIGHT_ID)
            .setMaxLevel(8)
            .setCooldownSeconds(20.0D)
            .build();

    public CometStrikeSpell() {
        this.baseManaCost = 60;
        this.manaCostPerLevel = 15;
        this.baseSpellPower = 12;
        this.spellPowerPerLevel = 3;
        this.castTime = 30;
    }

    @Override
    public ResourceLocation getSpellResource() {
        return new ResourceLocation(com.starlightarcana.StarlightArcana.MODID, "comet_strike");
    }

    @Override
    public DefaultConfig getDefaultConfig() {
        return defaultConfig;
    }

    @Override
    public CastType getCastType() {
        return CastType.LONG;
    }

    private float getImpactRadius(int spellLevel) {
        return 2.5F + 0.4F * spellLevel;
    }

    @Override
    public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
        return List.of(
                Component.translatable("ui.starlight_arcana.damage",
                        Utils.stringTruncation(getSpellPower(spellLevel, caster), 1)),
                Component.translatable("ui.starlight_arcana.radius",
                        Utils.stringTruncation(getImpactRadius(spellLevel), 1))
        );
    }

    @Override
    public void onCast(Level level, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
        final double range = 48.0D;
        HitResult hit = entity.pick(range, 0.0F, false);
        Vec3 impact = hit.getLocation();

        final float radius = getImpactRadius(spellLevel);
        final float damage = getSpellPower(spellLevel, entity);

        if (!level.isClientSide) {
            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
                    new net.minecraft.world.phys.AABB(impact, impact).inflate(radius),
                    e -> e != entity && e.isAlive() && !e.isAlliedTo(entity))) {
                target.hurt(level.damageSources().indirectMagic(entity, entity), damage);
            }
        }

        if (level instanceof ServerLevel serverLevel) {
            // 从 24 格高空垂直落下，越接近地面越密
            final int steps = 40;
            for (int i = 0; i < steps; i++) {
                double t = i / (double) (steps - 1);
                double y = impact.y + 24.0D * (1.0D - t);
                // 轻微螺旋，避免一条死直线
                double swirl = 0.35D * (1.0D - t);
                double angle = t * Math.PI * 6.0D;
                serverLevel.sendParticles(ModParticles.STARLIGHT.get(),
                        impact.x + Math.cos(angle) * swirl,
                        y,
                        impact.z + Math.sin(angle) * swirl,
                        1, 0.05D, 0.05D, 0.05D, 0.02D);
            }

            // 落地冲击：两圈星尘
            for (int ring = 0; ring < 2; ring++) {
                double r = radius * (0.5D + 0.5D * ring);
                int points = 36 + ring * 18;
                for (int i = 0; i < points; i++) {
                    double angle = i / (double) points * Math.PI * 2.0D;
                    serverLevel.sendParticles(ModParticles.STARDUST.get(),
                            impact.x + Math.cos(angle) * r,
                            impact.y + 0.15D,
                            impact.z + Math.sin(angle) * r,
                            1, 0.0D, 0.08D, 0.0D, 0.0D);
                }
            }

            serverLevel.addFreshEntity(
                    new StarlightCircleEntity(level, impact.x, impact.y + 0.01D, impact.z));

            serverLevel.playSound(null, impact.x, impact.y, impact.z,
                    SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.0F, 1.4F);
        }

        super.onCast(level, spellLevel, entity, castSource, playerMagicData);
    }
}
