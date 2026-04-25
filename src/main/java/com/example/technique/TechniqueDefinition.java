package com.example.technique;

import net.minecraft.server.level.ServerPlayer;

public record TechniqueDefinition(
        String id,
        String displayName,
        String rank,
        TechniqueCategory category,
        TechniqueCastFamily castFamily,
        TechniqueInputMode inputMode,
        TechniqueRuntimeType runtimeType,
        TechniqueWorkflowType workflowType,
        TechniqueUseType useType,
        TechniqueElement element,
        TechniqueElement requiredElement,
        String requiredTrait,
        float baseCost,
        float baseTechniqueHealth,
        int baseCastTimeTicks,
        int baseRequiredControl,
        float penaltyMultiplier,
        float masteryEfficiencyStep,
        float minRequirementPercent,
        SealSequence sealSequence,
        String sealInputAction,
        TechniqueExecutor executor
) {

    public TechniqueDefinition(
            String id,
            String displayName,
            String rank,
            TechniqueCategory category,
            TechniqueCastFamily castFamily,
            TechniqueInputMode inputMode,
            TechniqueRuntimeType runtimeType,
            TechniqueWorkflowType workflowType,
            TechniqueUseType useType,
            TechniqueElement element,
            TechniqueElement requiredElement,
            String requiredTrait,
            float baseCost,
            float baseTechniqueHealth,
            int baseCastTimeTicks,
            int baseRequiredControl,
            float penaltyMultiplier,
            float masteryEfficiencyStep,
            float minRequirementPercent,
            TechniqueExecutor executor
    ) {
        this(
                id,
                displayName,
                rank,
                category,
                castFamily,
                inputMode,
                runtimeType,
                workflowType,
                useType,
                element,
                requiredElement,
                requiredTrait,
                baseCost,
                baseTechniqueHealth,
                baseCastTimeTicks,
                baseRequiredControl,
                penaltyMultiplier,
                masteryEfficiencyStep,
                minRequirementPercent,
                null,
                null,
                executor
        );
    }

    @FunctionalInterface
    public interface TechniqueExecutor {
        void execute(ServerPlayer player, TechniqueContext context);
    }

    public boolean usesPreparedFlow() {
        return useType == TechniqueUseType.CHARGE_AND_RELEASE || useType == TechniqueUseType.HOLD_TO_MAINTAIN;
    }

    public boolean isChannelTechnique() {
        return useType == TechniqueUseType.HOLD_TO_MAINTAIN;
    }
}
