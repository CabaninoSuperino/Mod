package com.example.technique.use;

import com.example.network.ClientTechniquePacket;
import com.example.technique.TechniqueDefinition;
import com.example.technique.TechniqueUseType;
import net.minecraft.client.Minecraft;

public final class TechniqueUseHandlers {

    private TechniqueUseHandlers() {
    }

    public static boolean requiresPreparedState(TechniqueDefinition definition) {
        if (definition == null) {
            return false;
        }
        return definition.useType() == TechniqueUseType.CHARGE_AND_RELEASE
                || definition.useType() == TechniqueUseType.HOLD_TO_MAINTAIN;
    }

    public static boolean usesChargingTicks(TechniqueDefinition definition) {
        return definition != null && definition.useType() == TechniqueUseType.CHARGE_AND_RELEASE;
    }

    public static void onStartUse(Minecraft client, TechniqueDefinition definition) {
        if (definition == null) {
            return;
        }

        switch (definition.useType()) {
            case CHARGE_AND_RELEASE -> ChargeAndReleaseUseBehaviors.get(definition).onStartUse(client, definition);
            case HOLD_TO_MAINTAIN -> ClientTechniquePacket.sendAction(definition.id(), "start_hold", 0);
            default -> {
            }
        }
    }

    public static void onTickUse(Minecraft client, TechniqueDefinition definition) {
        if (definition == null) {
            return;
        }

        if (definition.useType() == TechniqueUseType.HOLD_TO_MAINTAIN) {
            ClientTechniquePacket.sendAction(definition.id(), "maintain_hold", 0);
        }
    }

    public static void onCancelUse(TechniqueDefinition definition) {
        onCancelUse(null, definition);
    }

    public static void onCancelUse(Minecraft client, TechniqueDefinition definition) {
        if (definition == null) {
            return;
        }

        switch (definition.useType()) {
            case CHARGE_AND_RELEASE -> ChargeAndReleaseUseBehaviors.get(definition).onCancelUse(client, definition);
            case HOLD_TO_MAINTAIN -> ClientTechniquePacket.sendAction(definition.id(), "cancel_hold", 0);
            default -> {
            }
        }
    }

    public static boolean onPrimaryPressed(TechniqueDefinition definition, int chargingTicks) {
        if (definition == null) {
            return false;
        }

        return switch (definition.useType()) {
            case CHARGE_AND_RELEASE -> {
                ClientTechniquePacket.sendAction(definition.id(), "charged_release", chargingTicks);
                yield true;
            }
            case HOLD_TO_MAINTAIN -> false;
            default -> false;
        };
    }

    public static void onPrimaryHold(TechniqueDefinition definition) {
        if (definition == null) {
            return;
        }

        if (definition.useType() == TechniqueUseType.HOLD_TO_MAINTAIN) {
            ClientTechniquePacket.sendAction(definition.id(), "strike", 0);
        }
    }

    public static void onSecondaryReady(TechniqueDefinition definition) {
        onSecondaryReady(null, definition);
    }

    public static void onSecondaryReady(Minecraft client, TechniqueDefinition definition) {
        if (definition == null) {
            return;
        }

        if (definition.useType() == TechniqueUseType.CHARGE_AND_RELEASE) {
            ChargeAndReleaseUseBehaviors.get(definition).onSecondaryReady(client, definition);
        }
    }

    public static boolean supportsSecondaryReady(TechniqueDefinition definition) {
        return definition != null
                && definition.useType() == TechniqueUseType.CHARGE_AND_RELEASE
                && ChargeAndReleaseUseBehaviors.get(definition).supportsSecondaryReady();
    }

    public static void activateWindowAction(Minecraft client, TechniqueDefinition definition) {
        if (client == null || client.player == null || definition == null || definition.useType() != TechniqueUseType.WINDOW_ACTION) {
            return;
        }

        WindowActionUseClientBehavior behavior = WindowActionUseClientBehaviors.get(definition.id());
        long expireTick = client.player.tickCount + Math.max(1, behavior.getWindowDurationTicks());
        setWindowActionState(definition.id(), expireTick);
        behavior.onActivated(client);
    }

    public static void tickWindowAction(Minecraft client, boolean forwardDown, boolean shiftDown, boolean previousForwardDown) {
        if (client == null || client.player == null || windowActionTechniqueId == null) {
            return;
        }

        if (client.player.tickCount > windowActionExpireTick) {
            WindowActionUseClientBehaviors.get(windowActionTechniqueId).onExpired(client);
            return;
        }

        WindowActionUseClientBehaviors.get(windowActionTechniqueId)
                .onTick(client, forwardDown, shiftDown, previousForwardDown);
    }

    public static int incrementWindowChargeTicks(int maxTicks) {
        windowActionChargeTicks = Math.min(maxTicks, windowActionChargeTicks + 1);
        return windowActionChargeTicks;
    }

    public static void clearWindowActionState() {
        windowActionTechniqueId = null;
        windowActionExpireTick = 0L;
        windowActionChargeTicks = 0;
    }

    public static boolean hasActiveWindowAction() {
        return windowActionTechniqueId != null;
    }

    private static void setWindowActionState(String techniqueId, long expireTick) {
        windowActionTechniqueId = techniqueId;
        windowActionExpireTick = expireTick;
        windowActionChargeTicks = 0;
    }

    public static String getStatusLabel(TechniqueDefinition definition, boolean activeUse, int chargingTicks) {
        if (definition == null || !activeUse) {
            return null;
        }

        return switch (definition.useType()) {
            case CHARGE_AND_RELEASE -> "Charging " + definition.displayName() + ": " + chargingTicks;
            case HOLD_TO_MAINTAIN -> "Maintaining " + definition.displayName();
            case TOGGLE_STATE -> "Toggled " + definition.displayName();
            case WINDOW_ACTION -> "Window " + definition.displayName();
            case COMMAND_TRIGGER -> "Command " + definition.displayName();
            case ACTIVATE_ON_LAST_SEAL -> null;
        };
    }

    private static String windowActionTechniqueId;
    private static long windowActionExpireTick;
    private static int windowActionChargeTicks;
}
