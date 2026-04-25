package com.example.technique.runtime;

import com.example.technique.TechniqueDefinition;

import java.util.HashMap;
import java.util.Map;

public final class HeldWeaponTechniqueBehaviors {

    private static final Map<String, HeldWeaponTechniqueBehavior> BEHAVIORS = new HashMap<>();

    private HeldWeaponTechniqueBehaviors() {
    }

    public static HeldWeaponTechniqueBehavior get(String techniqueId) {
        return BEHAVIORS.get(techniqueId);
    }

    public static HeldWeaponTechniqueBehavior get(TechniqueDefinition definition) {
        return get(definition.id());
    }

    public static void register(String techniqueId, HeldWeaponTechniqueBehavior behavior) {
        HeldWeaponTechniqueBehavior previous = BEHAVIORS.putIfAbsent(techniqueId, behavior);
        if (previous != null) {
            throw new IllegalStateException("Duplicate held weapon behavior for technique: " + techniqueId);
        }
    }
}
