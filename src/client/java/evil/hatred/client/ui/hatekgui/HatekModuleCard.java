package evil.hatred.client.ui.hatekgui;

import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.system.backend.KeyStorage;
import evil.hatred.api.utils.clickgui.render.msdf.Fonts;
import evil.hatred.api.utils.clickgui.render.msdf.MsdfFont;
import evil.hatred.api.utils.clickgui.render.renderers.DrawUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class HatekModuleCard {
    private final Module module;
    private final List<HatekSettingComponent> settings = new ArrayList<>();
    private final HatekStyle.Anim expandAnimation = new HatekStyle.Anim(0.0F, 13.0F);
    private final HatekStyle.Anim toggleAnimation = new HatekStyle.Anim(0.0F, 16.0F);
    private final HatekStyle.Anim hoverAnimation = new HatekStyle.Anim(0.0F, 16.0F);
    private boolean expanded;
    private boolean binding;
    private float x;
    private float y;
    private float height = HatekStyle.COLLAPSED_H;

    HatekModuleCard(Module module) {
        this.module = module;
        module.getSettings().forEach(setting -> settings.add(new HatekSettingComponent(setting)));
        toggleAnimation.snap(module.isEnabled() ? 1.0F : 0.0F);
    }

    Module module() {
        return module;
    }

    float height(float delta) {
        expandAnimation.to(expanded && !settings.isEmpty());
        float progress = ease(expandAnimation.update(delta));
        height = HatekStyle.COLLAPSED_H + (expandedHeight() - HatekStyle.COLLAPSED_H) * progress;
        return height;
    }

    private float expandedHeight() {
        float result = HatekStyle.HEADER_H;
        for (HatekSettingComponent setting : settings) {
            result += setting.measureHeight();
        }
        return result + HatekStyle.CARD_BOTTOM_PAD;
    }

    void render(DrawContext context, float x, float y, double mouseX, double mouseY,
                float delta, float alpha, int accent) {
        this.x = x;
        this.y = y;
        height(delta);
        MatrixStack matrices = context.getMatrices();

        hoverAnimation.to(HatekStyle.hovered(mouseX, mouseY, x, y, HatekStyle.CARD_W, height));
        float hover = hoverAnimation.update(delta);
        round(matrices, x, y, HatekStyle.CARD_W, height, HatekStyle.CARD_R,
                HatekStyle.lerp(HatekStyle.CARD_BG, HatekStyle.CARD_BG_HOVER, hover), alpha);

        renderHeader(context, mouseX, mouseY, delta, alpha, accent);

        float expansion = expandAnimation.get();
        if (expansion <= 0.01F) {
            return;
        }
        float settingY = y + HatekStyle.HEADER_H;
        float settingsAlpha = alpha * HatekStyle.clamp((expansion - 0.12F) / 0.70F, 0.0F, 1.0F);
        for (HatekSettingComponent setting : settings) {
            if (!setting.isVisible()) {
                continue;
            }
            setting.render(context, x + HatekStyle.ROW_X, settingY, mouseX, mouseY, settingsAlpha, accent, delta);
            settingY += setting.measureHeight();
        }
    }

    private void renderHeader(DrawContext context, double mouseX, double mouseY,
                              float delta, float alpha, int accent) {
        MatrixStack matrices = context.getMatrices();
        String icon = switch (module.getCategory()) {
            case COMBAT -> "\uE000";
            case MOVEMENT -> "\uE001";
            case RENDER -> "c";
            case PLAYER -> "d";
            case OTHER -> "e";
        };
        var iconFont = switch (module.getCategory()) {
            case COMBAT, MOVEMENT -> HatekFonts.generalIcons();
            case RENDER, PLAYER -> HatekFonts.categoryIcons();
            case OTHER -> HatekFonts.mincedIcons();
        };
        float iconSize = module.getCategory() == Category.OTHER ? 12.0F : 15.6F;
        iconFont.draw(context, icon, x + 12.0F,
                iconFont.centeredBaseline(icon, iconSize, y + 22.5F), iconSize,
                HatekStyle.withAlpha(accent, alpha));
        drawInterfaceText(context, module.getName(), x + 35.0F, y + 22.5F,
                HatekStyle.WHITE, 16.8F, alpha);

        float badgeX = x + 190.0F;
        float badgeY = y + 13.0F;
        boolean badgeHover = HatekStyle.hovered(mouseX, mouseY, badgeX, badgeY, 33.0F, 18.0F);
        round(matrices, badgeX, badgeY, 33.0F, 18.0F, 7.0F,
                binding ? HatekStyle.withAlpha(accent, 0.65F) : (badgeHover ? HatekStyle.WHITE_08 : HatekStyle.WHITE_04), alpha);
        String bind = binding && System.currentTimeMillis() % 700L > 350L ? "..." : bindLabel();
        drawInterfaceText(context, bind, badgeX + 7.0F, badgeY + 9.0F,
                binding ? HatekStyle.PANEL : HatekStyle.WHITE_45, 9.5F, alpha);
        var keyboard = HatekFonts.keyboard();
        keyboard.draw(context, "k", badgeX + 20.0F,
                keyboard.centeredBaseline("k", 8.0F, badgeY + 9.0F), 8.0F,
                HatekStyle.withAlpha(binding ? HatekStyle.PANEL : HatekStyle.WHITE_45, alpha));

        toggleAnimation.to(module.isEnabled());
        float enabled = ease(toggleAnimation.update(delta));
        float toggleX = x + 234.0F;
        float toggleY = y + 12.0F;
        round(matrices, toggleX, toggleY, 27.0F, 19.0F, 9.5F,
                HatekStyle.lerp(HatekStyle.TRACK_BG, accent, enabled), alpha);
        float knobX = toggleX + 3.0F + 8.0F * enabled;
        round(matrices, knobX, toggleY + 3.0F, 13.0F, 13.0F, 6.5F, HatekStyle.WHITE, alpha);
    }

    boolean mouseClicked(double mouseX, double mouseY, int button, Screen parent) {
        if (!HatekStyle.hovered(mouseX, mouseY, x, y, HatekStyle.CARD_W, height)) {
            return false;
        }

        if (HatekStyle.hovered(mouseX, mouseY, x + 234.0F, y + 12.0F, 27.0F, 19.0F) && button == 0) {
            module.toggle();
            return true;
        }
        if (HatekStyle.hovered(mouseX, mouseY, x + 190.0F, y + 13.0F, 33.0F, 18.0F)) {
            if (button == 0) {
                binding = true;
            } else if (button == 1) {
                module.setBind(-999);
            }
            return true;
        }
        if (button == 1 && HatekStyle.hovered(mouseX, mouseY, x, y, HatekStyle.CARD_W, HatekStyle.COLLAPSED_H)) {
            if (parent instanceof HatekClickGuiScreen screen) {
                if (hasSettings()) {
                    screen.openDrawer(module);
                }
                return true;
            }
        }
        if (button == 0 && HatekStyle.hovered(mouseX, mouseY, x, y, HatekStyle.CARD_W, HatekStyle.COLLAPSED_H)) {
            module.toggle();
            return true;
        }
        return true;
    }

    private boolean hasSettings() {
        return module.getSettings().stream().anyMatch(evil.hatred.api.module.setting.Setting::isVisible);
    }

    void mouseReleased() {
        settings.forEach(HatekSettingComponent::mouseReleased);
    }

    boolean keyPressed(int keyCode) {
        if (binding) {
            module.setBind(keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_DELETE ? -999 : keyCode);
            binding = false;
            return true;
        }
        for (HatekSettingComponent setting : settings) {
            if (setting.keyPressed(keyCode)) {
                return true;
            }
        }
        return false;
    }

    boolean charTyped(char chr) {
        for (HatekSettingComponent setting : settings) {
            if (setting.charTyped(chr)) {
                return true;
            }
        }
        return false;
    }

    boolean capturesInput() {
        if (binding) {
            return true;
        }
        return settings.stream().anyMatch(HatekSettingComponent::capturesInput);
    }

    private String bindLabel() {
        String label = KeyStorage.getBind(module.getBind());
        if (label.equalsIgnoreCase("None")) {
            return "-";
        }
        return label.length() > 3 ? label.substring(0, 3).toUpperCase(Locale.ROOT) : label.toUpperCase(Locale.ROOT);
    }

    private static float ease(float value) {
        value = HatekStyle.clamp(value, 0.0F, 1.0F);
        return value * value * (3.0F - 2.0F * value);
    }

    private static void round(MatrixStack matrices, float x, float y, float width, float height,
                              float radius, int color, float alpha) {
        DrawUtil.drawRound(matrices, x, y, width, height, radius, HatekStyle.withAlpha(color, alpha));
    }

    private static void drawInterfaceText(DrawContext context, String value, float x, float centerY,
                                          int color, float size, float alpha) {
        var font = HatekFonts.text();
        font.draw(context, value, x, font.centeredBaseline(value, size, centerY), size,
                HatekStyle.withAlpha(color, alpha));
    }

}
