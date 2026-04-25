package com.example.technique.runtime;

import com.example.technique.TechniqueDefinition;
import com.example.technique.fire.FireballTechnique;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;

public final class ProjectileTechniqueBehaviors {

    private static final Map<String, ProjectileTechniqueBehavior> BEHAVIORS = new HashMap<>();
    private static final ProjectileTechniqueBehavior DEFAULT = new ProjectileTechniqueBehavior() { };

    static {
        register("fireball", new ProjectileTechniqueBehavior() {
            @Override
            public boolean handleAction(ServerPlayer player, TechniqueDefinition definition, String action, int extraValue) {
                if ("start_charge".equals(action)) {
                    FireballTechnique.startCharging(player);
                    return true;
                }
                if ("cancel_charge".equals(action)) {
                    FireballTechnique.cancelCharging(player);
                    return true;
                }
                return false;
            }
        });
        register("water_bullet", DEFAULT);
    }

    private ProjectileTechniqueBehaviors() {
    }

    public static ProjectileTechniqueBehavior get(TechniqueDefinition definition) {
        return BEHAVIORS.getOrDefault(definition.id(), DEFAULT);
    }

    public static void register(String techniqueId, ProjectileTechniqueBehavior behavior) {
        BEHAVIORS.put(techniqueId, behavior);
    }
}
