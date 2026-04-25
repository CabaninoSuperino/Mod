package com.example.technique.water;

import com.example.server.ServerTechniqueGuards;
import com.example.technique.SealSequence;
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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

public final class WaterBulletTechnique {

    public static final TechniqueDefinition DEFINITION = new TechniqueDefinition(
            "water_bullet",
            "Water Bullet",
            "D",
            TechniqueCategory.NINJUTSU,
            TechniqueCastFamily.SEAL_SEQUENCE,
            TechniqueInputMode.PREPARE_AND_RELEASE,
            TechniqueRuntimeType.PROJECTILE,
            TechniqueWorkflowType.PREPARE_RELEASE,
            TechniqueUseType.CHARGE_AND_RELEASE,
            TechniqueElement.WATER,
            TechniqueElement.WATER,
            null,
            12.0f,
            12.0f,
            10,
            3,
            0.35f,
            0.04f,
            0.50f,
            SealSequence.of(6, 1),
            "prepare",
            WaterBulletTechnique::execute
    );

    private WaterBulletTechnique() {
    }

    private static void execute(ServerPlayer player, TechniqueContext context) {
        if (!ServerTechniqueGuards.canSpawnOwnedProjectile(player)) {
            return;
        }
        Vec3 look = player.getLookAngle().normalize();
        Vec3 spawnPos = player.getEyePosition().add(look.scale(0.7));
        float chargeScale = Math.min(1.0f, context.extraValue() / 40.0f);
        float basePower = TechniqueLogic.getCombatPower(context);
        float damage = TechniqueLogic.getProjectileDamage(basePower, chargeScale, 0.34f, 0.20f);
        float speed = 1.05f + Math.min(0.28f, context.playerControl() * 0.016f) + chargeScale * 0.20f;
        float techniqueHealth = TechniqueLogic.getProjectileTechniqueHealth(basePower, 0.9f, chargeScale, 0.8f);

        WaterBulletTechniqueEntity projectile = new WaterBulletTechniqueEntity(player.level(), player, damage, techniqueHealth);
        projectile.setPos(spawnPos.x, spawnPos.y - 0.1, spawnPos.z);
        projectile.shoot(look.x, look.y, look.z, speed, 0.01f);
        player.level().addFreshEntity(projectile);
    }
}
