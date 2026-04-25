package com.example.technique.use;

import com.example.technique.TechniqueDefinition;
import net.minecraft.client.Minecraft;

public interface ChargeAndReleaseUseBehavior {

    default void onStartUse(Minecraft client, TechniqueDefinition definition) {
    }

    default void onCancelUse(Minecraft client, TechniqueDefinition definition) {
    }

    default void onSecondaryReady(Minecraft client, TechniqueDefinition definition) {
    }

    default boolean supportsSecondaryReady() {
        return false;
    }
}
