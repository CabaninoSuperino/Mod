package com.example.effect;

import com.example.JitsuFight;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public final class ModEffects {

    public static final MobEffect WATER_WALKING = Registry.register(
            BuiltInRegistries.MOB_EFFECT,
            new ResourceLocation(JitsuFight.MOD_ID, "water_walking"),
            new WaterWalkingEffect()
    );

    private ModEffects() {
    }

    public static void register() {
    }

    private static final class WaterWalkingEffect extends MobEffect {
        private WaterWalkingEffect() {
            super(MobEffectCategory.BENEFICIAL, 0x4FB7FF);
        }
    }
}
