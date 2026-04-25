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

public final class EarthWallTechnique {

    public static final TechniqueDefinition DEFINITION = new TechniqueDefinition(
            "earth_wall",
            "Earth Wall",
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
            16.0f,
            16.0f,
            12,
            4,
            1.15f,
            0.01f,
            0.55f,
            SealSequence.of(5, 1),
            "cast",
            EarthWallTechnique::execute
    );

    private EarthWallTechnique() {
    }

    private static void execute(ServerPlayer player, com.example.technique.TechniqueContext context) {
        EarthWallTechniqueEntity.spawnFor(player.serverLevel(), player, Blocks.PACKED_MUD.defaultBlockState(), 100, context.finalTechniquePower());
    }
}
