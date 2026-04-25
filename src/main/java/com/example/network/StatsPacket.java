package com.example.network;

import com.example.stats.NinjaStats;
import com.example.stats.NinjaStatsAttachment;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class StatsPacket {

    public static final ResourceLocation UPGRADE_STAT =
            new ResourceLocation("jitsufight", "upgrade_stat");

    public static void registerServer() {
        ServerPlayNetworking.registerGlobalReceiver(UPGRADE_STAT, (server, player, handler, buf, responseSender) -> {
            String statKey = buf.readUtf();
            server.execute(() -> {
                NinjaStats stats = ((NinjaStatsAttachment) player).getNinjaStats();

                if (!stats.isUpgradeableStat(statKey)) {
                    player.displayClientMessage(Component.literal("Unknown stat: " + statKey), true);
                    return;
                }

                if (!stats.upgradeStat(statKey, player)) {
                    player.displayClientMessage(Component.literal("Not enough XP for " + statKey), true);
                    return;
                }

                StatsSyncPacket.sendToClient(player);
            });
        });
    }
}
