package com.example.mixin;

import com.example.effect.ModEffects;
import com.example.stats.NinjaStats;
import com.example.stats.NinjaStatsAttachment;
import com.example.technique.water.WaterWalkingLogic;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class WaterWalkingMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void tickWaterWalking(CallbackInfo ci) {
        if (!((Object) this instanceof Player player)) {
            return;
        }

        if (!player.hasEffect(ModEffects.WATER_WALKING)) {
            return;
        }

        if (!player.isAlive()) {
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.removeEffect(ModEffects.WATER_WALKING);
            }
            return;
        }

        if (player.isShiftKeyDown()) {
            return;
        }

        if (!WaterWalkingLogic.isWalkingOnWaterSurface(player)) {
            return;
        }

        int effectiveControl = 1;
        if (player instanceof NinjaStatsAttachment statsAttachment) {
            NinjaStats stats = statsAttachment.getNinjaStats();
            effectiveControl = Math.max(1, stats.getEffectiveControl());
        }

        if (player instanceof ServerPlayer serverPlayer && player.tickCount % 4 == 0) {
            NinjaStats stats = ((NinjaStatsAttachment) serverPlayer).getNinjaStats();
            float upkeepCost = Math.max(0.03f, 0.12f - (effectiveControl - 1) * 0.01f);
            if (!stats.useChakra(upkeepCost)) {
                serverPlayer.removeEffect(ModEffects.WATER_WALKING);
                serverPlayer.displayClientMessage(Component.literal("Not enough chakra for water walking"), true);
                return;
            }
        }

        if (Math.abs(player.xxa) < 0.01f && Math.abs(player.zza) < 0.01f) {
            Vec3 movement = player.getDeltaMovement();
            player.setDeltaMovement(movement.x * 0.35, movement.y, movement.z * 0.35);
        }
        player.fallDistance = 0.0f;
    }

    @Inject(method = "getWaterSlowDown", at = @At("HEAD"), cancellable = true)
    private void getWaterWalkingSlowDown(CallbackInfoReturnable<Float> cir) {
        if (!((Object) this instanceof Player player)) {
            return;
        }

        if (WaterWalkingLogic.isWalkingOnWaterSurface(player)) {
            cir.setReturnValue(1.0f);
        }
    }

}
