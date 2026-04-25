package com.example.technique.fire;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import com.mojang.math.Axis;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class FireballTechniqueRenderer extends EntityRenderer<FireballTechniqueEntity> {

    private static final ResourceLocation TEXTURE = new ResourceLocation("jitsufight", "textures/entity/fireball.png");

    public FireballTechniqueRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(FireballTechniqueEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.translate(0.0f, 0.1f, 0.0f);
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
        if (entity.isChargingVisual()) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(-(entity.tickCount + partialTick) * 12.0f));
        }

        float scale = entity.getVisualScale() * entity.getPowerScale();
        poseStack.scale(scale, scale, scale);

        Matrix4f matrix = poseStack.last().pose();
        Matrix3f normalMatrix = poseStack.last().normal();
        VertexConsumer consumer = buffer.getBuffer(net.minecraft.client.renderer.RenderType.entityTranslucent(TEXTURE));

        drawQuad(consumer, matrix, normalMatrix, packedLight, 1.0f, 255, 255, 255, 235);
        drawQuad(consumer, matrix, normalMatrix, packedLight, 0.72f, 255, 210, 120, 200);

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
                .overlayCoords(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
                .uv2(packedLight)
                .normal(normalMatrix, 0.0f, 0.0f, 1.0f)
                .endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(FireballTechniqueEntity entity) {
        return TEXTURE;
    }
}
