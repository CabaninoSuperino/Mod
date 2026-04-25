package com.example.technique.runtime;

import com.example.items.ModItems;
import com.example.technique.TechniqueDefinition;
import com.example.technique.rasengan.RasenganTechnique;
import com.example.technique.weapon.TechniqueHeldItemState;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

public final class TemporaryItemTechniqueBehaviors {

    private static final Map<String, TemporaryItemTechniqueBehavior> BEHAVIORS = new HashMap<>();

    static {
        register("rasengan", new TemporaryItemTechniqueBehavior() {
            @Override
            public ItemStack createTemporaryItem(ServerPlayer player, TechniqueDefinition definition) {
                return new ItemStack(ModItems.RASENGAN_ORB);
            }

            @Override
            public int getHoldRefreshTicks() {
                return RasenganTechnique.HOLD_REFRESH_TICKS;
            }

            @Override
            public boolean startHolding(ServerPlayer player, TechniqueDefinition definition) {
                RasenganTechnique.startHolding(player);
                return true;
            }

            @Override
            public void maintainHolding(ServerPlayer player, TechniqueDefinition definition) {
                RasenganTechnique.maintainHolding(player);
            }

            @Override
            public void stopHolding(ServerPlayer player, TechniqueDefinition definition) {
                RasenganTechnique.stopHolding(player);
            }

            @Override
            public void tickActive(ServerPlayer player, TechniqueHeldItemState state) {
                RasenganTechnique.tickActive(player, state);
            }

            @Override
            public void performPrimaryAction(ServerPlayer player, TechniqueDefinition definition) {
                RasenganTechnique.performStrike(player);
            }
        });
    }

    private TemporaryItemTechniqueBehaviors() {
    }

    public static TemporaryItemTechniqueBehavior get(String techniqueId) {
        return BEHAVIORS.get(techniqueId);
    }

    public static TemporaryItemTechniqueBehavior get(TechniqueDefinition definition) {
        return get(definition.id());
    }

    public static void register(String techniqueId, TemporaryItemTechniqueBehavior behavior) {
        TemporaryItemTechniqueBehavior previous = BEHAVIORS.putIfAbsent(techniqueId, behavior);
        if (previous != null) {
            throw new IllegalStateException("Duplicate temporary item behavior for technique: " + techniqueId);
        }
    }
}
