package com.example.mixin.client;

import com.example.animation.ClientPlayerAnimationState;
import com.example.animation.HandSealPose;
import com.example.items.technique.TechniqueHeldItemMarker;
import com.example.technique.TechniqueInputController;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererTechniqueMixin {

    @Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
    private void jitsufight$renderTechniqueHand(AbstractClientPlayer player, float partialTick, float pitch,
                                                InteractionHand hand, float swingProgress, ItemStack stack,
                                                float equipProgress, PoseStack poseStack,
                                                MultiBufferSource buffer, int packedLight, CallbackInfo ci) {
        if (!player.isLocalPlayer()) {
            return;
        }

        if (stack.getItem() instanceof TechniqueHeldItemMarker) {
            return;
        }

        if (!TechniqueInputController.shouldHideLocalHeldItem()) {
            return;
        }

        HandSealPose pose = ClientPlayerAnimationState.getHandSealPose(player.getUUID());
        ci.cancel();

        if (pose == HandSealPose.NONE) {
            return;
        }

        if (hand == InteractionHand.OFF_HAND) {
            return;
        }

        HumanoidArm mainArm = player.getMainArm();
        HumanoidArm offArm = mainArm.getOpposite();

        poseStack.pushPose();
        applySealFirstPersonTransform(poseStack, pose, mainArm);
        ((ItemInHandRendererAccessor) this).jitsufight$renderPlayerArm(poseStack, buffer, packedLight, 0.0f, 0.0f, mainArm);
        poseStack.popPose();

        poseStack.pushPose();
        applySealFirstPersonTransform(poseStack, pose, offArm);
        ((ItemInHandRendererAccessor) this).jitsufight$renderPlayerArm(poseStack, buffer, packedLight, 0.0f, 0.0f, offArm);
        poseStack.popPose();
    }

    private void applySealFirstPersonTransform(PoseStack poseStack, HandSealPose pose, HumanoidArm arm) {
        float side = arm == HumanoidArm.RIGHT ? 1.0f : -1.0f;

        switch (pose) {
            case SEAL_ONE -> {
                if (arm == HumanoidArm.RIGHT) {
                    poseStack.translate(-0.02f, 0.46f, -0.19f);
                    poseStack.mulPose(Axis.XP.rotationDegrees(-52.0f));
                    poseStack.mulPose(Axis.YP.rotationDegrees(10.0f));
                    poseStack.mulPose(Axis.ZP.rotationDegrees(8.0f));
                } else {
                    poseStack.translate(0.13f, 0.38f, -0.16f);
                    poseStack.mulPose(Axis.XP.rotationDegrees(-48.0f));
                    poseStack.mulPose(Axis.YP.rotationDegrees(-32.0f));
                    poseStack.mulPose(Axis.ZP.rotationDegrees(-36.0f));
                }
            }
            case SEAL_TWO -> {
                if (arm == HumanoidArm.RIGHT) {
                    poseStack.translate(-0.08f, 0.26f, -0.18f);
                    poseStack.mulPose(Axis.XP.rotationDegrees(-18.0f));
                    poseStack.mulPose(Axis.YP.rotationDegrees(6.0f));
                    poseStack.mulPose(Axis.ZP.rotationDegrees(-52.0f));
                } else {
                    poseStack.translate(0.05f, 0.44f, -0.16f);
                    poseStack.mulPose(Axis.XP.rotationDegrees(-52.0f));
                    poseStack.mulPose(Axis.YP.rotationDegrees(-6.0f));
                    poseStack.mulPose(Axis.ZP.rotationDegrees(-18.0f));
                }
            }
            case SEAL_THREE -> {
                poseStack.translate(side * -0.01f, 0.40f, -0.18f);
                poseStack.mulPose(Axis.XP.rotationDegrees(-48.0f));
                poseStack.mulPose(Axis.YP.rotationDegrees(side * 8.0f));
                poseStack.mulPose(Axis.ZP.rotationDegrees(side * 18.0f));
            }
            case SEAL_FOUR -> {
                if (arm == HumanoidArm.RIGHT) {
                    poseStack.translate(-0.03f, 0.75f, -0.19f);
                    poseStack.mulPose(Axis.XP.rotationDegrees(-50.0f));
                    poseStack.mulPose(Axis.YP.rotationDegrees(12.0f));
                    poseStack.mulPose(Axis.ZP.rotationDegrees(6.0f));
                } else {
                    poseStack.translate(0.11f, 0.72f, -0.16f);
                    poseStack.mulPose(Axis.XP.rotationDegrees(-50.0f));
                    poseStack.mulPose(Axis.YP.rotationDegrees(-28.0f));
                    poseStack.mulPose(Axis.ZP.rotationDegrees(-6.0f));
                }
            }
            case SEAL_FIVE -> {
                poseStack.translate(side * -0.01f, 0.78f, -0.08f);
                poseStack.mulPose(Axis.XP.rotationDegrees(-34.0f));
                poseStack.mulPose(Axis.YP.rotationDegrees(side * 4.0f));
                poseStack.mulPose(Axis.ZP.rotationDegrees(side * -8.0f));
            }
            case SEAL_SIX -> {
                if (arm == HumanoidArm.RIGHT) {
                    poseStack.translate(-0.09f, 0.46f, -0.18f);
                    poseStack.mulPose(Axis.XP.rotationDegrees(-54.0f));
                    poseStack.mulPose(Axis.YP.rotationDegrees(42.0f));
                    poseStack.mulPose(Axis.ZP.rotationDegrees(36.0f));
                } else {
                    poseStack.translate(0.05f, 0.40f, -0.15f);
                    poseStack.mulPose(Axis.XP.rotationDegrees(-54.0f));
                    poseStack.mulPose(Axis.YP.rotationDegrees(-8.0f));
                    poseStack.mulPose(Axis.ZP.rotationDegrees(44.0f));
                }
            }
            case SEAL_SEVEN -> {
                if (arm == HumanoidArm.RIGHT) {
                    poseStack.translate(-0.22f, 0.02f, -0.10f);
                    poseStack.mulPose(Axis.XP.rotationDegrees(4.0f));
                    poseStack.mulPose(Axis.YP.rotationDegrees(0.0f));
                    poseStack.mulPose(Axis.ZP.rotationDegrees(0.0f));
                } else {
                    poseStack.translate(0.03f, 0.40f, -0.16f);
                    poseStack.mulPose(Axis.XP.rotationDegrees(-48.0f));
                    poseStack.mulPose(Axis.YP.rotationDegrees(-4.0f));
                    poseStack.mulPose(Axis.ZP.rotationDegrees(46.0f));
                }
            }
            case SEAL_EIGHT -> {
                if (arm == HumanoidArm.RIGHT) {
                    poseStack.translate(-0.03f, 0.40f, -0.16f);
                    poseStack.mulPose(Axis.XP.rotationDegrees(-48.0f));
                    poseStack.mulPose(Axis.YP.rotationDegrees(4.0f));
                    poseStack.mulPose(Axis.ZP.rotationDegrees(-46.0f));
                } else {
                    poseStack.translate(0.22f, 0.02f, -0.10f);
                    poseStack.mulPose(Axis.XP.rotationDegrees(0.0f));
                    poseStack.mulPose(Axis.YP.rotationDegrees(0.0f));
                    poseStack.mulPose(Axis.ZP.rotationDegrees(0.0f));
                }
            }
            case NONE -> {
            }
        }
    }

}
