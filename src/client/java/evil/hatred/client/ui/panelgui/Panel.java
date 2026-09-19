package evil.hatred.client.ui.panelgui;

import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleManager;
import evil.hatred.api.system.interfaces.QuickImports;
import evil.hatred.api.utils.animation.AnimationUtil;
import evil.hatred.api.utils.animation.Easing;
import evil.hatred.api.utils.render.RenderUtil;
import evil.hatred.api.utils.render.fonts.Fonts;
import evil.hatred.client.modules.impl.render.Themes;
import evil.hatred.client.ui.panelgui.SearchComponent;
import evil.hatred.client.ui.panelgui.components.ModuleComponent;
import evil.hatred.client.ui.panelgui.components.ThemesSettingsComponent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class Panel
extends Screen
implements QuickImports {
    private float x;
    private float y;
    private final float width = 820.0f;
    private final float height = 295.0f;
    private static final Category[] CATEGORIES = new Category[]{Category.COMBAT, Category.MOVEMENT, Category.RENDER, Category.PLAYER, Category.OTHER};
    private final Map<Category, List<ModuleComponent>> columns = new EnumMap<Category, List<ModuleComponent>>(Category.class);
    private final Map<Category, List<ModuleComponent>> filteredColumns = new EnumMap<Category, List<ModuleComponent>>(Category.class);
    private final SearchComponent search = new SearchComponent();
    private final ThemesSettingsComponent themesComponent = new ThemesSettingsComponent(Themes.getInstance());
    private String lastSearchQuery = "";
    private final AnimationUtil alphaAnimation = new AnimationUtil();
    private final AnimationUtil themesOpenAnimation = new AnimationUtil();
    private static final long ANIM_DURATION_MS = 200L;
    private static final long THEMES_ANIM_DURATION_MS = 180L;
    private static final float MODULE_ROW_HEIGHT = 20.0f;
    private static final int VISIBLE_MODULES_COUNT = 12;
    private static final float VISIBLE_MODULES_HEIGHT = 240.0f;
    private static final float CATEGORY_TITLE_Y_OFFSET = 25.0f;
    private static final float THEMES_CARD_WIDTH = 165.0f;
    private static final float THEMES_HEADER_HEIGHT = 14.0f;
    private static final float SCROLL_LERP_FACTOR = 0.28f;
    private static final float SCROLL_SNAP_EPSILON = 0.15f;
    private static final float DRAW_CULL_MARGIN = 2.0f;
    private final Map<Category, Float> targetScrollOffsets = new EnumMap<Category, Float>(Category.class);
    private final Map<Category, Float> currentScrollOffsets = new EnumMap<Category, Float>(Category.class);
    private float themesX;
    private float themesY;
    private boolean themesOpen = false;
    private boolean draggingThemes = false;
    private float themesDragOffsetX = 0.0f;
    private float themesDragOffsetY = 0.0f;

    public Panel(Text title) {
        super(title);
        this.rebuildColumns();
        this.alphaAnimation.setValue(0.0);
    }

    private void rebuildColumns() {
        this.columns.clear();
        this.filteredColumns.clear();
        this.targetScrollOffsets.clear();
        this.currentScrollOffsets.clear();
        List<Module> modules = ModuleManager.getInstance().getModules();
        for (Category category : CATEGORIES) {
            List list = modules.stream().filter(module -> module.getCategory() == category).filter(module -> module != Themes.getInstance()).map(ModuleComponent::new).collect(Collectors.toList());
            this.columns.put(category, list);
            this.filteredColumns.put(category, list);
            this.targetScrollOffsets.put(category, Float.valueOf(0.0f));
            this.currentScrollOffsets.put(category, Float.valueOf(0.0f));
        }
        this.refreshFilteredComponents("");
    }

    protected void init() {
        super.init();
        this.x = (float)mc.getWindow().getScaledWidth() / 2.0f - 410.0f;
        this.y = (float)mc.getWindow().getScaledHeight() / 2.0f - 147.5f;
        this.search.setX(this.x + 410.0f - 150.0f);
        this.search.setY(this.y + 295.0f + 8.0f);
        this.search.init();
        this.alphaAnimation.run(1.0, 200L, Easing.CUBIC_OUT);
        this.resetScrollOffsets();
        this.themesX = (float)mc.getWindow().getScaledWidth() - 165.0f - 8.0f;
        this.themesY = 8.0f;
        this.themesOpen = false;
        this.themesOpenAnimation.setValue(0.0);
        this.themesComponent.setWidth(165.0f);
        this.clampThemesPosition();
    }

    private void updateSmoothScrolling() {
        for (Category category : this.columns.keySet()) {
            float current;
            float target = this.targetScrollOffsets.getOrDefault((Object)category, Float.valueOf(0.0f)).floatValue();
            current = Math.abs(target - (current = this.currentScrollOffsets.getOrDefault((Object)category, Float.valueOf(0.0f)).floatValue())) <= 0.15f ? target : (current += (target - current) * 0.28f);
            this.currentScrollOffsets.put(category, Float.valueOf(current));
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void render(DrawContext context, int mouseX, int mouseY, float partialTicks) {
        this.updateSmoothScrolling();
        float currentAlpha = (float)this.alphaAnimation.getValue();
        if (currentAlpha <= 0.01f && (this.alphaAnimation.getToValue() == 0.0 || !this.alphaAnimation.isAlive())) {
            return;
        }
        this.x = (float)mc.getWindow().getScaledWidth() / 2.0f - 410.0f;
        this.y = (float)mc.getWindow().getScaledHeight() / 2.0f - 147.5f;
        this.themesOpenAnimation.update();
        this.themesOpenAnimation.run(this.themesOpen ? 1.0 : 0.0, 180L, Easing.CUBIC_OUT, true);
        float themesAnim = (float)this.themesOpenAnimation.getValue();
        this.themesComponent.setWidth(165.0f);
        this.clampThemesPosition();
        int panelAlpha = (int)(currentAlpha * 175.0f);
        int headerAlpha = (int)(currentAlpha * 255.0f);
        String currentSearchQuery = this.getSearchQuery();
        if (!currentSearchQuery.equals(this.lastSearchQuery)) {
            this.refreshFilteredComponents(currentSearchQuery);
            this.resetScrollOffsets();
            this.lastSearchQuery = currentSearchQuery;
        }
        float gutter = 5.0f;
        float colWidth = (820.0f - gutter * (float)(CATEGORIES.length - 1) - 220.0f) / (float)CATEGORIES.length;
        float startX = this.x + 20.0f;
        float headerY = this.y - 10.0f;
        block6: for (int i = 0; i < CATEGORIES.length; ++i) {
            Category category = CATEGORIES[i];
            float colX = startX + (float)i * (colWidth + gutter);
            float listY = headerY + 22.0f;
            float contentStart = listY + 20.0f;
            float scrollAreaX1 = colX + 60.0f;
            float scrollAreaY1 = contentStart - 4.0f;
            float scrollAreaX2 = colX + 60.0f + colWidth;
            float scrollAreaY2 = contentStart + 240.0f;
            float listContainerY = listY - 6.0f;
            float listContainerHeight = 270.0f;
            float visibleModuleHeight = 240.0f;
            RenderUtil.RECT.draw(context.getMatrices(), scrollAreaX1, listContainerY, colWidth, listContainerHeight, 6.0f, Themes.getPanelBackgroundColor(panelAlpha));
            String categoryLabel = category.getLabel();
            float titleSize = 11.0f;
            float categoryWidth = Fonts.PS_BOLD.getWidth(categoryLabel, titleSize);
            float categoryCenterX = scrollAreaX1 + colWidth / 2.0f;
            Fonts.PS_BOLD.drawText(context.getMatrices(), categoryLabel, categoryCenterX - categoryWidth / 2.0f, headerY + 25.0f, titleSize, Themes.getAccentColor(headerAlpha));
            List<ModuleComponent> components = this.getVisibleComponents(category);
            for (ModuleComponent component : components) {
                component.setX(colX + 60.0f);
                component.setWidth(colWidth);
            }
            float contentTotalHeight = this.calculateContentTotalHeight(components);
            float maxScroll = Math.max(0.0f, contentTotalHeight - 240.0f);
            float minOffset = -maxScroll;
            float clampedTarget = Math.max(minOffset, Math.min(0.0f, this.targetScrollOffsets.getOrDefault((Object)category, Float.valueOf(0.0f)).floatValue()));
            float clampedCurrent = Math.max(minOffset, Math.min(0.0f, this.currentScrollOffsets.getOrDefault((Object)category, Float.valueOf(0.0f)).floatValue()));
            this.targetScrollOffsets.put(category, Float.valueOf(clampedTarget));
            this.currentScrollOffsets.put(category, Float.valueOf(clampedCurrent));
            float scrollOffset = clampedCurrent;
            context.enableScissor((int)scrollAreaX1, (int)contentStart, (int)scrollAreaX2, (int)scrollAreaY2);
            try {
                float currentY = contentStart + scrollOffset;
                for (ModuleComponent component : components) {
                    float componentHeight = component.updateAnimation(partialTicks);
                    component.setY(currentY);
                    if (currentY > scrollAreaY2 + 2.0f) {
                        continue block6;
                    }
                    float componentBottom = currentY + componentHeight;
                    if (componentBottom >= contentStart - 2.0f) {
                        component.draw(context, mouseX, mouseY, partialTicks, currentAlpha);
                    }
                    currentY += componentHeight + 2.0f;
                }
                continue;
            }
            finally {
                context.disableScissor();
            }
        }
        int panelAlphaStrong = (int)(currentAlpha * 185.0f);
        int textAlphaStrong = (int)(currentAlpha * 255.0f);
        RenderUtil.RECT.draw(context.getMatrices(), this.themesX, this.themesY, 165.0f, 14.0f, 6.0f, Themes.getPanelBackgroundColor(panelAlphaStrong));
        String themesLabel = "Themes";
        float themesTextSize = 7.6f;
        float themesLabelWidth = Fonts.PS_BOLD.getWidth(themesLabel, themesTextSize);
        float themesLabelX = this.themesX + 82.5f - themesLabelWidth / 2.0f;
        Fonts.PS_BOLD.drawText(context.getMatrices(), themesLabel, themesLabelX, this.themesY + 3.5f, themesTextSize, Themes.getAccentColor(textAlphaStrong));
        if (themesAnim > 0.001f) {
            float themesBodyY = this.themesY + 14.0f + 2.0f;
            float themesBodyHeight = this.themesComponent.getHeight();
            float animatedThemesHeight = themesBodyHeight * themesAnim;
            int themesBodyAlpha = (int)(currentAlpha * themesAnim * 255.0f);
            this.themesComponent.setX(this.themesX);
            this.themesComponent.setY(themesBodyY);
            this.themesComponent.setWidth(165.0f);
            context.enableScissor((int)this.themesX, (int)themesBodyY, (int)(this.themesX + 165.0f), (int)(themesBodyY + animatedThemesHeight));
            try {
                this.themesComponent.draw(context, mouseX, mouseY, partialTicks, (float)themesBodyAlpha / 255.0f);
            }
            finally {
                context.disableScissor();
            }
        }
        this.search.setX(this.x + 410.0f - this.search.getWidth() / 2.0f);
        this.search.setY(this.y + 295.0f + 8.0f);
        this.search.draw(context, mouseX, mouseY, partialTicks, currentAlpha);
        super.render(context, mouseX, mouseY, partialTicks);
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalDelta, double verticalDelta) {
        float contentStart;
        if (!this.isInteractable()) {
            return false;
        }
        float headerY = this.y - 10.0f;
        float listY = headerY + 22.0f;
        float listYStart = contentStart = listY + 20.0f;
        float listYEnd = contentStart + 240.0f;
        if (mouseY >= (double)listYStart && mouseY <= (double)listYEnd) {
            float gutter = 5.0f;
            float colWidth = (820.0f - gutter * (float)(CATEGORIES.length - 1) - 220.0f) / (float)CATEGORIES.length;
            float startX = this.x + 20.0f;
            for (int i = 0; i < CATEGORIES.length; ++i) {
                Category category = CATEGORIES[i];
                float colXStart = startX + (float)i * (colWidth + gutter) + 60.0f;
                float colXEnd = colXStart + colWidth;
                if (!(mouseX >= (double)colXStart) || !(mouseX <= (double)colXEnd)) continue;
                int direction = (int)Math.signum(verticalDelta);
                if (direction == 0) {
                    return false;
                }
                float targetOffset = this.targetScrollOffsets.getOrDefault((Object)category, Float.valueOf(0.0f)).floatValue();
                targetOffset += (float)direction * 20.0f;
                float contentTotalHeight = this.calculateContentTotalHeight(this.getVisibleComponents(category));
                float maxScroll = Math.max(0.0f, contentTotalHeight - 240.0f);
                float snappedOffset = (float)Math.round(targetOffset / 20.0f) * 20.0f;
                targetOffset = snappedOffset < -maxScroll ? -maxScroll : Math.min(0.0f, snappedOffset);
                this.targetScrollOffsets.put(category, Float.valueOf(targetOffset));
                return true;
            }
        }
        return false;
    }

    public void tick() {
        super.tick();
        this.alphaAnimation.update();
        if (this.alphaAnimation.getToValue() == 0.0 && !this.alphaAnimation.isAlive()) {
            mc.setScreen(null);
        }
    }

    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
    }

    private boolean isInteractable() {
        return this.alphaAnimation.getValue() > (double)0.9f && !this.alphaAnimation.isAlive();
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!this.isInteractable()) {
            return false;
        }
        if (this.isThemesHeaderHovered((float)mouseX, (float)mouseY)) {
            if (button == 1) {
                this.themesOpen = !this.themesOpen;
                this.clampThemesPosition();
                return true;
            }
            if (button == 0) {
                this.draggingThemes = true;
                this.themesDragOffsetX = (float)mouseX - this.themesX;
                this.themesDragOffsetY = (float)mouseY - this.themesY;
                return true;
            }
        }
        if (this.search.mouseClicked((float)mouseX, (float)mouseY, button)) {
            return true;
        }
        if (this.themesOpen && this.themesComponent.mouseClicked((float)mouseX, (float)mouseY, button)) {
            return true;
        }
        for (Category category : CATEGORIES) {
            for (ModuleComponent component : this.getVisibleComponents(category)) {
                if (!component.mouseClicked((float)mouseX, (float)mouseY, button)) continue;
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (!this.isInteractable()) {
            return false;
        }
        if (this.draggingThemes && button == 0) {
            this.themesX = (float)mouseX - this.themesDragOffsetX;
            this.themesY = (float)mouseY - this.themesDragOffsetY;
            this.clampThemesPosition();
            return true;
        }
        if (this.themesOpen) {
            this.themesComponent.mouseDragged(mouseX, mouseY, button);
        }
        for (Category category : CATEGORIES) {
            for (ModuleComponent component : this.getVisibleComponents(category)) {
                component.mouseDragged(mouseX, mouseY, button);
            }
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (!this.isInteractable()) {
            return false;
        }
        if (this.draggingThemes && button == 0) {
            this.draggingThemes = false;
            return true;
        }
        float mx = (float)mouseX;
        float my = (float)mouseY;
        for (Category category : CATEGORIES) {
            for (ModuleComponent component : this.getVisibleComponents(category)) {
                component.mouseReleased(mx, my, button);
            }
        }
        this.search.mouseReleased(mx, my, button);
        if (this.themesOpen) {
            this.themesComponent.mouseReleased(mx, my, button);
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!this.isInteractable()) {
            return false;
        }
        if (this.search.keyPressed(keyCode, scanCode, modifiers)) {
            return true;
        }
        if (this.themesOpen && this.themesComponent.keyPressed(keyCode, scanCode, modifiers)) {
            return true;
        }
        for (Category category : CATEGORIES) {
            for (ModuleComponent component : this.getVisibleComponents(category)) {
                if (!component.keyPressed(keyCode, scanCode, modifiers)) continue;
                return true;
            }
        }
        if (keyCode == 256) {
            this.startFadeOut();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    public boolean charTyped(char chr, int modifiers) {
        if (!this.isInteractable()) {
            return false;
        }
        if (this.search.charTyped(chr, modifiers)) {
            return true;
        }
        if (this.themesOpen && this.themesComponent.charTyped(chr, modifiers)) {
            return true;
        }
        for (Category category : CATEGORIES) {
            for (ModuleComponent component : this.getVisibleComponents(category)) {
                if (!component.charTyped(chr, modifiers)) continue;
                return true;
            }
        }
        return super.charTyped(chr, modifiers);
    }

    public void close() {
        this.draggingThemes = false;
        this.startFadeOut();
    }

    public void startFadeOut() {
        if (this.alphaAnimation.getToValue() != 0.0) {
            this.alphaAnimation.run(0.0, 200L, Easing.CUBIC_IN);
        }
    }

    public boolean shouldPause() {
        return false;
    }

    public boolean shouldCloseOnEsc() {
        return false;
    }

    private String getSearchQuery() {
        return this.search.getText().trim().toLowerCase(Locale.ROOT);
    }

    private List<ModuleComponent> getVisibleComponents(Category category) {
        return this.filteredColumns.getOrDefault((Object)category, Collections.emptyList());
    }

    private float calculateContentTotalHeight(List<ModuleComponent> components) {
        float contentTotalHeight = 0.0f;
        for (ModuleComponent component : components) {
            contentTotalHeight += component.getLayoutHeight() + 2.0f;
        }
        return contentTotalHeight;
    }

    private void resetScrollOffsets() {
        for (Category category : CATEGORIES) {
            this.targetScrollOffsets.put(category, Float.valueOf(0.0f));
            this.currentScrollOffsets.put(category, Float.valueOf(0.0f));
        }
    }

    private void refreshFilteredComponents(String query) {
        String safeQuery = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        for (Category category : CATEGORIES) {
            List<ModuleComponent> categoryComponents = this.columns.getOrDefault((Object)category, Collections.emptyList());
            if (safeQuery.isEmpty()) {
                this.filteredColumns.put(category, categoryComponents);
                continue;
            }
            ArrayList<ModuleComponent> filtered = new ArrayList<ModuleComponent>();
            for (ModuleComponent component : categoryComponents) {
                if (!component.getModuleNameLower().contains(safeQuery)) continue;
                filtered.add(component);
            }
            this.filteredColumns.put(category, filtered);
        }
    }

    private boolean isThemesHeaderHovered(float mouseX, float mouseY) {
        return mouseX >= this.themesX && mouseX <= this.themesX + 165.0f && mouseY >= this.themesY && mouseY <= this.themesY + 14.0f;
    }

    private void clampThemesPosition() {
        float screenW = mc.getWindow().getScaledWidth();
        float screenH = mc.getWindow().getScaledHeight();
        float openFactor = Math.max(this.themesOpen ? 1.0f : 0.0f, (float)this.themesOpenAnimation.getValue());
        float themesWindowHeight = 14.0f + (2.0f + this.themesComponent.getHeight()) * openFactor;
        float minX = 4.0f;
        float minY = 4.0f;
        float maxX = Math.max(minX, screenW - 165.0f - 4.0f);
        float maxY = Math.max(minY, screenH - themesWindowHeight - 4.0f);
        this.themesX = Math.max(minX, Math.min(maxX, this.themesX));
        this.themesY = Math.max(minY, Math.min(maxY, this.themesY));
    }
}

