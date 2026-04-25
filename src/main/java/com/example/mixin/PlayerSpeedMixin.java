package com.example.mixin;

import com.example.stats.NinjaCombatLogic;
import com.example.stats.NinjaStats;
import com.example.stats.NinjaStatsAttachment;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(ServerPlayer.class)
public class PlayerSpeedMixin {

    @Unique
    private static final UUID SPEED_STAT_MOD_UUID = UUID.fromString("e4d84b3b-3dcf-44de-af58-21f3b6df3f43");

    @Unique
    private int lastEffectiveSpeed = Integer.MIN_VALUE;

    @Unique
    private boolean lastSprintingState = false;

    @Inject(method = "tick", at = @At("HEAD"))
    private void applySpeedStat(CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        NinjaStats stats = ((NinjaStatsAttachment) player).getNinjaStats();
        int effectiveSpeed = stats.getEffectiveSpeed();
        boolean sprinting = player.isSprinting();

        if (effectiveSpeed == lastEffectiveSpeed && sprinting == lastSprintingState) {
            return;
        }
        lastEffectiveSpeed = effectiveSpeed;
        lastSprintingState = sprinting;

        var attr = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (attr != null) {
            attr.removeModifier(SPEED_STAT_MOD_UUID);
            double bonus = NinjaCombatLogic.getWalkSpeedBonus(effectiveSpeed);
            if (sprinting) {
                bonus += NinjaCombatLogic.getSprintSpeedBonus(effectiveSpeed);
            }
            if (bonus > 0) {
                attr.addTransientModifier(new AttributeModifier(
                        SPEED_STAT_MOD_UUID,
                        "ninja_speed_stat",
                        bonus,
                        AttributeModifier.Operation.ADDITION
                ));
            }
        }
    }
}
