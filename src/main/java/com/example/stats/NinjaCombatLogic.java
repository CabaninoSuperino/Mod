package com.example.stats;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;

import java.util.Collection;

public final class NinjaCombatLogic {

    private NinjaCombatLogic() {
    }

    public static float getArmorWeight(Player player) {
        float armorWeight = 0.0f;
        for (ItemStack armor : player.getArmorSlots()) {
            if (armor.getItem() instanceof ArmorItem armorItem) {
                armorWeight += armorItem.getMaterial().getDefenseForType(armorItem.getType());
            }
        }
        return armorWeight;
    }

    public static float getWeaponWeight(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0.0f;
        }

        Collection<AttributeModifier> speedModifiers =
                stack.getAttributeModifiers(EquipmentSlot.MAINHAND).get(Attributes.ATTACK_SPEED);
        if (speedModifiers.isEmpty()) {
            return 0.0f;
        }

        double attackSpeedDelta = speedModifiers.iterator().next().getAmount();
        return (float) Math.max(0.0, (4.0 - (4.0 + attackSpeedDelta)) * 1.5);
    }

    public static float getTotalWeight(Player player) {
        return getArmorWeight(player) + getWeaponWeight(player.getMainHandItem());
    }

    public static float getCarryCapacity(int strength) {
        return 12.0f + strength * 3.0f;
    }

    public static float getOverload(int strength, Player player) {
        return Math.max(0.0f, getTotalWeight(player) - getCarryCapacity(strength));
    }

    public static int getWeightStrengthPenalty(int strength, Player player) {
        return Math.min(2, Math.round(getOverload(strength, player) * 0.18f));
    }

    public static int getWeightSpeedPenaltyDisplay(int strength, Player player) {
        return Math.min(2, Math.round(getOverload(strength, player) * 0.14f));
    }

    public static double getWeightSpeedPenalty(int strength, Player player) {
        return Math.min(0.055, getOverload(strength, player) * 0.018);
    }

    public static double getAttackDamageBonus(int strength, Player player) {
        float effectiveStrength = Math.max(0.0f, strength - getWeightStrengthPenalty(strength, player));
        return Math.max(0.0f, effectiveStrength - 1.0f) * 0.12;
    }

    public static double getAttackSpeedBonus(int strength, Player player) {
        float effectiveStrength = Math.max(0.0f, strength - getWeightStrengthPenalty(strength, player));
        double baseBonus = Math.max(0.0f, effectiveStrength - 1.0f) * 0.08;
        double overloadPenalty = Math.min(0.25, getOverload(strength, player) * 0.04);
        return baseBonus - overloadPenalty;
    }

    public static float getThrowSpeedBonus(int strength, Player player) {
        float effectiveStrength = Math.max(0.0f, strength - getWeightStrengthPenalty(strength, player));
        return Math.min(Math.max(0.0f, effectiveStrength - 1.0f) * 0.05f, 0.5f);
    }

    public static double getWalkSpeedBonus(int speed) {
        return Math.min(0.03, Math.max(0, speed - 1) * 0.0035);
    }

    public static double getSprintSpeedBonus(int speed) {
        return Math.min(0.012, Math.max(0, speed - 1) * 0.0015);
    }

    public static float getSprintChakraCost(int speed, int strength, int control) {
        int speedGap = Math.max(0, speed - strength);
        float baseCost = 0.45f;
        float speedCost = Math.max(0, speed - 1) * 0.08f;
        float gapCost = speedGap * 0.18f;
        float controlMultiplier = Math.max(0.45f, 1.0f - Math.max(0, control - 1) * 0.06f);
        return (baseCost + speedCost + gapCost) * controlMultiplier;
    }

    public static int getSprintCooldownTicks(int speed) {
        return Math.min(80, 20 + Math.max(0, speed - 1) * 6);
    }

    public static float getSprintFatigueGain(int speed, int strength) {
        return 0.03f + Math.max(0, speed - strength) * 0.12f;
    }

    public static float getSprintFatigueRecovery() {
        return 0.16f;
    }

    public static float getSprintFatigueThreshold(int strength) {
        return 6.0f + Math.max(0, strength - 1) * 2.5f;
    }

    public static boolean shouldLockSprint(float fatigue, int strength) {
        return fatigue > getSprintFatigueThreshold(strength);
    }

    public static double getSprintFatiguePenalty(float fatigue, int strength) {
        float threshold = getSprintFatigueThreshold(strength);
        if (fatigue <= threshold) {
            return 0.0;
        }

        float overflow = fatigue - threshold;
        return Math.min(0.03, 0.01 + overflow * 0.004);
    }

    public static int getDisplayedWeightPenalty(int strength, Player player) {
        return getWeightStrengthPenalty(strength, player);
    }
}
