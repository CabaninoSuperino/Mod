package com.example.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FoodData.class)
public class HungerMixin {

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void cancelVanillaRegen(Player player, CallbackInfo ci) {
        // Hunger works as a visual chakra bar in this mod.
        // Vanilla hunger damage and natural regeneration are replaced by ChakraMixin.
        ci.cancel();
    }
}
