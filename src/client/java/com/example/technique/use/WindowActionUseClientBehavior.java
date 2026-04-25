package com.example.technique.use;

import net.minecraft.client.Minecraft;

public interface WindowActionUseClientBehavior {

    default int getWindowDurationTicks() {
        return 0;
    }

    default void onActivated(Minecraft client) {
    }

    default void onTick(Minecraft client, boolean forwardDown, boolean shiftDown, boolean previousForwardDown) {
    }

    default void onExpired(Minecraft client) {
    }
}
