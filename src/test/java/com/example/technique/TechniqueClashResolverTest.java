package com.example.technique;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TechniqueClashResolverTest {

    static {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void equalEffectivePowerDestroysBothTechniques() {
        FakeClashEntity fire = fakeTechnique(10.0f, TechniqueElement.FIRE, TechniqueClashProfile.PROJECTILE, 1.0f, new Vec3(0.0, 0.0, 0.0));
        FakeClashEntity wind = fakeTechnique(10.0f, TechniqueElement.WIND, TechniqueClashProfile.PROJECTILE, 1.5f, new Vec3(1.0, 0.0, 0.0));

        boolean resolved = TechniqueClashResolver.resolve(fire, wind);

        assertTrue(resolved);
        assertEquals(0.0f, fire.health, 0.0001f);
        assertEquals(0.0f, wind.health, 0.0001f);
        assertFalse(fire.survivedLastClash);
        assertFalse(wind.survivedLastClash);
    }

    @Test
    void survivingTechniqueKeepsCorrectRawHealthAfterDefenseAndInteraction() {
        FakeClashEntity wall = fakeTechnique(5.0f, TechniqueElement.EARTH, TechniqueClashProfile.BARRIER, 1.35f, new Vec3(0.0, 0.0, 0.0));
        FakeClashEntity water = fakeTechnique(18.0f, TechniqueElement.WATER, TechniqueClashProfile.PROJECTILE, 1.0f, new Vec3(1.0, 0.0, 0.0));

        boolean resolved = TechniqueClashResolver.resolve(wall, water);

        assertTrue(resolved);
        assertEquals(0.0f, wall.health, 0.0001f);
        assertTrue(water.health > 0.0f);

        float expectedWaterEffective = 18.0f
                * TechniqueClashResolver.getElementMultiplier(TechniqueElement.WATER, TechniqueElement.EARTH)
                * TechniqueClashResolver.getInteractionMultiplier(TechniqueClashProfile.PROJECTILE, TechniqueClashProfile.BARRIER)
                / 1.35f;
        float expectedWallEffective = 5.0f
                * TechniqueClashResolver.getElementMultiplier(TechniqueElement.EARTH, TechniqueElement.WATER)
                * TechniqueClashResolver.getInteractionMultiplier(TechniqueClashProfile.BARRIER, TechniqueClashProfile.PROJECTILE);
        float remainingEffective = expectedWaterEffective - expectedWallEffective;
        float expectedRawWaterHealth = remainingEffective
                * 1.35f
                / (TechniqueClashResolver.getElementMultiplier(TechniqueElement.WATER, TechniqueElement.EARTH)
                * TechniqueClashResolver.getInteractionMultiplier(TechniqueClashProfile.PROJECTILE, TechniqueClashProfile.BARRIER));

        assertEquals(expectedRawWaterHealth, water.health, 0.0001f);
        assertTrue(water.survivedLastClash);
        assertFalse(wall.survivedLastClash);
    }

    private static FakeClashEntity fakeTechnique(float health, TechniqueElement element, TechniqueClashProfile profile,
                                                 float defenseModifier, Vec3 position) {
        Entity entity = Mockito.mock(Entity.class);
        Mockito.when(entity.isAlive()).thenReturn(true);
        Mockito.when(entity.position()).thenReturn(position);
        return new FakeClashEntity(entity, health, element, profile, defenseModifier);
    }

    private static final class FakeClashEntity implements TechniqueClashEntity {
        private final Entity entity;
        private final TechniqueElement element;
        private final TechniqueClashProfile profile;
        private final float defenseModifier;
        private float health;
        private boolean survivedLastClash;

        private FakeClashEntity(Entity entity, float health, TechniqueElement element,
                                TechniqueClashProfile profile, float defenseModifier) {
            this.entity = entity;
            this.health = health;
            this.element = element;
            this.profile = profile;
            this.defenseModifier = defenseModifier;
        }

        @Override
        public TechniqueElement jitsufight$getTechniqueElement() {
            return element;
        }

        @Override
        public float jitsufight$getTechniqueHealth() {
            return health;
        }

        @Override
        public void jitsufight$setTechniqueHealth(float health) {
            this.health = health;
        }

        @Override
        public Entity jitsufight$asEntity() {
            return entity;
        }

        @Override
        public void jitsufight$onTechniqueClash(Vec3 clashPoint, boolean survived) {
            this.survivedLastClash = survived;
        }

        @Override
        public TechniqueClashProfile jitsufight$getClashProfile() {
            return profile;
        }

        @Override
        public float jitsufight$getClashDefenseModifier() {
            return defenseModifier;
        }
    }
}
