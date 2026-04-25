package com.example.technique;

import com.example.animation.ClientPlayerAnimationState;
import com.example.animation.HandSealPose;
import com.example.network.ClientTechniquePacket;
import com.example.network.PlayerAnimationPacket;
import com.example.technique.use.TechniqueUseHandlers;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public final class TechniqueInputController {

    private static final String[] NATURE_NAMES = {
            "Chakra", "Fire", "Wind", "Lightning", "Earth", "Water", "Yin", "Yang"
    };

    private static final List<Integer> SEAL_BUFFER = new ArrayList<>();
    private static final List<Integer> DISPLAY_SEQUENCE = new ArrayList<>();
    private static final boolean[] PREVIOUS_HOTBAR_STATE = new boolean[8];

    private static boolean techniqueModeActive;
    private static boolean previousAltDown;
    private static boolean previousLeftMouseDown;
    private static boolean previousRightMouseDown;
    private static boolean previousForwardDown;
    private static int rememberedHotbarSlot = -1;
    private static int selectedNatureIndex = -1;
    private static String preparedTechniqueId;
    private static long preparedTechniqueExpireTick;
    private static long lastSealTick;
    private static boolean chargingPreparedTechnique;
    private static int chargingTicks;
    private static long lastDirectReleaseTick;
    private static long lastRasenganStrikeTick;
    private static long lastRasenganMaintainTick;
    private static int holdReleaseGraceTicks;
    private static boolean rasenganExtended;
    private static int lastPressedTechniqueSlot = -1;
    private static long lastPressedTechniqueSlotTick;
    private static int heldSealSlot = -1;
    private static long heldSealStartTick;
    private static long lastHeldSealSyncTick;

    private TechniqueInputController() {
    }

    public static void tick(Minecraft client) {
        if (client.player == null || client.level == null) {
            ClientPlayerAnimationState.clearAll();
            resetTransientState(false);
            return;
        }

        if (client.screen != null) {
            clearHeldSealState(client);
            resetTransientState(false);
            return;
        }

        long window = client.getWindow().getWindow();
        boolean altDown = InputConstants.isKeyDown(window, GLFW.GLFW_KEY_LEFT_ALT)
                || InputConstants.isKeyDown(window, GLFW.GLFW_KEY_RIGHT_ALT);
        boolean leftMouseDown = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean rightMouseDown = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        boolean forwardDown = client.options.keyUp.isDown();
        boolean shiftDown = client.options.keyShift.isDown();

        if (preparedTechniqueId != null && client.player.tickCount > preparedTechniqueExpireTick) {
            clearPreparedTechnique();
        }

        rasenganExtended = false;

        if (altDown && !previousAltDown) {
            techniqueModeActive = !techniqueModeActive;
            if (techniqueModeActive) {
                rememberedHotbarSlot = client.player.getInventory().selected;
                clearSealSelectionState();
            } else {
                clearPreparedTechnique();
                clearSealSelectionState();
                restoreRememberedHotbarSlot(client);
            }
        }
        previousAltDown = altDown;

        if (techniqueModeActive) {
            lockVanillaHotbar(client);
            handleTechniqueSelection(client);
            updateHeldSealPose(client);
        } else {
            clearHeldSealState(client);
            clearSealSelectionState();
        }

        handlePreparedTechnique(client, leftMouseDown, rightMouseDown);
        handleShunshinDash(client, forwardDown, shiftDown);
        previousLeftMouseDown = leftMouseDown;
        previousRightMouseDown = rightMouseDown;
        previousForwardDown = forwardDown;
    }

    private static void handleTechniqueSelection(Minecraft client) {
        if (!DISPLAY_SEQUENCE.isEmpty() && heldSealSlot == -1 && client.player.tickCount - lastSealTick > 40) {
            DISPLAY_SEQUENCE.clear();
            selectedNatureIndex = -1;
        }

        KeyMapping[] hotbarKeys = client.options.keyHotbarSlots;
        int limit = Math.min(8, hotbarKeys.length);
        for (int i = 0; i < limit; i++) {
            boolean down = hotbarKeys[i].isDown();
            if (down && !PREVIOUS_HOTBAR_STATE[i]) {
                onNumberPressed(client, i);
            }
            PREVIOUS_HOTBAR_STATE[i] = down;
        }
        for (int i = limit; i < PREVIOUS_HOTBAR_STATE.length; i++) {
            PREVIOUS_HOTBAR_STATE[i] = false;
        }
    }

    private static void onNumberPressed(Minecraft client, int index) {
        lastSealTick = client.player.tickCount;
        lastPressedTechniqueSlot = index;
        lastPressedTechniqueSlotTick = client.player.tickCount;
        heldSealSlot = index;
        heldSealStartTick = client.player.tickCount;
        lastHeldSealSyncTick = client.player.tickCount;
        playHandSealPose(client, index);

        if (selectedNatureIndex == -1) {
            selectedNatureIndex = index;
            SEAL_BUFFER.clear();
            DISPLAY_SEQUENCE.clear();
            DISPLAY_SEQUENCE.add(index + 1);
            return;
        }

        DISPLAY_SEQUENCE.add(index + 1);
        TechniqueDefinition registeredTechnique = ModTechniques.findBySealSequence(DISPLAY_SEQUENCE);
        if (registeredTechnique != null) {
            handleRegisteredTechnique(client, registeredTechnique);
            return;
        }

    }

    private static void playHandSealPose(Minecraft client, int slotIndex) {
        if (client.player == null) {
            return;
        }

        HandSealPose pose = HandSealPose.fromHotbarSlot(slotIndex);
        int durationTicks = 8;
        sendHandSealPose(client, pose, durationTicks);
    }

    private static void sendHandSealPose(Minecraft client, HandSealPose pose, int durationTicks) {
        if (client.player == null) {
            return;
        }

        ClientPlayerAnimationState.setHandSealPose(client.player.getUUID(), pose, durationTicks);

        var buf = PacketByteBufs.create();
        buf.writeInt(pose.ordinal());
        buf.writeInt(durationTicks);
        ClientPlayNetworking.send(PlayerAnimationPacket.PLAY_HAND_SEAL, buf);
    }

    private static void updateHeldSealPose(Minecraft client) {
        if (client.player == null) {
            return;
        }

        if (heldSealSlot < 0 || heldSealSlot >= client.options.keyHotbarSlots.length) {
            return;
        }

        if (!client.options.keyHotbarSlots[heldSealSlot].isDown()) {
            clearHeldSealState(client);
            return;
        }

        lastSealTick = client.player.tickCount;

        if (client.player.tickCount - lastHeldSealSyncTick >= 4) {
            sendHandSealPose(client, HandSealPose.fromHotbarSlot(heldSealSlot), 8);
            lastHeldSealSyncTick = client.player.tickCount;
        }
    }

    private static void clearHeldSealState(Minecraft client) {
        if (heldSealSlot != -1) {
            sendHandSealPose(client, HandSealPose.NONE, 0);
        }
        heldSealSlot = -1;
        heldSealStartTick = 0L;
        lastHeldSealSyncTick = 0L;
    }

    private static void handleRegisteredTechnique(Minecraft client, TechniqueDefinition registeredTechnique) {
        if (TechniqueUseHandlers.requiresPreparedState(registeredTechnique)) {
            preparedTechniqueId = registeredTechnique.id();
            preparedTechniqueExpireTick = client.player.tickCount + 200;
        } else {
            String action = registeredTechnique.sealInputAction();
            ClientTechniquePacket.sendAction(
                    registeredTechnique.id(),
                    action == null || action.isBlank() ? "cast" : action,
                    0
            );

            TechniqueUseHandlers.activateWindowAction(client, registeredTechnique);
        }

        clearSealSelectionState();
    }

    private static void handlePreparedTechnique(Minecraft client, boolean leftMouseDown, boolean rightMouseDown) {
        TechniqueDefinition preparedDefinition = preparedTechniqueId == null ? null : ModTechniques.get(preparedTechniqueId);
        if (preparedDefinition == null || !TechniqueUseHandlers.requiresPreparedState(preparedDefinition)) {
            clearPreparedTechniqueStateOnly();
            return;
        }

        if (!techniqueModeActive
                && !(preparedDefinition.useType() == TechniqueUseType.HOLD_TO_MAINTAIN && chargingPreparedTechnique)) {
            clearPreparedTechnique();
            return;
        }

        boolean rightPressed = rightMouseDown && !previousRightMouseDown;
        boolean leftPressed = leftMouseDown && !previousLeftMouseDown;

        if (rightPressed && !chargingPreparedTechnique) {
            chargingPreparedTechnique = true;
            chargingTicks = 0;
            holdReleaseGraceTicks = 0;
            TechniqueUseHandlers.onStartUse(client, preparedDefinition);
            lastRasenganMaintainTick = client.player.tickCount;
            if (preparedDefinition.useType() == TechniqueUseType.HOLD_TO_MAINTAIN) {
                techniqueModeActive = false;
                clearHeldSealState(client);
                clearSealSelectionState();
                restoreRememberedHotbarSlot(client);
            }
        }

        if (chargingPreparedTechnique) {
            if (rightMouseDown) {
                holdReleaseGraceTicks = 0;
                if (TechniqueUseHandlers.usesChargingTicks(preparedDefinition)) {
                    chargingTicks = Math.min(60, chargingTicks + 1);
                }
                preparedTechniqueExpireTick = client.player.tickCount + 10;
                if (preparedDefinition.useType() == TechniqueUseType.HOLD_TO_MAINTAIN
                        && client.player.tickCount - lastRasenganMaintainTick >= 5) {
                    TechniqueUseHandlers.onTickUse(client, preparedDefinition);
                    lastRasenganMaintainTick = client.player.tickCount;
                }
            } else {
                if (preparedDefinition.useType() == TechniqueUseType.HOLD_TO_MAINTAIN) {
                    holdReleaseGraceTicks++;
                    if (holdReleaseGraceTicks >= 3) {
                        TechniqueUseHandlers.onCancelUse(client, preparedDefinition);
                        clearPreparedTechnique();
                    }
                } else {
                    TechniqueUseHandlers.onCancelUse(client, preparedDefinition);
                    clearPreparedTechnique();
                }
            }
        }

        if (chargingPreparedTechnique
                && preparedDefinition.useType() == TechniqueUseType.HOLD_TO_MAINTAIN
                && leftMouseDown
                && client.player.tickCount - lastRasenganStrikeTick >= 2) {
            rasenganExtended = true;
            TechniqueUseHandlers.onPrimaryHold(preparedDefinition);
            lastRasenganStrikeTick = client.player.tickCount;
            preparedTechniqueExpireTick = client.player.tickCount + 120;
        }

        if (leftPressed) {
            if (chargingPreparedTechnique && preparedDefinition.useType() != TechniqueUseType.HOLD_TO_MAINTAIN) {
                if (TechniqueUseHandlers.onPrimaryPressed(preparedDefinition, chargingTicks)) {
                    clearPreparedTechnique();
                }
            }
        }

        if (preparedDefinition.useType() == TechniqueUseType.CHARGE_AND_RELEASE
                && TechniqueUseHandlers.supportsSecondaryReady(preparedDefinition)
                && !chargingPreparedTechnique
                && leftMouseDown
                && client.player.tickCount - lastDirectReleaseTick >= 4) {
            TechniqueUseHandlers.onSecondaryReady(client, preparedDefinition);
            lastDirectReleaseTick = client.player.tickCount;
            preparedTechniqueExpireTick = client.player.tickCount + 120;
        }
    }

    private static void resetTransientState(boolean clearPrepared) {
        clearPreparedTechnique();
        techniqueModeActive = false;
        previousAltDown = false;
        previousLeftMouseDown = false;
        previousRightMouseDown = false;
        previousForwardDown = false;
        selectedNatureIndex = -1;
        DISPLAY_SEQUENCE.clear();
        chargingPreparedTechnique = false;
        chargingTicks = 0;
        lastDirectReleaseTick = 0L;
        TechniqueUseHandlers.clearWindowActionState();
        rememberedHotbarSlot = -1;
        lastPressedTechniqueSlot = -1;
        lastPressedTechniqueSlotTick = 0L;
        heldSealSlot = -1;
        heldSealStartTick = 0L;
        lastHeldSealSyncTick = 0L;
        for (int i = 0; i < PREVIOUS_HOTBAR_STATE.length; i++) {
            PREVIOUS_HOTBAR_STATE[i] = false;
        }
        if (clearPrepared) {
            preparedTechniqueId = null;
        }
    }

    private static void lockVanillaHotbar(Minecraft client) {
        if (client.player == null) {
            return;
        }
        if (rememberedHotbarSlot < 0) {
            rememberedHotbarSlot = client.player.getInventory().selected;
        }
        if (client.player.getInventory().selected != rememberedHotbarSlot) {
            client.player.getInventory().selected = rememberedHotbarSlot;
        }
    }

    private static void restoreRememberedHotbarSlot(Minecraft client) {
        if (client.player != null && rememberedHotbarSlot >= 0) {
            client.player.getInventory().selected = rememberedHotbarSlot;
        }
        rememberedHotbarSlot = -1;
    }

    private static void clearSealSelectionState() {
        selectedNatureIndex = -1;
        DISPLAY_SEQUENCE.clear();
    }

    private static void handleShunshinDash(Minecraft client, boolean forwardDown, boolean shiftDown) {
        TechniqueUseHandlers.tickWindowAction(client, forwardDown, shiftDown, previousForwardDown);
    }

    private static void cancelFireballChargeIfNeeded() {
        TechniqueDefinition definition = preparedTechniqueId == null ? null : ModTechniques.get(preparedTechniqueId);
        if (chargingPreparedTechnique && definition != null) {
            TechniqueUseHandlers.onCancelUse(Minecraft.getInstance(), definition);
        }
    }

    private static boolean isHoldReleaseTechnique(String techniqueId) {
        TechniqueDefinition definition = techniqueId == null ? null : ModTechniques.get(techniqueId);
        return TechniqueUseHandlers.requiresPreparedState(definition);
    }

    private static void clearPreparedTechniqueStateOnly() {
        chargingPreparedTechnique = false;
        chargingTicks = 0;
        lastDirectReleaseTick = 0L;
        lastRasenganStrikeTick = 0L;
        lastRasenganMaintainTick = 0L;
        holdReleaseGraceTicks = 0;
        rasenganExtended = false;
    }

    private static void clearPreparedTechnique() {
        cancelFireballChargeIfNeeded();
        preparedTechniqueId = null;
        clearPreparedTechniqueStateOnly();
    }

    public static boolean isTechniqueModeActive() {
        return techniqueModeActive;
    }

    public static boolean shouldBlockVanillaUse(Minecraft client) {
        return isTechniqueModeActive() || (client != null && isRasenganActive(client.player));
    }

    public static boolean shouldBlockVanillaAttack(Minecraft client) {
        return isTechniqueModeActive() || (client != null && isRasenganActive(client.player));
    }

    public static boolean shouldHideLocalHeldItem() {
        Minecraft client = Minecraft.getInstance();
        return client.player != null
                && (techniqueModeActive && !hasVisibleTechniqueWeapon(client.player));
    }

    public static String getSelectedNatureLabel() {
        if (selectedNatureIndex < 0 || selectedNatureIndex >= NATURE_NAMES.length) {
            return "None";
        }
        return NATURE_NAMES[selectedNatureIndex];
    }

    public static String getSealBufferLabel() {
        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < DISPLAY_SEQUENCE.size(); i++) {
            if (i > 0) {
                builder.append(" > ");
            }
            builder.append(DISPLAY_SEQUENCE.get(i));
        }

        if (builder.length() == 0) {
            return "-";
        }

        return builder.toString();
    }

    public static List<Integer> getDisplaySequenceSnapshot() {
        return List.copyOf(DISPLAY_SEQUENCE);
    }

    public static String getPreparedTechniqueLabel() {
        return preparedTechniqueId == null ? "None" : preparedTechniqueId;
    }

    public static TechniqueDefinition getPreparedTechniqueDefinition() {
        return preparedTechniqueId == null ? null : ModTechniques.get(preparedTechniqueId);
    }

    public static boolean isChargingPreparedTechnique() {
        return chargingPreparedTechnique;
    }

    public static boolean isHoldingPreparedTechnique(String techniqueId) {
        return chargingPreparedTechnique && techniqueId != null && techniqueId.equals(preparedTechniqueId);
    }

    public static boolean isRasenganActive(Player player) {
        return player != null
                && chargingPreparedTechnique
                && "rasengan".equals(preparedTechniqueId);
    }

    public static boolean isRasenganExtended(Player player) {
        return player != null && isRasenganActive(player) && rasenganExtended;
    }

    private static boolean hasVisibleTechniqueWeapon(Player player) {
        return false;
    }

    public static int getChargingTicks() {
        return chargingTicks;
    }

    public static String getPreparedWorkflowStatusLabel() {
        TechniqueDefinition definition = getPreparedTechniqueDefinition();
        return TechniqueUseHandlers.getStatusLabel(definition, chargingPreparedTechnique, chargingTicks);
    }

    public static String[] getTechniqueHotbarLabels() {
        String[] labels = new String[8];
        if (!techniqueModeActive || selectedNatureIndex == -1) {
            System.arraycopy(NATURE_NAMES, 0, labels, 0, NATURE_NAMES.length);
            return labels;
        }

        switch (selectedNatureIndex) {
            case 0 -> {
                labels[0] = "Seal 1";
                labels[2] = "Seal 3";
                labels[5] = "Water";
            }
            case 1 -> {
                labels[0] = "Seal 1";
                labels[1] = "Seal 2";
                labels[2] = "Seal 3";
            }
            case 4 -> {
                labels[0] = "Seal 1";
                labels[1] = "Seal 2";
            }
            case 6 -> labels[0] = "Seal 1";
            default -> {
                for (int i = 0; i < labels.length; i++) {
                    labels[i] = "-";
                }
            }
        }

        for (int i = 0; i < labels.length; i++) {
            if (labels[i] == null) {
                labels[i] = "-";
            }
        }
        return labels;
    }

    public static int getTechniqueHotbarSelectedIndex() {
        return selectedNatureIndex;
    }

    public static boolean isTechniqueHotbarSlotBuffered(int slotIndex) {
        return false;
    }

    public static boolean isTechniqueRootPage() {
        return techniqueModeActive && selectedNatureIndex == -1;
    }

    public static int getTechniqueActiveNatureIndex() {
        return selectedNatureIndex;
    }

    public static boolean isTechniqueNatureImplemented(int slotIndex) {
        return switch (slotIndex) {
            case 0, 1, 4, 5, 6 -> true;
            default -> false;
        };
    }

    public static boolean isTechniqueHotbarSlotSelected(int slotIndex, long currentTick) {
        return lastPressedTechniqueSlot == slotIndex && currentTick - lastPressedTechniqueSlotTick <= 10;
    }

    public static boolean isHoldingSeal() {
        return heldSealSlot >= 0;
    }

    public static int getHeldSealSlot() {
        return heldSealSlot;
    }

    public static int getHeldSealTicks(Minecraft client) {
        if (client == null || client.player == null || heldSealSlot < 0) {
            return 0;
        }
        return (int) Math.max(0L, client.player.tickCount - heldSealStartTick);
    }

    public static boolean isTechniqueSealSlotAvailable(int slotIndex) {
        if (selectedNatureIndex < 0) {
            return false;
        }

        for (TechniqueDefinition definition : ModTechniques.getAll()) {
            SealSequence sequence = definition.sealSequence();
            if (sequence == null) {
                continue;
            }

            int[] slots = sequence.slots();
            if (slots.length >= 2 && slots[0] == selectedNatureIndex + 1 && slots[1] == slotIndex + 1) {
                return true;
            }
        }

        return false;
    }
}
