package com.example.technique;

import com.example.network.StatsSyncPacket;
import com.example.stats.ChakraActionHelper;
import com.example.stats.NinjaStats;
import com.example.stats.NinjaStatsAttachment;
import com.example.technique.clone.IllusionCloneTechnique;
import com.example.technique.earth.CobblestoneWallTechnique;
import com.example.technique.earth.EarthCloneAttackTechnique;
import com.example.technique.earth.EarthCloneDefendTechnique;
import com.example.technique.earth.EarthCloneFollowTechnique;
import com.example.technique.earth.EarthCloneTechnique;
import com.example.technique.earth.EarthWallTechnique;
import com.example.technique.fire.FireballTechnique;
import com.example.technique.rasengan.RasenganTechnique;
import com.example.technique.runtime.TechniqueRuntimeHandler;
import com.example.technique.runtime.TechniqueRuntimeHandlers;
import com.example.technique.shunshin.ShunshinTechnique;
import com.example.technique.use.ServerTechniqueUseHandler;
import com.example.technique.use.ServerTechniqueUseHandlers;
import com.example.technique.water.WaterBulletTechnique;
import com.example.technique.water.WaterWalkingTechnique;
import com.example.technique.workflow.TechniqueWorkflowHandler;
import com.example.technique.workflow.TechniqueWorkflowHandlers;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.StringJoiner;

public final class ModTechniques {

    private static final Map<String, TechniqueDefinition> TECHNIQUES = new HashMap<>();

    public static final TechniqueDefinition FIREBALL = register(FireballTechnique.DEFINITION);
    public static final TechniqueDefinition WATER_BULLET = register(WaterBulletTechnique.DEFINITION);
    public static final TechniqueDefinition WATER_WALKING = register(WaterWalkingTechnique.DEFINITION);
    public static final TechniqueDefinition ILLUSION_CLONE = register(IllusionCloneTechnique.DEFINITION);
    public static final TechniqueDefinition EARTH_WALL = register(EarthWallTechnique.DEFINITION);
    public static final TechniqueDefinition COBBLESTONE_WALL = register(CobblestoneWallTechnique.DEFINITION);
    public static final TechniqueDefinition EARTH_CLONE = register(EarthCloneTechnique.DEFINITION);
    public static final TechniqueDefinition EARTH_CLONE_FOLLOW = register(EarthCloneFollowTechnique.DEFINITION);
    public static final TechniqueDefinition EARTH_CLONE_ATTACK = register(EarthCloneAttackTechnique.DEFINITION);
    public static final TechniqueDefinition EARTH_CLONE_DEFEND = register(EarthCloneDefendTechnique.DEFINITION);
    public static final TechniqueDefinition SHUNSHIN = register(ShunshinTechnique.DEFINITION);
    public static final TechniqueDefinition RASENGAN = register(RasenganTechnique.DEFINITION);

    private ModTechniques() {
    }

    public static TechniqueDefinition get(String id) {
        return TECHNIQUES.get(id);
    }

    public static Iterable<TechniqueDefinition> getAll() {
        return TECHNIQUES.values();
    }

    public static TechniqueDefinition findBySealSequence(List<Integer> input) {
        for (TechniqueDefinition definition : TECHNIQUES.values()) {
            if (definition.sealSequence() != null && definition.sealSequence().matches(input)) {
                return definition;
            }
        }
        return null;
    }

    public static void handleAction(ServerPlayer player, String techniqueId, String action, int extraValue) {
        TechniqueDefinition definition = get(techniqueId);
        if (definition == null) {
            return;
        }

        NinjaStats stats = ((NinjaStatsAttachment) player).getNinjaStats();
        if (!stats.knowsTechnique(techniqueId)) {
            player.displayClientMessage(Component.literal("Technique is not in your catalog"), true);
            return;
        }

        if (!meetsRequirements(stats, definition)) {
            player.displayClientMessage(getMissingRequirementMessage(definition), true);
            return;
        }

        TechniqueWorkflowHandler workflowHandler = getWorkflowHandler(definition);
        TechniqueRuntimeHandler runtimeHandler = getRuntimeHandler(definition);
        ServerTechniqueUseHandler useHandler = getUseHandler(definition);

        if (workflowHandler.handleAction(player, definition, action, extraValue)) {
            return;
        }

        if (useHandler.handleAction(player, definition, action, extraValue)) {
            return;
        }

        if (runtimeHandler.handleAction(player, definition, action, extraValue)) {
            return;
        }
    }

