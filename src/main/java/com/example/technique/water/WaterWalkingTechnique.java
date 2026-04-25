package com.example.technique.water;

import com.example.effect.ModEffects;
import com.example.technique.SealSequence;
import com.example.technique.TechniqueCastFamily;
import com.example.technique.TechniqueCategory;
import com.example.technique.TechniqueDefinition;
import com.example.technique.TechniqueElement;
import com.example.technique.TechniqueInputMode;
import com.example.technique.TechniqueRuntimeType;
import com.example.technique.TechniqueUseType;
import com.example.technique.TechniqueWorkflowType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class WaterWalkingTechnique {

    public static final TechniqueDefinition DEFINITION = new TechniqueDefinition(
            "water_walking",
            "Water Walking",
            "D",
            TechniqueCategory.NINJUTSU,
            TechniqueCastFamily.SEAL_SEQUENCE,
            TechniqueInputMode.TOGGLE,
            TechniqueRuntimeType.SELF_EFFECT,
            TechniqueWorkflowType.TOGGLE,
            TechniqueUseType.TOGGLE_STATE,
            TechniqueElement.WATER,
            TechniqueElement.WATER,
            null,
            4.0f,
            0.0f,
            8,
            2,
            0.35f,
            0.03f,
            0.50f,
            SealSequence.of(1, 6),
            "toggle",
            WaterWalkingTechnique::execute
    );

    private WaterWalkingTechnique() {
    }

    private static void execute(ServerPlayer player, com.example.technique.TechniqueContext context) {
        boolean nextState = !player.hasEffect(ModEffects.WATER_WALKING);
        if (nextState) {
            player.addEffect(new MobEffectInstance(ModEffects.WATER_WALKING, 20 * 60 * 30, 0, false, true, true));
        } else {
            player.removeEffect(ModEffects.WATER_WALKING);
        }

        player.displayClientMessage(Component.literal(nextState
                ? "Water walking enabled"
                : "Water walking disabled"), true);
    }
}
