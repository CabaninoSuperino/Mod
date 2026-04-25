package com.example.mixin;

import com.example.technique.weapon.TechniqueHeldItemController;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public class TechniqueHeldItemMixin {

    @Inject(method = "tick", at = @At("TAIL"))
    private void jitsufight$tickHeldTechnique(CallbackInfo ci) {
        TechniqueHeldItemController.tick((ServerPlayer) (Object) this);
    }
}
