package com.example.technique.runtime;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public abstract class AbstractHeldWeaponTechnique {

    protected abstract ItemStack createHeldItem(ServerPlayer player);

    protected abstract float getUpkeepCost(ServerPlayer player);

    protected int getHoldRefreshTicks() {
        return 8;
    }
}
