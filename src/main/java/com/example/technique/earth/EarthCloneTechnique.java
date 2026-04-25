package com.example.technique.earth;

import com.example.server.ServerTechniqueGuards;
import com.example.technique.SealSequence;
import com.example.technique.TechniqueCastFamily;
import com.example.technique.TechniqueCategory;
import com.example.technique.TechniqueContext;
import com.example.technique.TechniqueDefinition;
import com.example.technique.TechniqueElement;
import com.example.technique.TechniqueInputMode;
import com.example.technique.TechniqueRuntimeType;
import com.example.technique.TechniqueUseType;
import com.example.technique.TechniqueWorkflowType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class EarthCloneTechnique {

    public static final TechniqueDefinition DEFINITION = new TechniqueDefinition(
            "earth_clone",
            "Earth Clone",
            "C",
            TechniqueCategory.NINJUTSU,
            TechniqueCastFamily.SEAL_SEQUENCE,
            TechniqueInputMode.INSTANT,
            TechniqueRuntimeType.SUMMON,
            TechniqueWorkflowType.INSTANT,
            TechniqueUseType.ACTIVATE_ON_LAST_SEAL,
            TechniqueElement.EARTH,
            TechniqueElement.EARTH,
            null,
            22.0f,
            7.0f,
            16,
            5,
            0.9f,
            0.02f,
            0.55f,
            SealSequence.of(5, 7),
            "cast",
            EarthCloneTechnique::execute
    );

    private EarthCloneTechnique() {
    }

    private static void execute(ServerPlayer player, TechniqueContext context) {
        if (!ServerTechniqueGuards.canSpawnClone(player)) {
            player.displayClientMessage(Component.literal("Clone limit reached"), true);
            return;
        }
        EarthCloneEntity.spawnFor(player, EarthCloneTechniqueHelper.getPreferredFormation(player));
    }
}
