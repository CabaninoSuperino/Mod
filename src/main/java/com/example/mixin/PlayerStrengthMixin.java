package com.example.mixin;

import com.example.server.ServerOptimizationConfig;
import com.example.stats.NinjaCombatLogic;
import com.example.stats.NinjaStats;
import com.example.stats.NinjaStatsAttachment;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(ServerPlayer.class)
public class PlayerStrengthMixin {

    @Unique private static final UUID WEIGHT_SPEED_MOD_UUID = UUID.fromString("0c6a5d2f-c3bf-47c3-8235-f10dfa2e1c44");
    @Unique private static final UUID DAMAGE_MOD_UUID = UUID.fromString("b2c3d4e5-f6a7-8901-bcde-f12345678901");
    @Unique private static final UUID ATTACK_SPEED_MOD_UUID = UUID.fromString("c3d4e5f6-a7b8-9012-cdef-123456789012");

    @Unique private int lastArmorHash = 0;
    @Unique private int lastStrength = 0;
    @Unique private int lastSpeed = 0;
    @Unique private String lastWeapon = "";

    @Inject(method = "tick", at = @At("HEAD"))
    private void applyNinjaPhysicalAttributes(CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        NinjaStats stats = ((NinjaStatsAttachment) player).getNinjaStats();

        int strength = stats.getEffectiveStrength();
        int speed = stats.getEffectiveSpeed();
        String currentWeapon = player.getMainHandItem().getDescriptionId();
        int currentArmorHash = getArmorHash(player);

        if (strength == lastStrength
                && speed == lastSpeed
                && currentWeapon.equals(lastWeapon)
                && currentArmorHash == lastArmorHash) {
            return;
        }

        lastStrength = strength;
        lastSpeed = speed;
        lastWeapon = currentWeapon;
        lastArmorHash = currentArmorHash;

        applyModifier(player, Attributes.MOVEMENT_SPEED, WEIGHT_SPEED_MOD_UUID, "ninja_speed_weight",
                -NinjaCombatLogic.getWeightSpeedPenalty(strength, player));
        applyModifier(player, Attributes.ATTACK_DAMAGE, DAMAGE_MOD_UUID, "ninja_damage",
                NinjaCombatLogic.getAttackDamageBonus(strength, player));
        applyModifier(player, Attributes.ATTACK_SPEED, ATTACK_SPEED_MOD_UUID, "ninja_attack_speed",
                NinjaCombatLogic.getAttackSpeedBonus(strength, player));

        stats.setWeightPenalty(NinjaCombatLogic.getDisplayedWeightPenalty(strength, player));
        com.example.network.StatsSyncPacket.sendIfDirty(player, ServerOptimizationConfig.get().statSyncIntervalTicks());
    }

    @Unique
    private void applyModifier(ServerPlayer player, Attribute attribute, UUID uuid, String name, double amount) {
        var attr = player.getAttribute(attribute);
        if (attr == null) {
            return;
        }

        attr.removeModifier(uuid);
        if (Math.abs(amount) > 0.0001) {
            attr.addTransientModifier(new AttributeModifier(uuid, name, amount, AttributeModifier.Operation.ADDITION));
        }
    }

    @Unique
    private int getArmorHash(ServerPlayer player) {
        int hash = 0;
        for (ItemStack armor : player.getArmorSlots()) {
            hash = hash * 31 + armor.getDescriptionId().hashCode();
        }
        return hash;
    }
}
