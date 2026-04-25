package com.example.mixin;

import com.example.server.ServerOptimizationConfig;
import com.example.stats.NinjaCombatLogic;
import com.example.stats.NinjaStats;
import com.example.stats.NinjaStatsAttachment;
import net.minecraft.nbt.CompoundTag;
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
public class ChakraMixin {

    @Unique
    private static final UUID NINJA_DEBUFF_ID = UUID.fromString("a1b2c3d4-e5f6-7890-abcd-ef1234567890");
    @Unique
    private static final UUID SPRINT_FATIGUE_ID = UUID.fromString("d5e6f708-1a2b-43cd-9ef0-1234567890ab");

    @Unique
    private int chakraExhaustionTicks = 0;

    @Unique
    private float chakraRegenFoodBuffer = 0.0f;

    @Unique
    private int sprintCooldownTicks = 0;

    @Unique
    private float sprintFatigue = 0.0f;

    @Inject(method = "tick", at = @At("HEAD"))
    private void tickChakra(CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        NinjaStats stats = ((NinjaStatsAttachment) player).getNinjaStats();

        int foodLevel = player.getFoodData().getFoodLevel();
        float maxChakra = stats.getMaxChakra();

        boolean isActionAttempted = false;

        if (this.sprintCooldownTicks > 0) {
            this.sprintCooldownTicks--;
            player.setSprinting(false);
        }

        int effectiveStrength = Math.max(1, stats.getEffectiveStrength());
        boolean sprintLockedByFatigue = NinjaCombatLogic.shouldLockSprint(this.sprintFatigue, effectiveStrength);
        if (sprintLockedByFatigue) {
            player.setSprinting(false);
        }

        if (player.isSprinting() && player.tickCount % 4 == 0) {
            isActionAttempted = true;
            int effectiveSpeed = Math.max(1, stats.getEffectiveSpeed());
            int effectiveControl = Math.max(1, stats.getEffectiveControl());
            float sprintCost = NinjaCombatLogic.getSprintChakraCost(effectiveSpeed, effectiveStrength, effectiveControl);
            if (!stats.useChakra(sprintCost)) {
                this.sprintCooldownTicks = NinjaCombatLogic.getSprintCooldownTicks(effectiveSpeed);
                player.setSprinting(false);
            } else {
                this.sprintFatigue += NinjaCombatLogic.getSprintFatigueGain(effectiveSpeed, effectiveStrength);
            }
        }

        if ((player.getDeltaMovement().x != 0 || player.getDeltaMovement().z != 0)
                && !player.isSprinting() && player.tickCount % 10 == 0) {
            isActionAttempted = true;
            stats.useChakra(0.15f);
        }

        if (!player.isSprinting()) {
            this.sprintFatigue = Math.max(0.0f, this.sprintFatigue - NinjaCombatLogic.getSprintFatigueRecovery());
        }

        float currentChakra = stats.getCurrentChakra();
        float lifeForceFoodEfficiency = stats.getLifeForceFoodEfficiency();
        float lifeForceExhaustionResistance = stats.getLifeForceExhaustionResistance();
        int lifeForceHealInterval = stats.getLifeForceHealIntervalTicks();

        if (currentChakra <= 0.5f) {
            this.chakraExhaustionTicks++;
            int damageDelay = Math.max(20, Math.round((isActionAttempted ? 20 : 40) * lifeForceExhaustionResistance));

            if (this.chakraExhaustionTicks % damageDelay == 0) {
                player.hurt(player.damageSources().magic(), 1.0f);
                player.setSprinting(false);
            }
        } else {
            this.chakraExhaustionTicks = 0;
        }

        var moveAttr = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (moveAttr != null) {
            float exhaustion = stats.getExhaustionCoefficient();
            double targetPenalty = -(moveAttr.getBaseValue() * (exhaustion * 0.4));
            AttributeModifier currentMod = moveAttr.getModifier(NINJA_DEBUFF_ID);
            double sprintFatiguePenalty = -NinjaCombatLogic.getSprintFatiguePenalty(this.sprintFatigue, effectiveStrength);
            AttributeModifier sprintFatigueMod = moveAttr.getModifier(SPRINT_FATIGUE_ID);

            if (exhaustion > 0) {
                if (currentMod == null || Math.abs(currentMod.getAmount() - targetPenalty) > 0.001) {
                    moveAttr.removeModifier(NINJA_DEBUFF_ID);
                    moveAttr.addTransientModifier(new AttributeModifier(
                            NINJA_DEBUFF_ID,
                            "ninja_exhaustion_slow",
                            targetPenalty,
                            AttributeModifier.Operation.ADDITION
                    ));
                }
            } else if (currentMod != null) {
                moveAttr.removeModifier(NINJA_DEBUFF_ID);
            }

            if (Math.abs(sprintFatiguePenalty) > 0.0001) {
                if (sprintFatigueMod == null || Math.abs(sprintFatigueMod.getAmount() - sprintFatiguePenalty) > 0.001) {
                    moveAttr.removeModifier(SPRINT_FATIGUE_ID);
                    moveAttr.addTransientModifier(new AttributeModifier(
                            SPRINT_FATIGUE_ID,
                            "ninja_sprint_fatigue",
                            sprintFatiguePenalty,
                            AttributeModifier.Operation.ADDITION
                    ));
                }
            } else if (sprintFatigueMod != null) {
                moveAttr.removeModifier(SPRINT_FATIGUE_ID);
            }
        }

        int effectiveControl = Math.max(1, stats.getEffectiveControl());
        float regenRate = 0.09f + (effectiveControl - 1) * 0.015f;
        boolean isMoving = player.getDeltaMovement().x != 0 || player.getDeltaMovement().z != 0;

        if (foodLevel > 0 && currentChakra < maxChakra) {
            float foodMultiplier = foodLevel / 20.0f;
            float stateMultiplier;
            if (player.isSprinting()) {
                stateMultiplier = 0.3f;
            } else if (isMoving) {
                stateMultiplier = 0.75f;
            } else {
                stateMultiplier = 1.2f;
            }

            float regenAmount = regenRate * foodMultiplier * stateMultiplier;
            float beforeRegen = stats.getCurrentChakra();
            stats.regenChakra(regenAmount);
            float actualRegen = stats.getCurrentChakra() - beforeRegen;

            if (actualRegen > 0) {
                this.chakraRegenFoodBuffer += actualRegen / lifeForceFoodEfficiency;
                while (this.chakraRegenFoodBuffer >= 8.0f && player.getFoodData().getFoodLevel() > 0) {
                    player.getFoodData().setFoodLevel(player.getFoodData().getFoodLevel() - 1);
                    this.chakraRegenFoodBuffer -= 8.0f;
                }
            }
        }

        currentChakra = stats.getCurrentChakra();

        if (player.getHealth() < player.getMaxHealth() && player.tickCount % lifeForceHealInterval == 0) {
            float ratio = currentChakra / maxChakra;
            float healAmount = 0.0f;
            float chakraCost = 0.0f;
            if (ratio > 0.7f) {
                healAmount = 0.5f;
                chakraCost = Math.max(1.1f, maxChakra * 0.011f);
            } else if (ratio > 0.4f) {
                healAmount = 0.2f;
                chakraCost = Math.max(0.45f, maxChakra * 0.0045f);
            }

            if (healAmount > 0.0f && stats.useChakra(chakraCost)) {
                player.heal(healAmount);
            }
        }

        int syncInterval = ServerOptimizationConfig.get().statSyncIntervalTicks();
        if (player.tickCount % syncInterval == 0) {
            com.example.network.StatsSyncPacket.sendIfDirty(player, syncInterval);
        }
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void saveChakraState(CompoundTag tag, CallbackInfo ci) {
        CompoundTag chakraState = new CompoundTag();
        chakraState.putInt("ExhaustionTicks", this.chakraExhaustionTicks);
        chakraState.putFloat("RegenFoodBuffer", this.chakraRegenFoodBuffer);
        chakraState.putInt("SprintCooldownTicks", this.sprintCooldownTicks);
        chakraState.putFloat("SprintFatigue", this.sprintFatigue);
        tag.put("JitsuFightChakraState", chakraState);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void loadChakraState(CompoundTag tag, CallbackInfo ci) {
        if (!tag.contains("JitsuFightChakraState")) {
            this.chakraExhaustionTicks = 0;
            this.chakraRegenFoodBuffer = 0.0f;
            this.sprintCooldownTicks = 0;
            this.sprintFatigue = 0.0f;
            return;
        }

        CompoundTag chakraState = tag.getCompound("JitsuFightChakraState");
        this.chakraExhaustionTicks = chakraState.getInt("ExhaustionTicks");
        this.chakraRegenFoodBuffer = chakraState.getFloat("RegenFoodBuffer");
        this.sprintCooldownTicks = chakraState.getInt("SprintCooldownTicks");
        this.sprintFatigue = chakraState.getFloat("SprintFatigue");
    }
}
