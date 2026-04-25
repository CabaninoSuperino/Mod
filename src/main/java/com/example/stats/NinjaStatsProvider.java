package com.example.stats;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

public class NinjaStatsProvider {

    private final NinjaStats stats = new NinjaStats();

    public NinjaStats getStats() {
        return stats;
    }

    public CompoundTag save() {
        return stats.save();
    }

    public void load(CompoundTag tag) {
        stats.load(tag);
    }

    // Статический метод для получения статов игрока
    public static NinjaStats getStatsFor(Player player) {
        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            return ((NinjaStatsAttachment) serverPlayer).getNinjaStats();
        }
        return new NinjaStats();
    }
}