package com.example.mixin.client;

import com.example.technique.TechniqueInputController;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public class MinecraftTechniqueInputMixin {

    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void jitsufight$blockVanillaUseInTechniqueMode(CallbackInfo ci) {
        if (TechniqueInputController.shouldBlockVanillaUse((Minecraft) (Object) this)) {
            ci.cancel();
        }
    }

    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void jitsufight$blockVanillaAttackInTechniqueMode(CallbackInfoReturnable<Boolean> cir) {
        if (TechniqueInputController.shouldBlockVanillaAttack((Minecraft) (Object) this)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
    private void jitsufight$blockContinuousAttackInTechniqueMode(boolean breaking, CallbackInfo ci) {
        if (TechniqueInputController.shouldBlockVanillaAttack((Minecraft) (Object) this)) {
            ci.cancel();
        }
    }
}
