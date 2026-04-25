package com.example.network;

import com.example.animation.ClientPlayerAnimationState;
import com.example.animation.HandSealPose;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import java.util.UUID;

public final class ClientPlayerAnimationPacket {

    private ClientPlayerAnimationPacket() {
    }

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(PlayerAnimationPacket.SYNC_HAND_SEAL, (client, handler, buf, responseSender) -> {
            UUID playerId = buf.readUUID();
            HandSealPose pose = HandSealPose.fromOrdinal(buf.readInt());
            int durationTicks = buf.readInt();

            client.execute(() -> ClientPlayerAnimationState.setHandSealPose(playerId, pose, durationTicks));
        });
    }
}
