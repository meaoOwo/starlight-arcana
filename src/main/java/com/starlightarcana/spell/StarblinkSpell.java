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
 * 星轨跃迁 — 沿视线方向瞬移，最多 12 格，起点和终点各留一个法阵残影。
 *
 * <p>用原版 Entity#pick 做一次方块射线检测当落点，然后往回退半格避免卡进墙里。
 * 不做「穿墙」判定，故意只在视线可达的地方落地 —— 这样不会把玩家送进基岩里。
 */
public class StarblinkSpell extends AbstractSpell {

    private final DefaultConfig defaultConfig = new DefaultConfig()
            .setMinRarity(SpellRarity.UNCOMMON)
            .setSchoolResource(ModSchools.STARLIGHT_ID)
            .setMaxLevel(6)
            .setCooldownSeconds(8.0D)
            .build();

    public StarblinkSpell() {
        this.baseManaCost = 25;
        this.manaCostPerLevel = 6;
        this.baseSpellPower = 1;
        this.spellPowerPerLevel = 1;
        this.castTime = 0;
    }

    @Override
    public ResourceLocation getSpellResource() {
        return new ResourceLocation(com.starlightarcana.StarlightArcana.MODID, "starblink");
    }

    @Override
    public DefaultConfig getDefaultConfig() {
        return defaultConfig;
    }

    @Override
    public CastType getCastType() {
        return CastType.INSTANT;
    }

    private double getRange(int spellLevel) {
        return 8.0D + 2.0D * spellLevel;
    }

    @Override
    public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
        return List.of(Component.translatable("ui.starlight_arcana.range",
                Utils.stringTruncation(getRange(spellLevel), 0)));
    }

    @Override
    public void onCast(Level level, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
        Vec3 origin = entity.position();
        Vec3 eye = entity.getEyePosition();

        HitResult hit = entity.pick(getRange(spellLevel), 0.0F, false);
        Vec3 raw = hit.getLocation();

        // 从命中点往施法者方向退半格，免得整个人卡进方块里
        Vec3 back = origin.subtract(raw);
        Vec3 dest = back.lengthSqr() > 1.0E-4D
                ? raw.add(back.normalize().scale(0.5D))
                : raw;

        if (level instanceof ServerLevel serverLevel) {
            // 起点残影
            serverLevel.addFreshEntity(
                    new StarlightCircleEntity(level, origin.x, origin.y + 0.01D, origin.z));

            // 沿途拖尾
            Vec3 from = eye;
            Vec3 to = dest.add(0.0D, 1.0D, 0.0D);
            for (int i = 0; i <= 24; i++) {
                Vec3 p = from.lerp(to, i / 24.0D);
                serverLevel.sendParticles(ModParticles.STARLIGHT.get(),
                        p.x, p.y, p.z, 1, 0.05D, 0.05D, 0.05D, 0.0D);
            }

            // 终点残影
            serverLevel.addFreshEntity(
                    new StarlightCircleEntity(level, dest.x, dest.y + 0.01D, dest.z));

            serverLevel.playSound(null, origin.x, origin.y, origin.z,
                    SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.6F);
        }

        // 真正的位移（客户端不做，由服务端同步）
        if (!level.isClientSide) {
            entity.teleportTo(dest.x, dest.y, dest.z);
            entity.hurtMarked = true;
        }

        super.onCast(level, spellLevel, entity, castSource, playerMagicData);
    }
}
