package com.example.technique;

public record TechniqueContext(
        TechniqueDefinition definition,
        int mastery,
        int playerControl,
        float effectiveRequiredControl,
        float finalCost,
        float finalTechniquePower,
        int finalCastTimeTicks,
        String action,
        int extraValue
) {
}
