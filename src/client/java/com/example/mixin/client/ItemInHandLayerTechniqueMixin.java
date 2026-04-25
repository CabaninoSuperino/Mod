package com.example.mixin.client;

import com.example.animation.ClientPlayerAnimationState;
import com.example.animation.HandSealPose;
import com.example.items.technique.TechniqueHeldItemMarker;
import com.example.technique.TechniqueInputController;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandLayer.class)
public class ItemInHandLayerTechniqueMixin {

    @Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
    private void jitsufight$hideThirdPersonHeldItem(LivingEntity livingEntity, ItemStack stack,
                                                    ItemDisplayContext displayContext, HumanoidArm arm,
                                                    PoseStack poseStack, MultiBufferSource buffer,
                                                    int packedLight, CallbackInfo ci) {
        if (!(livingEntity instanceof Player player)) {
            return;
        }

        boolean localTechniqueMode = Minecraft.getInstance().player != null
                && Minecraft.getInstance().player.getUUID().equals(player.getUUID())
                && TechniqueInputController.shouldHideLocalHeldItem();
        boolean activeSealPose = ClientPlayerAnimationState.getHandSealPose(player.getUUID()) != HandSealPose.NONE;

        if (stack.getItem() instanceof TechniqueHeldItemMarker) {
            return;
        }

        if (localTechniqueMode || activeSealPose) {
            ci.cancel();
        }
    }
}
