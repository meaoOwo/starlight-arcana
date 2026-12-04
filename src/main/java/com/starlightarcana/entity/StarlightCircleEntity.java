package com.starlightarcana.entity;

import com.starlightarcana.registry.ModEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/**
 * 贴地的法阵。自己不画任何东西，纯粹是个“数据点”，
 * 由客户端 StarlightCircleRenderer 把一张贴图平铺在地面上。
 *
 * <p>为什么用实体而不是粒子：粒子永远面向摄像机、还会自转，
 * 没法做贴地的法阵。实体 + 自定义渲染器才能铺在地面并跟着世界坐标走。
 */
public class StarlightCircleEntity extends Entity {

    private static final int LIFETIME = 60;

    public StarlightCircleEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public StarlightCircleEntity(Level level, double x, double y, double z) {
        this(ModEntities.STARLIGHT_CIRCLE.get(), level);
        this.setPos(x, y, z);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.tickCount > LIFETIME) {
            this.discard();
        }
    }

    /** 法阵很大，别被原版的视距剔除掉 */
    @Override
    public boolean shouldRenderAtSqrDistance(double distanceSqr) {
        return distanceSqr < 256.0D * 256.0D;
    }

    /** 客户端看不到它自带的模型（本来就没有），但需要这条包把实体同步过去 */
    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return new ClientboundAddEntityPacket(this);
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
