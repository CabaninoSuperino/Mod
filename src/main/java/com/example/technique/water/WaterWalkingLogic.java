package com.example.technique.water;

import com.example.effect.ModEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.FluidState;

public final class WaterWalkingLogic {

    private WaterWalkingLogic() {
    }

    public static boolean isWaterWalkingActive(Player player) {
        return player.hasEffect(ModEffects.WATER_WALKING) && !player.isShiftKeyDown();
    }

    public static boolean isWalkingOnWaterSurface(Player player) {
        if (!isWaterWalkingActive(player) || player.isUnderWater()) {
            return false;
        }

        BlockPos supportPos = BlockPos.containing(player.getX(), player.getBoundingBox().minY - 0.05, player.getZ());
        BlockPos supportBelowPos = supportPos.below();
        FluidState supportFluid = player.level().getFluidState(supportPos);
        FluidState supportBelowFluid = player.level().getFluidState(supportBelowPos);
        return supportFluid.is(FluidTags.WATER) || supportBelowFluid.is(FluidTags.WATER);
    }
}