    public static boolean startCast(ServerPlayer player, TechniqueDefinition definition, String action, int extraValue) {
        TechniqueCastAttachment castAttachment = (TechniqueCastAttachment) player;
        if (castAttachment.jitsufight$isCastingTechnique()) {
            player.displayClientMessage(Component.literal("Already casting a technique"), true);
            return false;
        }

        NinjaStats stats = ((NinjaStatsAttachment) player).getNinjaStats();
        if (!meetsRequirements(stats, definition)) {
            player.displayClientMessage(getMissingRequirementMessage(definition), true);
            return false;
        }

        TechniqueContext context = TechniqueLogic.buildContext(definition, stats, action, extraValue);
        castAttachment.jitsufight$startTechniqueCast(context);

        player.displayClientMessage(Component.literal(
                definition.displayName()
                        + " | mode " + action
                        + " | cost " + Math.round(context.finalCost())
                        + " | cast " + (context.finalCastTimeTicks() / 20.0f) + "s"
                        + " | mastery " + context.mastery()
        ), true);
        return true;
    }

    public static void finishCast(ServerPlayer player, TechniqueContext context) {
        if (!ChakraActionHelper.spendForAction(player, context.finalCost(), 0.6f)) {
            return;
        }

        getRuntimeHandler(context.definition()).activate(player, context.definition(), context);

        NinjaStats stats = ((NinjaStatsAttachment) player).getNinjaStats();
        stats.increaseTechniqueMastery(context.definition().id(), 1);
        StatsSyncPacket.sendToClient(player);

        player.displayClientMessage(Component.literal(
                context.definition().displayName() + " released | mastery " + stats.getTechniqueMastery(context.definition().id())
        ), true);
    }

    public static boolean meetsRequirements(NinjaStats stats, TechniqueDefinition definition) {
        return stats.hasElement(definition.requiredElement()) && stats.hasTrait(definition.requiredTrait());
    }

    public static Component getMissingRequirementMessage(TechniqueDefinition definition) {
        return Component.literal("Missing requirement: " + getMissingRequirementLabel(definition));
    }

    public static boolean hasExplicitRequirements(TechniqueDefinition definition) {
        return (definition.requiredElement() != null
                && definition.requiredElement() != TechniqueElement.NONE
                && definition.requiredElement() != TechniqueElement.CHAKRA)
                || (definition.requiredTrait() != null && !definition.requiredTrait().isBlank());
    }

    public static String getMissingRequirementLabel(TechniqueDefinition definition) {
        StringJoiner joiner = new StringJoiner(", ");
        if (definition.requiredElement() != null && definition.requiredElement() != TechniqueElement.NONE && definition.requiredElement() != TechniqueElement.CHAKRA) {
            joiner.add("element " + formatId(definition.requiredElement().name()));
        }
        if (definition.requiredTrait() != null && !definition.requiredTrait().isBlank()) {
            joiner.add("trait " + formatId(definition.requiredTrait()));
        }
        return joiner.length() > 0 ? joiner.toString() : "special requirements";
    }

    private static String formatId(String id) {
        String normalized = id.toLowerCase().replace('_', ' ');
        if (normalized.isEmpty()) {
            return id;
        }
        return Character.toUpperCase(normalized.charAt(0)) + normalized.substring(1);
    }

    private static TechniqueDefinition register(TechniqueDefinition definition) {
        TechniqueDefinition previous = TECHNIQUES.putIfAbsent(definition.id(), definition);
        if (previous != null) {
            throw new IllegalStateException("Duplicate technique definition id: " + definition.id());
        }
        return definition;
    }

    public static TechniqueWorkflowHandler getWorkflowHandler(TechniqueDefinition definition) {
        return TechniqueWorkflowHandlers.get(definition);
    }

    public static TechniqueRuntimeHandler getRuntimeHandler(TechniqueDefinition definition) {
        return TechniqueRuntimeHandlers.get(definition);
    }

    public static ServerTechniqueUseHandler getUseHandler(TechniqueDefinition definition) {
        return ServerTechniqueUseHandlers.get(definition);
    }
}
