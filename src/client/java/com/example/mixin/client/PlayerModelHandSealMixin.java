package com.example.mixin.client;

import com.example.animation.ClientPlayerAnimationState;
import com.example.animation.HandSealPose;
import com.example.items.technique.TechniqueHeldItemMarker;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
public abstract class PlayerModelHandSealMixin extends HumanoidModel<LivingEntity> {

    @Shadow
    public ModelPart leftSleeve;

    @Shadow
    public ModelPart rightSleeve;

    protected PlayerModelHandSealMixin(ModelPart root) {
        super(root);
    }

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void applyHandSealPose(LivingEntity entity, float limbSwing, float limbSwingAmount,
                                   float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (!(entity instanceof AbstractClientPlayer player)) {
            return;
        }

        if (player.getMainHandItem().getItem() instanceof TechniqueHeldItemMarker) {
            applyRasenganPose(player);
            this.leftSleeve.copyFrom(this.leftArm);
            this.rightSleeve.copyFrom(this.rightArm);
            return;
        }

        HandSealPose pose = ClientPlayerAnimationState.getHandSealPose(player.getUUID());
        if (pose == HandSealPose.NONE) {
            return;
        }

        this.body.xRot = 0.08f;

        switch (pose) {
            case SEAL_ONE -> {
                this.rightArm.xRot = -1.42f;
                this.rightArm.yRot = -0.25f;
                this.rightArm.zRot = 0.12f;
                this.leftArm.xRot = -1.41f;
                this.leftArm.yRot = 1.35f;
                this.leftArm.zRot = -0.62f;
            }
            case SEAL_TWO -> {
                this.rightArm.xRot = -0.35f;
                this.rightArm.yRot = -0.30f;
                this.rightArm.zRot = -0.87f;
                this.leftArm.xRot = -1.30f;
                this.leftArm.yRot = 0.50f;
                this.leftArm.zRot = -0.62f;
            }
            case SEAL_THREE -> {
                this.rightArm.xRot = -1.24f;
                this.rightArm.yRot = -0.40f;
                this.rightArm.zRot = 0.28f;
                this.leftArm.xRot = -1.24f;
                this.leftArm.yRot = 0.40f;
                this.leftArm.zRot = -0.28f;
            }
            case SEAL_FOUR -> {
                this.rightArm.xRot = -1.22f;
                this.rightArm.yRot = -0.38f;
                this.rightArm.zRot = 0.12f;
                this.leftArm.xRot = -1.26f;
                this.leftArm.yRot = 1.21f;
                this.leftArm.zRot = -0.01f;
            }
            case SEAL_FIVE -> {
                this.rightArm.xRot = -1.23f;
                this.rightArm.yRot = -0.1f;
                this.rightArm.zRot = -0.34f;
                this.leftArm.xRot = -1.23f;
                this.leftArm.yRot = 0.1f;
                this.leftArm.zRot = 0.34f;
            }
            case SEAL_SIX -> {
                this.rightArm.xRot = -1.42f;
                this.rightArm.yRot = -1.35f;
                this.rightArm.zRot = 0.63f;
                this.leftArm.xRot = -1.46f;
                this.leftArm.yRot = 0.46f;
                this.leftArm.zRot = 0.78f;
            }
            case SEAL_SEVEN -> {
                this.rightArm.xRot = -0f;
                this.rightArm.yRot = -0f;
                this.rightArm.zRot = 0f;
                this.leftArm.xRot = -1.19f;
                this.leftArm.yRot = 0.18f;
                this.leftArm.zRot = 0.80f;
            }
            case SEAL_EIGHT -> {
                this.rightArm.xRot = -1.19f;
                this.rightArm.yRot = -0.18f;
                this.rightArm.zRot = -0.80f;
                this.leftArm.xRot = 0f;
                this.leftArm.yRot = 0f;
                this.leftArm.zRot = 0f;
            }
            case NONE -> {
            }
        }

        this.leftSleeve.copyFrom(this.leftArm);
        this.rightSleeve.copyFrom(this.rightArm);
    }

    private void applyRasenganPose(AbstractClientPlayer player) {
        boolean extended = player.isLocalPlayer() && ClientPlayerAnimationState.getHandSealPose(player.getUUID()) == HandSealPose.NONE;
        HumanoidArm mainArm = player.getMainArm();
        boolean rightMain = mainArm == HumanoidArm.RIGHT;

        this.body.xRot = 0.04f;
        this.body.yRot = 0.0f;
        this.rightArm.yRot = 0.0f;
        this.leftArm.yRot = 0.0f;

        if (rightMain) {
            if (com.example.technique.TechniqueInputController.isRasenganExtended(player)) {
                this.rightArm.xRot = -1.42f;
                this.rightArm.yRot = -0.10f;
                this.rightArm.zRot = 0.02f;
                this.leftArm.xRot = -0.30f;
                this.leftArm.yRot = 0.18f;
                this.leftArm.zRot = -0.10f;
            } else {
                this.rightArm.xRot = -0.92f;
                this.rightArm.yRot = -0.18f;
                this.rightArm.zRot = 0.08f;
                this.leftArm.xRot = -0.18f;
                this.leftArm.yRot = 0.10f;
                this.leftArm.zRot = -0.04f;
            }
        } else {
            if (com.example.technique.TechniqueInputController.isRasenganExtended(player)) {
                this.leftArm.xRot = -1.42f;
                this.leftArm.yRot = 0.10f;
                this.leftArm.zRot = -0.02f;
                this.rightArm.xRot = -0.30f;
                this.rightArm.yRot = -0.18f;
                this.rightArm.zRot = 0.10f;
            } else {
                this.leftArm.xRot = -0.92f;
                this.leftArm.yRot = 0.18f;
                this.leftArm.zRot = -0.08f;
                this.rightArm.xRot = -0.18f;
                this.rightArm.yRot = -0.10f;
                this.rightArm.zRot = 0.04f;
            }
        }
    }
}
