package com.example.technique.workflow;

import com.example.technique.TechniqueContext;
import com.example.technique.TechniqueDefinition;
import net.minecraft.server.level.ServerPlayer;

public interface TechniqueWorkflowHandler {

    default boolean handleAction(ServerPlayer player, TechniqueDefinition definition, String action, int extraValue) {
        return false;
    }

    default boolean beginCast(ServerPlayer player, TechniqueDefinition definition, String action, int extraValue) {
        return false;
    }

    default void tickCast(ServerPlayer player, TechniqueDefinition definition, TechniqueContext context) {
    }

    default void cancelCast(ServerPlayer player, TechniqueDefinition definition, TechniqueContext context) {
    }

    default void releaseCast(ServerPlayer player, TechniqueDefinition definition, TechniqueContext context) {
    }

    default boolean isComplete(TechniqueContext context) {
        return true;
    }
}
