package com.example.stats;

import net.minecraft.server.level.ServerPlayer;

public final class ChakraActionHelper {

    private ChakraActionHelper() {
    }

    public static boolean spendForAction(ServerPlayer player, float chakraCost, float healthPerMissingChakra) {
        NinjaStats stats = ((NinjaStatsAttachment) player).getNinjaStats();
        float currentChakra = stats.getCurrentChakra();

        if (currentChakra >= chakraCost) {
            stats.useChakra(chakraCost);
            return true;
        }

        stats.setCurrentChakra(0.0f);

        float missingChakra = Math.max(0.0f, chakraCost - currentChakra);
        float healthCost = Math.max(1.0f, missingChakra * healthPerMissingChakra);
        player.hurt(player.damageSources().magic(), healthCost);
        return player.isAlive();
    }
}
