package com.example.mixin;

import com.example.stats.NinjaStats;
import com.example.stats.NinjaStatsAttachment;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ServerPlayer.class)
public class PlayerDurabilityMixin {

    @ModifyVariable(method = "hurt", at = @At("HEAD"), argsOnly = true, index = 2)
    private float applyDurabilityStat(float amount, DamageSource source) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        NinjaStats stats = ((NinjaStatsAttachment) player).getNinjaStats();

        // Каждый уровень прочности снижает урон на 3%
        float reduction = (stats.getDurability() - 1) * 0.03f;
        reduction = Math.min(reduction, 0.75f); // максимум 75% снижения

        return amount * (1.0f - reduction);
    }
}
