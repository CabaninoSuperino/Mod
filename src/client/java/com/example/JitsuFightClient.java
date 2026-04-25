package com.example;
import com.example.client.render.JitsuFightBuiltinItemRenderers;
import com.example.client.render.FireballTechniqueGeoRenderer;
import com.example.gui.ChakraHud;
import com.example.gui.StatsScreen;
import com.example.items.ModEntities;
import com.example.items.ModItems;
import com.example.network.ClientPlayerAnimationPacket;
import com.example.network.ClientStatsSyncPacket;
import com.example.technique.TechniqueVfxBudget;
import com.example.technique.clone.IllusionCloneRenderer;
import com.example.technique.earth.EarthCloneRenderer;
import com.example.technique.NoopEntityRenderer;
import com.example.technique.TechniqueInputController;
import com.example.technique.water.WaterBulletTechniqueRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class JitsuFightClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntities.KUNAI, KunaiRenderer::new);
        EntityRendererRegistry.register(ModEntities.EXPLOSIVE_KUNAI, ExplosiveKunaiRenderer::new);
        EntityRendererRegistry.register(ModEntities.SHURIKEN, ShurikenRenderer::new);
        EntityRendererRegistry.register(ModEntities.SENBON, SenbonRenderer::new);
        EntityRendererRegistry.register(ModEntities.FIREBALL_TECHNIQUE, FireballTechniqueGeoRenderer::new);
        EntityRendererRegistry.register(ModEntities.ILLUSION_CLONE, IllusionCloneRenderer::new);
        EntityRendererRegistry.register(ModEntities.EARTH_CLONE, EarthCloneRenderer::new);
        EntityRendererRegistry.register(ModEntities.WATER_BULLET_TECHNIQUE, WaterBulletTechniqueRenderer::new);
        EntityRendererRegistry.register(ModEntities.EARTH_WALL_TECHNIQUE, NoopEntityRenderer::new);
        EntityRendererRegistry.register(ModEntities.RASENGAN_TECHNIQUE, NoopEntityRenderer::new);
        JitsuFightBuiltinItemRenderers.register();

        ClientPlayerAnimationPacket.register();
        ClientStatsSyncPacket.register();
        ChakraHud.register();

        ItemProperties.register(ModItems.KUNAI, new ResourceLocation("pulling"),
                (stack, level, entity, seed) ->
                        entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F
        );
        ItemProperties.register(ModItems.EXPLOSIVE_KUNAI, new ResourceLocation("pulling"),
                (stack, level, entity, seed) ->
                        entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F
        );

        ModKeybinds.register();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (ModKeybinds.STATS_KEY.consumeClick()) {
                client.setScreen(new StatsScreen());
            }
            while (ModKeybinds.VFX_QUALITY_KEY.consumeClick()) {
                TechniqueVfxBudget.Quality quality = TechniqueVfxBudget.cycleQuality();
                if (client.player != null) {
                    client.player.displayClientMessage(
                            Component.literal("VFX Quality: " + quality.getDisplayName()),
                            true
                    );
                }
            }
            TechniqueInputController.tick(client);
        });
    }
}
