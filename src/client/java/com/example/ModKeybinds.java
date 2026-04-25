package com.example;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;

public class ModKeybinds {

    public static KeyMapping STATS_KEY;
    public static KeyMapping VFX_QUALITY_KEY;

    public static void register() {
        STATS_KEY = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.jitsufight.stats",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_G,
                "key.categories.jitsufight"
        ));
        VFX_QUALITY_KEY = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.jitsufight.vfx_quality",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_H,
                "key.categories.jitsufight"
        ));
    }
}
