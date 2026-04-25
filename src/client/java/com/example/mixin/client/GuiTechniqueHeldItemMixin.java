package com.example.mixin.client;

import com.example.items.technique.TechniqueHeldItemMarker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class GuiTechniqueHeldItemMixin {
    @Shadow @Final private Minecraft minecraft;

    @Inject(method = "renderSlot", at = @At("HEAD"), cancellable = true)
    private void jitsufight$hideTechniqueHeldItemInHotbar(GuiGraphics graphics, int x, int y, float partialTick,
                                                          Player player, ItemStack stack, int seed, CallbackInfo ci) {
        if (stack.getItem() instanceof TechniqueHeldItemMarker) {
            ItemStack visualStack = getVisualFallbackStack(stack);
            if (!visualStack.isEmpty()) {
                graphics.renderItem(player, visualStack, x, y, seed);
                graphics.renderItemDecorations(this.minecraft.font, visualStack, x, y);
            }
            ci.cancel();
        }
    }

    private static ItemStack getVisualFallbackStack(ItemStack markerStack) {
        CompoundTag tag = markerStack.getTag();
        if (tag == null || !tag.contains("JitsuFightPreviousVisual")) {
            return ItemStack.EMPTY;
        }
        return ItemStack.of(tag.getCompound("JitsuFightPreviousVisual"));
    }
}
