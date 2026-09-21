package evil.hatred.client.ui.clickgui;

import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.ModuleManager;
import evil.hatred.client.ui.clickgui.component.Component;
import evil.hatred.client.ui.clickgui.component.impl.BindComponent;
import evil.hatred.client.ui.clickgui.component.impl.TextComponent;
import evil.hatred.api.utils.clickgui.IMinecraft;
import evil.hatred.api.utils.clickgui.render.helper.HoverUtil;
import evil.hatred.api.utils.clickgui.render.math.Animation;
import evil.hatred.api.utils.clickgui.render.math.Easing;
import evil.hatred.api.utils.clickgui.render.math.Scissor;
import evil.hatred.api.utils.clickgui.render.msdf.Fonts;
import evil.hatred.api.utils.clickgui.render.msdf.MsdfFont;
import evil.hatred.api.utils.clickgui.render.providers.ColorProvider;
import evil.hatred.api.utils.clickgui.render.renderers.DrawUtil;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Getter
@Setter
public class Panel implements IMinecraft {
    public static final int VISIBLE_MODULE_COUNT = 9;
    public static final float MODULE_HEIGHT = 19.0f;
    public static final float MODULE_GAP = 3.5f;
    public static final float HEADER_HEIGHT = 20.0f;
    public static final float CONTENT_TOP_PADDING = 2.0f;
    public static final float CONTENT_BOTTOM_PADDING = 4.0f;
    public static final float MODULE_SCROLL_STEP = MODULE_HEIGHT + MODULE_GAP;
    public static final float PANEL_HEIGHT = HEADER_HEIGHT
            + CONTENT_TOP_PADDING
            + VISIBLE_MODULE_COUNT * MODULE_HEIGHT
            + (VISIBLE_MODULE_COUNT - 1) * MODULE_GAP
            + CONTENT_BOTTOM_PADDING;

    public float x, y, width, height;
    public final Category category;
    public List<ModuleComponent> moduleComponents = new ArrayList<>();
    private Animation animation = new Animation(Easing.QUINTIC_OUT, 350);
    private Animation animationAlpha = new Animation(Easing.BOUNCE_OUT, 350);
    private final Animation scrollbarAnim = new Animation(Easing.CUBIC_IN_OUT, 220);
    float scroll;
    float maxScroll;

    private final ClickGuiFrame parent;

    public Panel(Category category, ClickGuiFrame parent) {
        this.category = category;
        this.parent = parent;
        ModuleManager.getInstance().getModules().stream()
                .filter(m -> m.getCategory() == this.category)
                .sorted(Comparator.comparing(m -> m.getName().toLowerCase()))
                .forEach(m -> moduleComponents.add(new ModuleComponent(m, this)));
    }

    public void clampScroll() {
        if (maxScroll > 0) {
            scroll = MathHelper.clamp(scroll, -maxScroll, 0);
        } else {
            scroll = 0;
        }
    }

    public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        animationAlpha.run(parent.isClosing() ? 0.0f : 1.0f);
        float alpha = MathHelper.clamp(255.0f * animationAlpha.getValue(), 0.0f, 255.0f);
        float alphaRatio = alpha / 255f;
        float cornerRadius = 8f;
        float headerHeight = HEADER_HEIGHT;

        
        
        
        int panelColor = ColorProvider.setAlpha(ColorProvider.getColorWindowBg(), (int)(30 * alphaRatio));

        DrawUtil.drawRoundBlur(x, y, width, height, cornerRadius, ColorProvider.rgba(75, 75, 75, (int)(255 * alphaRatio)), 20f);
        DrawUtil.drawRound(x, y, width, height, cornerRadius, panelColor);
        DrawUtil.drawRound(x, y, width, headerHeight, new org.joml.Vector4f(cornerRadius, 0, 0, cornerRadius), ColorProvider.setAlpha(ColorProvider.getColorHeaderBg(), (int)(80 * alphaRatio)));

        

        
        String title = category.name();
        String capitalizedTitle = title.substring(0, 1).toUpperCase() + title.substring(1).toLowerCase();
        float combatTitleWidth = DrawUtil.textWidth(Fonts.SFREGULAR.get(), "Combat", 8.5f);

