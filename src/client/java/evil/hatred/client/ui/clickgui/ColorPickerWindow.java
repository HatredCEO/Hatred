/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.NativeImage
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.client.renderer.texture.DynamicTexture
 *  net.minecraft.network.chat.Component
 *  net.minecraft.util.Mth
 */
package evil.hatred.client.ui.clickgui;

import evil.hatred.api.module.setting.ColorSetting;
import evil.hatred.api.system.interfaces.QuickImports;
import evil.hatred.api.utils.render.RenderUtil;
import evil.hatred.api.utils.render.fonts.Fonts;
import java.awt.Color;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

public class ColorPickerWindow
extends Screen
implements QuickImports {
    private final ColorSetting setting;
    private final Screen parentScreen;
    private float centerX;
    private float centerY;
    private static final float PANEL_W = 150.0f;
    private static final float PANEL_H = 230.0f;
    private static final int SQ = 150;
    private boolean draggingSquare;
    private boolean draggingHue;
    private boolean draggingAlpha;
    private float hue;
    private float saturation;
    private float brightness;
    private float alpha;
    private NativeImageBackedTexture satBrightTex;
    private NativeImageBackedTexture hueBarTex;
    private NativeImageBackedTexture alphaBarTex;
    private float animSatPos;
    private float animBrightPos;
    private float animHuePos;
    private float animAlphaPos;

    public ColorPickerWindow(ColorSetting setting) {
        this(setting, null);
    }

    public ColorPickerWindow(ColorSetting setting, Screen parentScreen) {
        super(Text.of((String)"Color Picker"));
        this.setting = setting;
        this.parentScreen = parentScreen;
        Color c = (Color)setting.getValue();
        float[] hsb = Color.RGBtoHSB(c.getRed(), c.getGreen(), c.getBlue(), null);
        this.hue = hsb[0];
        this.saturation = hsb[1];
        this.brightness = hsb[2];
        this.alpha = (float)c.getAlpha() / 255.0f;
    }

    protected void init() {
        this.centerX = ((float)mc.getWindow().getScaledWidth() - 150.0f) / 2.0f;
        this.centerY = ((float)mc.getWindow().getScaledHeight() - 230.0f) / 2.0f;
        this.animHuePos = this.hue * 150.0f + this.centerX;
        this.animSatPos = this.saturation * 150.0f + this.centerX;
        this.animBrightPos = (1.0f - this.brightness) * 150.0f + this.centerY;
        this.animAlphaPos = this.alpha * 150.0f + this.centerX;
        this.buildTextures();
    }

    private void buildTextures() {
        Color col;
        int rgb;
        NativeImage sbImg = new NativeImage(150, 150, false);
        for (int i = 0; i < 150; ++i) {
            for (int j = 0; j < 150; ++j) {
                rgb = Color.HSBtoRGB(this.hue, (float)i / 150.0f, 1.0f - (float)j / 150.0f);
                col = new Color(rgb);
                sbImg.setColorArgb(i, j, this.toAbgr(col.getRed(), col.getGreen(), col.getBlue(), 255));
            }
        }
        if (this.satBrightTex != null) {
            this.satBrightTex.close();
        }
        this.satBrightTex = new NativeImageBackedTexture(sbImg);
        this.satBrightTex.upload();
        NativeImage hImg = new NativeImage(150, 10, false);
        for (int i = 0; i < 150; ++i) {
            rgb = Color.HSBtoRGB((float)i / 150.0f, 1.0f, 1.0f);
            col = new Color(rgb);
            for (int j = 0; j < 10; ++j) {
                hImg.setColorArgb(i, j, this.toAbgr(col.getRed(), col.getGreen(), col.getBlue(), 255));
            }
        }
        if (this.hueBarTex != null) {
            this.hueBarTex.close();
        }
        this.hueBarTex = new NativeImageBackedTexture(hImg);
        this.hueBarTex.upload();
        this.buildAlphaTexture();
    }

    private void buildAlphaTexture() {
        NativeImage aImg = new NativeImage(150, 10, false);
        int rgb = Color.HSBtoRGB(this.hue, this.saturation, this.brightness);
        Color base = new Color(rgb);
        for (int i = 0; i < 150; ++i) {
            int a = (int)((float)i / 150.0f * 255.0f);
            for (int j = 0; j < 10; ++j) {
                aImg.setColorArgb(i, j, this.toAbgr(base.getRed(), base.getGreen(), base.getBlue(), a));
            }
        }
        if (this.alphaBarTex != null) {
            this.alphaBarTex.close();
        }
        this.alphaBarTex = new NativeImageBackedTexture(aImg);
        this.alphaBarTex.upload();
    }

    private int toAbgr(int r, int g, int b, int a) {
        return a << 24 | b << 16 | g << 8 | r;
    }

    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int glId;
        float hueBarY = this.centerY + 150.0f + 10.0f;
        float alphaBarY = hueBarY + 20.0f;
        RenderUtil.RECT.draw(context.getMatrices(), this.centerX - 5.0f, this.centerY - 5.0f, 160.0f, 240.0f, 5.0f, new Color(34, 34, 34));
        if (this.satBrightTex != null && (glId = this.satBrightTex.getGlId()) >= 0) {
            RenderUtil.TEXTURE_RECT.draw(context.getMatrices(), this.centerX, this.centerY, 150.0f, 150.0f, 0.0f, Color.WHITE, 0.0f, 0.0f, 1.0f, 1.0f, glId);
        }
        if (this.hueBarTex != null && (glId = this.hueBarTex.getGlId()) >= 0) {
            RenderUtil.TEXTURE_RECT.draw(context.getMatrices(), this.centerX, hueBarY, 150.0f, 10.0f, 0.0f, Color.WHITE, 0.0f, 0.0f, 1.0f, 1.0f, glId);
        }
        if (this.alphaBarTex != null && (glId = this.alphaBarTex.getGlId()) >= 0) {
            RenderUtil.TEXTURE_RECT.draw(context.getMatrices(), this.centerX, alphaBarY, 150.0f, 10.0f, 0.0f, Color.WHITE, 0.0f, 0.0f, 1.0f, 1.0f, glId);
        }
        this.animHuePos = this.lerp(this.animHuePos, this.hue * 150.0f + this.centerX, 0.3f);
        this.animSatPos = this.lerp(this.animSatPos, this.saturation * 150.0f + this.centerX, 0.3f);
        this.animBrightPos = this.lerp(this.animBrightPos, (1.0f - this.brightness) * 150.0f + this.centerY, 0.3f);
        this.animAlphaPos = this.lerp(this.animAlphaPos, this.alpha * 150.0f + this.centerX, 0.3f);
        RenderUtil.RECT.draw(context.getMatrices(), this.animSatPos - 3.0f, this.animBrightPos - 3.0f, 6.0f, 6.0f, 3.0f, Color.WHITE);
        RenderUtil.RECT.draw(context.getMatrices(), this.animHuePos - 3.0f, hueBarY - 2.0f, 6.0f, 14.0f, 3.0f, Color.WHITE);
        RenderUtil.RECT.draw(context.getMatrices(), this.animAlphaPos - 3.0f, alphaBarY - 2.0f, 6.0f, 14.0f, 3.0f, Color.WHITE);
        Color c = (Color)this.setting.getValue();
        String rgbText = String.format("RGB: %d, %d, %d", c.getRed(), c.getGreen(), c.getBlue());
        String hexText = String.format("#%02X%02X%02X", c.getRed(), c.getGreen(), c.getBlue());
        Fonts.PS_REGULAR.drawText(context.getMatrices(), rgbText, this.centerX, alphaBarY + 25.0f, 8.0f, Color.WHITE);
        Fonts.PS_REGULAR.drawText(context.getMatrices(), hexText, this.centerX, alphaBarY + 38.0f, 8.0f, Color.WHITE);
        super.render(context, mouseX, mouseY, delta);
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        float hueBarY = this.centerY + 150.0f + 10.0f;
        float alphaBarY = hueBarY + 20.0f;
        if (button == 0) {
            this.draggingSquare = this.isHov(this.centerX, this.centerY, 150.0f, 150.0f, mouseX, mouseY);
            this.draggingHue = this.isHov(this.centerX, hueBarY, 150.0f, 10.0f, mouseX, mouseY);
            this.draggingAlpha = this.isHov(this.centerX, alphaBarY, 150.0f, 10.0f, mouseX, mouseY);
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            this.draggingSquare = false;
            this.draggingHue = false;
            this.draggingAlpha = false;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    public void tick() {
        double mx = ColorPickerWindow.mc.mouse.getX() * (double)mc.getWindow().getScaledWidth() / (double)mc.getWindow().getWidth();
        double my = ColorPickerWindow.mc.mouse.getY() * (double)mc.getWindow().getScaledHeight() / (double)mc.getWindow().getHeight();
        boolean changed = false;
        if (this.draggingSquare) {
            changed |= this.setSatBright((float)(mx - (double)this.centerX) / 150.0f, 1.0f - (float)(my - (double)this.centerY) / 150.0f);
        }
        if (this.draggingHue) {
            changed |= this.setHue((float)(mx - (double)this.centerX) / 150.0f);
        }
        if (this.draggingAlpha) {
            changed |= this.setAlpha((float)(mx - (double)this.centerX) / 150.0f);
        }
        if (changed) {
            this.applyColor();
            this.buildAlphaTexture();
            if (this.alphaBarTex != null) {
                this.alphaBarTex.upload();
            }
            if (this.satBrightTex != null && this.draggingHue) {
                this.rebuildSatBright();
                this.satBrightTex.upload();
            }
        }
    }

    private void rebuildSatBright() {
        NativeImage img = this.satBrightTex.getImage();
        if (img == null) {
            return;
        }
        for (int i = 0; i < 150; ++i) {
            for (int j = 0; j < 150; ++j) {
                int rgb = Color.HSBtoRGB(this.hue, (float)i / 150.0f, 1.0f - (float)j / 150.0f);
                Color col = new Color(rgb);
                img.setColorArgb(i, j, this.toAbgr(col.getRed(), col.getGreen(), col.getBlue(), 255));
            }
        }
    }

    private void applyColor() {
        int rgb = Color.HSBtoRGB(this.hue, this.saturation, this.brightness);
        Color c = new Color(rgb);
        this.setting.setValue(new Color(c.getRed(), c.getGreen(), c.getBlue(), (int)(this.alpha * 255.0f)));
    }

    private boolean setSatBright(float s, float b) {
        float ns = MathHelper.clamp((float)s, (float)0.0f, (float)1.0f);
        float nb = MathHelper.clamp((float)b, (float)0.0f, (float)1.0f);
        if (this.saturation != ns || this.brightness != nb) {
            this.saturation = ns;
            this.brightness = nb;
            return true;
        }
        return false;
    }

    private boolean setHue(float h) {
        float nh = MathHelper.clamp((float)h, (float)0.0f, (float)1.0f);
        if (this.hue != nh) {
            this.hue = nh;
            return true;
        }
        return false;
    }

    private boolean setAlpha(float a) {
        float na = MathHelper.clamp((float)a, (float)0.0f, (float)1.0f);
        if (this.alpha != na) {
            this.alpha = na;
            return true;
        }
        return false;
    }

    private boolean isHov(float x, float y, float w, float h, double mx, double my) {
        return mx >= (double)x && mx <= (double)(x + w) && my >= (double)y && my <= (double)(y + h);
    }

    private float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    public void removed() {
        if (this.satBrightTex != null) {
            this.satBrightTex.close();
            this.satBrightTex = null;
        }
        if (this.hueBarTex != null) {
            this.hueBarTex.close();
            this.hueBarTex = null;
        }
        if (this.alphaBarTex != null) {
            this.alphaBarTex.close();
            this.alphaBarTex = null;
        }
    }

    public boolean shouldPause() {
        return false;
    }

    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
    }

    public void blur() {
    }

    protected void applyBlur() {
    }

    public void close() {
        if (mc != null && this.parentScreen != null) {
            mc.setScreen(this.parentScreen);
            return;
        }
        super.close();
    }
}

