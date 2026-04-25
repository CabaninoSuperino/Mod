package com.example.network;

import com.example.animation.HandSealPose;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class PlayerAnimationPacket {

    public static final ResourceLocation PLAY_HAND_SEAL =
            new ResourceLocation("jitsufight", "play_hand_seal");
    public static final ResourceLocation SYNC_HAND_SEAL =
            new ResourceLocation("jitsufight", "sync_hand_seal");

    private PlayerAnimationPacket() {
    }

    public static void registerServer() {
        ServerPlayNetworking.registerGlobalReceiver(PLAY_HAND_SEAL, (server, player, handler, buf, responseSender) -> {
            HandSealPose pose = HandSealPose.fromOrdinal(buf.readInt());
            int requestedDuration = buf.readInt();
            int durationTicks = pose == HandSealPose.NONE
                    ? 0
                    : Math.max(1, Math.min(10, requestedDuration));
            server.execute(() -> broadcastHandSeal(player, pose, durationTicks));
        });
    }

    private static void broadcastHandSeal(ServerPlayer source, HandSealPose pose, int durationTicks) {
        for (ServerPlayer target : PlayerLookup.tracking(source)) {
            ServerPlayNetworking.send(target, SYNC_HAND_SEAL, createSyncBuf(source, pose, durationTicks));
        }
        ServerPlayNetworking.send(source, SYNC_HAND_SEAL, createSyncBuf(source, pose, durationTicks));
    }

    private static net.minecraft.network.FriendlyByteBuf createSyncBuf(ServerPlayer source, HandSealPose pose, int durationTicks) {
        var buf = PacketByteBufs.create();
        buf.writeUUID(source.getUUID());
        buf.writeInt(pose.ordinal());
        buf.writeInt(durationTicks);
        return buf;
    }
}
