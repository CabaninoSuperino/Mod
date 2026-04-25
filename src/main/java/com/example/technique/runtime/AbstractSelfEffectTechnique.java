package com.example.technique.runtime;

import net.minecraft.server.level.ServerPlayer;

public abstract class AbstractSelfEffectTechnique {

    protected abstract void enable(ServerPlayer player);

    protected abstract void disable(ServerPlayer player);

    protected boolean isActive(ServerPlayer player) {
        return false;
    }
}
