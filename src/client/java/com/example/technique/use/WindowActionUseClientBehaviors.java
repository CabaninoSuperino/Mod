package com.example.technique.use;

import com.example.network.ClientTechniquePacket;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.HashMap;
import java.util.Map;

public final class WindowActionUseClientBehaviors {

    private static final Map<String, WindowActionUseClientBehavior> BEHAVIORS = new HashMap<>();
    private static final WindowActionUseClientBehavior DEFAULT = new WindowActionUseClientBehavior() {
    };
    private static final int MAX_SHUNSHIN_CHARGE_TICKS = 60;

    static {
        register("shunshin", new WindowActionUseClientBehavior() {
            @Override
            public int getWindowDurationTicks() {
                return 140;
            }

            @Override
            public void onTick(Minecraft client, boolean forwardDown, boolean shiftDown, boolean previousForwardDown) {
                if (client.player == null) {
                    return;
                }

                if (shiftDown) {
                    int chargeTicks = TechniqueUseHandlers.incrementWindowChargeTicks(MAX_SHUNSHIN_CHARGE_TICKS);
                    int percent = Math.round((chargeTicks / (float) MAX_SHUNSHIN_CHARGE_TICKS) * 100.0f);
                    client.player.displayClientMessage(Component.literal("Shunshin charge: " + percent + "%"), true);
                }

                if (forwardDown && !previousForwardDown) {
                    ClientTechniquePacket.sendAction("shunshin", "dash", 0);
                    TechniqueUseHandlers.clearWindowActionState();
                }
            }

            @Override
            public void onExpired(Minecraft client) {
                TechniqueUseHandlers.clearWindowActionState();
            }
        });
    }

    private WindowActionUseClientBehaviors() {
    }

    public static WindowActionUseClientBehavior get(String techniqueId) {
        return BEHAVIORS.getOrDefault(techniqueId, DEFAULT);
    }

    public static void register(String techniqueId, WindowActionUseClientBehavior behavior) {
        BEHAVIORS.put(techniqueId, behavior);
    }
}
