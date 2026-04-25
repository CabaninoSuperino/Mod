package com.example.gui;

import com.example.network.ClientStatsSyncPacket;
import com.example.technique.TechniqueInputController;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class ChakraHud {

    private static final ResourceLocation[] NATURE_ICONS = {
            new ResourceLocation("jitsufight", "textures/gui/technique/chakra.png"),
            new ResourceLocation("jitsufight", "textures/gui/technique/fire.png"),
            new ResourceLocation("jitsufight", "textures/gui/technique/wind.png"),
            new ResourceLocation("jitsufight", "textures/gui/technique/lightning.png"),
            new ResourceLocation("jitsufight", "textures/gui/technique/earth.png"),
            new ResourceLocation("jitsufight", "textures/gui/technique/water.png"),
            new ResourceLocation("jitsufight", "textures/gui/technique/yin.png"),
            new ResourceLocation("jitsufight", "textures/gui/technique/yang.png")
    };

    public static void register() {
        HudRenderCallback.EVENT.register(ChakraHud::render);
    }

    private static void render(GuiGraphics graphics, float tickDelta) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.options.hideGui) {
            return;
        }

        float currentChakra = ClientStatsSyncPacket.CLIENT_STATS.getCurrentChakra();
        float maxChakra = ClientStatsSyncPacket.CLIENT_STATS.getMaxChakra();
        float threshold = maxChakra * 0.3f;

        int barWidth = 100;
        int barHeight = 4;
        int x = 10;
        int y = 10;

        graphics.fill(x, y, x + barWidth, y + barHeight, 0xFF000000);

        float ratio = maxChakra > 0 ? currentChakra / maxChakra : 0;
        int color;
        if (currentChakra < threshold) {
            float pulse = (float) (Math.sin(System.currentTimeMillis() / 200.0) * 0.5 + 0.5);
            int green = (int) (pulse * 100);
            color = (0xFF << 24) | (0xFF << 16) | (green << 8);
        } else {
            color = 0xFF0080FF;
        }

        int filledWidth = (int) (barWidth * ratio);
        if (filledWidth > 0) {
            graphics.fill(x, y, x + filledWidth, y + barHeight, color);
        }

        String text = (int) currentChakra + "/" + (int) maxChakra;
        graphics.drawString(client.font, text, x + barWidth + 4, y, 0x0080FF);

        if (TechniqueInputController.isTechniqueModeActive()) {
            renderTechniqueHotbar(graphics, client);
            renderSealStack(graphics, client);
        }

        int hudX = 10;
        int hudY = 24;
        graphics.drawString(client.font, "Prepared: " + TechniqueInputController.getPreparedTechniqueLabel(), hudX, hudY, 0x55FF55);
        String workflowStatus = TechniqueInputController.getPreparedWorkflowStatusLabel();
        if (workflowStatus != null) {
            graphics.drawString(client.font, workflowStatus, hudX, hudY + 12, 0xFFAA00);
        }
    }

    private static void renderSealStack(GuiGraphics graphics, Minecraft client) {
        List<Integer> sequence = TechniqueInputController.getDisplaySequenceSnapshot();
        if (sequence.isEmpty()) {
            return;
        }

        int slotSize = 20;
        int gap = 4;
        int x = 10;
        int bottomY = graphics.guiHeight() - 84;
        int heldSlot = TechniqueInputController.getHeldSealSlot() + 1;

        for (int i = 0; i < sequence.size(); i++) {
            int sealValue = sequence.get(sequence.size() - 1 - i);
            int y = bottomY - i * (slotSize + gap);
            int borderColor = sealValue == heldSlot ? 0xFFFFFFFF : 0xFF3A3A3A;
            int fillColor = sealValue == heldSlot ? 0xC0182028 : 0xB0141418;

            graphics.fill(x, y, x + slotSize, y + slotSize, fillColor);
            graphics.fill(x, y, x + slotSize, y + 1, borderColor);
            graphics.fill(x, y + slotSize - 1, x + slotSize, y + slotSize, borderColor);
            graphics.fill(x, y, x + 1, y + slotSize, borderColor);
            graphics.fill(x + slotSize - 1, y, x + slotSize, y + slotSize, borderColor);

            int iconIndex = sealValue - 1;
            if (iconIndex >= 0 && iconIndex < NATURE_ICONS.length) {
                graphics.blit(NATURE_ICONS[iconIndex], x + 2, y + 2, 0, 0, 16, 16, 16, 16);
            }
        }
    }

    private static void renderTechniqueHotbar(GuiGraphics graphics, Minecraft client) {
        int activeNatureIndex = TechniqueInputController.getTechniqueActiveNatureIndex();
        boolean rootPage = TechniqueInputController.isTechniqueRootPage();
        long currentTick = client.player != null ? client.player.tickCount : 0L;
        int slotSize = 20;
        int gap = 2;
        int groupWidth = slotSize * 4 + gap * 3;
        int vanillaHotbarWidth = 182;
        int centerX = graphics.guiWidth() / 2;
        int leftStartX = centerX - (vanillaHotbarWidth / 2) - 10 - groupWidth;
        int rightStartX = centerX + (vanillaHotbarWidth / 2) + 10;
        int y = graphics.guiHeight() - 18;

        for (int i = 0; i < 8; i++) {
            int groupIndex = i < 4 ? i : i - 4;
            int x = (i < 4 ? leftStartX : rightStartX) + groupIndex * (slotSize + gap);
            boolean buffered = TechniqueInputController.isTechniqueHotbarSlotBuffered(i);
            boolean availableSeal = TechniqueInputController.isTechniqueSealSlotAvailable(i);
            boolean supportedNature = TechniqueInputController.isTechniqueNatureImplemented(i);
            boolean selectedNature = activeNatureIndex == i;
            boolean selectedSlot = TechniqueInputController.isTechniqueHotbarSlotSelected(i, currentTick);
            int bgColor;
            int borderColor;
            if (rootPage) {
                bgColor = supportedNature ? 0xC0141418 : 0x90080808;
                borderColor = selectedSlot ? 0xFFFFFFFF : (supportedNature ? 0xFF4A4A4A : 0xFF222222);
            } else {
                if (selectedNature) {
                    bgColor = 0xC0182028;
                } else {
                    bgColor = supportedNature ? 0xB0141418 : 0x90080808;
                }
                borderColor = selectedSlot ? 0xFFFFFFFF : (supportedNature ? 0xFF4A4A4A : 0xFF222222);
            }

            graphics.fill(x, y, x + slotSize, y + slotSize, bgColor);
            graphics.fill(x, y, x + slotSize, y + 1, borderColor);
            graphics.fill(x, y + slotSize - 1, x + slotSize, y + slotSize, borderColor);
            graphics.fill(x, y, x + 1, y + slotSize, borderColor);
            graphics.fill(x + slotSize - 1, y, x + slotSize, y + slotSize, borderColor);

            if (i < NATURE_ICONS.length) {
                float alpha = supportedNature ? 1.0f : 0.28f;
                graphics.setColor(1.0f, 1.0f, 1.0f, alpha);
                graphics.blit(NATURE_ICONS[i], x + 2, y + 2, 0, 0, 16, 16, 16, 16);
                graphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);
            }

        }
    }
}
