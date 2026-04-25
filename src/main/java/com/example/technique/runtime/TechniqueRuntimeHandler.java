package com.example.technique.runtime;

import com.example.technique.TechniqueContext;
import com.example.technique.TechniqueDefinition;
import net.minecraft.server.level.ServerPlayer;

public interface TechniqueRuntimeHandler {

    default boolean handleAction(ServerPlayer player, TechniqueDefinition definition, String action, int extraValue) {
        return false;
    }

    default void activate(ServerPlayer player, TechniqueDefinition definition, TechniqueContext context) {
        definition.executor().execute(player, context);
    }

    default void tick(ServerPlayer player, TechniqueDefinition definition, TechniqueContext context) {
    }

    default void stop(ServerPlayer player, TechniqueDefinition definition, TechniqueContext context) {
    }

    default void performPrimaryAction(ServerPlayer player, TechniqueDefinition definition, TechniqueContext context) {
    }

    default void performSecondaryAction(ServerPlayer player, TechniqueDefinition definition, TechniqueContext context) {
    }
}
