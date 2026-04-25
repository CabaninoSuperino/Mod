package com.example.mixin;

import com.example.technique.water.WaterWalkingLogic;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityWaterWalkingMixin {
    @Inject(method = "isEyeInFluid", at = @At("HEAD"), cancellable = true)
    private void jitsufight$ignoreEyeWaterOnSurface(TagKey<Fluid> fluidTag, CallbackInfoReturnable<Boolean> cir) {
        if (!((Object) this instanceof Player player)) {
            return;
        }

        if (fluidTag == FluidTags.WATER && WaterWalkingLogic.isWalkingOnWaterSurface(player)) {
            cir.setReturnValue(false);
        }
    }
}
