package com.example.network;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.FriendlyByteBuf;

public final class ClientTechniquePacket {

    private ClientTechniquePacket() {
    }

    public static void sendAction(String techniqueId, String action, int extraValue) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeUtf(techniqueId);
        buf.writeUtf(action);
        buf.writeInt(extraValue);
        ClientPlayNetworking.send(TechniquePacket.CAST_TECHNIQUE, buf);
    }
}
