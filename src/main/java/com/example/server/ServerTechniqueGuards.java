package com.example.server;

import com.example.technique.clone.IllusionCloneEntity;
import com.example.technique.earth.EarthCloneEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;

public final class ServerTechniqueGuards {

    private ServerTechniqueGuards() {
    }

    public static boolean canSpawnOwnedProjectile(ServerPlayer player) {
        int limit = ServerOptimizationConfig.get().maxOwnedProjectilesPerPlayer();
        AABB searchBox = player.getBoundingBox().inflate(32.0);
        int activeProjectiles = player.serverLevel().getEntitiesOfClass(
                Projectile.class,
                searchBox,
                projectile -> projectile.isAlive() && projectile.getOwner() == player
        ).size();
        return activeProjectiles < limit;
    }

    public static boolean canSpawnClone(ServerPlayer player) {
        int limit = ServerOptimizationConfig.get().maxClonesPerPlayer();
        AABB searchBox = player.getBoundingBox().inflate(48.0);
        int activeIllusionClones = player.serverLevel().getEntitiesOfClass(
                IllusionCloneEntity.class,
                searchBox,
                clone -> clone.isAlive() && player.getUUID().equals(clone.getOwnerUuid())
        ).size();
        int activeEarthClones = player.serverLevel().getEntitiesOfClass(
                EarthCloneEntity.class,
                searchBox,
                clone -> clone.isAlive() && player.getUUID().equals(clone.getOwnerUuid())
        ).size();
        return activeIllusionClones + activeEarthClones < limit;
    }

    public static boolean shouldCheckTechniqueClash(Entity entity) {
        int interval = ServerOptimizationConfig.get().techniqueClashCheckIntervalTicks();
        return interval <= 1 || entity.tickCount % interval == 0;
    }
}
