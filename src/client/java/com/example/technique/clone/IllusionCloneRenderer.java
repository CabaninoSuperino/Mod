package com.example.technique.clone;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

public class IllusionCloneRenderer extends MobRenderer<IllusionCloneEntity, PlayerModel<IllusionCloneEntity>> {

    private final PlayerModel<IllusionCloneEntity> defaultModel;
    private final PlayerModel<IllusionCloneEntity> slimModel;

    public IllusionCloneRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5f);
        this.defaultModel = this.model;
        this.slimModel = new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER_SLIM), true);
        this.addLayer(new IllusionCloneArmorLayer(this, context, false));
        this.addLayer(new IllusionCloneArmorLayer(this, context, true));
    }

    @Override
    public void render(IllusionCloneEntity entity, float entityYaw, float partialTicks,
                       com.mojang.blaze3d.vertex.PoseStack poseStack,
                       net.minecraft.client.renderer.MultiBufferSource buffer, int packedLight) {
        this.model = usesSlimArms(entity) ? this.slimModel : this.defaultModel;
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(IllusionCloneEntity entity) {
        UUID ownerUuid = entity.getOwnerUuid();
        if (ownerUuid != null && Minecraft.getInstance().level != null) {
            var player = Minecraft.getInstance().level.getPlayerByUUID(ownerUuid);
            if (player instanceof AbstractClientPlayer clientPlayer) {
                return clientPlayer.getSkinTextureLocation();
            }
        }
        return DefaultPlayerSkin.getDefaultSkin(ownerUuid == null ? entity.getUUID() : ownerUuid);
    }

    static boolean usesSlimArms(IllusionCloneEntity entity) {
        UUID ownerUuid = entity.getOwnerUuid();
        if (ownerUuid != null && Minecraft.getInstance().level != null) {
            var player = Minecraft.getInstance().level.getPlayerByUUID(ownerUuid);
            if (player instanceof AbstractClientPlayer clientPlayer) {
                return "slim".equals(clientPlayer.getModelName());
            }
        }
        return false;
    }
}
