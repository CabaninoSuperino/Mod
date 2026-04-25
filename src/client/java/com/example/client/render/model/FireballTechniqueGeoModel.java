package com.example.client.render.model;

import com.example.JitsuFight;
import com.example.technique.fire.FireballTechniqueEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public final class FireballTechniqueGeoModel extends GeoModel<FireballTechniqueEntity> {

    private static final ResourceLocation MODEL = new ResourceLocation(JitsuFight.MOD_ID, "geo/fireball_technique.geo.json");
    private static final ResourceLocation TEXTURE = new ResourceLocation(JitsuFight.MOD_ID, "textures/entity/fireball.png");
    private static final ResourceLocation ANIMATION = new ResourceLocation(JitsuFight.MOD_ID, "animations/fireball_technique.animation.json");

    @Override
    public ResourceLocation getModelResource(FireballTechniqueEntity animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(FireballTechniqueEntity animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(FireballTechniqueEntity animatable) {
        return ANIMATION;
    }

    @Override
    public RenderType getRenderType(FireballTechniqueEntity animatable, ResourceLocation texture) {
        return RenderType.entityTranslucent(texture);
    }
}
