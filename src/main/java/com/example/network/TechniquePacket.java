package com.example.network;

import com.example.server.ServerOptimizationConfig;
import com.example.technique.ModTechniques;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class TechniquePacket {

    public static final ResourceLocation CAST_TECHNIQUE =
            new ResourceLocation("jitsufight", "cast_technique");
    private static final Map<UUID, PacketRateState> RATE_LIMIT = new HashMap<>();

    private TechniquePacket() {
    }

    public static void registerServer() {
        ServerPlayNetworking.registerGlobalReceiver(CAST_TECHNIQUE, (server, player, handler, buf, responseSender) -> {
            String techniqueId = buf.readUtf();
            String action = buf.readUtf();
            int extraValue = buf.readInt();
            server.execute(() -> {
                if (isRateLimited(player)) {
                    return;
                }
                ModTechniques.handleAction(player, techniqueId, action, extraValue);
            });
        });
    }

    public static void clearRateLimit(net.minecraft.server.level.ServerPlayer player) {
        RATE_LIMIT.remove(player.getUUID());
    }

    private static boolean isRateLimited(net.minecraft.server.level.ServerPlayer player) {
        ServerOptimizationConfig config = ServerOptimizationConfig.get();
        UUID playerId = player.getUUID();
        PacketRateState state = RATE_LIMIT.computeIfAbsent(playerId, ignored -> new PacketRateState());
        int currentTick = player.tickCount;

        if (currentTick - state.lastAcceptedTick < config.techniquePacketCooldownTicks()) {
            return true;
        }

        if (currentTick - state.windowStartTick >= config.techniquePacketWindowTicks()) {
            state.windowStartTick = currentTick;
            state.acceptedPackets = 0;
        }

        if (state.acceptedPackets >= config.techniquePacketBurstLimit()) {
            return true;
        }

        state.lastAcceptedTick = currentTick;
        state.acceptedPackets++;
        return false;
    }

    private static final class PacketRateState {
        private int lastAcceptedTick = Integer.MIN_VALUE / 4;
        private int windowStartTick = Integer.MIN_VALUE / 4;
        private int acceptedPackets = 0;
    }
}
