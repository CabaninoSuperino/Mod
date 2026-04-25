package com.example.items;

import com.example.items.kunai.ExplosiveKunaiProjectile;
import com.example.items.kunai.KunaiProjectile;
import com.example.technique.clone.IllusionCloneEntity;
import com.example.technique.earth.EarthCloneEntity;
import com.example.technique.earth.EarthWallTechniqueEntity;
import com.example.technique.fire.FireballTechniqueEntity;
import com.example.technique.rasengan.RasenganTechniqueEntity;
import com.example.technique.water.WaterBulletTechniqueEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import com.example.items.shuriken.ShurikenProjectile;
import com.example.items.senbon.SenbonProjectile;

public class ModEntities {

    public static final EntityType<KunaiProjectile> KUNAI = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            new ResourceLocation("jitsufight", "kunai_projectile"),
            FabricEntityTypeBuilder.<KunaiProjectile>create(MobCategory.MISC, KunaiProjectile::new)
                    .dimensions(EntityDimensions.fixed(0.25f, 0.25f))
                    .trackRangeBlocks(4).trackedUpdateRate(10)
                    .build()
    );

    public static final EntityType<ExplosiveKunaiProjectile> EXPLOSIVE_KUNAI = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            new ResourceLocation("jitsufight", "explosive_kunai"),
            FabricEntityTypeBuilder.<ExplosiveKunaiProjectile>create(MobCategory.MISC, ExplosiveKunaiProjectile::new)
                    .dimensions(EntityDimensions.fixed(0.25f, 0.25f))
                    .trackRangeBlocks(4).trackedUpdateRate(10)
                    .build()
    );

    public static final EntityType<ShurikenProjectile> SHURIKEN = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            new ResourceLocation("jitsufight", "shuriken"),
            FabricEntityTypeBuilder.<ShurikenProjectile>create(MobCategory.MISC, ShurikenProjectile::new)
                    .dimensions(EntityDimensions.fixed(0.25f, 0.25f))
                    .trackRangeBlocks(4).trackedUpdateRate(10)
                    .build()
    );

    public static final EntityType<SenbonProjectile> SENBON = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            new ResourceLocation("jitsufight", "senbon"),
            FabricEntityTypeBuilder.<SenbonProjectile>create(MobCategory.MISC, SenbonProjectile::new)
                    .dimensions(EntityDimensions.fixed(0.1f, 0.1f))
                    .trackRangeBlocks(4).trackedUpdateRate(10)
                    .build()
    );

    public static final EntityType<FireballTechniqueEntity> FIREBALL_TECHNIQUE = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            new ResourceLocation("jitsufight", "fireball_technique"),
            FabricEntityTypeBuilder.<FireballTechniqueEntity>create(MobCategory.MISC, FireballTechniqueEntity::new)
                    .dimensions(EntityDimensions.fixed(0.6f, 0.6f))
                    .trackRangeBlocks(8).trackedUpdateRate(10)
                    .build()
    );

    public static final EntityType<IllusionCloneEntity> ILLUSION_CLONE = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            new ResourceLocation("jitsufight", "illusion_clone"),
            FabricEntityTypeBuilder.<IllusionCloneEntity>create(MobCategory.MISC, IllusionCloneEntity::new)
                    .dimensions(EntityDimensions.fixed(0.6f, 1.8f))
                    .trackRangeBlocks(10).trackedUpdateRate(10)
                    .build()
    );

    public static final EntityType<EarthCloneEntity> EARTH_CLONE = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            new ResourceLocation("jitsufight", "earth_clone"),
            FabricEntityTypeBuilder.<EarthCloneEntity>create(MobCategory.CREATURE, EarthCloneEntity::new)
                    .dimensions(EntityDimensions.fixed(0.6f, 1.8f))
                    .trackRangeBlocks(10).trackedUpdateRate(2)
                    .build()
    );

    public static final EntityType<WaterBulletTechniqueEntity> WATER_BULLET_TECHNIQUE = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            new ResourceLocation("jitsufight", "water_bullet_technique"),
            FabricEntityTypeBuilder.<WaterBulletTechniqueEntity>create(MobCategory.MISC, WaterBulletTechniqueEntity::new)
                    .dimensions(EntityDimensions.fixed(0.45f, 0.45f))
                    .trackRangeBlocks(8).trackedUpdateRate(10)
                    .build()
    );

    public static final EntityType<EarthWallTechniqueEntity> EARTH_WALL_TECHNIQUE = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            new ResourceLocation("jitsufight", "earth_wall_technique"),
            FabricEntityTypeBuilder.<EarthWallTechniqueEntity>create(MobCategory.MISC, EarthWallTechniqueEntity::new)
                    .dimensions(EntityDimensions.fixed(0.1f, 0.1f))
                    .trackRangeBlocks(8).trackedUpdateRate(20)
                    .build()
    );

    public static final EntityType<RasenganTechniqueEntity> RASENGAN_TECHNIQUE = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            new ResourceLocation("jitsufight", "rasengan_technique"),
            FabricEntityTypeBuilder.<RasenganTechniqueEntity>create(MobCategory.MISC, RasenganTechniqueEntity::new)
                    .dimensions(EntityDimensions.fixed(0.8f, 0.8f))
                    .trackRangeBlocks(8).trackedUpdateRate(10)
                    .build()
    );


    public static void register() {
    }
}
