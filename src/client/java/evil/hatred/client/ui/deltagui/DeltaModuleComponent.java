package evil.hatred.client.ui.deltagui;

import evil.hatred.api.module.Module;
import evil.hatred.api.module.setting.Setting;
import evil.hatred.api.system.backend.KeyStorage;
import evil.hatred.api.utils.clickgui.cursor.CursorManager;
import evil.hatred.api.utils.clickgui.render.helper.HoverUtil;
import evil.hatred.api.utils.clickgui.render.math.Animation;
import evil.hatred.api.utils.clickgui.render.math.Easing;
import evil.hatred.api.utils.clickgui.render.math.Scissor;
import evil.hatred.api.utils.clickgui.render.msdf.Fonts;
import evil.hatred.api.utils.clickgui.render.providers.ColorProvider;
import evil.hatred.api.utils.clickgui.render.renderers.DrawUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public final class DeltaModuleComponent {
    private static final float BASE_HEIGHT = 16.0f;

    private final Module module;
    private final List<DeltaSettingComponent> components = new ArrayList<>();
    private final Animation openAnimation = new Animation(Easing.CIRC_IN, 260);
    private final Animation hoverAnimation = new Animation(Easing.CIRC_IN, 220);
    private final Animation enabledAnimation = new Animation(Easing.CIRC_IN, 260);
    private final Animation bindAnimation = new Animation(Easing.CIRC_IN, 220);

    private float x;
    private float y;
    private float width;
    private float height = BASE_HEIGHT;
    private boolean open;
    private boolean hovered;
    private boolean binding;

    DeltaModuleComponent(Module module) {
        this.module = module;
        for (Setting<?> setting : module.getSettings()) {
            components.add(new DeltaSettingComponent(setting));
        }
    }

    void setBounds(float x, float y, float width) {
        this.x = x;
        this.y = y;
        this.width = width;
    }

    void render(DrawContext context, int mouseX, int mouseY, float delta, float clipTop, float clipBottom) {
        MatrixStack matrices = context.getMatrices();
        hovered = mouseY >= clipTop && mouseY <= clipBottom && HoverUtil.isHovered(mouseX, mouseY, x, y, width, BASE_HEIGHT);
        if (hovered) {
            CursorManager.requestHand();
        }

        openAnimation.run(open);
        hoverAnimation.run(hovered);
        enabledAnimation.run(module.isEnabled());
        bindAnimation.run(module.hasBind() || binding);

        float settingsHeight = 0.0f;
        if (!components.isEmpty()) {
            for (DeltaSettingComponent component : components) {
                component.tickVisibility();
                float visible = MathHelper.clamp(component.getVisibleValue(), 0.0f, 1.0f);
                if (component.isVisible()) {
                    settingsHeight += (component.getHeight() + 4.0f) * visible;
                }
            }
        }
        float extend = openAnimation.getValue();
        height = BASE_HEIGHT + settingsHeight * extend;

        if (y + height <= clipTop || y >= clipBottom) {
            return;
        }

        float enabled = enabledAnimation.getValue();
        float hover = hoverAnimation.getValue();
        float fade = (float) Math.pow(DeltaPanel.expoOut(MathHelper.clamp((clipBottom - y) / BASE_HEIGHT, 0.0f, 1.0f)), 1.0d);
        float center = y + BASE_HEIGHT / 2.0f;

        DeltaDraw.round(matrices, x, y, width, height, 4.0f,
                DeltaPanel.applyAlpha(DeltaPanel.PRIMARY, 0.039215688f * enabled * fade));
        DeltaDraw.round(matrices, x, y, width, height, 4.0f,
                DeltaPanel.applyAlpha(ColorProvider.rgba(255, 255, 255, 255), 0.023529412f * hover * fade));
        DeltaDraw.round(matrices, x, y, width, height, 4.0f, 0.5f,
                DeltaPanel.applyAlpha(DeltaPanel.OUTLINE_SMALL, 0.019607844f * enabled * fade));

        if (binding) {
            renderBindingText(matrices, center, fade);
        } else {
            renderHeader(matrices, center, enabled, fade);
        }

        if (extend > 0.0f && !components.isEmpty()) {
            renderSettings(context, mouseX, mouseY, delta, clipTop, clipBottom, extend);
        }
    }

    private void renderBindingText(MatrixStack matrices, float center, float fade) {
        String text = "Press a key...";
        float textWidth = DeltaFonts.width(Fonts.DELTA_ONEST.get(), text, 7.25f);
        DeltaFonts.draw(matrices, Fonts.DELTA_ONEST.get(), text, x + (width - textWidth) / 2.0f,
                DeltaFonts.centeredY(Fonts.DELTA_ONEST.get(), text, 7.25f, center) - 0.5f,
                7.25f, DeltaPanel.applyAlpha(DeltaPanel.TEXT, fade));
    }

    private void renderHeader(MatrixStack matrices, float center, float enabled, float fade) {
        DeltaFonts.draw(matrices, Fonts.DELTA_ONEST.get(), module.getName(), x + 4.0f,
                DeltaFonts.centeredY(Fonts.DELTA_ONEST.get(), module.getName(), 7.25f, center) - 0.5f,
                7.25f, DeltaPanel.applyAlpha(DeltaPanel.TEXT, fade));

        float bind = bindAnimation.getValue();
        if (bind > 0.0f) {
            String bindText = binding ? "?" : KeyStorage.getBind(module.getBind());
            float iconWidth = DeltaFonts.width(Fonts.DELTA_ICONS.get(), "C", 6.0f);
            float boxWidth = 4.0f + iconWidth + 2.5f + DeltaFonts.width(Fonts.DELTA_ONEST.get(), bindText, 6.0f) + 4.0f;
            float boxX = x + 4.0f + DeltaFonts.width(Fonts.DELTA_ONEST.get(), module.getName(), 7.25f) + 4.0f;
            float boxY = center - 4.5f;
            DeltaDraw.round(matrices, boxX, boxY, boxWidth, 9.0f, 2.0f,
                    DeltaPanel.applyAlpha(DeltaPanel.PRIMARY, 0.15686275f * bind * fade));
            DeltaDraw.round(matrices, boxX, boxY, boxWidth, 9.0f, 2.0f, 0.5f,
                    DeltaPanel.applyAlpha(DeltaPanel.OUTLINE_MEDIUM, 0.039215688f * bind * fade));
            DeltaFonts.draw(matrices, Fonts.DELTA_ICONS.get(), "C", boxX + 4.0f,
                    DeltaFonts.centeredY(Fonts.DELTA_ICONS.get(), "C", 6.0f, center),
                    6.0f, DeltaPanel.applyAlpha(DeltaPanel.TEXT, bind * fade));
            DeltaFonts.draw(matrices, Fonts.DELTA_ONEST.get(), bindText, boxX + 4.0f + iconWidth + 2.5f,
                    DeltaFonts.centeredY(Fonts.DELTA_ONEST.get(), bindText, 6.0f, center),
                    6.0f, DeltaPanel.applyAlpha(DeltaPanel.TEXT, bind * fade));
        }

        if (!components.isEmpty()) {
            float dotsWidth = DeltaFonts.width(Fonts.DELTA_ONEST.get(), "...", 10.0f);
            float dotsX = (x + width - 4.0f - dotsWidth) - (enabled > 0.0f ? 18.0f : 0.0f);
            DeltaFonts.draw(matrices, Fonts.DELTA_ONEST.get(), "...", dotsX,
                    DeltaFonts.centeredY(Fonts.DELTA_ONEST.get(), "...", 10.0f, center),
                    10.0f, DeltaPanel.applyAlpha(DeltaPanel.TEXT_DISABLED, fade));
        }

        if (enabled > 0.0f) {
            float toggleX = x + width - 4.0f - 14.0f;
            float toggleY = center - 4.25f;
            DeltaDraw.round(matrices, toggleX, toggleY, 14.0f, 8.5f, 3.25f,
                    DeltaPanel.applyAlpha(DeltaPanel.PRIMARY, 0.49019608f * enabled * fade));
            DeltaDraw.round(matrices, toggleX, toggleY, 14.0f, 8.5f, 3.25f, 0.3f,
                    DeltaPanel.applyAlpha(DeltaPanel.OUTLINE_SMALL, 0.019607844f * enabled * fade));
            int knob = ColorProvider.interpolateColor(ColorProvider.rgba(150, 150, 155, 255), DeltaPanel.TEXT, enabled);
            DeltaDraw.round(matrices, toggleX + 1.5f + 5.5f * enabled, toggleY + 1.5f, 5.5f, 5.5f, 1.75f,
                    DeltaPanel.applyAlpha(knob, enabled * fade));
        }
    }

    private void renderSettings(DrawContext context, int mouseX, int mouseY, float delta, float clipTop, float clipBottom, float extend) {
        float clipY = Math.max(y + BASE_HEIGHT, clipTop);
        float clipHeight = Math.max(0.0f, Math.min(y + height, clipBottom) - clipY);
        float baseY = y + BASE_HEIGHT - 4.0f * (1.0f - extend);
        float offset = 0.0f;

        Scissor.push();
        Scissor.setFromComponentCoordinates(x, clipY, width, clipHeight);

        for (DeltaSettingComponent component : components) {
            float visible = MathHelper.clamp(component.getVisibleValue(), 0.0f, 1.0f);
            if (!component.isVisible() && visible <= 0.0f) {
                continue;
            }

            float targetY = baseY + offset - 4.0f * (1.0f - visible);
            float currentY = baseY + (targetY - baseY) * extend;
            component.setBounds(x + 4.5f, currentY, width - 8.0f);
            component.render(context, mouseX, mouseY, delta, extend * visible);
            offset += (component.getHeight() + 4.0f) * visible;
        }

        Scissor.unset();
        Scissor.pop();
    }

    void renderPopups(DrawContext context, int mouseX, int mouseY, float delta) {
    }

    void mouseClicked(double mouseX, double mouseY, int button) {
        if (binding) {
            if (button == 2 && HoverUtil.isHovered(mouseX, mouseY, x, y, width, BASE_HEIGHT)) {
                binding = false;
                return;
            }
            module.setBind(KeyStorage.mouseButtonToBind(button));
            binding = false;
            return;
        }

        if (HoverUtil.isHovered(mouseX, mouseY, x, y, width, BASE_HEIGHT)) {
            if (button == 0) {
                module.setEnabled(!module.isEnabled());
            } else if (button == 1 && !components.isEmpty()) {
                open = !open;
            } else if (button == 2) {
                binding = true;
            }
            return;
        }

        if (open) {
            for (DeltaSettingComponent component : components) {
                if (component.isVisible() && component.getVisibleValue() > 0.5f) {
                    component.mouseClicked(mouseX, mouseY, button);
                }
            }
        }
    }

    void mouseReleased(double mouseX, double mouseY, int button) {
        if (!open) {
            return;
        }
        for (DeltaSettingComponent component : components) {
            component.mouseReleased(mouseX, mouseY, button);
        }
    }

    boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (binding) {
            module.setBind(keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_DELETE ? -999 : keyCode);
            binding = false;
            return true;
        }

        if (open) {
            for (DeltaSettingComponent component : components) {
                if (component.keyPressed(keyCode, scanCode, modifiers)) {
                    return true;
                }
            }
        }
        return false;
    }

    boolean charTyped(char chr, int modifiers) {
        if (open) {
            for (DeltaSettingComponent component : components) {
                component.charTyped(chr, modifiers);
            }
        }
        return false;
    }

    void setOpen(boolean open) {
        this.open = open;
    }

    void setBinding(boolean binding) {
        this.binding = binding;
    }

    void resetBindings() {
        this.binding = false;
        for (DeltaSettingComponent component : components) {
            component.setBinding(false);
            component.setFocused(false);
        }
    }

    Module getModule() {
        return module;
    }

    float getHeight() {
        return height;
    }

    boolean isHovered() {
        return hovered;
    }
}
