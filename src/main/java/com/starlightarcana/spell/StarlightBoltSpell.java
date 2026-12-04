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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 星辉之矢 — 蓄力后沿视线射出一道星辉长枪，命中处炸开一个地面法阵。
 *
 * <p>渲染分三层：
 * 1. 弹道：自定义 STARLIGHT 粒子（亮、快、往上飘）
 * 2. 命中：自定义 STARLIGHT 粒子爆散
 * 3. 地面：StarlightCircleEntity，由客户端渲染器铺一张法阵贴图
 */
public class StarlightBoltSpell extends AbstractSpell {

    private final DefaultConfig defaultConfig = new DefaultConfig()
            .setMinRarity(SpellRarity.COMMON)
            .setSchoolResource(ModSchools.STARLIGHT_ID)
            .setMaxLevel(10)
            .setCooldownSeconds(4.0D)
            .build();

    public StarlightBoltSpell() {
        this.baseManaCost = 20;
        this.manaCostPerLevel = 5;
        this.baseSpellPower = 6;
        this.spellPowerPerLevel = 1;
        this.castTime = 16;
    }

    @Override
    public ResourceLocation getSpellResource() {
        return new ResourceLocation(com.starlightarcana.StarlightArcana.MODID, "starlight_bolt");
    }

    @Override
    public DefaultConfig getDefaultConfig() {
        return defaultConfig;
    }

    @Override
    public CastType getCastType() {
        return CastType.LONG;
    }

    @Override
    public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
        return List.of(Component.translatable("ui.starlight_arcana.damage",
                Utils.stringTruncation(getSpellPower(spellLevel, caster), 1)));
    }

    @Override
    public void onCast(Level level, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
        final double range = 32.0D;
        HitResult hit = entity.pick(range, 0.0F, false);
        Vec3 from = entity.getEyePosition();
        Vec3 to = hit.getLocation();

        if (level instanceof ServerLevel serverLevel) {
            // 1. 弹道：越靠后越密，看起来像加速的光
            for (int i = 0; i <= 28; i++) {
                double t = i / 28.0D;
                Vec3 p = from.lerp(to, t);
                serverLevel.sendParticles(ModParticles.STARLIGHT.get(),
                        p.x, p.y, p.z, 1, 0.02D, 0.02D, 0.02D, 0.01D);
            }

            // 2. 命中爆散
            serverLevel.sendParticles(ModParticles.STARLIGHT.get(),
                    to.x, to.y + 0.1D, to.z, 18, 0.35D, 0.35D, 0.35D, 0.08D);
            serverLevel.sendParticles(ModParticles.STARDUST.get(),
                    to.x, to.y + 0.1D, to.z, 10, 0.5D, 0.2D, 0.5D, 0.02D);

            // 3. 地面法阵
            serverLevel.addFreshEntity(new StarlightCircleEntity(level, to.x, to.y + 0.01D, to.z));
        }

        if (hit instanceof EntityHitResult entityHit) {
            Entity target = entityHit.getEntity();
            if (target != entity) {
                float damage = getSpellPower(spellLevel, entity);
                target.hurt(level.damageSources().indirectMagic(entity, entity), damage);
            }
        }

        super.onCast(level, spellLevel, entity, castSource, playerMagicData);
    }
}
