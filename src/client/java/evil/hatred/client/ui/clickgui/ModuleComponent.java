package evil.hatred.client.ui.clickgui;

import lombok.Getter;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.setting.*;
import evil.hatred.client.ui.clickgui.component.Component;
import evil.hatred.client.ui.clickgui.component.impl.*;
import evil.hatred.api.utils.clickgui.cursor.CursorManager;
import evil.hatred.api.utils.clickgui.render.helper.HoverUtil;
import evil.hatred.api.utils.clickgui.render.math.Animation;
import evil.hatred.api.utils.clickgui.render.math.Easing;
import evil.hatred.api.utils.clickgui.render.msdf.Fonts;
import evil.hatred.api.utils.clickgui.render.providers.ColorProvider;
import evil.hatred.api.utils.clickgui.render.renderers.DrawUtil;

import java.util.ArrayList;
import java.util.List;

@Getter
public class ModuleComponent extends Component {
    private final Module module;
    private final Panel panel;

    private final Animation animation = new Animation(Easing.QUINTIC_OUT, 320);
    private final Animation hoverAnim = new Animation(Easing.QUINTIC_OUT, 300);
    private final Animation enabledAnim = new Animation(Easing.QUINTIC_OUT, 400);

    public boolean open;
    private boolean isHovered;
    private boolean binding;

    private final List<Component> components = new ArrayList<>();

    public ModuleComponent(Module module, Panel panel) {
        this.module = module;
        this.panel = panel;
        for (Setting setting : module.getSettings()) {
            switch (setting) {
                case BooleanSetting option -> components.add(new BooleanComponent(option));
                case ModeSetting option -> components.add(new ModeComponent(option));
                case MultiBooleanSetting option -> components.add(new ModeListComponent(option));
                case RangeSetting option -> components.add(new RangeSliderComponent(option));
                case SliderSetting option -> components.add(new SliderComponent(option));
                case BindSetting option -> components.add(new BindComponent(option));
                case ColorSetting option -> components.add(new ColorPickerComponent(option));
                case RunSetting option -> components.add(new RunComponent(option));
                case StringSetting option -> components.add(new TextComponent(option));
                default -> {
                }
            }
        }

        if (module.getName().equals("Themes")) {
            components.add(new ThemeActionComponent(this));
        }
    }

    public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        isHovered = HoverUtil.isHovered(mouseX, mouseY, x, y, width, 19);

        hoverAnim.run(isHovered);
        animation.run(open);
        enabledAnim.run(module.isEnabled());

        if (HoverUtil.isHovered(mouseX, mouseY, x, y, width, 19)) CursorManager.requestHand();

        float alpha = Math.max(Math.min(panel.getAnimationAlpha().getValue(), 1), 0);

        int textColor = ColorProvider.interpolateColor(
                ColorProvider.setAlpha(ColorProvider.getColorInactiveText(), (int)(255 * alpha)),
                ColorProvider.setAlpha(ColorProvider.getColorText(), (int)(255 * alpha)),
                enabledAnim.getValue()
        );

        float currentHeight = 19f + ((height - 19f) * animation.getValue());

        DrawUtil.drawRound(x, y, width, currentHeight - 0.5f, 3f,
                ColorProvider.setAlpha(ColorProvider.getColorMain(), (int)(70 * alpha)));

        float enabledProgress = Math.max(0f, Math.min(1f, enabledAnim.getValue()));
        if (enabledProgress > 0.01f) {
            int accentAlpha = (int)(50 * alpha * enabledProgress);
            DrawUtil.drawRound(x, y, width, currentHeight - 0.5f, 3f,
                    ColorProvider.setAlpha(ColorProvider.getThemeColor(), accentAlpha),
                    ColorProvider.setAlpha(ColorProvider.getThemeColor(), accentAlpha),
                    ColorProvider.setAlpha(ColorProvider.getThemeColorTwo(), accentAlpha),
                    ColorProvider.setAlpha(ColorProvider.getThemeColorTwo(), accentAlpha));
        }

        if (binding) {
            String bindText = "Press a key...";
            DrawUtil.drawText(Fonts.SFREGULAR.get(), bindText, x + width / 2f - DrawUtil.textWidth(Fonts.SFREGULAR.get(), bindText, 7.5f) / 2f, y + 5.75f, ColorProvider.rgba(255, 255, 255, (int)(255 * alpha)), 7.5f);
        } else {
            DrawUtil.drawText(Fonts.SFREGULAR.get(), module.getName(), x + 4.5f, y + 5.25f, textColor, 7.5f);

            if (!components.isEmpty()) {
                DrawUtil.drawText(Fonts.DIVINE.get(), "h", x + width - 12, y + 5.75f, textColor, 7.5f);
            }
        }

