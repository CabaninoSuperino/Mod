package com.example.technique.clone;

import com.example.items.ModEntities;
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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

public final class IllusionCloneTechnique {

    public static final TechniqueDefinition DEFINITION = new TechniqueDefinition(
            "illusion_clone",
            "Illusion Clone",
            "E",
            TechniqueCategory.GENJUTSU,
            TechniqueCastFamily.SEAL_SEQUENCE,
            TechniqueInputMode.INSTANT,
            TechniqueRuntimeType.SUMMON,
            TechniqueWorkflowType.INSTANT,
            TechniqueUseType.ACTIVATE_ON_LAST_SEAL,
            TechniqueElement.YIN,
            null,
            null,
            8.0f,
            0.0f,
            8,
            2,
            0.35f,
            0.04f,
            0.5f,
            SealSequence.of(7, 1),
            "cast",
            IllusionCloneTechnique::execute
    );

    private IllusionCloneTechnique() {
    }

    private static void execute(ServerPlayer player, TechniqueContext context) {
        if (!ServerTechniqueGuards.canSpawnClone(player)) {
            return;
        }
        Level level = player.level();
        IllusionCloneEntity clone = new IllusionCloneEntity(ModEntities.ILLUSION_CLONE, level);
        clone.setOwnerUuid(player.getUUID());
        clone.moveTo(player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot());
        clone.setYRot(player.getYRot());
        clone.setYBodyRot(player.getYRot());
        clone.setYHeadRot(player.getYRot());
        clone.setXRot(player.getXRot());
        level.addFreshEntity(clone);
    }
}
