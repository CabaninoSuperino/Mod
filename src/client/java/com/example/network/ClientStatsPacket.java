package com.example.network;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.FriendlyByteBuf;

public class ClientStatsPacket {

    public static void sendUpgrade(String statKey) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeUtf(statKey);
        ClientPlayNetworking.send(StatsPacket.UPGRADE_STAT, buf);
    }
}
