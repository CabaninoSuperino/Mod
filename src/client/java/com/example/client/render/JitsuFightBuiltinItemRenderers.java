package com.example.client.render;

import com.example.items.ModItems;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;

public final class JitsuFightBuiltinItemRenderers {

    private JitsuFightBuiltinItemRenderers() {
    }

    public static void register() {
        RasenganHeldItemRenderer renderer = new RasenganHeldItemRenderer();
        BuiltinItemRendererRegistry.INSTANCE.register(ModItems.RASENGAN_ORB, renderer::renderByItem);
    }
}
