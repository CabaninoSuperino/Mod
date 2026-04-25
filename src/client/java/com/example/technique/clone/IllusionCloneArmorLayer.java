package com.example.technique.clone;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import com.mojang.blaze3d.vertex.PoseStack;

public class IllusionCloneArmorLayer extends HumanoidArmorLayer<IllusionCloneEntity, PlayerModel<IllusionCloneEntity>, HumanoidModel<IllusionCloneEntity>> {

    private final boolean slimArmsLayer;

    public IllusionCloneArmorLayer(RenderLayerParent<IllusionCloneEntity, PlayerModel<IllusionCloneEntity>> parent,
                                   EntityRendererProvider.Context context, boolean slimArmsLayer) {
        super(
                parent,
                new HumanoidModel<>(context.bakeLayer(slimArmsLayer ? ModelLayers.PLAYER_SLIM_INNER_ARMOR : ModelLayers.PLAYER_INNER_ARMOR)),
                new HumanoidModel<>(context.bakeLayer(slimArmsLayer ? ModelLayers.PLAYER_SLIM_OUTER_ARMOR : ModelLayers.PLAYER_OUTER_ARMOR)),
                context.getModelManager()
        );
        this.slimArmsLayer = slimArmsLayer;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, IllusionCloneEntity entity,
                       float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (IllusionCloneRenderer.usesSlimArms(entity) != this.slimArmsLayer) {
            return;
        }
        super.render(poseStack, buffer, packedLight, entity, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch);
    }
}
