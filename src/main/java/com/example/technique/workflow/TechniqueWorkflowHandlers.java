package com.example.technique.workflow;

import com.example.technique.ModTechniques;
import com.example.technique.TechniqueDefinition;
import com.example.technique.TechniqueWorkflowType;
import net.minecraft.server.level.ServerPlayer;

import java.util.EnumMap;
import java.util.Map;

public final class TechniqueWorkflowHandlers {

    private static final Map<TechniqueWorkflowType, TechniqueWorkflowHandler> HANDLERS =
            new EnumMap<>(TechniqueWorkflowType.class);

    static {
        HANDLERS.put(TechniqueWorkflowType.INSTANT, new DirectCastWorkflowHandler());
        HANDLERS.put(TechniqueWorkflowType.PREPARE_RELEASE, new PreparedCastWorkflowHandler());
        HANDLERS.put(TechniqueWorkflowType.CHANNEL, new ChannelWorkflowHandler());
        HANDLERS.put(TechniqueWorkflowType.TOGGLE, new ToggleWorkflowHandler());
        HANDLERS.put(TechniqueWorkflowType.STAGED, new StagedWorkflowHandler());
    }

    private TechniqueWorkflowHandlers() {
    }

    public static TechniqueWorkflowHandler get(TechniqueDefinition definition) {
        return HANDLERS.getOrDefault(definition.workflowType(), HANDLERS.get(TechniqueWorkflowType.INSTANT));
    }

    private static final class DirectCastWorkflowHandler implements TechniqueWorkflowHandler {
        @Override
        public boolean handleAction(ServerPlayer player, TechniqueDefinition definition, String action, int extraValue) {
            if (!matches(definition, action, "cast")) {
                return false;
            }
            return ModTechniques.startCast(player, definition, action, extraValue);
        }
    }

    private static final class PreparedCastWorkflowHandler implements TechniqueWorkflowHandler {
    }

    private static final class ChannelWorkflowHandler implements TechniqueWorkflowHandler {
    }

    private static final class ToggleWorkflowHandler implements TechniqueWorkflowHandler {
        @Override
        public boolean handleAction(ServerPlayer player, TechniqueDefinition definition, String action, int extraValue) {
            if (!matches(definition, action, "toggle")) {
                return false;
            }
            return ModTechniques.startCast(player, definition, action, extraValue);
        }
    }

    private static final class StagedWorkflowHandler implements TechniqueWorkflowHandler {
        @Override
        public boolean handleAction(ServerPlayer player, TechniqueDefinition definition, String action, int extraValue) {
            if (!matches(definition, action, "cast")) {
                return false;
            }
            return ModTechniques.startCast(player, definition, action, extraValue);
        }
    }

    private static boolean matches(TechniqueDefinition definition, String action, String fallback) {
        String expected = definition.sealInputAction();
        if (expected == null || expected.isBlank()) {
            expected = fallback;
        }
        return expected.equals(action);
    }
}
