package com.example.gui;

import com.example.network.ClientStatsSyncPacket;
import com.example.stats.NinjaStats;
import com.example.technique.ModTechniques;
import com.example.technique.SealSequence;
import com.example.technique.TechniqueCategory;
import com.example.technique.TechniqueDefinition;
import com.example.technique.TechniqueElement;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class TechniqueCatalogScreen extends Screen {

    private static final ResourceLocation SCROLL_BG =
            new ResourceLocation("jitsufight", "textures/gui/tech_catalog_scroll_bg1.png");

    private static final ResourceLocation STYLE_TAIJUTSU =
            new ResourceLocation("jitsufight", "textures/gui/style/taijutsu.png");
    private static final ResourceLocation STYLE_KENJUTSU =
            new ResourceLocation("jitsufight", "textures/gui/style/kenjutsu.png");
    private static final ResourceLocation STYLE_GENJUTSU =
            new ResourceLocation("jitsufight", "textures/gui/style/genjutsu.png");
    private static final ResourceLocation STYLE_CHAKRA =
            new ResourceLocation("jitsufight", "textures/gui/style/chakra.png");
    private static final ResourceLocation STYLE_FIRE =
            new ResourceLocation("jitsufight", "textures/gui/style/fire.png");
    private static final ResourceLocation STYLE_WATER =
            new ResourceLocation("jitsufight", "textures/gui/style/water.png");
    private static final ResourceLocation STYLE_EARTH =
            new ResourceLocation("jitsufight", "textures/gui/style/earth.png");
    private static final ResourceLocation STYLE_WIND =
            new ResourceLocation("jitsufight", "textures/gui/style/wind.png");
    private static final ResourceLocation STYLE_LIGHTNING =
            new ResourceLocation("jitsufight", "textures/gui/style/lightning.png");

    private static final int BG_WIDTH = 416;
    private static final int BG_HEIGHT = 276;
    private static final int SCROLL_TOP_MARGIN = 58;
    private static final int SCROLL_BOTTOM_MARGIN = 57;
    private static final int SCROLL_SIDE_MARGIN = 58;

    private static final int INK_TEXT = 0x3E2A19;
    private static final int SUBTEXT = 0x6F5A41;
    private static final int MUTED_TEXT = 0x5F503F;
    private static final int ACCENT_TEXT = 0x5E6A3D;
    private static final int DIVIDER = 0x3A402D1E;
    private static final int ENTRY_SELECTED = 0x80D8C08A;
    private static final int ENTRY_HOVER = 0x35E8D9B4;
    private static final int ICON_ACTIVE = 0x50D2BB7B;

    private static final int STYLE_WIDTH = 38;
    private static final int INFO_WIDTH = 122;
    private static final int ENTRY_HEIGHT = 24;
    private static final int STYLE_ENTRY_HEIGHT = 28;
    private static final int STYLE_ICON_SIZE = 20;
    private static final int GAP = 3;
    private static final int PANEL_TOP = 12;
    private static final int PANEL_INSET = 4;
    private static final int SECTION_SPACING = 6;
    private static final int CONTENT_TOP = 13;

    private double techScroll = 0;
    private int maxTechScroll = 0;
    private double styleScroll = 0;
    private int maxStyleScroll = 0;

    private TechniqueGroup activeGroup = TechniqueGroup.TAIJUTSU;
    private TechniqueElement activeElementFilter = null;
    private String selectedTechniqueId;
    private String hoveredTechniqueId;
    private Component hoveredStyleTooltip;

    public TechniqueCatalogScreen() {
        super(Component.translatable("screen.jitsufight.technique_catalog"));
    }

    @Override
    protected void init() {
        ensureValidSelection();
        this.clearWidgets();
        this.addRenderableWidget(Button.builder(Component.translatable("gui.jitsufight.back"),
                        btn -> this.minecraft.setScreen(new StatsScreen()))
                .bounds(this.width / 2 + 155, this.height / 2 + 122, 65, 20).build());
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        int x = (this.width - BG_WIDTH) / 2;
        int panelLeft = x + SCROLL_SIDE_MARGIN;
        int panelTop = (this.height - BG_HEIGHT) / 2 + SCROLL_TOP_MARGIN + PANEL_TOP;
        int panelBottom = (this.height - BG_HEIGHT) / 2 + BG_HEIGHT - SCROLL_BOTTOM_MARGIN;
        int contentTop = panelTop + CONTENT_TOP;
        int listLeft = panelLeft + STYLE_WIDTH + SECTION_SPACING;
        int listWidth = (x + BG_WIDTH - SCROLL_SIDE_MARGIN - panelLeft) - STYLE_WIDTH - INFO_WIDTH - (SECTION_SPACING * 2);

        if (mouseY < contentTop || mouseY > panelBottom) {
            return false;
        }

        if (mouseX >= panelLeft && mouseX <= panelLeft + STYLE_WIDTH) {
            this.styleScroll = Math.max(0, Math.min(maxStyleScroll, this.styleScroll - (delta * 18)));
            return true;
        }

        if (mouseX >= listLeft && mouseX <= listLeft + listWidth) {
            this.techScroll = Math.max(0, Math.min(maxTechScroll, this.techScroll - (delta * 20)));
            return true;
        }

        return false;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        hoveredTechniqueId = null;
        hoveredStyleTooltip = null;

        int x = (this.width - BG_WIDTH) / 2;
        int y = (this.height - BG_HEIGHT) / 2;

        graphics.blit(SCROLL_BG, x, y, 0, 0, BG_WIDTH, BG_HEIGHT, BG_WIDTH, BG_HEIGHT);

        int panelLeft = x + SCROLL_SIDE_MARGIN;
        int headerTop = y + SCROLL_TOP_MARGIN;
        int panelRight = x + BG_WIDTH - SCROLL_SIDE_MARGIN;
        int panelBottom = y + BG_HEIGHT - SCROLL_BOTTOM_MARGIN;
        int sectionTop = headerTop + PANEL_TOP;

        int styleLeft = panelLeft;
        int styleRight = styleLeft + STYLE_WIDTH;
        int listLeft = styleRight + SECTION_SPACING;
        int listWidth = (panelRight - panelLeft) - STYLE_WIDTH - INFO_WIDTH - (SECTION_SPACING * 2);
        int infoLeft = panelRight - INFO_WIDTH;

        drawHeader(graphics, panelLeft, headerTop, panelRight - panelLeft);
        drawSectionDivider(graphics, styleRight + (SECTION_SPACING / 2), sectionTop + 4, panelBottom - 2);
        drawSectionDivider(graphics, infoLeft - (SECTION_SPACING / 2), sectionTop + 4, panelBottom - 2);

        drawPanelHeader(graphics, styleLeft, sectionTop, STYLE_WIDTH, "Styles");
        drawPanelHeader(graphics, listLeft, sectionTop, listWidth, "Techniques");
        drawPanelHeader(graphics, infoLeft, sectionTop, INFO_WIDTH, "Details");

        graphics.enableScissor(styleLeft + 1, sectionTop + CONTENT_TOP, styleRight - 1, panelBottom - 1);
        drawStyleList(graphics, styleLeft + 4, sectionTop + CONTENT_TOP, panelBottom - PANEL_INSET, mouseX, mouseY);
        graphics.disableScissor();

        graphics.enableScissor(listLeft + 1, sectionTop + CONTENT_TOP, listLeft + listWidth - 1, panelBottom - 1);
        drawTechniqueList(
                graphics,
                listLeft + PANEL_INSET,
                sectionTop + CONTENT_TOP,
                panelBottom - PANEL_INSET,
                listWidth - (PANEL_INSET * 2),
                mouseX,
                mouseY
        );
        graphics.disableScissor();

        drawInfoPanel(
                graphics,
                infoLeft + PANEL_INSET,
                sectionTop + CONTENT_TOP,
                INFO_WIDTH - (PANEL_INSET * 2),
                panelBottom - PANEL_INSET
        );

        super.render(graphics, mouseX, mouseY, partialTick);

        if (hoveredStyleTooltip != null) {
            graphics.renderTooltip(this.font, hoveredStyleTooltip, mouseX, mouseY);
        }
    }

    private void drawStyleList(GuiGraphics graphics, int left, int top, int bottom, int mouseX, int mouseY) {
        int curY = top - (int) styleScroll;
        List<Object> allStyles = getAllStyles();
        int visibleHeight = bottom - top - 6;

        this.maxStyleScroll = Math.max(0, (allStyles.size() * (STYLE_ENTRY_HEIGHT + GAP)) - visibleHeight);

        for (Object style : allStyles) {
            int slotLeft = left;
            int slotRight = left + STYLE_WIDTH - 8;
            boolean active = isStyleActive(style);
            boolean hovered = isInside(mouseX, mouseY, slotLeft, curY, slotRight, curY + STYLE_ENTRY_HEIGHT);

            if (curY + STYLE_ENTRY_HEIGHT > top && curY < bottom) {
                int iconX = slotLeft + ((slotRight - slotLeft) - STYLE_ICON_SIZE) / 2;
                int iconY = curY + (STYLE_ENTRY_HEIGHT - STYLE_ICON_SIZE) / 2;

                if (active) {
                    int pad = 3;
                    graphics.fill(iconX - pad, iconY - pad, iconX + STYLE_ICON_SIZE + pad, iconY + STYLE_ICON_SIZE + pad, ICON_ACTIVE);
                }

                ResourceLocation icon = getStyleIcon(style);
                if (icon != null) {
                    graphics.blit(icon, iconX, iconY, 0, 0, STYLE_ICON_SIZE, STYLE_ICON_SIZE, STYLE_ICON_SIZE, STYLE_ICON_SIZE);
                } else {
                    graphics.drawCenteredString(this.font, getStyleLabel(style).substring(0, 1), slotLeft + ((slotRight - slotLeft) / 2), curY + 10, INK_TEXT);
                }

                graphics.fill(slotLeft + 5, curY + STYLE_ENTRY_HEIGHT - 1, slotRight - 5, curY + STYLE_ENTRY_HEIGHT, 0x302D2014);
            }

            if (hovered) {
                hoveredStyleTooltip = Component.literal(getStyleLabel(style));
            }

            curY += STYLE_ENTRY_HEIGHT + GAP;
        }
    }

    private void drawTechniqueList(GuiGraphics graphics, int left, int top, int bottom, int width, int mouseX, int mouseY) {
        List<TechniqueDefinition> techniques = getVisibleTechniques();
        int visibleHeight = bottom - top - 6;
        this.maxTechScroll = Math.max(0, (techniques.size() * (ENTRY_HEIGHT + GAP)) - visibleHeight);

        int curY = top - (int) techScroll;

        for (TechniqueDefinition def : techniques) {
            if (curY + ENTRY_HEIGHT > top && curY < bottom) {
                boolean selected = def.id().equals(selectedTechniqueId);
                boolean hovered = isInside(mouseX, mouseY, left, curY, left + width, curY + ENTRY_HEIGHT);

                if (hovered) {
                    hoveredTechniqueId = def.id();
                }

                if (selected || hovered) {
                    graphics.fill(left + 1, curY + 1, left + width - 1, curY + ENTRY_HEIGHT - 1, selected ? ENTRY_SELECTED : ENTRY_HOVER);
                }

                graphics.drawString(
                        this.font,
                        this.font.plainSubstrByWidth(def.displayName(), width - 14),
                        left + 7,
                        curY + 6,
                        INK_TEXT,
                        false
                );

                String meta = localizeElement(def.element()) + " - Rank " + def.rank();
                graphics.drawString(
                        this.font,
                        this.font.plainSubstrByWidth(meta, width - 14),
                        left + 7,
                        curY + 18,
                        SUBTEXT,
                        false
                );

                graphics.fill(left + 4, curY + ENTRY_HEIGHT - 1, left + width - 4, curY + ENTRY_HEIGHT, 0x402D2014);
            }
            curY += ENTRY_HEIGHT + GAP;
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }

        int x = (this.width - BG_WIDTH) / 2;
        int panelLeft = x + SCROLL_SIDE_MARGIN;
        int panelTop = (this.height - BG_HEIGHT) / 2 + SCROLL_TOP_MARGIN + PANEL_TOP;
        int contentTop = panelTop + CONTENT_TOP;

        int styleY = contentTop - (int) styleScroll;
        int styleLeft = panelLeft + 4;
        int styleRight = panelLeft + STYLE_WIDTH - 4;
        for (Object style : getAllStyles()) {
            if (isInside(mouseX, mouseY, styleLeft, styleY, styleRight, styleY + STYLE_ENTRY_HEIGHT)) {
                activateStyle(style);
                return true;
            }
            styleY += STYLE_ENTRY_HEIGHT + GAP;
        }

        int listLeft = panelLeft + STYLE_WIDTH + SECTION_SPACING;
        int listWidth = (x + BG_WIDTH - SCROLL_SIDE_MARGIN - panelLeft) - STYLE_WIDTH - INFO_WIDTH - (SECTION_SPACING * 2);
        int techY = contentTop - (int) techScroll;
        for (TechniqueDefinition def : getVisibleTechniques()) {
            if (isInside(mouseX, mouseY, listLeft + PANEL_INSET, techY, listLeft + listWidth - PANEL_INSET, techY + ENTRY_HEIGHT)) {
                selectedTechniqueId = def.id();
                return true;
            }
            techY += ENTRY_HEIGHT + GAP;
        }

        return false;
    }

    private void drawHeader(GuiGraphics graphics, int left, int top, int width) {
        NinjaStats stats = ClientStatsSyncPacket.CLIENT_STATS;
        graphics.drawString(this.font, "Scroll Archive", left + 2, top, INK_TEXT, false);
        String known = "Learned: " + stats.getLearnedTechniques().size();
        graphics.drawString(this.font, known, left + width - this.font.width(known) - 2, top, ACCENT_TEXT, false);
        graphics.fill(left, top + 12, left + width, top + 13, 0x40000000);
    }

    private void drawInfoPanel(GuiGraphics graphics, int left, int top, int width, int bottom) {
        TechniqueDefinition def = getFocusedTechnique();
        if (def == null) {
            return;
        }

        int curY = top;
        for (FormattedCharSequence line : this.font.split(Component.literal(def.displayName()), width)) {
            graphics.drawString(this.font, line, left, curY, INK_TEXT, false);
            curY += 10;
        }

        curY += 4;
        graphics.drawString(this.font, "Rank " + def.rank(), left, curY, SUBTEXT, false);
        curY += 12;
        graphics.drawString(this.font, "Element: " + localizeElement(def.element()), left, curY, SUBTEXT, false);
        curY += 14;

        drawInfoLine(graphics, left, curY, width, "Cost", Integer.toString((int) def.baseCost()), 0x516A77);
        curY += 12;
        drawInfoLine(graphics, left, curY, width, "Control", Integer.toString(def.baseRequiredControl()), 0x6A5F37);
        curY += 12;
        drawInfoLine(graphics, left, curY, width, "Seals", toCastLabel(def.sealSequence()), 0x7F5B7C);
        curY += 16;

        for (FormattedCharSequence line : this.font.split(getDescription(def), width)) {
            if (curY + 9 > bottom) {
                break;
            }
            graphics.drawString(this.font, line, left, curY, MUTED_TEXT, false);
            curY += 10;
        }
    }

    private void drawSectionDivider(GuiGraphics graphics, int x, int top, int bottom) {
        graphics.fill(x, top, x + 1, bottom, DIVIDER);
    }

    private void drawPanelHeader(GuiGraphics graphics, int left, int top, int width, String title) {
        graphics.drawString(this.font, title, left + 6, top + 4, SUBTEXT, false);
        int lineY = top + 13;
        graphics.fill(left + 6, lineY, left + width - 6, lineY + 1, 0x402D2014);
    }

    private void drawInfoLine(GuiGraphics graphics, int left, int top, int width, String label, String value, int color) {
        graphics.drawString(this.font, this.font.plainSubstrByWidth(label + ": " + value, width), left, top, color, false);
    }

    private boolean isInside(double mouseX, double mouseY, int x1, int y1, int x2, int y2) {
        return mouseX >= x1 && mouseX <= x2 && mouseY >= y1 && mouseY <= y2;
    }

    private void ensureValidSelection() {
        List<TechniqueDefinition> visible = getVisibleTechniques();
        if (visible.isEmpty()) {
            selectedTechniqueId = null;
            return;
        }
        if (selectedTechniqueId == null || visible.stream().noneMatch(def -> def.id().equals(selectedTechniqueId))) {
            selectedTechniqueId = visible.get(0).id();
        }
    }

    private TechniqueDefinition getFocusedTechnique() {
        if (hoveredTechniqueId != null) {
            return ModTechniques.get(hoveredTechniqueId);
        }
        return selectedTechniqueId == null ? null : ModTechniques.get(selectedTechniqueId);
    }

    private List<TechniqueDefinition> getVisibleTechniques() {
        List<TechniqueDefinition> result = new ArrayList<>();
        for (TechniqueDefinition def : ModTechniques.getAll()) {
            if (def.category() == activeGroup.category) {
                if (activeElementFilter == null || def.element() == activeElementFilter) {
                    result.add(def);
                }
            }
        }
        result.sort(Comparator.comparing(TechniqueDefinition::rank).thenComparing(TechniqueDefinition::displayName));
        return result;
    }

    private List<TechniqueElement> getAvailableElements() {
        List<TechniqueElement> elements = new ArrayList<>();
        for (TechniqueDefinition def : ModTechniques.getAll()) {
            if (def.category() == TechniqueCategory.NINJUTSU && def.element() != null) {
                if (!elements.contains(def.element())) {
                    elements.add(def.element());
                }
            }
        }
        elements.sort(Comparator.comparing(Enum::ordinal));
        return elements;
    }

    private List<Object> getAllStyles() {
        List<Object> allStyles = new ArrayList<>();
        for (TechniqueGroup group : TechniqueGroup.values()) {
            if (group != TechniqueGroup.NINJUTSU) {
                allStyles.add(group);
            }
        }
        allStyles.addAll(getAvailableElements());
        return allStyles;
    }

    private void activateStyle(Object style) {
        if (style instanceof TechniqueGroup group) {
            activeGroup = group;
            activeElementFilter = null;
        } else {
            activeGroup = TechniqueGroup.NINJUTSU;
            activeElementFilter = (TechniqueElement) style;
        }
        techScroll = 0;
        ensureValidSelection();
    }

    private boolean isStyleActive(Object style) {
        if (style instanceof TechniqueGroup group) {
            return activeGroup == group && activeElementFilter == null;
        }
        return activeElementFilter == style;
    }

    private String getStyleLabel(Object style) {
        if (style instanceof TechniqueGroup group) {
            return group.label;
        }
        return localizeElement((TechniqueElement) style);
    }

    private ResourceLocation getStyleIcon(Object style) {
        if (style instanceof TechniqueGroup group) {
            return switch (group) {
                case TAIJUTSU -> STYLE_TAIJUTSU;
                case KENJUTSU -> STYLE_KENJUTSU;
                case GENJUTSU -> STYLE_GENJUTSU;
                case FUINJUTSU -> null;
                case NINJUTSU -> null;
            };
        }

        TechniqueElement element = (TechniqueElement) style;
        return switch (element) {
            case CHAKRA -> STYLE_CHAKRA;
            case FIRE -> STYLE_FIRE;
            case WATER -> STYLE_WATER;
            case EARTH -> STYLE_EARTH;
            case WIND -> STYLE_WIND;
            case LIGHTNING -> STYLE_LIGHTNING;
            default -> null;
        };
    }

    private String localizeElement(TechniqueElement element) {
        return element == null || element == TechniqueElement.NONE ? "Non-Elemental" : element.name();
    }

    private Component getDescription(TechniqueDefinition definition) {
        return Component.translatable("screen.jitsufight.technique_catalog.description." + definition.id());
    }

    private String toCastLabel(SealSequence sequence) {
        return sequence == null ? "-" : sequence.toDisplayString();
    }

    private enum TechniqueGroup {
        NINJUTSU(TechniqueCategory.NINJUTSU, "Ninjutsu"),
        TAIJUTSU(TechniqueCategory.TAIJUTSU, "Taijutsu"),
        KENJUTSU(TechniqueCategory.KENJUTSU, "Kenjutsu"),
        GENJUTSU(TechniqueCategory.GENJUTSU, "Genjutsu"),
        FUINJUTSU(TechniqueCategory.FUINJUTSU, "Fuinjutsu");

        private final TechniqueCategory category;
        private final String label;

        TechniqueGroup(TechniqueCategory category, String label) {
            this.category = category;
            this.label = label;
        }
    }
}
