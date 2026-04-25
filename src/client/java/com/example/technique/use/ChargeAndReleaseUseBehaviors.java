package com.example.technique.use;

import com.example.network.ClientTechniquePacket;
import com.example.technique.TechniqueDefinition;
import net.minecraft.client.Minecraft;

import java.util.HashMap;
import java.util.Map;

public final class ChargeAndReleaseUseBehaviors {

    private static final Map<String, ChargeAndReleaseUseBehavior> BEHAVIORS = new HashMap<>();
    private static final ChargeAndReleaseUseBehavior DEFAULT = new ChargeAndReleaseUseBehavior() {
    };

    static {
        register("fireball", new ChargeAndReleaseUseBehavior() {
            @Override
            public void onStartUse(Minecraft client, TechniqueDefinition definition) {
                ClientTechniquePacket.sendAction(definition.id(), "start_charge", 0);
            }

            @Override
            public void onCancelUse(Minecraft client, TechniqueDefinition definition) {
                ClientTechniquePacket.sendAction(definition.id(), "cancel_charge", 0);
            }

            @Override
            public void onSecondaryReady(Minecraft client, TechniqueDefinition definition) {
                ClientTechniquePacket.sendAction(definition.id(), "direct_release", 0);
            }

            @Override
            public boolean supportsSecondaryReady() {
                return true;
            }
        });
    }

    private ChargeAndReleaseUseBehaviors() {
    }

    public static ChargeAndReleaseUseBehavior get(TechniqueDefinition definition) {
        return BEHAVIORS.getOrDefault(definition.id(), DEFAULT);
    }

    public static void register(String techniqueId, ChargeAndReleaseUseBehavior behavior) {
        BEHAVIORS.put(techniqueId, behavior);
    }
}