        if (animation.getValue() > 0.01f) {
            float compY = y + 17.5f;
            float panelTop = panel.getY() + 20;
            float panelBottom = panel.getY() + panel.getHeight() - 4;
            float settingsY = y + 19;
            float settingsBottom = y + currentHeight;

            float intersectY = Math.max(settingsY, panelTop);
            float intersectBottom = Math.min(settingsBottom, panelBottom);
            float intersectHeight = Math.max(0, intersectBottom - intersectY);

            float darkHeight = currentHeight - 19f;
            if (darkHeight > 0) {
                DrawUtil.drawRound(x + 1f, y + 19, width - 2f, darkHeight, 0f, ColorProvider.rgba(0, 0, 0, (int)(30 * alpha * animation.getValue())));
            }

            for (Component component : components) {
                component.getAlphaAnim().setValue(Math.min(panel.getAnimationAlpha().getValue(), 1));
                component.getAlphaAnimSetting().run(component.isVisible());

                float visibleProgress = MathHelper.clamp(component.getAlphaAnimSetting().getValue(), 0f, 1f);
                if (component.isVisible() || visibleProgress > 0) {
                    component.setX(x);
                    component.setY(compY);
                    component.setWidth(width - 4);

                    evil.hatred.api.utils.clickgui.render.math.Scissor.push();
                    evil.hatred.api.utils.clickgui.render.math.Scissor.setFromComponentCoordinates(x, intersectY, width, intersectHeight);

                    component.render(matrixStack, mouseX, mouseY, partialTicks);

                    evil.hatred.api.utils.clickgui.render.math.Scissor.unset();
                    evil.hatred.api.utils.clickgui.render.math.Scissor.pop();

                    compY += component.getHeight() * visibleProgress;
                }
            }
        }
    }

    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (binding) {
            if (button == 2 && isHovered(mouseX, mouseY, 19)) {
                binding = false;
                return;
            }
            module.setBind(evil.hatred.api.system.backend.KeyStorage.mouseButtonToBind(button));
            binding = false;
            return;
        }

        if (isHovered(mouseX, mouseY, 19)) {
            if (button == 0) module.setEnabled(!module.isEnabled());
            if (button == 1 && !components.isEmpty()) open = !open;
            if (button == 2) {
                panel.getParent().resetAllBindings();
                binding = true;
            }
        }

        if (open) {
            for (Component component : components) {
                if (component.isVisible() && component.getAlphaAnimSetting().getValue() > 0.5f) {
                    component.mouseClicked(mouseX, mouseY, button);
                }
            }
        }
    }

    public void mouseReleased(double mouseX, double mouseY, int button) {
        if (open) {
            for (Component component : components) {
                component.mouseReleased(mouseX, mouseY, button);
            }
        }
    }

    public void keyPressed(int keyCode, int scanCode, int modifiers) {
        if (binding) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_DELETE) {
                module.setBind(-999);
            } else {
                module.setBind(keyCode);
            }
            binding = false;
            return;
        }

        if (open) {
            for (Component component : components) {
                component.keyPressed(keyCode, scanCode, modifiers);
            }
        }
    }

    public void charTyped(char chr, int modifiers) {
        if (open) {
            for (Component component : components) {
                component.charTyped(chr, modifiers);
            }
        }
    }

    public void setBinding(boolean binding) {
        this.binding = binding;
    }

    public void resetBindings() {
        this.binding = false;
        for (Component component : components) {
            if (component instanceof BindComponent bc) {
                bc.setBinding(false);
            } else if (component instanceof TextComponent tc) {
                tc.setFocused(false);
            }
        }
    }

    private boolean isHovered(double mouseX, double mouseY, float heightCheck) {
        return HoverUtil.isHovered(mouseX, mouseY, x, y, width, heightCheck);
    }

    public static class ThemeActionComponent extends Component {
        private final ModuleComponent parent;
        private final Animation hoverAnim = new Animation(Easing.QUINTIC_OUT, 300);

        public ThemeActionComponent(ModuleComponent parent) {
            this.parent = parent;
        }

        @Override
        public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
            float btnX = x + 2f;
            float btnY = y + 1f;
            float btnW = width - 4f;
            float btnH = 14f;

            boolean isHovered = HoverUtil.isHovered(mouseX, mouseY, btnX, btnY, btnW, btnH);
            hoverAnim.run(isHovered);
            if (isHovered) CursorManager.requestHand();

            float alpha = (float) getAlphaAnim().getValue();

            int outlineAlpha = (int) ((25 + (40 * hoverAnim.getValue())) * alpha);
            int outlineColor = ColorProvider.rgba(255, 255, 255, outlineAlpha);
            int innerColor = ColorProvider.rgba(44, 44, 44, (int)(140 * alpha));

            DrawUtil.drawRound(btnX - 0.5f, btnY - 0.5f, btnW + 1f, btnH + 0.5f, 3.5f, outlineColor);
            DrawUtil.drawRoundBlur(btnX, btnY, btnW, btnH - 0.5f, 3f, innerColor, 20f);

            int textColor = ColorProvider.rgba(255, 255, 255, (int)(255 * alpha));
            DrawUtil.drawText(Fonts.SFREGULAR.get(), "Open theme manager", btnX + 3.5f, btnY + 3.25f, textColor, 7.35f);
        }

        @Override
        public void mouseClicked(double mouseX, double mouseY, int button) {
            float btnX = x + 2f;
            float btnY = y + 1f;
            float btnW = width - 4f;
            float btnH = 14f;

            if (HoverUtil.isHovered(mouseX, mouseY, btnX, btnY, btnW, btnH) && button == 0) {
                ThemeManagerWindow tm = parent.getPanel().getParent().getThemeManager();
                tm.setOpen(!tm.isOpen());
            }
        }

        @Override
        public void mouseReleased(double mouseX, double mouseY, int button) {}

        @Override
        public void keyPressed(int keyCode, int scanCode, int modifiers) {}

        @Override
        public float getHeight() {
            return 16f;
        }

        @Override
        public boolean isVisible() {
            return true;
        }
    }
}
