package com.example.technique.use;

import com.example.technique.TechniqueDefinition;
import net.minecraft.server.level.ServerPlayer;

public interface ServerTechniqueUseHandler {

    boolean handleAction(ServerPlayer player, TechniqueDefinition definition, String action, int extraValue);
}
