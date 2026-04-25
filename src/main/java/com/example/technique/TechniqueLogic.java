package com.example.technique;

import com.example.stats.NinjaStats;
import com.example.stats.NinjaStatsAttachment;
import net.minecraft.world.entity.Entity;

import java.util.Set;

public final class TechniqueLogic {

    private TechniqueLogic() {
    }

    public static float getEffectiveRequiredControl(TechniqueDefinition definition, int mastery) {
        float masteryReduction = mastery * definition.masteryEfficiencyStep();
        float minRequired = definition.baseRequiredControl() * definition.minRequirementPercent();
        return Math.max(minRequired, definition.baseRequiredControl() - masteryReduction);
    }

    public static float getFinalCost(TechniqueDefinition definition, int playerControl, int mastery) {
        float effectiveRequired = getEffectiveRequiredControl(definition, mastery);
        if (playerControl >= effectiveRequired) {
            return definition.baseCost();
        }

        float controlDeficit = effectiveRequired - playerControl;
        float ratio = controlDeficit / Math.max(1.0f, effectiveRequired);
        return definition.baseCost() * (1.0f + ratio * definition.penaltyMultiplier());
    }

    public static int getFinalCastTimeTicks(TechniqueDefinition definition, int playerControl, int mastery) {
        float effectiveRequired = getEffectiveRequiredControl(definition, mastery);
        float timeMultiplier = 1.0f;

        if (playerControl < effectiveRequired) {
            float controlDeficit = effectiveRequired - playerControl;
            float ratio = controlDeficit / Math.max(1.0f, effectiveRequired);
            timeMultiplier += ratio * 0.4f;
        }

        float masteryAcceleration = Math.min(0.25f, mastery * 0.002f);
        timeMultiplier -= masteryAcceleration;
        return Math.max(8, Math.round(definition.baseCastTimeTicks() * timeMultiplier));
    }

    public static float getTechniquePowerMultiplier(TechniqueDefinition definition, int playerControl) {
        if (definition.baseTechniqueHealth() <= 0.0f) {
            return 1.0f;
        }

        // Technique power should not be reduced by mastery or temporary inefficiency.
        // Chakra control gives only a small positive boost on top of the base value.
        float controlBonus = Math.min(0.18f, Math.max(0, playerControl - 1) * 0.015f);
        return 1.0f + controlBonus;
    }

    public static float getFinalTechniquePower(TechniqueDefinition definition, int playerControl) {
        if (definition.baseTechniqueHealth() <= 0.0f) {
            return 0.0f;
        }
        return definition.baseTechniqueHealth() * getTechniquePowerMultiplier(definition, playerControl);
    }

    public static float getFinalTechniquePower(TechniqueDefinition definition, NinjaStats stats) {
        return getFinalTechniquePower(definition, stats.getEffectiveControl());
    }

    public static float getCombatPower(TechniqueContext context) {
        return Math.max(0.01f, context.finalTechniquePower());
    }

    public static float getProjectileDamage(float techniquePower, float chargeScale, float baseCoefficient, float chargeCoefficient) {
        return Math.max(0.0f, techniquePower) * (baseCoefficient + chargeScale * chargeCoefficient);
    }

    public static float getProjectileTechniqueHealth(float techniquePower, float baseCoefficient, float chargeScale, float chargeCoefficient) {
        return Math.max(0.01f, techniquePower) * (baseCoefficient + chargeScale * chargeCoefficient);
    }

    public static float getContactDamage(float techniquePower, int effectiveStrength, float flatBase, float powerCoefficient, float strengthCoefficient) {
        return flatBase
                + Math.max(0.0f, techniquePower) * powerCoefficient
                + Math.max(0, effectiveStrength) * strengthCoefficient;
    }

    public static float getTechniquePowerRatio(TechniqueDefinition definition, float finalTechniquePower) {
        if (definition.baseTechniqueHealth() <= 0.0f) {
            return 1.0f;
        }
        return Math.max(0.01f, finalTechniquePower) / Math.max(0.01f, definition.baseTechniqueHealth());
    }

    public static float getElementAdvantageMultiplier(TechniqueElement attacker, TechniqueElement defender) {
        if (attacker == null || defender == null) {
            return 1.0f;
        }

        return switch (attacker) {
            case WATER -> defender == TechniqueElement.FIRE ? 2.0f : 1.0f;
            case FIRE -> defender == TechniqueElement.WIND ? 1.5f : 1.0f;
            case WIND -> defender == TechniqueElement.LIGHTNING ? 1.5f : 1.0f;
            case LIGHTNING -> defender == TechniqueElement.WATER ? 1.5f : 1.0f;
            case EARTH -> defender == TechniqueElement.WATER ? 1.5f : 1.0f;
            case WOOD -> defender == TechniqueElement.WATER ? 1.25f : 1.0f;
            case ICE -> defender == TechniqueElement.WATER ? 1.35f : 1.0f;
            case SCORCH -> defender == TechniqueElement.WATER ? 1.75f : 1.0f;
            case LAVA -> defender == TechniqueElement.EARTH ? 1.5f : 1.0f;
            case STORM -> defender == TechniqueElement.WATER ? 1.4f : 1.0f;
            default -> 1.0f;
        };
    }

    public static float getElementAdvantageMultiplier(TechniqueElement attacker, Set<TechniqueElement> defenderElements) {
        if (defenderElements == null || defenderElements.isEmpty()) {
            return 1.0f;
        }

        float bestMultiplier = 1.0f;
        for (TechniqueElement defender : defenderElements) {
            bestMultiplier = Math.max(bestMultiplier, getElementAdvantageMultiplier(attacker, defender));
        }
        return bestMultiplier;
    }

    public static float getTargetElementMultiplier(TechniqueElement attacker, Entity target) {
        if (target instanceof NinjaStatsAttachment statsAttachment) {
            return getElementAdvantageMultiplier(attacker, statsAttachment.getNinjaStats().getUnlockedElements());
        }
        return 1.0f;
    }

    public static TechniqueContext buildContext(TechniqueDefinition definition, NinjaStats stats, String action, int extraValue) {
        int mastery = stats.getTechniqueMastery(definition.id());
        int playerControl = stats.getEffectiveControl();
        float requiredControl = getEffectiveRequiredControl(definition, mastery);
        float finalCost = getFinalCost(definition, playerControl, mastery);
        float finalTechniquePower = getFinalTechniquePower(definition, playerControl);
        int finalCastTime = getFinalCastTimeTicks(definition, playerControl, mastery);

        if ("charged_release".equals(action)) {
            float chargeScale = Math.min(1.0f, extraValue / 40.0f);
            finalCost += definition.baseCost() * 0.35f * chargeScale;
            finalCastTime += Math.round(6 * chargeScale);
        } else if ("direct_release".equals(action)) {
            finalCost *= 0.4f;
            finalCastTime = Math.max(2, Math.round(finalCastTime * 0.3f));
        }

        return new TechniqueContext(definition, mastery, playerControl, requiredControl, finalCost, finalTechniquePower, finalCastTime, action, extraValue);
    }
}
