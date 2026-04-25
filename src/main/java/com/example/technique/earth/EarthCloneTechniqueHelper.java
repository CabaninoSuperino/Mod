package com.example.technique.earth;

import com.example.stats.NinjaStats;
import com.example.stats.NinjaStatsAttachment;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class EarthCloneTechniqueHelper {

    private EarthCloneTechniqueHelper() {
    }

    public static void applyFormation(ServerPlayer player, EarthCloneFormation formation) {
        NinjaStats stats = ((NinjaStatsAttachment) player).getNinjaStats();
        stats.setEarthCloneFormation(formation.name());

        int changed = 0;
        for (EarthCloneEntity clone : player.serverLevel().getEntitiesOfClass(
                EarthCloneEntity.class,
                player.getBoundingBox().inflate(32.0),
                entity -> player.getUUID().equals(entity.getOwnerUuid())
        )) {
            clone.setFormation(formation);
            clone.setTarget(null);
            changed++;
        }

        player.displayClientMessage(Component.literal(
                changed > 0
                        ? "Earth clone formation: " + formation.name() + " (" + changed + " updated)"
                        : "Earth clone formation set: " + formation.name()
        ), true);
    }

    public static EarthCloneFormation getPreferredFormation(ServerPlayer player) {
        NinjaStats stats = ((NinjaStatsAttachment) player).getNinjaStats();
        try {
            return EarthCloneFormation.valueOf(stats.getEarthCloneFormation());
        } catch (IllegalArgumentException exception) {
            return EarthCloneFormation.FOLLOW;
        }
    }
}
