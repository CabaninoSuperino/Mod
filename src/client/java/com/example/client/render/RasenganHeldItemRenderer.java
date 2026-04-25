package com.example.client.render;

import com.example.client.render.model.RasenganHeldItemModel;
import com.example.items.technique.RasenganHeldItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import com.example.technique.TechniqueInputController;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public final class RasenganHeldItemRenderer extends GeoItemRenderer<RasenganHeldItem> {

    public RasenganHeldItemRenderer() {
        super(new RasenganHeldItemModel());
    }

    @Override
    public void preRender(PoseStack poseStack, RasenganHeldItem animatable, BakedGeoModel model,
                          MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender,
                          float partialTick, int packedLight, int packedOverlay,
                          float red, float green, float blue, float alpha) {
        if (this.renderPerspective == ItemDisplayContext.GUI) {
            poseStack.scale(0.001f, 0.001f, 0.001f);
        } else if (this.renderPerspective == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND
                || this.renderPerspective == ItemDisplayContext.FIRST_PERSON_LEFT_HAND) {
            float side = this.renderPerspective == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND ? 1.0f : -1.0f;
            boolean extended = Minecraft.getInstance().player != null
                    && TechniqueInputController.isRasenganExtended(Minecraft.getInstance().player);
            if (extended) {
                poseStack.translate(side * 0.06f, 0.26f, -0.18f);
                poseStack.scale(1.18f, 1.18f, 1.18f);
            } else {
                poseStack.translate(side * 0.03f, 0.22f, -0.01f);
                poseStack.scale(1.10f, 1.10f, 1.10f);
            }
        }

        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender,
                partialTick, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
