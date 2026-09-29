package evil.hatred.client.ui.hatekgui;

import evil.hatred.api.module.setting.BindSetting;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.ColorSetting;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.MultiBooleanSetting;
import evil.hatred.api.module.setting.RunSetting;
import evil.hatred.api.module.setting.Setting;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.api.module.setting.StringSetting;
import evil.hatred.api.system.backend.KeyStorage;
import evil.hatred.api.utils.clickgui.render.renderers.DrawUtil;
import evil.hatred.client.ui.clickgui.ColorPickerWindow;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import org.lwjgl.glfw.GLFW;

import java.awt.Color;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class HatekSettingComponent {
    private static final float FONT = 14.0F;
    private static final float VALUE_FONT = 13.0F;
    private static final float CHIP_FONT = 13.5F;
    private static final float ROW_W = HatekStyle.DRAWER_ROW_W;
    private static final float GAP = 5.0F;

    private final Setting<?> setting;
    private float x;
    private float y;
    private float height;
    private boolean dragging;
    private boolean binding;
    private boolean focused;
    private DrawContext drawContext;

    // Animation states
    private final HatekStyle.Anim toggleAnim = new HatekStyle.Anim(0.0F, 18.0F);
    private final HatekStyle.Anim hoverAnim = new HatekStyle.Anim(0.0F, 16.0F);
    private final HatekStyle.Anim sliderAnim = new HatekStyle.Anim(0.0F, 22.0F);
    private final HatekStyle.Anim thumbHoverAnim = new HatekStyle.Anim(0.0F, 18.0F);
    private final Map<String, HatekStyle.Anim> chipAnims = new HashMap<>();
    private final Map<String, HatekStyle.Anim> chipHoverAnims = new HashMap<>();

    HatekSettingComponent(Setting<?> setting) {
        this.setting = setting;
        if (setting instanceof BooleanSetting b) {
            toggleAnim.snap(Boolean.TRUE.equals(b.getValue()) ? 1.0F : 0.0F);
        } else if (setting instanceof SliderSetting s) {
            float progress = HatekStyle.clamp((s.getValue() - s.getMin()) / (s.getMax() - s.getMin()), 0.0F, 1.0F);
            sliderAnim.snap(progress);
        }
    }

    boolean isVisible() {
        return setting.isVisible();
    }

    float measureHeight() {
        if (!setting.isVisible()) {
            return 0.0F;
        }
        if (setting instanceof SliderSetting) {
            return 56.0F + GAP;
        }
        if (setting instanceof ModeSetting mode) {
            return chipsHeight(mode.getModes()) + GAP;
        }
        if (setting instanceof MultiBooleanSetting multi) {
            return chipsHeight(multi.getValue().stream().map(BooleanSetting::getName).toList()) + GAP;
        }
        if (setting instanceof RunSetting) {
            return 38.0F + GAP;
        }
        return 40.0F + GAP;
    }

    void render(DrawContext context, float x, float y, double mouseX, double mouseY, float alpha, int accent) {
        render(context, x, y, mouseX, mouseY, alpha, accent, 0.016F);
    }

    void render(DrawContext context, float x, float y, double mouseX, double mouseY, float alpha, int accent, float delta) {
        this.drawContext = context;
        this.x = x;
        this.y = y;
        this.height = measureHeight();
        if (!isVisible()) {
            return;
        }

        boolean isHovered = HatekStyle.hovered(mouseX, mouseY, x, y, ROW_W, height - GAP);
        hoverAnim.to(isHovered);
        float hot = hoverAnim.update(delta);

        if (setting instanceof BooleanSetting option) {
            renderBoolean(context.getMatrices(), option, mouseX, mouseY, alpha, accent, delta, hot);
        } else if (setting instanceof SliderSetting option) {
            renderSlider(context.getMatrices(), option, mouseX, mouseY, alpha, accent, delta, hot);
        } else if (setting instanceof ModeSetting option) {
            renderMode(context.getMatrices(), option, mouseX, mouseY, alpha, accent, delta, hot);
        } else if (setting instanceof MultiBooleanSetting option) {
            renderMulti(context.getMatrices(), option, mouseX, mouseY, alpha, accent, delta, hot);
        } else if (setting instanceof ColorSetting option) {
            renderColor(context.getMatrices(), option, alpha, hot);
        } else if (setting instanceof BindSetting option) {
            renderBind(context.getMatrices(), option, alpha, accent, hot);
        } else if (setting instanceof StringSetting option) {
            renderString(context.getMatrices(), option, alpha, accent, hot);
        } else if (setting instanceof RunSetting) {
            renderButton(context.getMatrices(), alpha, accent, hot);
        } else {
            row(context.getMatrices(), alpha, hot);
            text(context.getMatrices(), setting.getName(), x + 10.0F, y + 11.0F, HatekStyle.WHITE_45, FONT, alpha);
        }
    }

    private void renderBoolean(MatrixStack matrices, BooleanSetting option, double mouseX, double mouseY,
                               float alpha, int accent, float delta, float hot) {
        row(matrices, alpha, hot);
        text(matrices, option.getName(), x + 10.0F, y + 11.0F, HatekStyle.WHITE, FONT, alpha);

        boolean enabled = Boolean.TRUE.equals(option.getValue());
        toggleAnim.to(enabled);
        float toggle = toggleAnim.update(delta);

        float boxSize = 22.0F;
        float boxX = x + ROW_W - boxSize - 10.0F;
        float boxY = y + 9.0F;

        int boxBg = HatekStyle.lerp(0xFF161622, accent, toggle);
        if (HatekStyle.hovered(mouseX, mouseY, boxX - 2.0F, boxY - 2.0F, boxSize + 4.0F, boxSize + 4.0F)) {
            boxBg = HatekStyle.lerp(boxBg, HatekStyle.WHITE, 0.12F);
        }

        round(matrices, boxX, boxY, boxSize, boxSize, 6.0F, boxBg, alpha);

        if (toggle < 0.99F) {
            round(matrices, boxX, boxY, boxSize, 1.0F, 0.5F, HatekStyle.WHITE_08, alpha * (1.0F - toggle));
        }

        if (toggle > 0.02F) {
            float pop = (float) Math.sin(toggle * Math.PI * 0.5);
            matrices.push();
            matrices.translate(boxX + boxSize * 0.5F, boxY + boxSize * 0.5F, 0.0F);
            matrices.scale(pop, pop, 1.0F);
            matrices.translate(-boxX - boxSize * 0.5F, -boxY - boxSize * 0.5F, 0.0F);

            var font = HatekFonts.text();
            float tickSize = 14.0F;
            String tick = "\u2713";
            float tw = width(tick, tickSize);
            float tx = boxX + (boxSize - tw) * 0.5F;
            float ty = font.centeredBaseline(tick, tickSize, boxY + boxSize * 0.5F);
            font.draw(drawContext, tick, tx, ty, tickSize, HatekStyle.withAlpha(HatekStyle.PANEL, alpha * toggle));
            matrices.pop();
        }
    }

    private void renderSlider(MatrixStack matrices, SliderSetting option, double mouseX, double mouseY,
                             float alpha, int accent, float delta, float hot) {
        row(matrices, alpha, hot);
        if (dragging) {
            updateSlider(option, mouseX);
        }

        float progress = HatekStyle.clamp((option.getValue() - option.getMin()) / (option.getMax() - option.getMin()), 0.0F, 1.0F);
        sliderAnim.to(progress);
        float visualProgress = sliderAnim.update(delta);

        text(matrices, option.getName(), x + 10.0F, y + 9.0F, HatekStyle.WHITE, FONT, alpha);

        String value = formatValue(option);
        float valW = width(value, VALUE_FONT);
        int valColor = dragging || hot > 0.5F ? accent : HatekStyle.WHITE_45;
        text(matrices, value, x + ROW_W - valW - 10.0F, y + 9.0F, valColor, VALUE_FONT, alpha);

        float trackX = x + 10.0F;
        float trackY = y + 36.0F;
        float trackW = ROW_W - 20.0F;
        float trackH = 5.5F;

        round(matrices, trackX, trackY, trackW, trackH, 2.75F, HatekStyle.TRACK_BG, alpha);
        if (visualProgress > 0.005F) {
            round(matrices, trackX, trackY, trackW * visualProgress, trackH, 2.75F, accent, alpha);
        }

        boolean thumbHover = dragging || HatekStyle.hovered(mouseX, mouseY, trackX - 4.0F, trackY - 6.0F, trackW + 8.0F, 18.0F);
        thumbHoverAnim.to(thumbHover);
        float thumbScale = thumbHoverAnim.update(delta);
        float thumbR = 4.8F + 1.8F * thumbScale;
        float thumbX = trackX + trackW * visualProgress;
        float thumbY = trackY + trackH * 0.5F;

        round(matrices, thumbX - thumbR, thumbY - thumbR, thumbR * 2.0F, thumbR * 2.0F, thumbR, HatekStyle.WHITE, alpha);
    }

    private void renderMode(MatrixStack matrices, ModeSetting option, double mouseX, double mouseY,
                            float alpha, int accent, float delta, float hot) {
        row(matrices, alpha, hot);
        text(matrices, option.getName(), x + 10.0F, y + 9.0F, HatekStyle.WHITE, FONT, alpha);
        drawChips(matrices, option.getModes(), option.getValue(), null, mouseX, mouseY, alpha, accent, delta);
    }

    private void renderMulti(MatrixStack matrices, MultiBooleanSetting option, double mouseX, double mouseY,
                             float alpha, int accent, float delta, float hot) {
        row(matrices, alpha, hot);
        text(matrices, option.getName(), x + 10.0F, y + 9.0F, HatekStyle.WHITE, FONT, alpha);
        List<String> names = option.getValue().stream().map(BooleanSetting::getName).toList();
        drawChips(matrices, names, null, option, mouseX, mouseY, alpha, accent, delta);
    }

    private void drawChips(MatrixStack matrices, List<String> values, String selected,
                           MultiBooleanSetting multi, double mouseX, double mouseY,
                           float alpha, int accent, float delta) {
        float chipX = x + 10.0F;
        float chipY = y + 30.0F;
        float chipH = 26.0F;
        for (String value : values) {
            float textW = width(value, CHIP_FONT);
            float chipW = textW + 24.0F;
            if (chipX + chipW > x + ROW_W - 10.0F) {
                chipX = x + 10.0F;
                chipY += chipH + 6.0F;
            }

            boolean active = selected != null ? selected.equals(value) : multi != null && multi.isEnabled(value);
            boolean hovered = HatekStyle.hovered(mouseX, mouseY, chipX, chipY, chipW, chipH);

            HatekStyle.Anim anim = chipAnims.computeIfAbsent(value, k -> new HatekStyle.Anim(active ? 1.0F : 0.0F, 18.0F));
            anim.to(active);
            float act = anim.update(delta);

            HatekStyle.Anim hAnim = chipHoverAnims.computeIfAbsent(value, k -> new HatekStyle.Anim(0.0F, 14.0F));
            hAnim.to(hovered);
            float hHot = hAnim.update(delta);

            int bg = HatekStyle.lerp(HatekStyle.TRACK_BG, HatekStyle.withAlpha(accent, 0.70F), act);
            if (hHot > 0.01F) {
                bg = HatekStyle.lerp(bg, HatekStyle.WHITE, 0.08F * hHot);
            }

            round(matrices, chipX, chipY, chipW, chipH, 7.0F, bg, alpha);

            int textColor = HatekStyle.lerp(HatekStyle.WHITE_45, HatekStyle.WHITE, Math.max(act, hHot * 0.7F));
            var font = HatekFonts.text();
            float tx = chipX + (chipW - textW) * 0.5F;
            float ty = font.centeredBaseline(value, CHIP_FONT, chipY + chipH * 0.5F);
            font.draw(drawContext, value, tx, ty, CHIP_FONT, HatekStyle.withAlpha(textColor, alpha));

            chipX += chipW + 6.0F;
        }
    }

    private void renderColor(MatrixStack matrices, ColorSetting option, float alpha, float hot) {
        row(matrices, alpha, hot);
        text(matrices, option.getName(), x + 10.0F, y + 10.0F, HatekStyle.WHITE, FONT, alpha);
        Color color = option.getValue();
        int argb = color == null ? HatekStyle.WHITE : color.getRGB();
        float swatchW = 28.0F;
        float swatchH = 18.0F;
        float swatchX = x + ROW_W - swatchW - 10.0F;
        float swatchY = y + 10.0F;
        round(matrices, swatchX, swatchY, swatchW, swatchH, 6.0F, argb, alpha);
        round(matrices, swatchX, swatchY, swatchW, 1.0F, 0.5F, HatekStyle.WHITE_08, alpha);
    }

    private void renderBind(MatrixStack matrices, BindSetting option, float alpha, int accent, float hot) {
        row(matrices, alpha, hot);
        text(matrices, option.getName(), x + 10.0F, y + 10.0F, HatekStyle.WHITE, FONT, alpha);
        String label = binding ? (System.currentTimeMillis() % 700L > 350L ? "..." : "") : shortBind(option.getValue());
        float boxW = Math.max(40.0F, width(label, 11.0F) + 16.0F);
        float boxX = x + ROW_W - boxW - 10.0F;
        float boxY = y + 8.0F;
        int boxBg = binding ? HatekStyle.withAlpha(accent, 0.50F) : HatekStyle.WHITE_04;
        round(matrices, boxX, boxY, boxW, 22.0F, 7.0F, boxBg, alpha);
        text(matrices, label, boxX + (boxW - width(label, 11.0F)) / 2.0F, boxY + 4.5F,
                binding ? HatekStyle.PANEL : HatekStyle.WHITE_45, 11.0F, alpha);
    }

    private void renderString(MatrixStack matrices, StringSetting option, float alpha, int accent, float hot) {
        row(matrices, alpha, hot);
        text(matrices, option.getName(), x + 10.0F, y + 10.0F, HatekStyle.WHITE, FONT, alpha);
        float fieldW = 120.0F;
        float fieldX = x + ROW_W - fieldW - 10.0F;
        float fieldY = y + 8.0F;
        int fieldBg = focused ? HatekStyle.withAlpha(accent, 0.22F) : HatekStyle.WHITE_04;
        round(matrices, fieldX, fieldY, fieldW, 22.0F, 6.0F, fieldBg, alpha);
        String value = option.getValue() == null ? "" : option.getValue();
        if (value.length() > 16) {
            value = value.substring(value.length() - 16);
        }
        text(matrices, value + (focused && System.currentTimeMillis() % 1000L > 500L ? "|" : ""),
                fieldX + 8.0F, fieldY + 4.5F, HatekStyle.WHITE_45, 11.0F, alpha);
    }

    private void renderButton(MatrixStack matrices, float alpha, int accent, float hot) {
        int btnBg = HatekStyle.lerp(HatekStyle.withAlpha(accent, 0.18F), HatekStyle.withAlpha(accent, 0.35F), hot);
        round(matrices, x + 4.0F, y, ROW_W - 8.0F, 34.0F, 8.0F, btnBg, alpha);
        float textW = width(setting.getName(), FONT);
        text(matrices, setting.getName(), x + (ROW_W - textW) / 2.0F, y + 9.0F, HatekStyle.WHITE, FONT, alpha);
    }

    boolean mouseClicked(double mouseX, double mouseY, int button, Screen parent) {
        if (!isVisible() || !HatekStyle.hovered(mouseX, mouseY, x, y, ROW_W, height - GAP)) {
            focused = false;
            return false;
        }
        if (setting instanceof BooleanSetting option && button == 0) {
            option.toggle();
            return true;
        }
        if (setting instanceof SliderSetting option && button == 0
                && HatekStyle.hovered(mouseX, mouseY, x + 8.0F, y + 26.0F, ROW_W - 16.0F, 22.0F)) {
            dragging = true;
            updateSlider(option, mouseX);
            return true;
        }
        if (setting instanceof ModeSetting option && button == 0) {
            String hit = clickedChip(option.getModes(), mouseX, mouseY);
            if (hit != null) {
                option.setValue(hit);
                return true;
            }
        }
        if (setting instanceof MultiBooleanSetting option && button == 0) {
            String hit = clickedChip(option.getValue().stream().map(BooleanSetting::getName).toList(), mouseX, mouseY);
            if (hit != null) {
                option.toggle(hit);
                option.runAction();
                return true;
            }
        }
        if (setting instanceof ColorSetting option && button == 0) {
            MinecraftClient.getInstance().setScreen(new ColorPickerWindow(option, parent));
            return true;
        }
        if (setting instanceof BindSetting && button == 0) {
            binding = true;
            return true;
        }
        if (setting instanceof StringSetting && button == 0) {
            focused = true;
            return true;
        }
        if (setting instanceof RunSetting option && button == 0) {
            if (option.getValue() != null) {
                option.getValue().run();
            }
            return true;
        }
        return true;
    }

    void mouseReleased() {
        dragging = false;
    }

    boolean keyPressed(int keyCode) {
        if (binding && setting instanceof BindSetting option) {
            option.setValue(keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_DELETE ? -999 : keyCode);
            binding = false;
            return true;
        }
        if (focused && setting instanceof StringSetting option) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_ENTER) {
                focused = false;
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE && option.getValue() != null && !option.getValue().isEmpty()) {
                option.setValue(option.getValue().substring(0, option.getValue().length() - 1));
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_DELETE) {
                option.setValue("");
                return true;
            }
        }
        return false;
    }

    boolean charTyped(char chr) {
        if (focused && setting instanceof StringSetting option && !Character.isISOControl(chr)) {
            String current = option.getValue() == null ? "" : option.getValue();
            if (current.length() < 64) {
                option.setValue(current + chr);
            }
            return true;
        }
        return false;
    }

    boolean capturesInput() {
        return binding || focused;
    }

    private String clickedChip(List<String> values, double mouseX, double mouseY) {
        float chipX = x + 10.0F;
        float chipY = y + 30.0F;
        float chipH = 26.0F;
        for (String value : values) {
            float textW = width(value, CHIP_FONT);
            float chipW = textW + 24.0F;
            if (chipX + chipW > x + ROW_W - 10.0F) {
                chipX = x + 10.0F;
                chipY += chipH + 6.0F;
            }
            if (HatekStyle.hovered(mouseX, mouseY, chipX, chipY, chipW, chipH)) {
                return value;
            }
            chipX += chipW + 6.0F;
        }
        return null;
    }

    private float chipsHeight(List<String> values) {
        float chipX = 10.0F;
        float chipY = 30.0F;
        float chipH = 26.0F;
        for (String value : values) {
            float textW = width(value, CHIP_FONT);
            float chipW = textW + 24.0F;
            if (chipX + chipW > ROW_W - 10.0F) {
                chipX = 10.0F;
                chipY += chipH + 6.0F;
            }
            chipX += chipW + 6.0F;
        }
        return chipY + chipH + 10.0F;
    }

    private void updateSlider(SliderSetting option, double mouseX) {
        float progress = HatekStyle.clamp((float) ((mouseX - (x + 10.0F)) / (ROW_W - 20.0F)), 0.0F, 1.0F);
        float raw = option.getMin() + (option.getMax() - option.getMin()) * progress;
        float step = Math.max(0.0001F, option.getStep());
        java.math.BigDecimal inc = new java.math.BigDecimal(Float.toString(step)).stripTrailingZeros();
        int scale = Math.max(0, inc.scale());
        java.math.BigDecimal bdNum = new java.math.BigDecimal(Float.toString(raw));
        float value = bdNum.divide(inc, 0, java.math.RoundingMode.HALF_UP).multiply(inc).setScale(scale, java.math.RoundingMode.HALF_UP).floatValue();
        option.setValue(HatekStyle.clamp(value, option.getMin(), option.getMax()));
    }

    private void row(MatrixStack matrices, float alpha, float hot) {
        int bg = HatekStyle.lerp(HatekStyle.ROW_BG, 0xFF191924, hot);
        round(matrices, x, y, ROW_W, height - GAP, 8.0F, bg, alpha);
    }

    private static String formatValue(SliderSetting option) {
        int scale = Math.max(0, new java.math.BigDecimal(Float.toString(option.getStep())).stripTrailingZeros().scale());
        return new java.math.BigDecimal(Float.toString(option.getValue())).setScale(scale, java.math.RoundingMode.HALF_UP).toPlainString();
    }

    private static String shortBind(int bind) {
        String name = KeyStorage.getBind(bind);
        if (name.equalsIgnoreCase("None")) {
            return "-";
        }
        return name.length() > 5 ? name.substring(0, 5).toUpperCase(java.util.Locale.ROOT) : name.toUpperCase(java.util.Locale.ROOT);
    }

    private static void round(MatrixStack matrices, float x, float y, float width, float height,
                              float radius, int color, float alpha) {
        DrawUtil.drawRound(matrices, x, y, width, height, radius, HatekStyle.withAlpha(color, alpha));
    }

    private void text(MatrixStack matrices, String text, float x, float y, int color, float size, float alpha) {
        var font = HatekFonts.text();
        font.draw(drawContext, text, x, font.centeredBaseline(text, size, y + size * 0.5F), size,
                HatekStyle.withAlpha(color, alpha));
    }

    private static float width(String text, float size) {
        return HatekFonts.text().width(text, size);
    }
}
