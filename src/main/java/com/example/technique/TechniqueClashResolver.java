package com.example.technique;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public final class TechniqueClashResolver {

    private TechniqueClashResolver() {
    }

    public static boolean resolveNearby(Level level, TechniqueClashEntity self, double radius) {
        Entity selfEntity = self.jitsufight$asEntity();
        if (selfEntity == null || !selfEntity.isAlive()) {
            return false;
        }

        List<Entity> nearby = level.getEntities(selfEntity, selfEntity.getBoundingBox().inflate(radius),
                entity -> entity instanceof TechniqueClashEntity other
                        && entity.isAlive()
                        && entity.getId() > selfEntity.getId());

        for (Entity entity : nearby) {
            TechniqueClashEntity other = (TechniqueClashEntity) entity;
            if (resolve(self, other)) {
                return true;
            }
        }

        return false;
    }

    public static boolean resolve(TechniqueClashEntity a, TechniqueClashEntity b) {
        Entity entityA = a.jitsufight$asEntity();
        Entity entityB = b.jitsufight$asEntity();
        if (entityA == null || entityB == null || !entityA.isAlive() || !entityB.isAlive()) {
            return false;
        }

        float healthA = Math.max(0.0f, a.jitsufight$getTechniqueHealth());
        float healthB = Math.max(0.0f, b.jitsufight$getTechniqueHealth());
        if (healthA <= 0.0f || healthB <= 0.0f) {
            return false;
        }

        float multiplierA = TechniqueLogic.getElementAdvantageMultiplier(a.jitsufight$getTechniqueElement(), b.jitsufight$getTechniqueElement());
        float multiplierB = TechniqueLogic.getElementAdvantageMultiplier(b.jitsufight$getTechniqueElement(), a.jitsufight$getTechniqueElement());
        float interactionA = getInteractionMultiplier(a.jitsufight$getClashProfile(), b.jitsufight$getClashProfile());
        float interactionB = getInteractionMultiplier(b.jitsufight$getClashProfile(), a.jitsufight$getClashProfile());
        float effectiveA = healthA * multiplierA * interactionA / Math.max(0.01f, b.jitsufight$getClashDefenseModifier());
        float effectiveB = healthB * multiplierB * interactionB / Math.max(0.01f, a.jitsufight$getClashDefenseModifier());
        Vec3 clashPoint = entityA.position().add(entityB.position()).scale(0.5);

        if (Math.abs(effectiveA - effectiveB) <= 0.05f) {
            a.jitsufight$setTechniqueHealth(0.0f);
            b.jitsufight$setTechniqueHealth(0.0f);
            a.jitsufight$onTechniqueClash(clashPoint, false);
            b.jitsufight$onTechniqueClash(clashPoint, false);
            return true;
        }

        if (effectiveA > effectiveB) {
            float remainingEffective = effectiveA - effectiveB;
            float remainingHealth = remainingEffective
                    * Math.max(0.01f, b.jitsufight$getClashDefenseModifier())
                    / Math.max(0.01f, multiplierA * interactionA);
            a.jitsufight$setTechniqueHealth(remainingHealth);
            b.jitsufight$setTechniqueHealth(0.0f);
            a.jitsufight$onTechniqueClash(clashPoint, true);
            b.jitsufight$onTechniqueClash(clashPoint, false);
            return true;
        }

        float remainingEffective = effectiveB - effectiveA;
        float remainingHealth = remainingEffective
                * Math.max(0.01f, a.jitsufight$getClashDefenseModifier())
                / Math.max(0.01f, multiplierB * interactionB);
        b.jitsufight$setTechniqueHealth(remainingHealth);
        a.jitsufight$setTechniqueHealth(0.0f);
        a.jitsufight$onTechniqueClash(clashPoint, false);
        b.jitsufight$onTechniqueClash(clashPoint, true);
        return true;
    }

    public static float getElementMultiplier(TechniqueElement attacker, TechniqueElement defender) {
        return TechniqueLogic.getElementAdvantageMultiplier(attacker, defender);
    }

    public static float getInteractionMultiplier(TechniqueClashProfile attacker, TechniqueClashProfile defender) {
        if (attacker == null || defender == null) {
            return 1.0f;
        }

        return switch (attacker) {
            case PROJECTILE -> switch (defender) {
                case PROJECTILE -> 1.0f;
                case BARRIER -> 0.7f;
                case BEAM -> 0.85f;
                case HELD_WEAPON -> 0.9f;
                case FIELD -> 0.8f;
                case SUMMON, SPECIAL -> 1.0f;
            };
            case BARRIER -> switch (defender) {
                case PROJECTILE -> 1.15f;
                case BARRIER -> 1.0f;
                case BEAM -> 0.95f;
                case HELD_WEAPON -> 0.85f;
                case FIELD -> 1.0f;
                case SUMMON, SPECIAL -> 1.0f;
            };
            case BEAM -> switch (defender) {
                case PROJECTILE -> 1.1f;
                case BARRIER -> 0.95f;
                case BEAM -> 1.0f;
                case HELD_WEAPON -> 1.05f;
                case FIELD -> 1.1f;
                case SUMMON, SPECIAL -> 1.0f;
            };
            case HELD_WEAPON -> switch (defender) {
                case PROJECTILE -> 1.15f;
                case BARRIER -> 0.85f;
                case BEAM -> 0.95f;
                case HELD_WEAPON -> 1.0f;
                case FIELD -> 0.9f;
                case SUMMON, SPECIAL -> 1.0f;
            };
            case FIELD -> switch (defender) {
                case PROJECTILE -> 0.95f;
                case BARRIER -> 1.0f;
                case BEAM -> 0.9f;
                case HELD_WEAPON -> 0.95f;
                case FIELD -> 1.0f;
                case SUMMON, SPECIAL -> 1.0f;
            };
            case SUMMON, SPECIAL -> 1.0f;
        };
    }
}
