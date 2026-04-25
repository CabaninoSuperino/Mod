package com.example.client.render;

import com.example.client.render.model.FireballTechniqueGeoModel;
import com.example.technique.fire.FireballTechniqueEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public final class FireballTechniqueGeoRenderer extends GeoEntityRenderer<FireballTechniqueEntity> {

    public FireballTechniqueGeoRenderer(EntityRendererProvider.Context context) {
        super(context, new FireballTechniqueGeoModel());
        this.shadowRadius = 0.0f;
    }

    @Override
    protected void applyRotations(FireballTechniqueEntity entity, PoseStack poseStack, float ageInTicks, float rotationYaw, float partialTick) {
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0f));
    }

    @Override
    public void preRender(PoseStack poseStack, FireballTechniqueEntity animatable, BakedGeoModel model,
                          MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender,
                          float partialTick, int packedLight, int packedOverlay,
                          float red, float green, float blue, float alpha) {
        float scale = Math.max(animatable.isChargingVisual() ? 0.42f : 0.92f,
                animatable.getVisualScale() * animatable.getPowerScale());
        poseStack.scale(scale, scale, scale);
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender,
                partialTick, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
