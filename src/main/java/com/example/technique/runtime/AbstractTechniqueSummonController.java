package com.example.technique.runtime;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

import java.util.UUID;

public abstract class AbstractTechniqueSummonController extends PathfinderMob {

    protected UUID ownerUuid;
    protected int lifeTicks;

    protected AbstractTechniqueSummonController(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }
}
