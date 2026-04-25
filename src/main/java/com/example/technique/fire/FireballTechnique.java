package com.example.technique.fire;

import com.example.server.ServerOptimizationConfig;
import com.example.server.ServerTechniqueGuards;
import com.example.stats.NinjaStats;
import com.example.stats.NinjaStatsAttachment;
import com.example.technique.TechniqueCastFamily;
import com.example.technique.TechniqueCategory;
import com.example.technique.TechniqueContext;
import com.example.technique.TechniqueDefinition;
import com.example.technique.TechniqueElement;
import com.example.technique.TechniqueInputMode;
import com.example.technique.TechniqueLogic;
import com.example.technique.TechniqueRuntimeType;
import com.example.technique.TechniqueUseType;
import com.example.technique.TechniqueWorkflowType;
import com.example.technique.SealSequence;
import com.example.technique.TechniqueVfxBudget;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class FireballTechnique {
    private static final int FLAMETHROWER_SEGMENTS = 22;
    private static final double FLAMETHROWER_RANGE = 6.4;

    public static final TechniqueDefinition DEFINITION = new TechniqueDefinition(
            "fireball",
            "Fireball",
            "C",
            TechniqueCategory.NINJUTSU,
            TechniqueCastFamily.SEAL_SEQUENCE,
            TechniqueInputMode.PREPARE_AND_RELEASE,
            TechniqueRuntimeType.PROJECTILE,
            TechniqueWorkflowType.PREPARE_RELEASE,
            TechniqueUseType.CHARGE_AND_RELEASE,
            TechniqueElement.FIRE,
            TechniqueElement.FIRE,
            null,
            18.0f,
            18.0f,
            20,
            6,
            0.5f,
            0.08f,
            0.35f,
            SealSequence.of(2, 1, 2, 3),
            "prepare",
            FireballTechnique::execute
    );

    private FireballTechnique() {
    }

    public static void startCharging(ServerPlayer player) {
        if (findChargingVisual(player) != null) {
            return;
        }
        if (!ServerTechniqueGuards.canSpawnOwnedProjectile(player)) {
            return;
        }

        Vec3 look = player.getLookAngle().normalize();
        Vec3 spawnPos = player.getEyePosition().add(look.scale(0.95));
        FireballTechniqueEntity fireball = new FireballTechniqueEntity(player.level(), player, 0.0f, 0, 0.28f);
        fireball.setChargingVisual(true);
        fireball.setPos(spawnPos.x, spawnPos.y - 0.15, spawnPos.z);
        player.level().addFreshEntity(fireball);
    }

    public static void cancelCharging(ServerPlayer player) {
        FireballTechniqueEntity chargingVisual = findChargingVisual(player);
        if (chargingVisual != null) {
            chargingVisual.discard();
        }
    }

    private static void execute(ServerPlayer player, TechniqueContext context) {
        if ("direct_release".equals(context.action())) {
            executeFlamethrower(player);
            return;
        }
        if (!ServerTechniqueGuards.canSpawnOwnedProjectile(player)) {
            return;
        }

        FireballTechniqueEntity chargingVisual = findChargingVisual(player);
        float formedScale = chargingVisual != null ? chargingVisual.getVisualScale() : getChargeVisualScale(context.extraValue());
        cancelCharging(player);
        float chakraPotency = getChakraPotencyMultiplier(player);

        boolean charged = "charged_release".equals(context.action());
        float chargeScale = charged ? Math.min(1.0f, context.extraValue() / 40.0f) : 0.0f;

        float visualScale = charged ? Math.min(2.15f, formedScale * (1.22f + chakraPotency * 0.18f)) : 0.42f;
        Vec3 look = player.getLookAngle().normalize();
        Vec3 spawnPos = player.getEyePosition().add(look.scale(0.95 + Math.min(0.2f, visualScale * 0.08f)));

        float speed = charged ? 0.70f + chargeScale * 0.20f + chakraPotency * 0.05f : 0.78f;
        float basePower = TechniqueLogic.getCombatPower(context);
        float damage = charged
                ? TechniqueLogic.getProjectileDamage(basePower, chargeScale, 0.32f, 0.28f) * chakraPotency
                : TechniqueLogic.getProjectileDamage(basePower, 0.0f, 0.22f, 0.0f);
        int burnTicks = charged ? Math.round((100 + chargeScale * 70) * chakraPotency) : 50;
        float techniqueHealth = charged
                ? TechniqueLogic.getProjectileTechniqueHealth(basePower, 1.0f, chargeScale, 0.55f)
                : TechniqueLogic.getProjectileTechniqueHealth(basePower, 0.65f, 0.0f, 0.0f);

        FireballTechniqueEntity fireball = new FireballTechniqueEntity(player.level(), player, look.x, look.y, look.z, damage, burnTicks, visualScale, techniqueHealth);
        fireball.setPos(spawnPos.x, spawnPos.y - 0.12, spawnPos.z);
        fireball.shoot(look.x, look.y, look.z, speed, charged ? 0.02f : 0.06f);
        player.level().addFreshEntity(fireball);
    }

    private static void executeFlamethrower(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        ServerOptimizationConfig config = ServerOptimizationConfig.get();
        NinjaStats stats = ((NinjaStatsAttachment) player).getNinjaStats();
        Vec3 look = player.getLookAngle().normalize();
        Vec3 eyePos = player.getEyePosition();
        Vec3 start = eyePos.add(look.scale(0.45));
        double range = FLAMETHROWER_RANGE;
        float finalTechniquePower = TechniqueLogic.getFinalTechniquePower(DEFINITION, stats);
        int segments = TechniqueVfxBudget.scaleSegments(FLAMETHROWER_SEGMENTS, 14);

        for (int i = 0; i < segments; i++) {
            double progress = i / (double) (segments - 1);
            Vec3 point = start.add(look.scale(range * progress));
            double coreWidth = 0.40 - progress * 0.18;
            double verticalWidth = 0.26 - progress * 0.10;
            double speedNoise = 0.02 + (1.0 - progress) * 0.02;
            int flameCount = TechniqueVfxBudget.scaleParticles(10 + (int) Math.round((1.0 - progress) * 7.0));

            int flameParticleCount = config.scaleServerParticles(flameCount);
            if (flameParticleCount > 0) {
                level.sendParticles(ParticleTypes.FLAME, point.x, point.y, point.z, flameParticleCount,
                        coreWidth, verticalWidth, coreWidth, speedNoise);
            }

            if (config.secondaryServerParticles() && i < Math.max(4, segments / 4) && TechniqueVfxBudget.shouldEmit(i, 2)) {
                level.sendParticles(ParticleTypes.LAVA, point.x, point.y, point.z,
                        Math.max(0, config.scaleServerParticles(TechniqueVfxBudget.scaleParticles(2))),
                        coreWidth * 0.22, verticalWidth * 0.12, coreWidth * 0.22, 0.0);
            }

            if (config.secondaryServerParticles() && TechniqueVfxBudget.shouldEmit(i, 2)) {
                level.sendParticles(ParticleTypes.SMALL_FLAME, point.x, point.y, point.z,
                        Math.max(0, config.scaleServerParticles(TechniqueVfxBudget.scaleParticles(5 + (i < Math.max(4, segments / 4) ? 2 : 0)))),
                        coreWidth * 0.65, verticalWidth * 0.45, coreWidth * 0.65, speedNoise * 0.75);
            }

            if (config.secondaryServerParticles() && TechniqueVfxBudget.shouldEmit(i, 4)) {
                level.sendParticles(ParticleTypes.SMOKE, point.x, point.y, point.z,
                        Math.max(0, config.scaleServerParticles(TechniqueVfxBudget.scaleParticles(3))),
                        coreWidth * 0.40, verticalWidth * 0.25, coreWidth * 0.40, 0.004);
            }
        }

        AABB hitBox = player.getBoundingBox().expandTowards(look.scale(range)).inflate(2.4, 1.8, 2.4);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, hitBox,
                entity -> entity != player && entity.isAlive())) {
            Vec3 toTarget = target.getBoundingBox().getCenter().subtract(eyePos);
            double forwardDistance = toTarget.dot(look);
            if (forwardDistance <= 0.2 || forwardDistance > range) {
                continue;
            }

            Vec3 alongLook = look.scale(forwardDistance);
            double lateralDistance = toTarget.subtract(alongLook).length();
            double allowedRadius = 0.90 - (forwardDistance / range) * 0.22;
            if (lateralDistance > allowedRadius) {
                continue;
            }

            float intensity = (float) Mth.clamp(1.12 - (forwardDistance / range) * 0.40, 0.60, 1.0);
            float elementalMultiplier = TechniqueLogic.getTargetElementMultiplier(TechniqueElement.FIRE, target);
            float damage = TechniqueLogic.getContactDamage(finalTechniquePower, 0, 1.4f, 0.05f, 0.0f)
                    * intensity
                    * elementalMultiplier;
            target.hurt(player.damageSources().indirectMagic(player, player), damage);
            target.setSecondsOnFire(2 + Math.round(intensity * 2.0f));
        }
    }

    private static FireballTechniqueEntity findChargingVisual(ServerPlayer player) {
        AABB searchBox = player.getBoundingBox().inflate(4.0);
        for (FireballTechniqueEntity entity : player.serverLevel().getEntitiesOfClass(FireballTechniqueEntity.class, searchBox,
                fireball -> fireball.isChargingVisual() && fireball.getOwner() == player)) {
            return entity;
        }
        return null;
    }

    private static float getChargeVisualScale(int chargingTicks) {
        return Math.min(1.15f, 0.28f + chargingTicks * 0.022f);
    }

    private static float getChakraPotencyMultiplier(ServerPlayer player) {
        NinjaStats stats = ((NinjaStatsAttachment) player).getNinjaStats();
        float maxChakra = Math.max(100.0f, stats.getMaxChakra());
        float currentRatio = Mth.clamp(stats.getCurrentChakra() / maxChakra, 0.0f, 1.0f);
        float maxPoolBonus = Mth.clamp((maxChakra - 100.0f) / 400.0f, 0.0f, 1.0f);
        return 0.9f + currentRatio * 0.18f + maxPoolBonus * 0.22f;
    }
}
