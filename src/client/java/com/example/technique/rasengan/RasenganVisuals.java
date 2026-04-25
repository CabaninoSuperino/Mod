package com.example.technique.rasengan;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public final class RasenganVisuals {

    private static final ResourceLocation TEXTURE = new ResourceLocation("jitsufight", "textures/gui/technique/chakra.png");

    private RasenganVisuals() {
    }

    public static void applyFirstPersonTransform(PoseStack poseStack, HumanoidArm arm) {
        float side = arm == HumanoidArm.RIGHT ? 1.0f : -1.0f;
        poseStack.translate(side * -0.10f, 0.24f, -0.18f);
        poseStack.mulPose(Axis.XP.rotationDegrees(-28.0f));
        poseStack.mulPose(Axis.YP.rotationDegrees(side * 14.0f));
        poseStack.mulPose(Axis.ZP.rotationDegrees(side * -10.0f));
    }

    public static void renderOrb(PoseStack poseStack, MultiBufferSource buffer, int packedLight, float animationTicks) {
        poseStack.pushPose();
        poseStack.translate(0.0f, 0.05f, -0.16f);
        poseStack.mulPose(Axis.ZP.rotationDegrees(animationTicks * 22.0f));
        poseStack.scale(0.72f, 0.72f, 0.72f);

        Matrix4f matrix = poseStack.last().pose();
        Matrix3f normalMatrix = poseStack.last().normal();
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(TEXTURE));

        drawQuad(consumer, matrix, normalMatrix, packedLight, 1.0f, 160, 220, 255, 230);
        drawQuad(consumer, matrix, normalMatrix, packedLight, 0.68f, 220, 245, 255, 200);

        poseStack.mulPose(Axis.ZP.rotationDegrees(90.0f));
        drawQuad(consumer, matrix, normalMatrix, packedLight, 0.92f, 120, 200, 255, 170);
        poseStack.popPose();
    }

    public static void renderThirdPersonOrb(PoseStack poseStack, MultiBufferSource buffer, int packedLight, HumanoidArm arm, float animationTicks) {
        float side = arm == HumanoidArm.RIGHT ? 1.0f : -1.0f;
        poseStack.pushPose();
        poseStack.translate(side * 0.10f, 0.38f, -0.02f);
        poseStack.mulPose(Axis.XP.rotationDegrees(-12.0f));
        poseStack.mulPose(Axis.YP.rotationDegrees(side * -8.0f));
        renderOrb(poseStack, buffer, packedLight, animationTicks);
        poseStack.popPose();
    }

    private static void drawQuad(VertexConsumer consumer, Matrix4f matrix, Matrix3f normalMatrix, int packedLight,
                                 float size, int r, int g, int b, int a) {
        float half = 0.5f * size;
        vertex(consumer, matrix, normalMatrix, -half, -half, 0.0f, 0.0f, 1.0f, packedLight, r, g, b, a);
        vertex(consumer, matrix, normalMatrix, half, -half, 0.0f, 1.0f, 1.0f, packedLight, r, g, b, a);
        vertex(consumer, matrix, normalMatrix, half, half, 0.0f, 1.0f, 0.0f, packedLight, r, g, b, a);
        vertex(consumer, matrix, normalMatrix, -half, half, 0.0f, 0.0f, 0.0f, packedLight, r, g, b, a);
    }

    private static void vertex(VertexConsumer consumer, Matrix4f matrix, Matrix3f normalMatrix,
                               float x, float y, float z, float u, float v, int packedLight, int r, int g, int b, int a) {
        consumer.vertex(matrix, x, y, z)
                .color(r, g, b, a)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(packedLight)
                .normal(normalMatrix, 0.0f, 0.0f, 1.0f)
                .endVertex();
    }
}
