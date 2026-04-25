package com.example.technique.shunshin;

import com.example.technique.TechniqueContext;
import com.example.technique.TechniqueCastFamily;
import com.example.technique.TechniqueCategory;
import com.example.technique.TechniqueDefinition;
import com.example.technique.TechniqueElement;
import com.example.technique.TechniqueInputMode;
import com.example.technique.TechniqueRuntimeType;
import com.example.technique.TechniqueUseType;
import com.example.technique.TechniqueWorkflowType;
import com.example.technique.SealSequence;
import net.minecraft.server.level.ServerPlayer;

public final class ShunshinTechnique {

    public static final TechniqueDefinition DEFINITION = new TechniqueDefinition(
            "shunshin",
            "Shunshin",
            "D",
            TechniqueCategory.TAIJUTSU,
            TechniqueCastFamily.SEAL_SEQUENCE,
            TechniqueInputMode.DASH_WINDOW,
            TechniqueRuntimeType.SELF_EFFECT,
            TechniqueWorkflowType.STAGED,
            TechniqueUseType.WINDOW_ACTION,
            TechniqueElement.CHAKRA,
            null,
            null,
            10.0f,
            0.0f,
            6,
            3,
            0.35f,
            0.05f,
            0.45f,
            SealSequence.of(1, 3, 1),
            "cast",
            ShunshinTechnique::execute
    );

    private ShunshinTechnique() {
    }

    private static void execute(ServerPlayer player, TechniqueContext context) {
        ((ShunshinAttachment) player).jitsufight$activateShunshin(null, 140);
    }
}
