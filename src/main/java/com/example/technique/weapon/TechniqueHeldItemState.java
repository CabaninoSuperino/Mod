package com.example.technique.weapon;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;

public final class TechniqueHeldItemState {

    private String techniqueId = "";
    private ItemStack previousMainHand = ItemStack.EMPTY;
    private ItemStack activeMainHand = ItemStack.EMPTY;
    private int slot = -1;
    private int holdTicksRemaining = 0;
    private int upkeepTicks = 0;
    private int primaryActionCooldownTicks = 0;
    private int contactActionCooldownTicks = 0;
    private BlockPos breakingBlockPos;
    private float breakingBlockProgress = 0.0f;
    private int breakingBlockStage = -1;

    public boolean isActive() {
        return !techniqueId.isBlank() && slot >= 0;
    }

    public String techniqueId() {
        return techniqueId;
    }

    public ItemStack previousMainHand() {
        return previousMainHand;
    }

    public ItemStack activeMainHand() {
        return activeMainHand;
    }

    public int slot() {
        return slot;
    }

    public int holdTicksRemaining() {
        return holdTicksRemaining;
    }

    public int incrementUpkeepTicks() {
        upkeepTicks++;
        return upkeepTicks;
    }

    public void resetUpkeepTicks() {
        upkeepTicks = 0;
    }

    public int decrementHoldTicks() {
        holdTicksRemaining--;
        return holdTicksRemaining;
    }

    public int decrementPrimaryActionCooldown() {
        if (primaryActionCooldownTicks > 0) {
            primaryActionCooldownTicks--;
        }
        return primaryActionCooldownTicks;
    }

    public int primaryActionCooldownTicks() {
        return primaryActionCooldownTicks;
    }

    public void setPrimaryActionCooldownTicks(int ticks) {
        primaryActionCooldownTicks = Math.max(0, ticks);
    }

    public int decrementContactActionCooldown() {
        if (contactActionCooldownTicks > 0) {
            contactActionCooldownTicks--;
        }
        return contactActionCooldownTicks;
    }

    public int contactActionCooldownTicks() {
        return contactActionCooldownTicks;
    }

    public void setContactActionCooldownTicks(int ticks) {
        contactActionCooldownTicks = Math.max(0, ticks);
    }

    public BlockPos breakingBlockPos() {
        return breakingBlockPos;
    }

    public float breakingBlockProgress() {
        return breakingBlockProgress;
    }

    public int breakingBlockStage() {
        return breakingBlockStage;
    }

    public void beginBreakingBlock(BlockPos pos) {
        breakingBlockPos = pos;
        breakingBlockProgress = 0.0f;
        breakingBlockStage = -1;
    }

    public float addBreakingBlockProgress(float amount) {
        breakingBlockProgress += Math.max(0.0f, amount);
        return breakingBlockProgress;
    }

    public void setBreakingBlockStage(int stage) {
        breakingBlockStage = stage;
    }

    public void clearBreakingBlock() {
        breakingBlockPos = null;
        breakingBlockProgress = 0.0f;
        breakingBlockStage = -1;
    }

    public void activate(String techniqueId, int slot, ItemStack previousMainHand, ItemStack activeMainHand, int holdTicksRemaining) {
        this.techniqueId = techniqueId == null ? "" : techniqueId;
        this.slot = slot;
        this.previousMainHand = previousMainHand.copy();
        this.activeMainHand = activeMainHand.copy();
        this.holdTicksRemaining = holdTicksRemaining;
        this.upkeepTicks = 0;
        this.primaryActionCooldownTicks = 0;
        this.contactActionCooldownTicks = 0;
        this.breakingBlockPos = null;
        this.breakingBlockProgress = 0.0f;
        this.breakingBlockStage = -1;
    }

    public void refreshHold(int holdTicks) {
        this.holdTicksRemaining = holdTicks;
    }

    public void clear() {
        techniqueId = "";
        previousMainHand = ItemStack.EMPTY;
        activeMainHand = ItemStack.EMPTY;
        slot = -1;
        holdTicksRemaining = 0;
        upkeepTicks = 0;
        primaryActionCooldownTicks = 0;
        contactActionCooldownTicks = 0;
        breakingBlockPos = null;
        breakingBlockProgress = 0.0f;
        breakingBlockStage = -1;
    }
}
