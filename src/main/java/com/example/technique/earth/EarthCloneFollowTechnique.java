package com.example.technique.earth;

import com.example.technique.SealSequence;
import com.example.technique.TechniqueCastFamily;
import com.example.technique.TechniqueCategory;
import com.example.technique.TechniqueDefinition;
import com.example.technique.TechniqueElement;
import com.example.technique.TechniqueInputMode;
import com.example.technique.TechniqueRuntimeType;
import com.example.technique.TechniqueUseType;
import com.example.technique.TechniqueWorkflowType;

public final class EarthCloneFollowTechnique {

    public static final TechniqueDefinition DEFINITION = new TechniqueDefinition(
            "earth_clone_follow",
            "Clone Formation: Follow",
            "E",
            TechniqueCategory.NINJUTSU,
            TechniqueCastFamily.SEAL_SEQUENCE,
            TechniqueInputMode.INSTANT,
            TechniqueRuntimeType.COMMAND,
            TechniqueWorkflowType.INSTANT,
            TechniqueUseType.COMMAND_TRIGGER,
            TechniqueElement.EARTH,
            TechniqueElement.EARTH,
            null,
            4.0f,
            0.0f,
            6,
            2,
            0.2f,
            0.01f,
            0.5f,
            SealSequence.of(5, 7, 1),
            "cast",
            (player, context) -> EarthCloneTechniqueHelper.applyFormation(player, EarthCloneFormation.FOLLOW)
    );

    private EarthCloneFollowTechnique() {
    }
}
