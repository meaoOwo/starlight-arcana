package com.starlightarcana.client.particle;

import com.starlightarcana.registry.ModParticles;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * 星辉粒子。两种用法靠构造参数区分：
 *   bright=true  → 法术弹道用的亮火花（快、短命、往上飘）
 *   bright=false → 法阵外围的星尘（慢、久、向下沉）
 */
@OnlyIn(Dist.CLIENT)
public class StarlightParticle extends TextureSheetParticle {

    private final SpriteSet sprites;
    private final float baseSize;

    protected StarlightParticle(ClientLevel level, double x, double y, double z,
                                double vx, double vy, double vz,
                                SpriteSet sprites, boolean bright) {
        super(level, x, y, z, vx, vy, vz);
        this.sprites = sprites;

        this.hasPhysics = false;
        this.friction = 0.96F;

        if (bright) {
            // 亮火花：往上浮一点，20~30 刻后消失
            this.lifetime = 18 + this.random.nextInt(10);
            this.gravity = -0.01F;
            this.quadSize = 0.10F + this.random.nextFloat() * 0.06F;
            this.rCol = 0.85F;
            this.gCol = 0.94F;
            this.bCol = 1.00F;
        } else {
            // 星尘：沉下去，活得久
            this.lifetime = 40 + this.random.nextInt(20);
            this.gravity = 0.004F;
            this.quadSize = 0.05F + this.random.nextFloat() * 0.04F;
            this.rCol = 0.55F;
            this.gCol = 0.45F;
            this.bCol = 1.00F;
        }

        this.baseSize = this.quadSize;
        this.setSpriteFromAge(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        this.setSpriteFromAge(this.sprites);

        // 生到死之间平滑淡出 + 轻微收缩
        float life = (float) this.age / (float) this.lifetime;
        this.alpha = 1.0F - life;
        this.quadSize = this.baseSize * (1.0F - 0.4F * life);

        // 缓慢自旋，避免一堆粒子看着像贴纸
        this.oRoll = this.roll;
        this.roll += 0.05F;
    }

    @Override
    public ParticleRenderType getRenderType() {
        // 半透明、发光、受光照影响小 —— 魔法粒子的常用组合
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    /** 注册用的工厂：bright 决定用哪种粒子 */
    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;
        private final boolean bright;

        public Provider(SpriteSet sprites, boolean bright) {
            this.sprites = sprites;
            this.bright = bright;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level,
                                       double x, double y, double z,
                                       double vx, double vy, double vz) {
            return new StarlightParticle(level, x, y, z, vx, vy, vz, this.sprites, this.bright);
        }
    }

    /** 给 ModParticles 用的小工具 */
    public static ParticleProvider<SimpleParticleType> brightProvider(SpriteSet sprites) {
        return new Provider(sprites, true);
    }

    public static ParticleProvider<SimpleParticleType> dustProvider(SpriteSet sprites) {
        return new Provider(sprites, false);
    }

    public static SimpleParticleType brightType() {
        return ModParticles.STARLIGHT.get();
    }
}
