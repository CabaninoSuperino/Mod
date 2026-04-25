package com.example.client.render.model;

import com.example.JitsuFight;
import com.example.items.technique.RasenganHeldItem;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public final class RasenganHeldItemModel extends GeoModel<RasenganHeldItem> {

    private static final ResourceLocation MODEL = new ResourceLocation(JitsuFight.MOD_ID, "geo/rasengan_orb.geo.json");
    private static final ResourceLocation TEXTURE = new ResourceLocation(JitsuFight.MOD_ID, "textures/item/rasengan_orb.png");
    private static final ResourceLocation ANIMATION = new ResourceLocation(JitsuFight.MOD_ID, "animations/rasengan_orb.animation.json");

    @Override
    public ResourceLocation getModelResource(RasenganHeldItem animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(RasenganHeldItem animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(RasenganHeldItem animatable) {
        return ANIMATION;
    }

    @Override
    public RenderType getRenderType(RasenganHeldItem animatable, ResourceLocation texture) {
        return RenderType.entityTranslucent(texture);
    }
}
