package evil.hatred.client.ui.hatekgui;

import com.mojang.blaze3d.systems.RenderSystem;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleManager;
import evil.hatred.api.system.configs.ConfigManager;
import evil.hatred.api.utils.clickgui.cursor.CursorManager;
import evil.hatred.api.utils.clickgui.render.builders.Builder;
import evil.hatred.api.utils.clickgui.render.builders.states.QuadColorState;
import evil.hatred.api.utils.clickgui.render.builders.states.QuadRadiusState;
import evil.hatred.api.utils.clickgui.render.builders.states.SizeState;
import evil.hatred.api.utils.clickgui.render.math.Scissor;
import evil.hatred.api.utils.clickgui.render.msdf.Fonts;
import evil.hatred.api.utils.clickgui.render.msdf.MsdfFont;
import evil.hatred.api.utils.clickgui.render.renderers.DrawUtil;
import evil.hatred.api.system.backend.KeyStorage;
import evil.hatred.client.ui.clickgui.theme.ThemeManager;
import evil.hatred.client.modules.impl.render.Themes;
import evil.hatred.client.ui.interface2.Interface2Render;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class HatekClickGuiScreen extends Screen {
    private enum Tab {
        CONFIGS, THEMES, MODULES
    }

    private static final Tab[] NAV_TABS = {Tab.CONFIGS, Tab.THEMES};

    private record Placed(HatekModuleCard card, float x, float y) {
    }

    private static float panelX = Float.NaN;
    private static float panelY = Float.NaN;
    private static Category selectedCategory = Category.COMBAT;
    private static Tab selectedTab = Tab.MODULES;
    private static int accent = HatekStyle.DEFAULT_ACCENT;
    private static final Map<String, Float> SCROLL = new HashMap<>();

    private final Map<Module, HatekModuleCard> cards = new HashMap<>();
    private final Map<Category, HatekStyle.Anim> categoryHover = new EnumMap<>(Category.class);
    private final Map<Category, HatekStyle.Anim> categorySelectAnim = new EnumMap<>(Category.class);
    private final Map<Tab, HatekStyle.Anim> tabHover = new EnumMap<>(Tab.class);
    private final Map<Tab, HatekStyle.Anim> tabSelectAnim = new EnumMap<>(Tab.class);
    private final HatekStyle.Anim openAnimation = new HatekStyle.Anim(0.0F, 10.0F);
    private final HatekStyle.Anim selectorAnimation = new HatekStyle.Anim(0.0F, 17.0F);
    private final HatekStyle.Anim navAnimation = new HatekStyle.Anim(0.0F, 17.0F);
    private final HatekStyle.Anim scrollAnimation = new HatekStyle.Anim(0.0F, 17.0F);
    private final HatekStyle.Anim contentTransition = new HatekStyle.Anim(1.0F, 14.0F);

    private Module drawerModule;
    private final List<HatekSettingComponent> drawerSettings = new ArrayList<>();
    private final HatekStyle.Anim drawerAnimation = new HatekStyle.Anim(0.0F, 14.0F);
    private boolean drawerOpen;
    private float drawerScroll;
    private final HatekStyle.Anim drawerScrollAnim = new HatekStyle.Anim(0.0F, 18.0F);
    private float drawerContentHeight;
    private boolean drawerBinding;

    private final List<Placed> visibleLayout = new ArrayList<>();
    private boolean closing;
    private float closingProgress;
    private boolean rightShiftReady;
    private boolean draggingPanel;
    private float grabX;
    private float grabY;
    private float guiScale = 1.0F;
    private float localMouseX;
    private float localMouseY;
    private float contentHeight;
    private DrawContext drawContext;
    private Tab previousTab = selectedTab;
    private Category previousCategory = selectedCategory;
    private int transitionDirection = 1;
    private long lastFrameNanos = System.nanoTime();
    private long lastScrollMillis;

    public HatekClickGuiScreen() {
        super(Text.of("Hatek GUI"));
        rebuildCards();
        for (Category category : Category.values()) {
            categoryHover.put(category, new HatekStyle.Anim(0.0F, 18.0F));
            categorySelectAnim.put(category, new HatekStyle.Anim(category == selectedCategory ? 1.0F : 0.0F, 14.0F));
        }
        for (Tab tab : NAV_TABS) {
            tabHover.put(tab, new HatekStyle.Anim(0.0F, 18.0F));
            tabSelectAnim.put(tab, new HatekStyle.Anim(tab == selectedTab ? 1.0F : 0.0F, 14.0F));
        }
    }

    private void rebuildCards() {
        for (Module module : ModuleManager.getInstance().getModules()) {
            cards.computeIfAbsent(module, HatekModuleCard::new);
        }
    }

    public void openDrawer(Module module) {
        if (module == null) {
            return;
        }
        boolean hasVisibleSettings = module.getSettings().stream().anyMatch(evil.hatred.api.module.setting.Setting::isVisible);
        if (!hasVisibleSettings) {
            if (drawerOpen) {
                closeDrawer();
            }
            return;
        }
        if (drawerModule == module && drawerOpen) {
            closeDrawer();
            return;
        }
        drawerModule = module;
        drawerSettings.clear();
        for (evil.hatred.api.module.setting.Setting<?> setting : module.getSettings()) {
            if (setting.isVisible()) {
                drawerSettings.add(new HatekSettingComponent(setting));
            }
        }
        drawerOpen = true;
        drawerScroll = 0.0F;
        drawerScrollAnim.snap(0.0F);
        drawerBinding = false;
    }

    public void closeDrawer() {
        drawerOpen = false;
        drawerBinding = false;
        drawerSettings.forEach(HatekSettingComponent::mouseReleased);
    }

    @Override
    protected void init() {
        rebuildCards();
        updateScale();
        if (Float.isNaN(panelX) || Float.isNaN(panelY)) {
            panelX = screenWidth() * (445.0F / 1920.0F);
            panelY = screenHeight() * (220.0F / 1080.0F);
        }
        clampPanel();
        closing = false;
        closingProgress = 0.0F;
        drawerOpen = false;
        drawerAnimation.snap(0.0F);
        drawerScroll = 0.0F;
        drawerScrollAnim.snap(0.0F);
        drawerBinding = false;
        rightShiftReady = GLFW.glfwGetKey(client.getWindow().getHandle(), GLFW.GLFW_KEY_RIGHT_SHIFT) != GLFW.GLFW_PRESS;
        openAnimation.snap(0.0F);
        openAnimation.to(true);
        selectorAnimation.snap(selectedCategory.ordinal());
        for (Category category : Category.values()) {
            HatekStyle.Anim anim = categorySelectAnim.get(category);
            if (anim != null) {
                anim.snap(category == selectedCategory && selectedTab == Tab.MODULES ? 1.0F : 0.0F);
            }
        }
        for (Tab tab : NAV_TABS) {
            HatekStyle.Anim anim = tabSelectAnim.get(tab);
            if (anim != null) {
                anim.snap(tab == selectedTab ? 1.0F : 0.0F);
            }
        }
        navAnimation.snap(navIndex(selectedTab));
        scrollAnimation.snap(scrollTarget());
        contentTransition.snap(1.0F);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.drawContext = context;
        CursorManager.resetRequests();
        updateScale();
        clampPanel();

        long now = System.nanoTime();
        float frameDelta = Math.min(0.05F, Math.max(0.0F, (now - lastFrameNanos) / 1_000_000_000.0F));
        lastFrameNanos = now;

        float open;
        if (closing) {
            closingProgress += frameDelta / 0.09F;
            if (closingProgress >= 1.0F) {
                closing = false;
                closingProgress = 0.0F;
                client.setScreen(null);
                return;
            }
            open = Math.max(0.0F, 1.0F - closingProgress * closingProgress);
        } else {
            closingProgress = 0.0F;
            openAnimation.to(true);
            open = easeOut(openAnimation.update(frameDelta));
        }

        accent = HatekStyle.getClientAccent();

        localMouseX = (float) mouseX * guiScale - panelX;
        localMouseY = (float) mouseY * guiScale - panelY;
        float slide = (1.0F - open) * 10.0F;
        float scale = 0.94F + 0.06F * open;
        float panelCenterX = HatekStyle.PANEL_W / 2.0F;
        float panelCenterY = HatekStyle.PANEL_H / 2.0F;
        localMouseY -= slide;

        MatrixStack matrices = context.getMatrices();
        matrices.push();
        matrices.scale(1.0F / guiScale, 1.0F / guiScale, 1.0F);
        matrices.translate(panelX, panelY + slide, 0.0F);
        matrices.translate(panelCenterX, panelCenterY, 0.0F);
        matrices.scale(scale, scale, 1.0F);
        matrices.translate(-panelCenterX, -panelCenterY, 0.0F);

        renderDrawer(context, frameDelta, open);

        // Interface 2 style ambient glow around the panel
        int glowFirst = evil.hatred.api.utils.clickgui.render.providers.ColorProvider.getThemeColor();
        if (glowFirst == 0) glowFirst = accent;
        int glowSecond = evil.hatred.api.utils.clickgui.render.providers.ColorProvider.getThemeColorTwo();
        if (glowSecond == 0) glowSecond = accent;
        gradientGlow(matrices, 0.0F, 0.0F, HatekStyle.PANEL_W, HatekStyle.PANEL_H,
                HatekStyle.PANEL_R, glowFirst, glowSecond, open * 0.40F);

        round(matrices, 0.0F, 0.0F, HatekStyle.PANEL_W, HatekStyle.PANEL_H,
                HatekStyle.PANEL_R, HatekStyle.PANEL, open);
        renderSidebar(context, frameDelta, open);
        renderSourceMenu(matrices, open);
        renderContent(context, frameDelta, open);
        renderNav(context, frameDelta, open);
        renderScrollbar(matrices, frameDelta, open);

        matrices.pop();
        CursorManager.apply(client.getWindow().getHandle());
    }

    private void renderSidebar(DrawContext context, float delta, float alpha) {
        MatrixStack matrices = context.getMatrices();
        float sidebarY = (HatekStyle.PANEL_H - HatekStyle.SIDEBAR_H) / 2.0F;
        round(matrices, HatekStyle.SIDEBAR_X, sidebarY, HatekStyle.SIDEBAR_W, HatekStyle.SIDEBAR_H,
                HatekStyle.SIDEBAR_R, HatekStyle.SIDEBAR_BG, alpha);

        selectorAnimation.to(selectedCategory.ordinal());
        float selector = selectorAnimation.update(delta);
        float center = categoryCenter(selector);
        float stretch = 15.0F * (1.0F + Math.min(1.0F, Math.abs(selector - selectedCategory.ordinal())) * 0.65F);
        round(matrices, 18.0F, center - stretch / 2.0F, 2.5F, stretch, 1.25F,
                accent, alpha * (selectedTab == Tab.MODULES ? 1.0F : 0.45F));

        float centerX = HatekStyle.SIDEBAR_X + HatekStyle.SIDEBAR_W / 2.0F;

        for (Category category : Category.values()) {
            float iconCenter = categoryCenter(category.ordinal());
            boolean hovered = HatekStyle.hovered(localMouseX, localMouseY, HatekStyle.SIDEBAR_X,
                    iconCenter - HatekStyle.SIDEBAR_STEP / 2.0F, HatekStyle.SIDEBAR_W, HatekStyle.SIDEBAR_STEP);
            HatekStyle.Anim hover = categoryHover.get(category);
            hover.to(hovered);
            float hot = hover.update(delta);

            boolean isSelected = (selectedTab == Tab.MODULES && selectedCategory == category);
            HatekStyle.Anim select = categorySelectAnim.get(category);
            select.to(isSelected);
            float activeProgress = select.update(delta);

            int normalColor = HatekStyle.lerp(HatekStyle.WHITE_25, HatekStyle.WHITE_45, hot);
            int color = HatekStyle.lerp(normalColor, accent, activeProgress);

            float targetVisual = 17.0F + 5.5F * activeProgress + 1.2F * hot * (1.0F - activeProgress);
            drawCategoryIcon(context, category, centerX, iconCenter, targetVisual, color, alpha);
        }
    }

    private void renderSourceMenu(MatrixStack matrices, float alpha) {
        if (selectedTab != Tab.CONFIGS) {
            return;
        }
        float x = HatekStyle.SIDEBAR_X;
        float y = 55.0F;
        round(matrices, x, y, HatekStyle.SIDEBAR_W, 137.0F, HatekStyle.SIDEBAR_R, HatekStyle.SIDEBAR_BG, alpha);
        String[] actions = {"+", "R", "O"};
        for (int i = 0; i < actions.length; i++) {
            float centerY = y + 25.5F + i * 43.0F;
            int color = HatekStyle.hovered(localMouseX, localMouseY, x, centerY - 20.0F, HatekStyle.SIDEBAR_W, 40.0F)
                    ? accent : HatekStyle.WHITE_25;
            float textWidth = width(actions[i], 14.0F);
            text(matrices, actions[i], x + (HatekStyle.SIDEBAR_W - textWidth) / 2.0F,
                    centerY - 7.0F, color, 14.0F, alpha);
        }
    }

    private void renderContent(DrawContext context, float delta, float alpha) {
        float target = clampScroll(scrollTarget());
        SCROLL.put(scrollKey(), target);
        scrollAnimation.to(target);
        float scroll = scrollAnimation.update(delta);
        contentTransition.to(1.0F);
        float transition = easeOut(contentTransition.update(delta));

        double clipX = (panelX + HatekStyle.CONTENT_X) / guiScale;
        double clipY = (panelY + HatekStyle.CONTENT_TOP) / guiScale;
        double clipW = HatekStyle.CONTENT_W / guiScale;
        double clipH = HatekStyle.CONTENT_H / guiScale;
        Scissor.scissor(client.getWindow(), clipX, clipY, clipW, clipH);
        try {
            MatrixStack matrices = context.getMatrices();
            if (transition < 0.999F) {
                matrices.push();
                matrices.translate(-transitionDirection * 18.0F * transition, 0.0F, 0.0F);
                renderPage(context, previousTab, previousCategory, delta,
                        alpha * (1.0F - transition), scrollFor(previousTab, previousCategory), false);
                matrices.pop();
            }
            matrices.push();
            matrices.translate(transitionDirection * 18.0F * (1.0F - transition), 0.0F, 0.0F);
            renderPage(context, selectedTab, selectedCategory, delta, alpha * transition, scroll, true);
            matrices.pop();
        } finally {
            RenderSystem.disableScissor();
        }
    }

    private void renderPage(DrawContext context, Tab tab, Category category, float delta,
                            float alpha, float scroll, boolean interactive) {
        switch (tab) {
            case MODULES -> renderModules(context, category, delta, alpha, scroll, interactive);
            case THEMES -> renderThemes(context.getMatrices(), alpha, scroll);
            case CONFIGS -> renderConfigs(context.getMatrices(), alpha, scroll);
        }
    }

    private void renderModules(DrawContext context, Category category, float delta, float alpha,
                               float scroll, boolean interactive) {
        List<HatekModuleCard> categoryCards = cards.values().stream()
                .filter(card -> card.module().getCategory() == category)
                .sorted((left, right) -> Integer.compare(moduleIndex(left.module()), moduleIndex(right.module())))
                .toList();
        float[] columns = new float[HatekStyle.COLUMNS];
        if (interactive) {
            visibleLayout.clear();
        }
        for (HatekModuleCard card : categoryCards) {
            int column = shortest(columns);
            float cardHeight = card.height(delta);
            float cardX = HatekStyle.CONTENT_X + column * HatekStyle.COLUMN_PITCH;
            float cardY = HatekStyle.CONTENT_TOP + columns[column] - scroll;
            columns[column] += cardHeight + HatekStyle.CARD_GAP;
            if (cardY + cardHeight >= HatekStyle.CONTENT_TOP && cardY <= HatekStyle.CONTENT_TOP + HatekStyle.CONTENT_H) {
                if (interactive) {
                    visibleLayout.add(new Placed(card, cardX, cardY));
                }
                card.render(context, cardX, cardY, localMouseX, localMouseY, delta, alpha, accent);
            }
        }
        contentHeight = tallest(columns);
    }

    private void renderThemes(MatrixStack matrices, float alpha, float scroll) {
        List<Themes.Preset> themes = Themes.getReadyThemes();
        for (int i = 0; i < themes.size(); i++) {
            Themes.Preset preset = themes.get(i);
            int accentColor = preset.accent().getRGB();
            int disabledColor = preset.disabled().getRGB();
            int enabledColor = preset.enabled().getRGB();
            int backgroundColor = preset.background().getRGB();
            float x = HatekStyle.CONTENT_X + (i % HatekStyle.COLUMNS) * HatekStyle.COLUMN_PITCH;
            float y = HatekStyle.CONTENT_TOP + (i / HatekStyle.COLUMNS) * 112.0F - scroll;
            boolean hovered = HatekStyle.hovered(localMouseX, localMouseY, x, y, HatekStyle.CARD_W, 103.0F);
            boolean selected = (accent & 0x00FFFFFF) == (accentColor & 0x00FFFFFF);

            int cardLeft = mix(backgroundColor, disabledColor, hovered ? 0.42F : 0.28F);
            int cardRight = hovered ? 0xFF29292D : 0xFF202024;
            gradientRound(matrices, x, y, HatekStyle.CARD_W, 103.0F, HatekStyle.CARD_R,
                    cardLeft, cardRight, alpha);

            if (hovered || selected) {
                gradientGlow(matrices, x + 11.0F, y + 68.0F, HatekStyle.CARD_W - 22.0F, 16.0F,
                        8.0F, disabledColor, accentColor, alpha * (selected ? 0.48F : 0.25F));
            }

            text(matrices, "POLYAK THEME", x + 15.0F, y + 14.0F, HatekStyle.WHITE_25, 9.2F, alpha);
            text(matrices, preset.name(), x + 15.0F, y + 38.0F, HatekStyle.WHITE, 15.2F, alpha);

            // Two rounded shader passes form one continuous three-stop fade:
            // disabled -> enabled -> accent.
            float previewX = x + 15.0F;
            float previewY = y + 70.0F;
            float previewW = HatekStyle.CARD_W - 30.0F;
            gradientRound(matrices, previewX, previewY, previewW * 0.52F, 13.0F, 6.5F,
                    disabledColor, enabledColor, alpha);
            gradientRound(matrices, previewX + previewW * 0.48F, previewY, previewW * 0.52F, 13.0F, 6.5F,
                    enabledColor, accentColor, alpha);

            round(matrices, x + HatekStyle.CARD_W - 31.0F, y + 15.0F, 16.0F, 16.0F, 8.0F,
                    accentColor, alpha);
            if (accent == accentColor) {
                round(matrices, x + HatekStyle.CARD_W - 26.0F, y + 20.0F, 6.0F, 6.0F, 3.0F,
                        0xFFFFFFFF, alpha);
            }
        }
        int rows = (themes.size() + HatekStyle.COLUMNS - 1) / HatekStyle.COLUMNS;
        contentHeight = Math.max(0.0F, rows * 112.0F - HatekStyle.CARD_GAP);
    }

    private void renderConfigs(MatrixStack matrices, float alpha, float scroll) {
        List<String> configs = configs();
        int total = configs.size() + 1;
        for (int i = 0; i < total; i++) {
            float x = HatekStyle.CONTENT_X + (i % HatekStyle.COLUMNS) * HatekStyle.COLUMN_PITCH;
            float y = HatekStyle.CONTENT_TOP + (i / HatekStyle.COLUMNS) * 112.0F - scroll;
            boolean hovered = HatekStyle.hovered(localMouseX, localMouseY, x, y, HatekStyle.CARD_W, 103.0F);
            round(matrices, x, y, HatekStyle.CARD_W, 103.0F, HatekStyle.CARD_R,
                    hovered ? 0x0EFFFFFF : HatekStyle.WHITE_02, alpha);
            if (i == 0) {
                float plusW = width("+", 26.0F);
                text(matrices, "+", x + (HatekStyle.CARD_W - plusW) / 2.0F, y + 21.0F, accent, 26.0F, alpha);
                String label = "Save new config";
                text(matrices, label, x + (HatekStyle.CARD_W - width(label, 12.0F)) / 2.0F,
                        y + 62.0F, HatekStyle.WHITE_45, 12.0F, alpha);
                continue;
            }
            String config = configs.get(i - 1);
            round(matrices, x + 15.0F, y + 13.0F, 20.0F, 20.0F, 10.0F, accent, alpha);
            text(matrices, "Local", x + 43.0F, y + 13.0F, HatekStyle.WHITE_25, 10.5F, alpha);
            text(matrices, config, x + 15.0F, y + 45.0F, HatekStyle.WHITE, 14.7F, alpha);
            text(matrices, "Load", x + 15.0F, y + 76.0F, accent, 10.5F, alpha);
            text(matrices, "Copy", x + 55.0F, y + 76.0F, HatekStyle.WHITE_25, 10.5F, alpha);
            text(matrices, "Delete", x + HatekStyle.CARD_W - 54.0F, y + 76.0F, HatekStyle.DANGER, 10.5F, alpha);
        }
        int rows = (total + HatekStyle.COLUMNS - 1) / HatekStyle.COLUMNS;
        contentHeight = Math.max(0.0F, rows * 112.0F - HatekStyle.CARD_GAP);
    }

    private void renderNav(DrawContext context, float delta, float alpha) {
        MatrixStack matrices = context.getMatrices();
        round(matrices, HatekStyle.NAV_X, HatekStyle.NAV_Y, HatekStyle.NAV_W, HatekStyle.NAV_H,
                HatekStyle.NAV_R, HatekStyle.PANEL_RAISED, alpha);
        navAnimation.to(navIndex(selectedTab));
        float slot = navAnimation.update(delta);
        float indicatorY = HatekStyle.NAV_Y + HatekStyle.NAV_FIRST + slot * HatekStyle.NAV_STEP - 3.5F;
        float stretch = 7.0F * (1.0F + Math.min(1.0F, Math.abs(slot - navIndex(selectedTab))) * 1.4F);
        round(matrices, HatekStyle.NAV_X, indicatorY - (stretch - 7.0F) / 2.0F,
                2.0F, stretch, 1.0F, accent, alpha * (selectedTab == Tab.MODULES ? 0.0F : 1.0F));

        float centerX = HatekStyle.NAV_X + HatekStyle.NAV_W / 2.0F;

        for (int i = 0; i < NAV_TABS.length; i++) {
            Tab tab = NAV_TABS[i];
            float center = HatekStyle.NAV_Y + HatekStyle.NAV_FIRST + i * HatekStyle.NAV_STEP;
            boolean hovered = HatekStyle.hovered(localMouseX, localMouseY, HatekStyle.NAV_X,
                    center - HatekStyle.NAV_STEP / 2.0F, HatekStyle.NAV_W, HatekStyle.NAV_STEP);
            HatekStyle.Anim hover = tabHover.get(tab);
            hover.to(hovered);
            float hot = hover.update(delta);

            boolean isSelected = (selectedTab == tab);
            HatekStyle.Anim select = tabSelectAnim.computeIfAbsent(tab, k -> new HatekStyle.Anim(isSelected ? 1.0F : 0.0F, 14.0F));
            select.to(isSelected);
            float activeProgress = select.update(delta);

            int normalColor = HatekStyle.lerp(HatekStyle.WHITE_25, HatekStyle.WHITE_45, hot);
            int color = HatekStyle.lerp(normalColor, accent, activeProgress);

            float targetVisual = 17.0F + 5.5F * activeProgress + 1.2F * hot * (1.0F - activeProgress);
            drawNavIcon(context, tab, centerX, center, targetVisual, color, alpha);
        }
    }

    private void renderScrollbar(MatrixStack matrices, float delta, float alpha) {
        float overflow = Math.max(0.0F, contentHeight - HatekStyle.CONTENT_H);
        boolean recent = System.currentTimeMillis() - lastScrollMillis < 900L;
        boolean nearby = HatekStyle.hovered(localMouseX, localMouseY, 0.0F, 0.0F, HatekStyle.PANEL_W, HatekStyle.PANEL_H);
        float visibility = overflow > 0.0F ? (recent || nearby ? 1.0F : 0.35F) : 0.0F;
        if (visibility <= 0.0F) {
            return;
        }
        float x = 918.0F;
        float y = 26.0F;
        float h = 235.0F;
        round(matrices, x, y, 2.0F, h, 1.0F, HatekStyle.WHITE_04, alpha * visibility);
        float thumb = Math.max(30.0F, h * HatekStyle.CONTENT_H / Math.max(HatekStyle.CONTENT_H, contentHeight));
        float offset = overflow <= 0.0F ? 0.0F : (h - thumb) * (scrollTarget() / overflow);
        round(matrices, x, y + offset, 2.0F, thumb, 1.0F, accent, alpha * visibility);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (closing) {
            return true;
        }
        updateLocalMouse(mouseX, mouseY);

        // Drawer clicks
        if (drawerOpen && drawerAnimation.get() > 0.05F && drawerModule != null) {
            float drawerW = HatekStyle.DRAWER_W;
            float drawerH = HatekStyle.DRAWER_H;
            float drawerY = (HatekStyle.PANEL_H - drawerH) / 2.0F;
            float targetX = HatekStyle.PANEL_W;
            float slideOffset = (drawerW + 4.0F) * (1.0F - easeOut(drawerAnimation.get()));
            float currentX = targetX - slideOffset;

            if (HatekStyle.hovered(localMouseX, localMouseY, currentX, drawerY, drawerW, drawerH)) {
                // Close button
                float closeX = currentX + drawerW - 24.0F;
                float closeY = drawerY + 14.0F;
                if (HatekStyle.hovered(localMouseX, localMouseY, closeX - 4.0F, closeY - 2.0F, 18.0F, 18.0F)) {
                    closeDrawer();
                    return true;
                }

                // Bind badge
                float badgeX = currentX + drawerW - 68.0F;
                float badgeY = drawerY + 14.0F;
                if (HatekStyle.hovered(localMouseX, localMouseY, badgeX, badgeY, 38.0F, 18.0F)) {
                    if (button == 0) {
                        drawerBinding = true;
                    } else if (button == 1) {
                        drawerModule.setBind(-999);
                    }
                    return true;
                }

                // Settings
                float contentTop = drawerY + 54.0F;
                float renderedScroll = drawerScrollAnim.get();
                float settingY = contentTop - renderedScroll;
                for (HatekSettingComponent setting : drawerSettings) {
                    if (!setting.isVisible()) {
                        continue;
                    }
                    if (setting.mouseClicked(localMouseX, localMouseY, button, this)) {
                        return true;
                    }
                    settingY += setting.measureHeight();
                }
                return true;
            }
        }

        for (int i = 0; i < NAV_TABS.length; i++) {
            Tab tab = NAV_TABS[i];
            float center = HatekStyle.NAV_Y + HatekStyle.NAV_FIRST + i * HatekStyle.NAV_STEP;
            if (HatekStyle.hovered(localMouseX, localMouseY, HatekStyle.NAV_X,
                    center - HatekStyle.NAV_STEP / 2.0F, HatekStyle.NAV_W, HatekStyle.NAV_STEP)) {
                switchTab(tab);
                return true;
            }
        }

        for (Category category : Category.values()) {
            float center = categoryCenter(category.ordinal());
            if (HatekStyle.hovered(localMouseX, localMouseY, HatekStyle.SIDEBAR_X,
                    center - HatekStyle.SIDEBAR_STEP / 2.0F, HatekStyle.SIDEBAR_W, HatekStyle.SIDEBAR_STEP)) {
                beginTransition(Tab.MODULES, category);
                scrollAnimation.snap(scrollTarget());
                return true;
            }
        }

        if (selectedTab == Tab.MODULES) {
            for (Placed placed : visibleLayout.reversed()) {
                if (placed.card.mouseClicked(localMouseX, localMouseY, button, this)) {
                    return true;
                }
            }
        }

        if (selectedTab == Tab.THEMES && clickTheme(button)) {
            return true;
        }
        if (selectedTab == Tab.CONFIGS) {
            if (clickSourceAction(button) || clickConfig(button)) {
                return true;
            }
        }

        if (HatekStyle.hovered(localMouseX, localMouseY, 0.0F, 0.0F, HatekStyle.PANEL_W, HatekStyle.PANEL_H)) {
            draggingPanel = true;
            grabX = (float) mouseX * guiScale - panelX;
            grabY = (float) mouseY * guiScale - panelY;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean clickTheme(int button) {
        if (button != 0 || !isContentHovered()) {
            return false;
        }
        float scroll = scrollAnimation.get();
        List<Themes.Preset> themes = Themes.getReadyThemes();
        for (int i = 0; i < themes.size(); i++) {
            float x = HatekStyle.CONTENT_X + (i % HatekStyle.COLUMNS) * HatekStyle.COLUMN_PITCH;
            float y = HatekStyle.CONTENT_TOP + (i / HatekStyle.COLUMNS) * 112.0F - scroll;
            if (HatekStyle.hovered(localMouseX, localMouseY, x, y, HatekStyle.CARD_W, 103.0F)) {
                Themes.Preset preset = themes.get(i);
                int first = preset.accent().getRGB();
                int second = preset.enabled().getRGB();
                accent = first;
                Themes.getInstance().applyReadyTheme(preset.name());
                ThemeManager.getInstance().getCurrentTheme().setColors(first, second);
                return true;
            }
        }
        return false;
    }

    private boolean clickSourceAction(int button) {
        if (button != 0 || !HatekStyle.hovered(localMouseX, localMouseY,
                HatekStyle.SIDEBAR_X, 55.0F, HatekStyle.SIDEBAR_W, 137.0F)) {
            return false;
        }
        int index = Math.max(0, Math.min(2, (int) ((localMouseY - 55.0F) / 43.0F)));
        if (index == 0) {
            saveNewConfig();
        } else if (index == 1) {
            scrollAnimation.snap(0.0F);
            SCROLL.put(scrollKey(), 0.0F);
        } else {
            openConfigFolder();
        }
        return true;
    }

    private boolean clickConfig(int button) {
        if (button != 0 || !isContentHovered()) {
            return false;
        }
        List<String> configs = configs();
        int total = configs.size() + 1;
        float scroll = scrollAnimation.get();
        for (int i = 0; i < total; i++) {
            float x = HatekStyle.CONTENT_X + (i % HatekStyle.COLUMNS) * HatekStyle.COLUMN_PITCH;
            float y = HatekStyle.CONTENT_TOP + (i / HatekStyle.COLUMNS) * 112.0F - scroll;
            if (!HatekStyle.hovered(localMouseX, localMouseY, x, y, HatekStyle.CARD_W, 103.0F)) {
                continue;
            }
            if (i == 0) {
                saveNewConfig();
                return true;
            }
            String name = configs.get(i - 1);
            if (HatekStyle.hovered(localMouseX, localMouseY, x + HatekStyle.CARD_W - 65.0F, y + 67.0F, 60.0F, 28.0F)) {
                ConfigManager.getInstance().remove(name);
            } else if (HatekStyle.hovered(localMouseX, localMouseY, x + 48.0F, y + 67.0F, 52.0F, 28.0F)) {
                ConfigManager.getInstance().load(name);
                ConfigManager.getInstance().save(nextConfigName(name + "_copy"));
            } else {
                ConfigManager.getInstance().load(name);
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (draggingPanel && button == 0) {
            panelX = (float) mouseX * guiScale - grabX;
            panelY = (float) mouseY * guiScale - grabY;
            clampPanel();
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        draggingPanel = false;
        cards.values().forEach(HatekModuleCard::mouseReleased);
        drawerSettings.forEach(HatekSettingComponent::mouseReleased);
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        updateLocalMouse(mouseX, mouseY);

        // Drawer scroll
        if (drawerOpen && drawerAnimation.get() > 0.05F && drawerModule != null) {
            float drawerW = HatekStyle.DRAWER_W;
            float drawerH = HatekStyle.DRAWER_H;
            float drawerY = (HatekStyle.PANEL_H - drawerH) / 2.0F;
            float targetX = HatekStyle.PANEL_W;
            float slideOffset = (drawerW + 4.0F) * (1.0F - easeOut(drawerAnimation.get()));
            float currentX = targetX - slideOffset;
            if (HatekStyle.hovered(localMouseX, localMouseY, currentX, drawerY, drawerW, drawerH)) {
                float contentH = drawerH - 66.0F;
                float maxScroll = Math.max(0.0F, drawerContentHeight - contentH);
                drawerScroll = HatekStyle.clamp(drawerScroll - (float) verticalAmount * 28.0F, 0.0F, maxScroll);
                return true;
            }
        }

        if (!HatekStyle.hovered(localMouseX, localMouseY, 0.0F, 0.0F, HatekStyle.PANEL_W, HatekStyle.PANEL_H)) {
            return false;
        }
        float value = clampScroll(scrollTarget() - (float) verticalAmount * 48.0F);
        SCROLL.put(scrollKey(), value);
        lastScrollMillis = System.currentTimeMillis();
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (drawerBinding && drawerModule != null) {
            drawerModule.setBind(keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_DELETE ? -999 : keyCode);
            drawerBinding = false;
            return true;
        }
        for (HatekSettingComponent setting : drawerSettings) {
            if (setting.keyPressed(keyCode)) {
                return true;
            }
        }
        for (HatekModuleCard card : cards.values()) {
            if (card.keyPressed(keyCode)) {
                return true;
            }
        }
        if (cards.values().stream().anyMatch(HatekModuleCard::capturesInput)
                || drawerSettings.stream().anyMatch(HatekSettingComponent::capturesInput)) {
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT && !rightShiftReady) {
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE && drawerOpen) {
            closeDrawer();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT || (evil.hatred.client.modules.impl.render.ClickGUI.getInstance().getBind() != 0 && keyCode == evil.hatred.client.modules.impl.render.ClickGUI.getInstance().getBind())) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            rightShiftReady = true;
            return true;
        }
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        for (HatekSettingComponent setting : drawerSettings) {
            if (setting.charTyped(chr)) {
                return true;
            }
        }
        for (HatekModuleCard card : cards.values()) {
            if (card.charTyped(chr)) {
                return true;
            }
        }
        return super.charTyped(chr, modifiers);
    }

    @Override
    public void close() {
        if (!closing) {
            closing = true;
            closingProgress = 0.0F;
            draggingPanel = false;
            closeDrawer();
            cards.values().forEach(HatekModuleCard::mouseReleased);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void removed() {
        CursorManager.restoreDefault(client.getWindow().getHandle());
        super.removed();
    }

    private void switchTab(Tab tab) {
        if (selectedTab == tab) {
            return;
        }
        beginTransition(tab, selectedCategory);
        scrollAnimation.snap(scrollTarget());
    }

    private static int navIndex(Tab tab) {
        return tab == Tab.THEMES ? 1 : 0;
    }

    private void beginTransition(Tab tab, Category category) {
        if (selectedTab == tab && selectedCategory == category) {
            return;
        }
        closeDrawer();
        previousTab = selectedTab;
        previousCategory = selectedCategory;
        int from = selectedTab == Tab.MODULES ? selectedCategory.ordinal() : Category.values().length + selectedTab.ordinal();
        int to = tab == Tab.MODULES ? category.ordinal() : Category.values().length + tab.ordinal();
        transitionDirection = to >= from ? 1 : -1;
        selectedTab = tab;
        selectedCategory = category;
        contentTransition.snap(0.0F);
        contentTransition.to(1.0F);
    }

    private void saveNewConfig() {
        ConfigManager.getInstance().save(nextConfigName("config"));
    }

    private String nextConfigName(String base) {
        String clean = base.replaceAll("[^a-zA-Z0-9_-]", "_");
        if (!ConfigManager.getInstance().exists(clean)) {
            return clean;
        }
        int index = 1;
        while (ConfigManager.getInstance().exists(clean + "_" + index)) {
            index++;
        }
        return clean + "_" + index;
    }

    private void openConfigFolder() {
        try {
            java.nio.file.Path path = java.nio.file.Paths.get(evil.hatred.api.system.backend.ClientInfo.CONFIG_PATH_MAIN);
            java.awt.Desktop.getDesktop().open(path.toFile());
        } catch (Exception ignored) {
        }
    }

    private List<String> configs() {
        return ConfigManager.getInstance().getConfigsNames().stream()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }

    private void updateScale() {
        guiScale = Math.max(1.0F, (float) client.getWindow().getScaleFactor());
    }

    private void clampPanel() {
        panelX = HatekStyle.clamp(panelX, 0.0F, Math.max(0.0F, screenWidth() - HatekStyle.PANEL_W));
        panelY = HatekStyle.clamp(panelY, 0.0F, Math.max(0.0F, screenHeight() - HatekStyle.PANEL_H));
    }

    private void updateLocalMouse(double mouseX, double mouseY) {
        localMouseX = (float) mouseX * guiScale - panelX;
        localMouseY = (float) mouseY * guiScale - panelY;
    }

    private boolean isContentHovered() {
        return HatekStyle.hovered(localMouseX, localMouseY,
                HatekStyle.CONTENT_X, HatekStyle.CONTENT_TOP,
                HatekStyle.CONTENT_W, HatekStyle.CONTENT_H);
    }

    private float screenWidth() {
        return client.getWindow().getFramebufferWidth();
    }

    private float screenHeight() {
        return client.getWindow().getFramebufferHeight();
    }

    private String scrollKey() {
        return selectedTab == Tab.MODULES ? "modules:" + selectedCategory.name() : selectedTab.name();
    }

    private float scrollTarget() {
        return SCROLL.getOrDefault(scrollKey(), 0.0F);
    }

    private float scrollFor(Tab tab, Category category) {
        String key = tab == Tab.MODULES ? "modules:" + category.name() : tab.name();
        return SCROLL.getOrDefault(key, 0.0F);
    }

    private float clampScroll(float value) {
        return HatekStyle.clamp(value, 0.0F, Math.max(0.0F, contentHeight - HatekStyle.CONTENT_H));
    }

    private float categoryCenter(float index) {
        return HatekStyle.PANEL_H / 2.0F + (index - 2.0F) * HatekStyle.SIDEBAR_STEP;
    }

    private static int shortest(float[] values) {
        int result = 0;
        for (int i = 1; i < values.length; i++) {
            if (values[i] < values[result]) {
                result = i;
            }
        }
        return result;
    }

    private static int moduleIndex(Module module) {
        return ModuleManager.getInstance().getModules().indexOf(module);
    }

    private static float tallest(float[] values) {
        float result = 0.0F;
        for (float value : values) {
            result = Math.max(result, value);
        }
        return Math.max(0.0F, result - HatekStyle.CARD_GAP);
    }

    private static float easeOut(float value) {
        float inverse = 1.0F - HatekStyle.clamp(value, 0.0F, 1.0F);
        return 1.0F - inverse * inverse * inverse;
    }

    private static void drawCategoryIcon(DrawContext context, Category category, float centerX, float centerY,
                                         float targetVisualSize, int color, float alpha) {
        String icon = switch (category) {
            case COMBAT -> "\uE000";
            case MOVEMENT -> "\uE001";
            case RENDER -> "c";
            case PLAYER -> "d";
            case OTHER -> "e";
        };
        var font = switch (category) {
            case COMBAT, MOVEMENT -> HatekFonts.generalIcons();
            case RENDER, PLAYER -> HatekFonts.categoryIcons();
            case OTHER -> HatekFonts.mincedIcons();
        };
        float unitVisual = font.visualSize(icon, 1.0F);
        float size = unitVisual > 0.0F ? (targetVisualSize / unitVisual) : targetVisualSize;
        float drawX = font.centeredX(icon, size, centerX);
        float drawY = font.centeredBaseline(icon, size, centerY);
        font.draw(context, icon, drawX, drawY, size, HatekStyle.withAlpha(color, alpha));
    }

    private static void drawNavIcon(DrawContext context, Tab tab, float centerX, float centerY,
                                    float targetVisualSize, int color, float alpha) {
        String icon = switch (tab) {
            case THEMES -> "\uE100";
            case CONFIGS -> "\uE102";
            default -> "";
        };
        var font = HatekFonts.bottomIcons();
        float unitVisual = font.visualSize(icon, 1.0F);
        float size = unitVisual > 0.0F ? (targetVisualSize / unitVisual) : targetVisualSize;
        float drawX = font.centeredX(icon, size, centerX);
        float drawY = font.centeredBaseline(icon, size, centerY);
        font.draw(context, icon, drawX, drawY, size, HatekStyle.withAlpha(color, alpha));
    }

    private static void round(MatrixStack matrices, float x, float y, float width, float height,
                              float radius, int color, float alpha) {
        DrawUtil.drawRound(matrices, x, y, width, height, radius, HatekStyle.withAlpha(color, alpha));
    }

    private static void gradientRound(MatrixStack matrices, float x, float y, float width, float height,
                                      float radius, int left, int right, float alpha) {
        Builder.rectangle()
                .size(new SizeState(width, height))
                .radius(new QuadRadiusState(radius))
                .color(new QuadColorState(
                        HatekStyle.withAlpha(left, alpha), HatekStyle.withAlpha(left, alpha),
                        HatekStyle.withAlpha(right, alpha), HatekStyle.withAlpha(right, alpha)))
                .smoothness(1.0F)
                .build()
                .render(matrices.peek().getPositionMatrix(), x, y, 0.0F);
    }

    private static void gradientGlow(MatrixStack matrices, float x, float y, float width, float height,
                                     float radius, int left, int right, float alpha) {
        Builder.glow()
                .size(new SizeState(width, height))
                .radius(new QuadRadiusState(radius))
                .color(new QuadColorState(
                        HatekStyle.withAlpha(left, alpha), HatekStyle.withAlpha(left, alpha),
                        HatekStyle.withAlpha(right, alpha), HatekStyle.withAlpha(right, alpha)))
                .glowRadius(7.0F)
                .softness(0.0F)
                .intensity(1.35F)
                .additive(true)
                .build()
                .render(matrices.peek().getPositionMatrix(), x, y, 0.0F);
    }

    private static int mix(int first, int second, float amount) {
        return evil.hatred.api.utils.clickgui.render.providers.ColorProvider.interpolateColor(first, second, amount);
    }

    private void renderDrawer(DrawContext context, float delta, float alpha) {
        drawerAnimation.to(drawerOpen && !closing && drawerModule != null);
        float progress = easeOut(drawerAnimation.update(delta));
        if (progress <= 0.005F || drawerModule == null) {
            return;
        }

        MatrixStack matrices = context.getMatrices();
        float drawerW = HatekStyle.DRAWER_W;
        float drawerH = HatekStyle.DRAWER_H;
        float drawerY = (HatekStyle.PANEL_H - drawerH) / 2.0F;
        float targetX = HatekStyle.PANEL_W;
        float slideOffset = (drawerW + 4.0F) * (1.0F - progress);
        float currentX = targetX - slideOffset;
        float drawerAlpha = alpha * progress;

        double clipX = (panelX + HatekStyle.PANEL_W) / guiScale;
        double clipY = (panelY + drawerY - HatekStyle.DRAWER_FILLET_R - 8.0F) / guiScale;
        double clipW = (screenWidth() - (panelX + HatekStyle.PANEL_W) + 40.0F) / guiScale;
        double clipH = (drawerH + HatekStyle.DRAWER_FILLET_R * 2.0F + 16.0F) / guiScale;

        Scissor.scissor(client.getWindow(), clipX, clipY, Math.max(1.0, clipW), Math.max(1.0, clipH));
        try {
            evil.hatred.client.ui.interface2.Interface2Render.softShadow(context, currentX, drawerY, drawerW, drawerH,
                    HatekStyle.DRAWER_CORNER_R, 8.0F, HatekStyle.withAlpha(0x90000000, drawerAlpha));

            evil.hatred.client.ui.interface2.Interface2Render.attachedTabRightBody(context, currentX, drawerY, drawerW, drawerH,
                    HatekStyle.DRAWER_CORNER_R, HatekStyle.DRAWER_FILLET_R, HatekStyle.withAlpha(HatekStyle.PANEL, drawerAlpha));

            String icon = switch (drawerModule.getCategory()) {
                case COMBAT -> "\uE000";
                case MOVEMENT -> "\uE001";
                case RENDER -> "c";
                case PLAYER -> "d";
                case OTHER -> "e";
            };
            var iconFont = switch (drawerModule.getCategory()) {
                case COMBAT, MOVEMENT -> HatekFonts.generalIcons();
                case RENDER, PLAYER -> HatekFonts.categoryIcons();
                case OTHER -> HatekFonts.mincedIcons();
            };
            float iconSize = drawerModule.getCategory() == Category.OTHER ? 15.0F : 18.0F;
            iconFont.draw(context, icon, currentX + 16.0F,
                    iconFont.centeredBaseline(icon, iconSize, drawerY + 23.0F), iconSize,
                    HatekStyle.withAlpha(accent, drawerAlpha));

            text(matrices, drawerModule.getName(), currentX + 42.0F, drawerY + 12.0F,
                    HatekStyle.WHITE, 16.5F, drawerAlpha);
            text(matrices, "Settings", currentX + 42.0F, drawerY + 31.0F,
                    accent, 10.5F, drawerAlpha);

            float closeX = currentX + drawerW - 30.0F;
            float closeY = drawerY + 13.0F;
            boolean closeHover = HatekStyle.hovered(localMouseX, localMouseY, closeX, closeY, 22.0F, 22.0F);
            round(matrices, closeX, closeY, 22.0F, 22.0F, 6.0F,
                    closeHover ? HatekStyle.WHITE_08 : HatekStyle.WHITE_02, drawerAlpha);
            text(matrices, "\u2715", closeX + (22.0F - width("\u2715", 13.0F)) / 2.0F, closeY + 4.5F,
                    closeHover ? HatekStyle.DANGER : HatekStyle.WHITE_45, 13.0F, drawerAlpha);

            float badgeX = closeX - 48.0F;
            float badgeY = drawerY + 13.0F;
            boolean badgeHover = HatekStyle.hovered(localMouseX, localMouseY, badgeX, badgeY, 42.0F, 22.0F);
            round(matrices, badgeX, badgeY, 42.0F, 22.0F, 7.0F,
                    drawerBinding ? HatekStyle.withAlpha(accent, 0.65F) : (badgeHover ? HatekStyle.WHITE_08 : HatekStyle.WHITE_04), drawerAlpha);
            String bind = drawerBinding && System.currentTimeMillis() % 700L > 350L ? "..." : bindLabel(drawerModule);
            text(matrices, bind, badgeX + (42.0F - width(bind, 10.5F)) / 2.0F, badgeY + 5.5F,
                    drawerBinding ? HatekStyle.PANEL : HatekStyle.WHITE_45, 10.5F, drawerAlpha);

            round(matrices, currentX + 12.0F, drawerY + 46.0F, drawerW - 24.0F, 1.0F, 0.5F,
                    HatekStyle.WHITE_08, drawerAlpha);

            float contentTop = drawerY + 52.0F;
            float contentBottom = drawerY + drawerH - 12.0F;
            float contentH = contentBottom - contentTop;

            float totalSettingsH = 0.0F;
            for (HatekSettingComponent setting : drawerSettings) {
                if (setting.isVisible()) {
                    totalSettingsH += setting.measureHeight();
                }
            }
            drawerContentHeight = totalSettingsH;

            float maxScroll = Math.max(0.0F, totalSettingsH - contentH);
            drawerScroll = HatekStyle.clamp(drawerScroll, 0.0F, maxScroll);
            drawerScrollAnim.to(drawerScroll);
            float renderedScroll = drawerScrollAnim.update(delta);

            double settingsClipX = (panelX + currentX) / guiScale;
            double settingsClipY = (panelY + contentTop) / guiScale;
            double settingsClipW = drawerW / guiScale;
            double settingsClipH = contentH / guiScale;

            Scissor.scissor(client.getWindow(), settingsClipX, settingsClipY, Math.max(1.0, settingsClipW), Math.max(1.0, settingsClipH));
            try {
                if (drawerSettings.isEmpty()) {
                    text(matrices, "No settings available", currentX + 20.0F, contentTop + 20.0F,
                            HatekStyle.WHITE_25, 13.0F, drawerAlpha);
                } else {
                    float settingY = contentTop - renderedScroll;
                    for (HatekSettingComponent setting : drawerSettings) {
                        if (!setting.isVisible()) {
                            continue;
                        }
                        setting.render(context, currentX + 11.0F, settingY, localMouseX, localMouseY, drawerAlpha, accent, delta);
                        settingY += setting.measureHeight();
                    }
                }
            } finally {
                RenderSystem.disableScissor();
            }

            if (totalSettingsH > contentH && maxScroll > 0.0F) {
                float barH = Math.max(22.0F, contentH * (contentH / totalSettingsH));
                float barY = contentTop + (contentH - barH) * (renderedScroll / maxScroll);
                round(matrices, currentX + drawerW - 5.0F, barY, 2.5F, barH, 1.25F,
                        HatekStyle.WHITE_25, drawerAlpha * 0.7F);
            }
        } finally {
            RenderSystem.disableScissor();
        }
    }

    private String bindLabel(Module module) {
        String label = KeyStorage.getBind(module.getBind());
        if (label.equalsIgnoreCase("None")) {
            return "-";
        }
        return label.length() > 3 ? label.substring(0, 3).toUpperCase(Locale.ROOT) : label.toUpperCase(Locale.ROOT);
    }

    private void text(MatrixStack matrices, String text, float x, float y,
                      int color, float size, float alpha) {
        var font = HatekFonts.text();
        font.draw(drawContext, text, x, font.centeredBaseline(text, size, y + size * 0.5F), size,
                HatekStyle.withAlpha(color, alpha));
    }

    private float width(String text, float size) {
        return HatekFonts.text().width(text, size);
    }
}
