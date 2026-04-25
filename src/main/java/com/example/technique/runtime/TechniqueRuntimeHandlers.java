package com.example.technique.runtime;

import com.example.technique.TechniqueDefinition;
import com.example.technique.TechniqueRuntimeType;
import net.minecraft.server.level.ServerPlayer;

import java.util.EnumMap;
import java.util.Map;

public final class TechniqueRuntimeHandlers {

    private static final Map<TechniqueRuntimeType, TechniqueRuntimeHandler> HANDLERS =
            new EnumMap<>(TechniqueRuntimeType.class);

    static {
        TechniqueRuntimeHandler defaultHandler = new TechniqueRuntimeHandler() { };
        HANDLERS.put(TechniqueRuntimeType.PROJECTILE, new ProjectileFamilyRuntimeHandler());
        HANDLERS.put(TechniqueRuntimeType.STRUCTURE, defaultHandler);
        HANDLERS.put(TechniqueRuntimeType.SUMMON, defaultHandler);
        HANDLERS.put(TechniqueRuntimeType.TEMPORARY_ITEM, new TemporaryItemFamilyRuntimeHandler());
        HANDLERS.put(TechniqueRuntimeType.HELD_WEAPON, new HeldWeaponFamilyRuntimeHandler());
        HANDLERS.put(TechniqueRuntimeType.SELF_EFFECT, new SelfEffectFamilyRuntimeHandler());
        HANDLERS.put(TechniqueRuntimeType.COMMAND, defaultHandler);
        HANDLERS.put(TechniqueRuntimeType.RITUAL, defaultHandler);
        HANDLERS.put(TechniqueRuntimeType.SPECIAL, defaultHandler);
    }

    private TechniqueRuntimeHandlers() {
    }

    public static TechniqueRuntimeHandler get(TechniqueDefinition definition) {
        return HANDLERS.getOrDefault(definition.runtimeType(), HANDLERS.get(TechniqueRuntimeType.SPECIAL));
    }

    private static final class ProjectileFamilyRuntimeHandler implements TechniqueRuntimeHandler {

        @Override
        public boolean handleAction(ServerPlayer player, TechniqueDefinition definition, String action, int extraValue) {
            return ProjectileTechniqueBehaviors.get(definition).handleAction(player, definition, action, extraValue);
        }
    }

    private static final class HeldWeaponFamilyRuntimeHandler implements TechniqueRuntimeHandler {

        @Override
        public boolean handleAction(ServerPlayer player, TechniqueDefinition definition, String action, int extraValue) {
            HeldWeaponTechniqueBehavior behavior = HeldWeaponTechniqueBehaviors.get(definition);
            if (behavior == null) {
                return false;
            }

            return switch (action) {
                case "start_hold" -> behavior.startHolding(player, definition);
                case "maintain_hold" -> {
                    behavior.maintainHolding(player, definition);
                    yield true;
                }
                case "cancel_hold" -> {
                    behavior.stopHolding(player, definition);
                    yield true;
                }
                case "strike" -> {
                    behavior.performPrimaryAction(player, definition);
                    yield true;
                }
                default -> false;
            };
        }
    }

    private static final class TemporaryItemFamilyRuntimeHandler implements TechniqueRuntimeHandler {

        @Override
        public boolean handleAction(ServerPlayer player, TechniqueDefinition definition, String action, int extraValue) {
            TemporaryItemTechniqueBehavior behavior = TemporaryItemTechniqueBehaviors.get(definition);
            if (behavior == null) {
                return false;
            }

            return switch (action) {
                case "start_hold" -> behavior.startHolding(player, definition);
                case "maintain_hold" -> {
                    behavior.maintainHolding(player, definition);
                    yield true;
                }
                case "cancel_hold" -> {
                    behavior.stopHolding(player, definition);
                    yield true;
                }
                case "strike" -> {
                    behavior.performPrimaryAction(player, definition);
                    yield true;
                }
                default -> false;
            };
        }
    }

    private static final class SelfEffectFamilyRuntimeHandler implements TechniqueRuntimeHandler {
        @Override
        public boolean handleAction(net.minecraft.server.level.ServerPlayer player, TechniqueDefinition definition, String action, int extraValue) {
            return SelfEffectTechniqueBehaviors.get(definition).handleAction(player, definition, action, extraValue);
        }
    }
}
