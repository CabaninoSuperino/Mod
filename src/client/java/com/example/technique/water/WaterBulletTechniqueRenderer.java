package com.example.technique.water;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class WaterBulletTechniqueRenderer extends EntityRenderer<WaterBulletTechniqueEntity> {

    private static final ResourceLocation TEXTURE = new ResourceLocation("jitsufight", "textures/gui/technique/water.png");

    public WaterBulletTechniqueRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(WaterBulletTechniqueEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
        poseStack.mulPose(Axis.ZP.rotationDegrees((entity.tickCount + partialTick) * 10.0f));
        float scale = 0.55f * entity.getPowerScale();
        poseStack.scale(scale, scale, scale);

        Matrix4f matrix = poseStack.last().pose();
        Matrix3f normalMatrix = poseStack.last().normal();
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(TEXTURE));

        drawQuad(consumer, matrix, normalMatrix, packedLight, 1.0f, 170, 225, 255, 235);
        drawQuad(consumer, matrix, normalMatrix, packedLight, 0.64f, 110, 190, 255, 220);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    private void drawQuad(VertexConsumer consumer, Matrix4f matrix, Matrix3f normalMatrix, int packedLight,
                          float size, int r, int g, int b, int a) {
        float half = 0.5f * size;
        vertex(consumer, matrix, normalMatrix, -half, -half, 0.0f, 0.0f, 1.0f, packedLight, r, g, b, a);
        vertex(consumer, matrix, normalMatrix, half, -half, 0.0f, 1.0f, 1.0f, packedLight, r, g, b, a);
        vertex(consumer, matrix, normalMatrix, half, half, 0.0f, 1.0f, 0.0f, packedLight, r, g, b, a);
        vertex(consumer, matrix, normalMatrix, -half, half, 0.0f, 0.0f, 0.0f, packedLight, r, g, b, a);
    }

    private void vertex(VertexConsumer consumer, Matrix4f matrix, Matrix3f normalMatrix,
                        float x, float y, float z, float u, float v, int packedLight, int r, int g, int b, int a) {
        consumer.vertex(matrix, x, y, z)
                .color(r, g, b, a)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(packedLight)
                .normal(normalMatrix, 0.0f, 0.0f, 1.0f)
                .endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(WaterBulletTechniqueEntity entity) {
        return TEXTURE;
    }
}
