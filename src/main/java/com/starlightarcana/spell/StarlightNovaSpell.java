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
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 星辉新星 — 以自己为圆心炸开一圈星辉，把贴脸的敌人推出去。
 *
 * <p>这是学派里的「自保 + 清场」位置：伤害不高，但范围大、瞬发、带击退。
 */
public class StarlightNovaSpell extends AbstractSpell {

    private final DefaultConfig defaultConfig = new DefaultConfig()
            .setMinRarity(SpellRarity.RARE)
            .setSchoolResource(ModSchools.STARLIGHT_ID)
            .setMaxLevel(8)
            .setCooldownSeconds(12.0D)
            .build();

    public StarlightNovaSpell() {
        this.baseManaCost = 40;
        this.manaCostPerLevel = 10;
        this.baseSpellPower = 5;
        this.spellPowerPerLevel = 1;
        this.castTime = 0;
    }

    @Override
    public ResourceLocation getSpellResource() {
        return new ResourceLocation(com.starlightarcana.StarlightArcana.MODID, "starlight_nova");
    }

    @Override
    public DefaultConfig getDefaultConfig() {
        return defaultConfig;
    }

    @Override
    public CastType getCastType() {
        return CastType.INSTANT;
    }

    private float getRadius(int spellLevel) {
        return 3.5F + 0.5F * spellLevel;
    }

    @Override
    public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
        return List.of(
                Component.translatable("ui.starlight_arcana.damage",
                        Utils.stringTruncation(getSpellPower(spellLevel, caster), 1)),
                Component.translatable("ui.starlight_arcana.radius",
                        Utils.stringTruncation(getRadius(spellLevel), 1))
        );
    }

    @Override
    public void onCast(Level level, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
        final float radius = getRadius(spellLevel);
        final float damage = getSpellPower(spellLevel, entity);

        if (!level.isClientSide) {
            // 打所有活着的、不是自己人、不是自己的东西
            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
                    entity.getBoundingBox().inflate(radius),
                    e -> e != entity && e.isAlive() && !e.isAlliedTo(entity))) {

                target.hurt(level.damageSources().indirectMagic(entity, entity), damage);

                // 击退：从施法者指向目标的水平方向推出去
                Vec3 push = target.position().subtract(entity.position()).normalize().scale(0.9D);
                target.push(push.x, 0.35D, push.z);
                target.hurtMarked = true;
            }
        }

        if (level instanceof ServerLevel serverLevel) {
            // 三个同心圆环，模拟冲击波扩散
            for (int ring = 0; ring < 3; ring++) {
                double r = radius * (0.35D + 0.32D * ring);
                int points = 40 + ring * 20;
                for (int i = 0; i < points; i++) {
                    double angle = i / (double) points * Math.PI * 2.0D;
                    double x = entity.getX() + Math.cos(angle) * r;
                    double z = entity.getZ() + Math.sin(angle) * r;
                    serverLevel.sendParticles(ModParticles.STARLIGHT.get(),
                            x, entity.getY() + 0.6D, z, 1, 0.0D, 0.05D, 0.0D, 0.0D);
                }
            }

            // 中心的地面法阵，缩小一点当作爆发印记
            serverLevel.addFreshEntity(
                    new StarlightCircleEntity(level, entity.getX(), entity.getY() + 0.01D, entity.getZ()));

            serverLevel.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.2F, 0.8F);
        }

        super.onCast(level, spellLevel, entity, castSource, playerMagicData);
    }
}
