package com.example.animation;

import net.minecraft.client.Minecraft;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ClientPlayerAnimationState {

    private static final Map<UUID, ActiveSealPose> ACTIVE_SEALS = new ConcurrentHashMap<>();

    private ClientPlayerAnimationState() {
    }

    public static void setHandSealPose(UUID playerId, HandSealPose pose, int durationTicks) {
        Minecraft client = Minecraft.getInstance();
        long now = client.level != null ? client.level.getGameTime() : 0L;
        if (pose == HandSealPose.NONE || durationTicks <= 0) {
            ACTIVE_SEALS.remove(playerId);
            return;
        }
        ACTIVE_SEALS.put(playerId, new ActiveSealPose(pose, now + durationTicks));
    }

    public static HandSealPose getHandSealPose(UUID playerId) {
        Minecraft client = Minecraft.getInstance();
        long now = client.level != null ? client.level.getGameTime() : 0L;
        ActiveSealPose active = ACTIVE_SEALS.get(playerId);
        if (active == null) {
            return HandSealPose.NONE;
        }
        if (active.expiresAtTick < now) {
            ACTIVE_SEALS.remove(playerId);
            return HandSealPose.NONE;
        }
        return active.pose;
    }

    public static void clearAll() {
        ACTIVE_SEALS.clear();
    }

    private record ActiveSealPose(HandSealPose pose, long expiresAtTick) {
    }
}
