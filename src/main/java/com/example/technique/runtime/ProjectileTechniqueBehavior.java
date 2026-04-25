package com.example.technique.runtime;

import com.example.technique.TechniqueDefinition;
import net.minecraft.server.level.ServerPlayer;

public interface ProjectileTechniqueBehavior {

    default boolean handleAction(ServerPlayer player, TechniqueDefinition definition, String action, int extraValue) {
        return false;
    }
}
