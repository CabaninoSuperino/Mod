package com.example.technique.use;

import com.example.technique.ModTechniques;
import com.example.technique.TechniqueDefinition;
import com.example.technique.TechniqueUseType;
import com.example.technique.runtime.TechniqueRuntimeHandler;
import net.minecraft.server.level.ServerPlayer;

import java.util.EnumMap;
import java.util.Map;

public final class ServerTechniqueUseHandlers {

    private static final Map<TechniqueUseType, ServerTechniqueUseHandler> HANDLERS =
            new EnumMap<>(TechniqueUseType.class);

    static {
        HANDLERS.put(TechniqueUseType.ACTIVATE_ON_LAST_SEAL, new NoopUseHandler());
        HANDLERS.put(TechniqueUseType.CHARGE_AND_RELEASE, new ChargeAndReleaseUseHandler());
        HANDLERS.put(TechniqueUseType.HOLD_TO_MAINTAIN, new HoldToMaintainUseHandler());
        HANDLERS.put(TechniqueUseType.TOGGLE_STATE, new NoopUseHandler());
        HANDLERS.put(TechniqueUseType.WINDOW_ACTION, new WindowActionUseHandler());
        HANDLERS.put(TechniqueUseType.COMMAND_TRIGGER, new NoopUseHandler());
    }

    private ServerTechniqueUseHandlers() {
    }

    public static ServerTechniqueUseHandler get(TechniqueDefinition definition) {
        return HANDLERS.getOrDefault(definition.useType(), new NoopUseHandler());
    }

    private static final class NoopUseHandler implements ServerTechniqueUseHandler {
        @Override
        public boolean handleAction(ServerPlayer player, TechniqueDefinition definition, String action, int extraValue) {
            return false;
        }
    }

    private static final class ChargeAndReleaseUseHandler implements ServerTechniqueUseHandler {
        @Override
        public boolean handleAction(ServerPlayer player, TechniqueDefinition definition, String action, int extraValue) {
            TechniqueRuntimeHandler runtimeHandler = ModTechniques.getRuntimeHandler(definition);
            if ("start_charge".equals(action) || "cancel_charge".equals(action)) {
                return runtimeHandler.handleAction(player, definition, action, extraValue);
            }
            if ("charged_release".equals(action) || "direct_release".equals(action)) {
                return ModTechniques.startCast(player, definition, action, extraValue);
            }
            return false;
        }
    }

    private static final class HoldToMaintainUseHandler implements ServerTechniqueUseHandler {
        @Override
        public boolean handleAction(ServerPlayer player, TechniqueDefinition definition, String action, int extraValue) {
            TechniqueRuntimeHandler runtimeHandler = ModTechniques.getRuntimeHandler(definition);
            if ("start_hold".equals(action)
                    || "maintain_hold".equals(action)
                    || "cancel_hold".equals(action)
                    || "strike".equals(action)) {
                return runtimeHandler.handleAction(player, definition, action, extraValue);
            }
            return false;
        }
    }

    private static final class WindowActionUseHandler implements ServerTechniqueUseHandler {
        @Override
        public boolean handleAction(ServerPlayer player, TechniqueDefinition definition, String action, int extraValue) {
            TechniqueRuntimeHandler runtimeHandler = ModTechniques.getRuntimeHandler(definition);
            if ("dash".equals(action)) {
                return runtimeHandler.handleAction(player, definition, action, extraValue);
            }
            return false;
        }
    }
}
