package com.example.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public final class RasenganOrbItemRenderer {

    private static final ResourceLocation TEXTURE = new ResourceLocation("jitsufight", "textures/item/rasengan_orb.png");
    private static final float TEX_SIZE = 32.0f;

    private static final CubeDef[] CUBES = new CubeDef[]{
            new CubeDef(-4, -2, -2, 1, 4, 4,
                    new FaceUv(18, 21, 1, 4),
                    new FaceUv(18, 10, 4, 4),
                    new FaceUv(19, 21, 1, 4),
                    new FaceUv(14, 18, 4, 4),
                    new FaceUv(20, 21, 1, 4),
                    new FaceUv(21, 25, 1, -4)),
            new CubeDef(-2, -2, -4, 4, 4, 1,
                    new FaceUv(6, 12, 4, 4),
                    new FaceUv(4, 20, 1, 4),
                    new FaceUv(12, 6, 4, 4),
                    new FaceUv(20, 4, 1, 4),
                    new FaceUv(5, 20, 4, 1),
                    new FaceUv(20, 9, 4, -1)),
            new CubeDef(3, -2, -2, 1, 4, 4,
                    new FaceUv(9, 20, 1, 4),
                    new FaceUv(10, 12, 4, 4),
                    new FaceUv(10, 20, 1, 4),
                    new FaceUv(14, 10, 4, 4),
                    new FaceUv(11, 20, 1, 4),
                    new FaceUv(12, 24, 1, -4)),
            new CubeDef(-2, -2, 3, 4, 4, 1,
                    new FaceUv(14, 14, 4, 4),
                    new FaceUv(13, 20, 1, 4),
                    new FaceUv(6, 16, 4, 4),
                    new FaceUv(20, 14, 1, 4),
                    new FaceUv(20, 9, 4, 1),
                    new FaceUv(18, 21, 4, -1)),
            new CubeDef(-2, 3, -2, 4, 1, 4,
                    new FaceUv(20, 18, 4, 1),
                    new FaceUv(20, 19, 4, 1),
                    new FaceUv(21, 4, 4, 1),
                    new FaceUv(5, 21, 4, 1),
                    new FaceUv(16, 6, 4, 4),
                    new FaceUv(10, 20, 4, -4)),
            new CubeDef(-2, -4, -2, 4, 1, 4,
                    new FaceUv(21, 5, 4, 1),
                    new FaceUv(21, 6, 4, 1),
                    new FaceUv(21, 7, 4, 1),
                    new FaceUv(21, 14, 4, 1),
                    new FaceUv(0, 18, 4, 4),
                    new FaceUv(18, 4, 4, -4)),
            new CubeDef(-3, -3, -3, 6, 6, 6,
                    new FaceUv(0, 0, 6, 6),
                    new FaceUv(0, 6, 6, 6),
                    new FaceUv(6, 0, 6, 6),
                    new FaceUv(6, 6, 6, 6),
                    new FaceUv(0, 12, 6, 6),
                    new FaceUv(12, 6, 6, -6))
    };

    private RasenganOrbItemRenderer() {
    }

    public static void render(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack,
                              MultiBufferSource buffer, int packedLight, int packedOverlay) {
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        float time = getAnimationTime();
        float pulse = 1.0f + Mth.sin(time * 6.0f) * 0.035f;

        poseStack.pushPose();
        applyContextScale(displayContext, poseStack);
        poseStack.scale(pulse, pulse, pulse);
        poseStack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(time * -235.0f));
        poseStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(time * -470.0f));
        poseStack.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(time * 240.0f));

        renderDebugCore(poseStack, consumer, packedLight, packedOverlay);

        for (CubeDef cube : CUBES) {
            renderCube(poseStack, consumer, packedLight, packedOverlay, cube);
        }

        poseStack.popPose();
    }

    private static float getAnimationTime() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return (System.currentTimeMillis() % 100000L) / 1000.0f;
        }
        return minecraft.level.getGameTime() + minecraft.getFrameTime();
    }

    private static void applyContextScale(ItemDisplayContext displayContext, PoseStack poseStack) {
        switch (displayContext) {
            case FIRST_PERSON_LEFT_HAND, FIRST_PERSON_RIGHT_HAND -> {
                float side = displayContext == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND ? 1.0f : -1.0f;
                poseStack.translate(side * 0.38f, 0.34f, -0.08f);
                poseStack.scale(0.46f, 0.46f, 0.46f);
            }
            case THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND -> {
                float side = displayContext == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND ? 1.0f : -1.0f;
                poseStack.translate(side * 0.10f, 0.34f, 0.02f);
                poseStack.scale(0.50f, 0.50f, 0.50f);
            }
            case GUI, GROUND, FIXED -> poseStack.scale(0.46f, 0.46f, 0.46f);
            default -> poseStack.scale(0.50f, 0.50f, 0.50f);
        }
    }

    private static void renderDebugCore(PoseStack poseStack, VertexConsumer consumer, int light, int overlay) {
        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix4f = pose.pose();
        Matrix3f matrix3f = pose.normal();

        float min = -0.45f;
        float max = 0.45f;
        vertex(consumer, matrix4f, matrix3f, light, overlay, min, min, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 1.0f);
        vertex(consumer, matrix4f, matrix3f, light, overlay, max, min, 0.0f, 1.0f, 1.0f, 0.0f, 0.0f, 1.0f);
        vertex(consumer, matrix4f, matrix3f, light, overlay, max, max, 0.0f, 1.0f, 0.0f, 0.0f, 0.0f, 1.0f);
        vertex(consumer, matrix4f, matrix3f, light, overlay, min, max, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f);

        vertex(consumer, matrix4f, matrix3f, light, overlay, min, max, -0.02f, 0.0f, 0.0f, 0.0f, 0.0f, -1.0f);
        vertex(consumer, matrix4f, matrix3f, light, overlay, max, max, -0.02f, 1.0f, 0.0f, 0.0f, 0.0f, -1.0f);
        vertex(consumer, matrix4f, matrix3f, light, overlay, max, min, -0.02f, 1.0f, 1.0f, 0.0f, 0.0f, -1.0f);
        vertex(consumer, matrix4f, matrix3f, light, overlay, min, min, -0.02f, 0.0f, 1.0f, 0.0f, 0.0f, -1.0f);
    }

    private static void renderCube(PoseStack poseStack, VertexConsumer consumer, int light, int overlay, CubeDef cube) {
        float x1 = cube.x1() / 16.0f;
        float y1 = cube.y1() / 16.0f;
        float z1 = cube.z1() / 16.0f;
        float x2 = cube.x2() / 16.0f;
        float y2 = cube.y2() / 16.0f;
        float z2 = cube.z2() / 16.0f;

        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix4f = pose.pose();
        Matrix3f matrix3f = pose.normal();

        emitFace(consumer, matrix4f, matrix3f, light, overlay, x1, y1, z1, x2, y2, z1, 0.0f, 0.0f, -1.0f, cube.north);
        emitFace(consumer, matrix4f, matrix3f, light, overlay, x2, y1, z2, x1, y2, z2, 0.0f, 0.0f, 1.0f, cube.south);
        emitFace(consumer, matrix4f, matrix3f, light, overlay, x1, y1, z2, x1, y2, z1, -1.0f, 0.0f, 0.0f, cube.west);
        emitFace(consumer, matrix4f, matrix3f, light, overlay, x2, y1, z1, x2, y2, z2, 1.0f, 0.0f, 0.0f, cube.east);
        emitFace(consumer, matrix4f, matrix3f, light, overlay, x1, y2, z1, x2, y2, z2, 0.0f, 1.0f, 0.0f, cube.up);
        emitFace(consumer, matrix4f, matrix3f, light, overlay, x1, y1, z2, x2, y1, z1, 0.0f, -1.0f, 0.0f, cube.down);
    }

    private static void emitFace(VertexConsumer consumer, Matrix4f pose, Matrix3f normalMatrix, int light, int overlay,
                                 float x1, float y1, float z1, float x2, float y2, float z2,
                                 float nx, float ny, float nz, FaceUv uv) {
        float minU = uv.minU();
        float maxU = uv.maxU();
        float minV = uv.minV();
        float maxV = uv.maxV();

        if (nx != 0.0f) {
            vertex(consumer, pose, normalMatrix, light, overlay, x1, y1, z1, minU, maxV, nx, ny, nz);
            vertex(consumer, pose, normalMatrix, light, overlay, x2, y1, z2, maxU, maxV, nx, ny, nz);
            vertex(consumer, pose, normalMatrix, light, overlay, x2, y2, z2, maxU, minV, nx, ny, nz);
            vertex(consumer, pose, normalMatrix, light, overlay, x1, y2, z1, minU, minV, nx, ny, nz);
            return;
        }

        if (ny != 0.0f) {
            vertex(consumer, pose, normalMatrix, light, overlay, x1, y1, z1, minU, maxV, nx, ny, nz);
            vertex(consumer, pose, normalMatrix, light, overlay, x2, y1, z1, maxU, maxV, nx, ny, nz);
            vertex(consumer, pose, normalMatrix, light, overlay, x2, y2, z2, maxU, minV, nx, ny, nz);
            vertex(consumer, pose, normalMatrix, light, overlay, x1, y2, z2, minU, minV, nx, ny, nz);
            return;
        }

        vertex(consumer, pose, normalMatrix, light, overlay, x1, y1, z1, minU, maxV, nx, ny, nz);
        vertex(consumer, pose, normalMatrix, light, overlay, x2, y1, z1, maxU, maxV, nx, ny, nz);
        vertex(consumer, pose, normalMatrix, light, overlay, x2, y2, z2, maxU, minV, nx, ny, nz);
        vertex(consumer, pose, normalMatrix, light, overlay, x1, y2, z2, minU, minV, nx, ny, nz);
    }

    private static void vertex(VertexConsumer consumer, Matrix4f pose, Matrix3f normalMatrix, int light, int overlay,
                               float x, float y, float z, float u, float v, float nx, float ny, float nz) {
        consumer.vertex(pose, x, y, z)
                .color(255, 255, 255, 255)
                .uv(u, v)
                .overlayCoords(overlay)
                .uv2(light)
                .normal(normalMatrix, nx, ny, nz)
                .endVertex();
    }

    private record CubeDef(
            float originX,
            float originY,
            float originZ,
            float sizeX,
            float sizeY,
            float sizeZ,
            FaceUv north,
            FaceUv east,
            FaceUv south,
            FaceUv west,
            FaceUv up,
            FaceUv down
    ) {
        private float x1() {
            return originX;
        }

        private float y1() {
            return originY;
        }

        private float z1() {
            return originZ;
        }

        private float x2() {
            return originX + sizeX;
        }

        private float y2() {
            return originY + sizeY;
        }

        private float z2() {
            return originZ + sizeZ;
        }
    }

    private record FaceUv(float u, float v, float uSize, float vSize) {
        private float minU() {
            return Math.min(u, u + uSize) / TEX_SIZE;
        }

        private float maxU() {
            return Math.max(u, u + uSize) / TEX_SIZE;
        }

        private float minV() {
            return Math.min(v, v + vSize) / TEX_SIZE;
        }

        private float maxV() {
            return Math.max(v, v + vSize) / TEX_SIZE;
        }
    }
}
