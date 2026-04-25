package com.example.technique.runtime;

import com.example.technique.TechniqueDefinition;
import com.example.technique.shunshin.ShunshinAttachment;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;

public final class SelfEffectTechniqueBehaviors {

    private static final Map<String, SelfEffectTechniqueBehavior> BEHAVIORS = new HashMap<>();
    private static final SelfEffectTechniqueBehavior DEFAULT = new SelfEffectTechniqueBehavior() {
    };

    static {
        register("shunshin", new SelfEffectTechniqueBehavior() {
            @Override
            public boolean handleAction(ServerPlayer player, TechniqueDefinition definition, String action, int extraValue) {
                if (!"dash".equals(action)) {
                    return false;
                }

                if (((ShunshinAttachment) player).jitsufight$isShunshinOnCooldown()) {
                    player.displayClientMessage(Component.literal("Shunshin recovery"), true);
                    return true;
                }

                ((ShunshinAttachment) player).jitsufight$triggerShunshinDash();
                return true;
            }
        });
    }

    private SelfEffectTechniqueBehaviors() {
    }

    public static SelfEffectTechniqueBehavior get(TechniqueDefinition definition) {
        return BEHAVIORS.getOrDefault(definition.id(), DEFAULT);
    }

    public static void register(String techniqueId, SelfEffectTechniqueBehavior behavior) {
        BEHAVIORS.put(techniqueId, behavior);
    }
}
