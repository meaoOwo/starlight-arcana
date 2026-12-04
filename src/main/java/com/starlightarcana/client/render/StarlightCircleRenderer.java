package com.starlightarcana.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.starlightarcana.StarlightArcana;
import com.starlightarcana.entity.StarlightCircleEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

/**
 * 把一张法阵贴图平铺在地面上。
 *
 * <p>关键点：
 * <ul>
 *   <li>绕 X 轴 -90°，让四边形躺平（默认四边形是竖着的，正对摄像机）</li>
 *   <li>绕 Z 轴随时间旋转，法阵就有了“转起来”的感觉</li>
 *   <li>用 entityTranslucentEmissive，透明 + 自发光，夜里也亮</li>
 *   <li>光照用 FULL_BRIGHT，不受地形明暗影响</li>
 * </ul>
 */
public class StarlightCircleRenderer extends EntityRenderer<StarlightCircleEntity> {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation(StarlightArcana.MODID, "textures/entity/starlight_circle.png");

    private static final float RADIUS = 3.0F;
    private static final float LIFETIME = 60.0F;

    public StarlightCircleRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public void render(StarlightCircleEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {

        float time = entity.tickCount + partialTick;
        float progress = Math.min(time / LIFETIME, 1.0F);

        // 淡入淡出：0 → 1 → 0
        float alpha = (float) Math.sin(Math.PI * progress);

        // 展开：前 1/3 时间从小长到 3 格
        float grow = Math.min(progress * 3.0F, 1.0F);
        float scale = RADIUS * (0.45F + 0.55F * easeOut(grow));

        // 反向旋转的那一层，做出“双层法阵”的错位感
        float spin = time * 1.6F;

        poseStack.pushPose();
        poseStack.translate(0.0D, 0.03D, 0.0D);         // 稍微离地，避免和方块 z-fighting
        poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F)); // 躺平
        poseStack.mulPose(Axis.ZP.rotationDegrees(spin));   // 旋转

        Matrix4f matrix = poseStack.last().pose();
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityTranslucentEmissive(TEXTURE));

        // 四边形，四个角
        consumer.vertex(matrix, -scale, -scale, 0.0F)
                .color(1.0F, 1.0F, 1.0F, alpha)
                .uv(0.0F, 0.0F)
                .overlayCoords(0, 0)
                .uv2(LightTexture.FULL_BRIGHT)
                .normal(0.0F, 1.0F, 0.0F)
                .endVertex();
        consumer.vertex(matrix, -scale, scale, 0.0F)
                .color(1.0F, 1.0F, 1.0F, alpha)
                .uv(0.0F, 1.0F)
                .overlayCoords(0, 0)
                .uv2(LightTexture.FULL_BRIGHT)
                .normal(0.0F, 1.0F, 0.0F)
                .endVertex();
        consumer.vertex(matrix, scale, scale, 0.0F)
                .color(1.0F, 1.0F, 1.0F, alpha)
                .uv(1.0F, 1.0F)
                .overlayCoords(0, 0)
                .uv2(LightTexture.FULL_BRIGHT)
                .normal(0.0F, 1.0F, 0.0F)
                .endVertex();
        consumer.vertex(matrix, scale, -scale, 0.0F)
                .color(1.0F, 1.0F, 1.0F, alpha)
                .uv(1.0F, 0.0F)
                .overlayCoords(0, 0)
                .uv2(LightTexture.FULL_BRIGHT)
                .normal(0.0F, 1.0F, 0.0F)
                .endVertex();

        poseStack.popPose();

        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }

    /** 缓出，让“展开”没那么机械 */
    private static float easeOut(float t) {
        return 1.0F - (1.0F - t) * (1.0F - t);
    }

    @Override
    public ResourceLocation getTextureLocation(StarlightCircleEntity entity) {
        return TEXTURE;
    }
}
