package com.example.technique.earth;

import com.example.technique.SealSequence;
import com.example.technique.TechniqueCategory;
import com.example.technique.TechniqueCastFamily;
import com.example.technique.TechniqueDefinition;
import com.example.technique.TechniqueElement;
import com.example.technique.TechniqueInputMode;
import com.example.technique.TechniqueRuntimeType;
import com.example.technique.TechniqueUseType;
import com.example.technique.TechniqueWorkflowType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;

public final class CobblestoneWallTechnique {

    public static final TechniqueDefinition DEFINITION = new TechniqueDefinition(
            "cobblestone_wall",
            "Stone Wall",
            "C",
            TechniqueCategory.NINJUTSU,
            TechniqueCastFamily.SEAL_SEQUENCE,
            TechniqueInputMode.INSTANT,
            TechniqueRuntimeType.STRUCTURE,
            TechniqueWorkflowType.INSTANT,
            TechniqueUseType.ACTIVATE_ON_LAST_SEAL,
            TechniqueElement.EARTH,
            TechniqueElement.EARTH,
            null,
            20.0f,
            20.0f,
            14,
            5,
            1.2f,
            0.01f,
            0.55f,
            SealSequence.of(5, 2),
            "cast",
            CobblestoneWallTechnique::execute
    );

    private CobblestoneWallTechnique() {
    }

    private static void execute(ServerPlayer player, com.example.technique.TechniqueContext context) {
        EarthWallTechniqueEntity.spawnFor(player.serverLevel(), player, Blocks.COBBLESTONE.defaultBlockState(), 120, context.finalTechniquePower());
    }
}
