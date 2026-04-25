package com.example.technique;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public interface TechniqueClashEntity {
    TechniqueElement jitsufight$getTechniqueElement();
    float jitsufight$getTechniqueHealth();
    void jitsufight$setTechniqueHealth(float health);
    Entity jitsufight$asEntity();
    void jitsufight$onTechniqueClash(Vec3 clashPoint, boolean survived);

    default TechniqueClashProfile jitsufight$getClashProfile() {
        return TechniqueClashProfile.SPECIAL;
    }

    default float jitsufight$getClashDefenseModifier() {
        return 1.0f;
    }
}
