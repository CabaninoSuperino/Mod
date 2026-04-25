package com.example.technique;

import com.example.stats.NinjaStats;
import com.example.technique.fire.FireballTechnique;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TechniqueLogicTest {

    @Test
    void elementCounterUsesExpectedMultiplier() {
        assertEquals(2.0f, TechniqueLogic.getElementAdvantageMultiplier(TechniqueElement.WATER, TechniqueElement.FIRE), 0.0001f);
        assertEquals(1.0f, TechniqueLogic.getElementAdvantageMultiplier(TechniqueElement.FIRE, TechniqueElement.WATER), 0.0001f);
    }

    @Test
    void strongestCounterIsChosenFromTargetsKnownElements() {
        float multiplier = TechniqueLogic.getElementAdvantageMultiplier(
                TechniqueElement.WATER,
                Set.of(TechniqueElement.FIRE, TechniqueElement.EARTH)
        );

        assertEquals(2.0f, multiplier, 0.0001f);
    }

    @Test
    void finalTechniquePowerIsNotReducedByMasteryPenalty() {
        NinjaStats noviceStats = new NinjaStats();
        noviceStats.setChakraControl(1);
        noviceStats.setTechniqueMastery(FireballTechnique.DEFINITION.id(), 0);

        NinjaStats masteredStats = new NinjaStats();
        masteredStats.setChakraControl(1);
        masteredStats.setTechniqueMastery(FireballTechnique.DEFINITION.id(), 100);

        float novicePower = TechniqueLogic.getFinalTechniquePower(FireballTechnique.DEFINITION, noviceStats);
        float masteredPower = TechniqueLogic.getFinalTechniquePower(FireballTechnique.DEFINITION, masteredStats);

        assertEquals(FireballTechnique.DEFINITION.baseTechniqueHealth(), novicePower, 0.0001f);
        assertEquals(novicePower, masteredPower, 0.0001f);
    }

    @Test
    void finalTechniquePowerGetsSmallPositiveControlBonus() {
        NinjaStats lowControl = new NinjaStats();
        lowControl.setChakraControl(1);

        NinjaStats highControl = new NinjaStats();
        highControl.setChakraControl(12);

        float lowPower = TechniqueLogic.getFinalTechniquePower(FireballTechnique.DEFINITION, lowControl);
        float highPower = TechniqueLogic.getFinalTechniquePower(FireballTechnique.DEFINITION, highControl);

        assertEquals(FireballTechnique.DEFINITION.baseTechniqueHealth(), lowPower, 0.0001f);
        assertTrue(highPower > lowPower);
    }

    @Test
    void masteryAndControlReduceTechniqueCostButNotBelowBaseCost() {
        TechniqueDefinition definition = FireballTechnique.DEFINITION;

        float noviceCost = TechniqueLogic.getFinalCost(definition, 1, 0);
        float skilledCost = TechniqueLogic.getFinalCost(definition, 8, 100);

        assertTrue(noviceCost > definition.baseCost());
        assertEquals(definition.baseCost(), skilledCost, 0.0001f);
    }

    @Test
    void chargedReleaseChangesCostAndCastTimeButKeepsSameBasePowerAxis() {
        NinjaStats stats = new NinjaStats();
        stats.setChakraControl(6);

        TechniqueContext normal = TechniqueLogic.buildContext(FireballTechnique.DEFINITION, stats, "cast", 0);
        TechniqueContext charged = TechniqueLogic.buildContext(FireballTechnique.DEFINITION, stats, "charged_release", 40);

        assertEquals(normal.finalTechniquePower(), charged.finalTechniquePower(), 0.0001f);
        assertTrue(charged.finalCost() > normal.finalCost());
        assertTrue(charged.finalCastTimeTicks() > normal.finalCastTimeTicks());
    }
}