        String categoryIcon = switch (category) {
            case COMBAT -> "a";
            case MOVEMENT -> "b";
            case RENDER -> "c";
            case PLAYER -> "d";
            case OTHER -> "e";
        };
        MsdfFont iconFont = category == Category.OTHER ? Fonts.ICONS_MINCED.get() : Fonts.CATEGORY_ICONS.get();
        float iconSize = switch (category) {
            case MOVEMENT, RENDER, PLAYER -> 14.0f;
            case OTHER -> 9.0f;
            default -> 12.0f;
        };
        float iconWidth = DrawUtil.textWidth(iconFont, categoryIcon, iconSize);
        float titleZoneX = x - 7f;
        float titleZoneW = width * 0.48f;
        float iconZoneX = x + width - 18f;
        float iconZoneW = 14f;
        float titleX = titleZoneX + titleZoneW / 2f - combatTitleWidth / 2f + 2f;
        float iconX = iconZoneX + iconZoneW / 2f - iconWidth / 2f;
        float headerTextY = y + 6f;
        float titleY = y + 4.25f;

        DrawUtil.drawText(Fonts.SFREGULAR.get(), capitalizedTitle, titleX, titleY, ColorProvider.setAlpha(ColorProvider.getColorHeaderText(), (int) alpha), 8.5f);
        int iconColor = ColorProvider.setAlpha(ColorProvider.getColorIcons(), (int) alpha);
        DrawUtil.drawText(iconFont, categoryIcon, iconX, headerTextY, iconColor, iconSize);

        float offset = CONTENT_TOP_PADDING;
        clampScroll();
        animation.run(scroll);

        Scissor.push();
        Scissor.setFromComponentCoordinates(x, y + headerHeight, width, height - headerHeight - 4);

        for (ModuleComponent component : moduleComponents) {
            if (parent.searchCheck(component.getModule().getName())) {
                continue;
            }

            component.setX(x + 3.5f);
            component.setY((float) (y + headerHeight + offset + animation.getValue()));
            component.setWidth(width - 7f);

            float baseHeight = MODULE_HEIGHT;
            float extraHeight = 0;
            if (component.getAnimation().getValue() > 0.01f) {
                for (Component comp : component.getComponents()) {
                    float visibleProgress = MathHelper.clamp(comp.getAlphaAnimSetting().getValue(), 0f, 1f);
                    if (comp.isVisible() || visibleProgress > 0f) {
                        extraHeight += comp.getHeight() * visibleProgress;
                    }
                }
            }
            component.setHeight(baseHeight + (extraHeight * (float) component.getAnimation().getValue()));

            Scissor.setFromComponentCoordinates(x, y + headerHeight, width, height - headerHeight - 4);
            component.render(matrixStack, mouseX, mouseY, partialTicks);
            Scissor.setFromComponentCoordinates(x, y + headerHeight, width, height - headerHeight - 4);

            offset += component.getHeight() + MODULE_GAP;
        }
        float contentHeight = Math.max(0.0f, offset - MODULE_GAP);
        float viewportHeight = height - headerHeight - CONTENT_BOTTOM_PADDING;
        maxScroll = Math.max(0, contentHeight - viewportHeight);
        scrollbarAnim.run(maxScroll > 0f);



        Scissor.unset();
        Scissor.pop();
    }

    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (HoverUtil.isHovered(mouseX, mouseY, x, y + 20, width, height - 20)) {
            for (ModuleComponent moduleComponent : moduleComponents) {
                if (!parent.searchCheck(moduleComponent.getModule().getName())) {
                    moduleComponent.mouseClicked(mouseX, mouseY, button);
                }
            }
        }
    }

    public void mouseReleased(double mouseX, double mouseY, int button) {
        for (ModuleComponent moduleComponent : moduleComponents) {
            if (!parent.searchCheck(moduleComponent.getModule().getName())) {
                moduleComponent.mouseReleased(mouseX, mouseY, button);
            }
        }
    }

    public void mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (verticalAmount != 0.0 && HoverUtil.isHovered(mouseX, mouseY, x, y, width, height)) {
            scroll += (float) Math.signum(verticalAmount) * MODULE_SCROLL_STEP;
            clampScroll();
        }
    }

    public boolean hasActiveBinding() {
        for (ModuleComponent moduleComponent : moduleComponents) {
            if (moduleComponent.isBinding()) {
                return true;
            }
            if (moduleComponent.isOpen()) {
                for (Component component : moduleComponent.getComponents()) {
                    if (component instanceof BindComponent bc && bc.isBinding()) {
                        return true;
                    }
                    if (component instanceof TextComponent tc && tc.isFocused()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        boolean wasBinding = hasActiveBinding();
        for (ModuleComponent moduleComponent : moduleComponents) {
            moduleComponent.keyPressed(keyCode, scanCode, modifiers);
        }
        return wasBinding;
    }

    public void charTyped(char chr, int modifiers) {
        for (ModuleComponent moduleComponent : moduleComponents) {
            moduleComponent.charTyped(chr, modifiers);
        }
    }

}
