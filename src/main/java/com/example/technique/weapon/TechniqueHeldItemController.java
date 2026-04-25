package com.example.technique.weapon;

import com.example.items.technique.TechniqueHeldItemMarker;
import com.example.technique.runtime.HeldWeaponTechniqueBehavior;
import com.example.technique.runtime.HeldWeaponTechniqueBehaviors;
import com.example.technique.runtime.TemporaryItemTechniqueBehavior;
import com.example.technique.runtime.TemporaryItemTechniqueBehaviors;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class TechniqueHeldItemController {

    private TechniqueHeldItemController() {
    }

    public static boolean isActive(ServerPlayer player, String techniqueId) {
        TechniqueHeldItemState state = getState(player);
        return state.isActive() && techniqueId.equals(state.techniqueId());
    }

    public static void activate(ServerPlayer player, String techniqueId, ItemStack techniqueStack, int holdRefreshTicks) {
        TechniqueHeldItemState state = getState(player);
        if (state.isActive()) {
            stop(player);
        }

        int selectedSlot = player.getInventory().selected;
        ItemStack previousStack = player.getInventory().getItem(selectedSlot).copy();
        ItemStack activeStack = techniqueStack.copy();
        if (!previousStack.isEmpty()) {
            CompoundTag tag = activeStack.getOrCreateTag();
            tag.put("JitsuFightPreviousVisual", previousStack.save(new CompoundTag()));
        }
        player.getInventory().setItem(selectedSlot, activeStack);
        state.activate(techniqueId, selectedSlot, previousStack, activeStack, holdRefreshTicks);
        player.inventoryMenu.broadcastChanges();
    }

    public static void refresh(ServerPlayer player, String techniqueId, int holdRefreshTicks) {
        TechniqueHeldItemState state = getState(player);
        if (state.isActive() && techniqueId.equals(state.techniqueId())) {
            state.refreshHold(holdRefreshTicks);
        }
    }

    public static void stop(ServerPlayer player) {
        TechniqueHeldItemState state = getState(player);
        if (!state.isActive()) {
            return;
        }

        restorePreviousItemSafely(player, state);
        state.clear();
        player.inventoryMenu.broadcastChanges();
    }

    public static void tick(ServerPlayer player) {
        TechniqueHeldItemState state = getState(player);
        if (!state.isActive()) {
            return;
        }

        if (!player.isAlive()) {
            stop(player);
            return;
        }

        HeldWeaponTechniqueBehavior heldWeaponBehavior = HeldWeaponTechniqueBehaviors.get(state.techniqueId());
        if (heldWeaponBehavior != null) {
            heldWeaponBehavior.tickActive(player, state);
            return;
        }

        TemporaryItemTechniqueBehavior temporaryItemBehavior = TemporaryItemTechniqueBehaviors.get(state.techniqueId());
        if (temporaryItemBehavior != null) {
            temporaryItemBehavior.tickActive(player, state);
            return;
        }

        stop(player);
    }

    private static TechniqueHeldItemState getState(ServerPlayer player) {
        return ((TechniqueHeldItemAttachment) player).jitsufight$getHeldTechniqueState();
    }

    private static void restorePreviousItemSafely(ServerPlayer player, TechniqueHeldItemState state) {
        int markerSlot = findTechniqueMarkerSlot(player, state);
        int targetSlot = state.slot();

        if (markerSlot >= 0) {
            player.getInventory().setItem(markerSlot, state.previousMainHand().copy());
            return;
        }

        if (targetSlot >= 0
                && targetSlot < player.getInventory().getContainerSize()
                && player.getInventory().getItem(targetSlot).isEmpty()) {
            player.getInventory().setItem(targetSlot, state.previousMainHand().copy());
        }
    }

    private static int findTechniqueMarkerSlot(ServerPlayer player, TechniqueHeldItemState state) {
        if (state.activeMainHand().isEmpty()) {
            return -1;
        }

        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (isMatchingTechniqueMarker(stack, state)) {
                return slot;
            }
        }

        return -1;
    }

    private static boolean isMatchingTechniqueMarker(ItemStack stack, TechniqueHeldItemState state) {
        return !stack.isEmpty()
                && stack.getItem() instanceof TechniqueHeldItemMarker
                && ItemStack.isSameItemSameTags(stack, state.activeMainHand());
    }
}
