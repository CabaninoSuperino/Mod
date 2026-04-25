package com.example.gui;

import com.example.network.ClientStatsPacket;
import com.example.network.ClientStatsSyncPacket;
import com.example.stats.NinjaCombatLogic;
import com.example.stats.NinjaStats;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class StatsScreen extends Screen {

    private NinjaStats stats;

    public StatsScreen() {
        super(Component.literal("Ninja Stats"));
    }

    @Override
    protected void init() {
        stats = ClientStatsSyncPacket.CLIENT_STATS;

        int centerX = this.width / 2;
        int startY = 60;
        int spacing = 25;

        addStat("strength", "Strength", centerX, startY, 0);
        addStat("speed", "Speed", centerX, startY, 1);
        addStat("durability", "Durability", centerX, startY, 2);
        addStat("chakra", "Chakra", centerX, startY, 3);
        addStat("chakraControl", "Control", centerX, startY, 4);

        this.addRenderableWidget(Button.builder(
                Component.translatable("gui.jitsufight.techniques"),
                btn -> this.minecraft.setScreen(new TechniqueCatalogScreen())
        ).bounds(centerX - 145, startY + spacing * 6 + 10, 95, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.translatable("gui.jitsufight.close"),
                btn -> this.onClose()
        ).bounds(centerX + 60, startY + spacing * 6 + 10, 80, 20).build());
    }

    private void addStat(String statKey, String name, int centerX, int startY, int index) {
        int y = startY + 25 * index;
        this.addRenderableWidget(Button.builder(
                Component.literal("+ " + name),
                btn -> ClientStatsPacket.sendUpgrade(statKey)
        ).bounds(centerX + 90, y, 70, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);

        int centerX = this.width / 2;
        int startY = 60;

        graphics.drawCenteredString(this.font, "Ninja Stats", centerX, 20, 0xFFFFFF);

        if (this.minecraft.player != null) {
            graphics.drawString(this.font,
                    "XP level: " + this.minecraft.player.experienceLevel,
                    centerX - 120, 40, 0xFFFF00);
        }

        String[] statKeys = {"strength", "speed", "durability", "chakra", "chakraControl", "lifeForce"};
        String[] statNames = {"Strength", "Speed", "Durability", "Chakra", "Control", "Life Force"};

        for (int i = 0; i < statKeys.length; i++) {
            int y = startY + 25 * i + 6;
            int currentX = centerX - 120;

            int baseValue;
            int effectiveValue;
            int bonusValue = 0;

            switch (statKeys[i]) {
                case "strength" -> {
                    baseValue = stats.getStrength();
                    effectiveValue = Math.max(0, stats.getEffectiveStrength() - stats.getWeightPenalty());
                }
                case "speed" -> {
                    baseValue = stats.getSpeed();
                    int weightSpeedPenalty = 0;
                    if (this.minecraft.player != null) {
                        weightSpeedPenalty = NinjaCombatLogic.getWeightSpeedPenaltyDisplay(
                                stats.getEffectiveStrength(),
                                this.minecraft.player
                        );
                    }
                    effectiveValue = Math.max(0, stats.getEffectiveSpeed() - weightSpeedPenalty);
                }
                case "durability" -> {
                    baseValue = stats.getDurability();
                    bonusValue = this.minecraft.player != null ? this.minecraft.player.getArmorValue() : 0;
                    effectiveValue = stats.getEffectiveDurability() + bonusValue;
                }
                case "chakra" -> {
                    baseValue = (int) stats.getMaxChakra();
                    effectiveValue = (int) stats.getMaxChakra();
                }
                case "chakraControl" -> {
                    baseValue = stats.getChakraControl();
                    effectiveValue = stats.getEffectiveControl();
                }
                case "lifeForce" -> {
                    baseValue = stats.getLifeForce();
                    effectiveValue = stats.getLifeForce();
                }
                default -> {
                    baseValue = 0;
                    effectiveValue = 0;
                }
            }

            String mainText = statNames[i] + ": " + effectiveValue;
            graphics.drawString(this.font, mainText, currentX, y, 0xFFFFFF);

            int textOffset = this.font.width(mainText);

            if (bonusValue > 0) {
                String bonusText = " (+" + bonusValue + ")";
                graphics.drawString(this.font, bonusText, currentX + textOffset, y, 0x55FF55);
                textOffset += this.font.width(bonusText);
            }

            int totalPenalty = baseValue - (bonusValue > 0 ? effectiveValue - bonusValue : effectiveValue);
            if (bonusValue == 0 && totalPenalty > 0) {
                String penaltyText = " (-" + totalPenalty + ")";
                graphics.drawString(this.font, penaltyText, currentX + textOffset, y, 0xFF5555);
            }

            if (!"lifeForce".equals(statKeys[i])) {
                String costText = " (cost: " + stats.getCost(statKeys[i]) + ")";
                graphics.drawString(this.font, costText, currentX + 105, y, 0x777777);
            }
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
