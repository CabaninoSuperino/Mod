package com.example.technique.runtime;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public abstract class AbstractTechniqueStructureController extends Entity {

    protected int lifeTicks;

    protected AbstractTechniqueStructureController(EntityType<?> type, Level level, int lifeTicks) {
        super(type, level);
        this.lifeTicks = lifeTicks;
        this.noPhysics = true;
    }

    protected boolean tickLifetime() {
        if (--lifeTicks <= 0) {
            discard();
            return true;
        }
        return false;
    }
}
