package com.example.technique.runtime;

import com.example.technique.TechniqueDefinition;
import com.example.technique.weapon.TechniqueHeldItemState;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;

public interface HeldWeaponTechniqueBehavior {

    Item getHeldItem();

    int getHoldRefreshTicks();

    boolean startHolding(ServerPlayer player, TechniqueDefinition definition);

    void maintainHolding(ServerPlayer player, TechniqueDefinition definition);

    void stopHolding(ServerPlayer player, TechniqueDefinition definition);

    void tickActive(ServerPlayer player, TechniqueHeldItemState state);

    void performPrimaryAction(ServerPlayer player, TechniqueDefinition definition);
}
