package evil.hatred.client.ui.clickgui;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import evil.hatred.api.utils.clickgui.IMinecraft;
import evil.hatred.api.utils.clickgui.cursor.CursorManager;
import evil.hatred.api.utils.clickgui.render.helper.HoverUtil;
import evil.hatred.api.utils.clickgui.render.math.Animation;
import evil.hatred.api.utils.clickgui.render.math.Easing;
import evil.hatred.api.utils.clickgui.render.math.Scissor;
import evil.hatred.api.utils.clickgui.render.msdf.Fonts;
import evil.hatred.api.utils.clickgui.render.providers.ColorProvider;
import evil.hatred.api.utils.clickgui.render.renderers.DrawUtil;

import java.awt.Color;
import java.io.*;
import java.nio.file.Files;

@Getter
@Setter
public class ThemeManagerWindow implements IMinecraft {
    private float x, y, width = 110, height = 250;
    private boolean open;
    private final Animation openAnim   = new Animation(Easing.QUINTIC_OUT, 400);
    private final Animation scrollAnim = new Animation(Easing.CUBIC_IN_OUT, 200);
    private final Animation pickerAnim = new Animation(Easing.QUINTIC_OUT, 250);
    private final Animation presetScrollAnim = new Animation(Easing.CUBIC_IN_OUT, 180);

    private float scroll, maxScroll;
    private float presetScroll, presetMaxScroll;
    private float stripX, stripY, stripW, stripH;

    private final ClickGuiFrame parent;

    private static final File THEME_DIR = new File("hatred");
    private static final File THEME_FILE = new File(THEME_DIR, "themes.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    static final String[] COLOR_NAMES = {
        "Main", "Visual Modules", "Text", "Inactive Text",
        "Header Color", "Header Text", "Slider", "Slider Knob",
        "Slider Track", "Indicator", "Inactive Indicator", "Button",
        "Inactive Button", "Separator", "Field", "Inactive Field",
        "Tooltip Text", "Window Background", "Icon Color", "Client Color"
    };
    static final int COLOR_COUNT = COLOR_NAMES.length;

    private static final int[][] DUAL_PRESETS = {
        { 0xFFFF6B6B, 0xFF6B2DFF }, { 0xFFFFB86C, 0xFFFF6FCF },
        { 0xFFFFF06A, 0xFF44FFAA }, { 0xFFB8FF5E, 0xFF44AAFF },
        { 0xFF5EFFD6, 0xFF7B5EFF }, { 0xFF5ED8FF, 0xFFFF6B6B },
        { 0xFF6F8CFF, 0xFF5EFFD6 }, { 0xFFC56FFF, 0xFFFFD166 },
        { 0xFFFF7A90, 0xFF7AF0FF }, { 0xFFFF8A5E, 0xFF8AFF80 },
        { 0xFF8AFF80, 0xFFFF80C8 }, { 0xFF80FFE8, 0xFFFFB86C },
        { 0xFF80B3FF, 0xFFFFF06A }, { 0xFFD580FF, 0xFF80FFE8 },
        { 0xFFFF809F, 0xFF80B3FF }, { 0xFF00D4FF, 0xFF090979 },
        { 0xFF00F5A0, 0xFF00D9F5 }, { 0xFFFF512F, 0xFFF09819 },
        { 0xFFDA22FF, 0xFF9733EE }, { 0xFFFC466B, 0xFF3F5EFB },
        { 0xFF11998E, 0xFF38EF7D }, { 0xFFFFC371, 0xFFFF5F6D },
        { 0xFF36D1DC, 0xFF5B86E5 }, { 0xFFB721FF, 0xFF21D4FD },
        { 0xFFFF0844, 0xFFFFB199 }, { 0xFF00C9FF, 0xFF92FE9D },
        { 0xFFF7971E, 0xFFFFD200 }, { 0xFF8E2DE2, 0xFF4A00E0 },
        { 0xFF00B09B, 0xFF96C93D }, { 0xFFEECDA3, 0xFFEF629F },
    };

    private static final int[][] SOLID_PRESETS = {
        { 0xFFAA44FF, 0xFF0D0D10 }, { 0xFF44AAFF, 0xFF0A0A18 },
        { 0xFF44FFAA, 0xFF0A1810 }, { 0xFFFF4444, 0xFF1A0808 },
        { 0xFFFF9944, 0xFF1A1008 }, { 0xFF44FFEE, 0xFF081A18 },
        { 0xFFFF44AA, 0xFF1A0810 }, { 0xFFFFDD44, 0xFF1A1808 },
        { 0xFF44FF44, 0xFF081A08 }, { 0xFF4488FF, 0xFF080A1A },
        { 0xFFFF6B6B, 0xFF160909 }, { 0xFFFFB86C, 0xFF171008 },
        { 0xFFFFF06A, 0xFF161509 }, { 0xFFB8FF5E, 0xFF0E1608 },
        { 0xFF5EFFD6, 0xFF081613 }, { 0xFF5ED8FF, 0xFF081216 },
        { 0xFF6F8CFF, 0xFF090C18 }, { 0xFFC56FFF, 0xFF130918 },
        { 0xFFFF6FCF, 0xFF180912 }, { 0xFFFF8A5E, 0xFF180E08 },
        { 0xFF8AFF80, 0xFF0A1609 }, { 0xFF80FFE8, 0xFF081615 },
        { 0xFF80B3FF, 0xFF090F18 }, { 0xFFD580FF, 0xFF140918 },
        { 0xFFFF809F, 0xFF18090D },
    };

    private final java.util.List<SavedTheme> savedThemes = new java.util.ArrayList<>();

    private static class SavedTheme {
        String name;
        int[] colors;
        SavedTheme(String name, int[] colors) { this.name = name; this.colors = colors; }
    }

    private int[] currentColors;
    private int editingSlot = -1;
    private float[] hsv = new float[3];
    private boolean draggingSV, draggingH;
    private float pickerPopupX, pickerPopupY;

    private String themeName = "";
    private boolean nameFieldFocused = false;
    private static final float HEADER_H     = 20f;
    private static final float ROW_H        = 16f;
    private static final float PRESET_BOX   = 11f;
    private static final float PRESET_GAP   = 2f;
    private static final float PRESET_ROW_H = PRESET_BOX + 4f;
    private static final float PRESET_STRIP_H = PRESET_ROW_H * 2f;
    private static final float FIELD_H      = 16f;
    private static final float BTN_H        = 16f;
    private static final float FIXED_BOTTOM_H = 1f + 2f + PRESET_STRIP_H + 2f + 1f + 2f + FIELD_H + 2f + BTN_H + 3f;
    private static final float SV_SIZE      = 60f;
    private static final float HUE_W        = 6f;
    private static final float PICKER_PAD   = 4f;
    private static final float PICKER_W     = SV_SIZE + PICKER_PAD + HUE_W;
    private static final float PICKER_H_TOT = SV_SIZE;

    public ThemeManagerWindow(ClickGuiFrame parent) {
        this.parent = parent;
        currentColors = buildDefaultColors(0xFFAA44FF, 0xFF0D0D10);
        load();
        applyColors();
    }

    static int[] buildDefaultColors(int c1, int c2) {
        int[] c = new int[COLOR_COUNT];
        c[0]=c2; c[1]=c1; c[2]=0xFFE8E8E8; c[3]=0xFF888899; c[4]=0xFF0A0A0D;
        c[5]=c1; c[6]=c1; c[7]=0xFFFFFFFF; c[8]=0xFF2A2A35; c[9]=c1;
        c[10]=0xFF2A2A35; c[11]=c1; c[12]=0xFF2A2A35; c[13]=0xFF2A2A35;
        c[14]=0xFF1A1A22; c[15]=c2; c[16]=0xFFFFFFFF; c[17]=c2; c[18]=c1; c[19]=c1;
        return c;
    }

    static int[] buildGradientColors(int c1, int c2) {
        int[] c = buildDefaultColors(c1, 0xFF0D0D10);
        c[19] = c2;
        return c;
    }

    private void applyColors() {
        evil.hatred.client.ui.clickgui.theme.Theme t =
            evil.hatred.client.ui.clickgui.theme.ThemeManager.getInstance().getCurrentTheme();
        if (t == null || currentColors == null || currentColors.length < COLOR_COUNT) {
            return;
        }
        int[] c = currentColors;

        t.setAllColors(c[1], c[19],
                       c[0],  c[1],  c[2],  c[3],
                       c[4],  c[5],  c[6],  c[7],
                       c[8],  c[9],  c[10], c[11],
                       c[12], c[13], c[14], c[15],
                       c[16], c[17], c[18], c[19]);
    }

    public void save() {
        try {
            if (!THEME_DIR.exists()) THEME_DIR.mkdirs();
            JsonObject json = new JsonObject();
            JsonArray arr = new JsonArray();
            for (int col : currentColors) arr.add(col);
            json.add("colors", arr);
            JsonArray saved = new JsonArray();
            for (SavedTheme t : savedThemes) {
                JsonObject obj = new JsonObject();
                obj.addProperty("name", t.name);
                JsonArray ca = new JsonArray();
                for (int col : t.colors) ca.add(col);
                obj.add("colors", ca);
                saved.add(obj);
            }
            json.add("savedThemes", saved);
            Files.writeString(THEME_FILE.toPath(), GSON.toJson(json));
        } catch (IOException e) { e.printStackTrace(); }
    }

    public void load() {
        if (!THEME_FILE.exists()) return;
        try {
            JsonObject json = JsonParser.parseString(Files.readString(THEME_FILE.toPath())).getAsJsonObject();
            if (json.has("colors")) {
                JsonArray arr = json.getAsJsonArray("colors");
                for (int i = 0; i < Math.min(arr.size(), COLOR_COUNT); i++)
                    currentColors[i] = arr.get(i).getAsInt();
            }
            if (json.has("savedThemes")) {
                savedThemes.clear();
                for (com.google.gson.JsonElement el : json.getAsJsonArray("savedThemes")) {
                    JsonObject obj = el.getAsJsonObject();
                    String name = obj.get("name").getAsString();
                    JsonArray ca = obj.getAsJsonArray("colors");
                    int[] cols = new int[COLOR_COUNT];
                    for (int i = 0; i < Math.min(ca.size(), COLOR_COUNT); i++)
                        cols[i] = ca.get(i).getAsInt();
                    savedThemes.add(new SavedTheme(name, cols));
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private float scrollAreaH() {
        return height - HEADER_H - FIXED_BOTTOM_H;
    }

    private float scrollContentH() {
        return COLOR_COUNT * ROW_H + 2f;
    }

    private void clampScroll() {
        maxScroll = Math.max(0, scrollContentH() - scrollAreaH());
        if (maxScroll > 0) scroll = MathHelper.clamp(scroll, -maxScroll, 0);
        else scroll = 0;
    }

    private int allPresetsCount() {
        return Math.max(DUAL_PRESETS.length + savedThemes.size(), SOLID_PRESETS.length);
    }

    private void clampPresetScroll() {
        float areaW = width - 8f;
        float totalW = allPresetsCount() * PRESET_BOX + (allPresetsCount() - 1) * PRESET_GAP;
        presetMaxScroll = Math.max(0, totalW - areaW);
        if (presetMaxScroll > 0) presetScroll = MathHelper.clamp(presetScroll, -presetMaxScroll, 0);
        else presetScroll = 0;
    }

    private void clampPresetStripScroll(float areaW) {
        float totalW = allPresetsCount() * PRESET_BOX + Math.max(0, allPresetsCount() - 1) * PRESET_GAP;
        presetMaxScroll = Math.max(0, totalW - areaW);
        if (presetMaxScroll > 0) presetScroll = MathHelper.clamp(presetScroll, -presetMaxScroll, 0);
        else presetScroll = 0;
    }

    public void renderPresetStrip(MatrixStack matrixStack, float x, float y, float width,
                                  int mouseX, int mouseY, float partialTicks) {
        stripX = x;
        stripY = y;
        stripW = width;
        stripH = PRESET_STRIP_H;

        clampPresetStripScroll(width);
        presetScrollAnim.run(presetScroll);

        float topX = rowStartX(x, width, DUAL_PRESETS.length + savedThemes.size());
        float bottomX = rowStartX(x, width, SOLID_PRESETS.length);
        float topY = y + (PRESET_ROW_H - PRESET_BOX) / 2f;
        float bottomY = y + PRESET_ROW_H + (PRESET_ROW_H - PRESET_BOX) / 2f;

        Scissor.push();
        Scissor.setFromComponentCoordinates(x, y, width, PRESET_STRIP_H);

        float circleX = topX;
        for (int[] preset : DUAL_PRESETS) {
            renderPresetBox(circleX, topY, preset[0], preset[1], mouseX, mouseY);
            circleX += PRESET_BOX + PRESET_GAP;
        }
        for (SavedTheme st : savedThemes) {
            renderPresetBox(circleX, topY, st.colors[1], st.colors[19], mouseX, mouseY);
            circleX += PRESET_BOX + PRESET_GAP;
        }

        circleX = bottomX;
        for (int[] preset : SOLID_PRESETS) {
            renderPresetBox(circleX, bottomY, preset[0], preset[0], mouseX, mouseY);
            circleX += PRESET_BOX + PRESET_GAP;
        }

        Scissor.unset();
        Scissor.pop();
    }

    private float rowWidth(int count) {
        return count * PRESET_BOX + Math.max(0, count - 1) * PRESET_GAP;
    }

    private float rowStartX(float x, float width, int count) {
        float rowW = rowWidth(count);
        return x + (presetMaxScroll > 0 ? (float) presetScrollAnim.getValue() : (width - rowW) / 2f);
    }

    private void renderPresetBox(float boxX, float boxY, int firstColor, int secondColor, int mouseX, int mouseY) {
        boolean visible = boxX + PRESET_BOX >= stripX && boxX <= stripX + stripW;
        boolean hov = visible && HoverUtil.isHovered(mouseX, mouseY, boxX, boxY, PRESET_BOX, PRESET_BOX);
        if (hov) CursorManager.requestHand();

        boolean active = currentColors != null && currentColors.length > 1
                && currentColors[1] == firstColor && currentColors[19] == secondColor;
        int bgAlpha = active ? 180 : (hov ? 150 : 118);
        DrawUtil.drawRound(boxX, boxY, PRESET_BOX, PRESET_BOX, 3.5f,
                ColorProvider.rgba(4, 4, 6, bgAlpha));
        DrawUtil.drawRound(boxX + 0.75f, boxY + 0.75f, PRESET_BOX - 1.5f, PRESET_BOX - 1.5f, 3f,
                ColorProvider.rgba(13, 13, 17, hov ? 130 : 92));
        if (active) {
            DrawUtil.drawRound(boxX + 0.9f, boxY + 0.9f, PRESET_BOX - 1.8f, PRESET_BOX - 1.8f,
                    2.75f, ColorProvider.rgba(255, 255, 255, 88));
        }
        float inset = 1.45f;
        DrawUtil.drawRound(boxX + inset, boxY + inset, PRESET_BOX - inset * 2f, PRESET_BOX - inset * 2f, 2.25f,
                ColorProvider.setAlpha(firstColor, hov ? 255 : 230),
                ColorProvider.setAlpha(firstColor, hov ? 255 : 230),
                ColorProvider.setAlpha(secondColor, hov ? 255 : 230),
                ColorProvider.setAlpha(secondColor, hov ? 255 : 230));
    }

    public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        openAnim.run(open);
        if (openAnim.getValue() < 0.01f) return;

        float anim = (float) openAnim.getValue();
        float cx = x - (width * (1 - anim));
        int alpha = (int)(255 * anim);

        DrawUtil.drawRoundBlur(cx, y, width, height, 8f, ColorProvider.rgba(75,75,75,alpha), 20f);
        DrawUtil.drawRound(cx, y, width, height, 8f, ColorProvider.setAlpha(ColorProvider.getColorWindowBg(), (int)(30*anim)));
        DrawUtil.drawRound(cx, y, width, HEADER_H,
            new org.joml.Vector4f(8f,0,0,8f), ColorProvider.rgba(0,0,0,(int)(80*anim)));

        String title = "Theme Editor";
        float titleW = DrawUtil.textWidth(Fonts.SFREGULAR.get(), title, 8.5f);
        DrawUtil.drawText(Fonts.SFREGULAR.get(), title,
            cx + width/2f - titleW/2f, y + 6f, ColorProvider.rgba(255,255,255,alpha), 8.5f);

        clampScroll();
        clampPresetScroll();
        scrollAnim.run(scroll);
        presetScrollAnim.run(presetScroll);

        float scrollZoneY = y + HEADER_H;
        float scrollZoneH = scrollAreaH();

        Scissor.push();
        Scissor.setFromComponentCoordinates(cx, scrollZoneY, width, scrollZoneH);

        float off = (float) scrollAnim.getValue();
        float curY = scrollZoneY + 2f + off;
        for (int i = 0; i < COLOR_COUNT; i++) {
            renderRow(i, cx + 3.5f, curY, width - 7f, mouseX, mouseY, anim);
            curY += ROW_H;
        }

        Scissor.unset();
        Scissor.pop();

        float fixedY = y + height - FIXED_BOTTOM_H;

        DrawUtil.drawRound(cx+4, fixedY, width-8, 0.5f, 0f, ColorProvider.rgba(255,255,255,(int)(25*anim)));
        fixedY += 1f + 2f;
        float presetAreaX = cx + 4f;
        float presetAreaW = width - 8f;
        float presetOff = (float) presetScrollAnim.getValue();
        Scissor.push();
        Scissor.setFromComponentCoordinates(presetAreaX, fixedY, presetAreaW, PRESET_STRIP_H);
        float circleX = presetAreaX + presetOff;
        float circleY = fixedY + (PRESET_ROW_H - PRESET_BOX) / 2f;
        for (int[] preset : DUAL_PRESETS) {
            renderPresetBox(circleX, circleY, preset[0], preset[1], mouseX, mouseY);
            circleX += PRESET_BOX + PRESET_GAP;
        }
        for (SavedTheme st : savedThemes) {
            renderPresetBox(circleX, circleY, st.colors[1], st.colors[19], mouseX, mouseY);
            circleX += PRESET_BOX + PRESET_GAP;
        }
        circleX = presetAreaX + presetOff;
        circleY = fixedY + PRESET_ROW_H + (PRESET_ROW_H - PRESET_BOX) / 2f;
        for (int[] preset : SOLID_PRESETS) {
            renderPresetBox(circleX, circleY, preset[0], preset[0], mouseX, mouseY);
            circleX += PRESET_BOX + PRESET_GAP;
        }
        Scissor.unset();
        Scissor.pop();
        fixedY += PRESET_STRIP_H + 2f;

        DrawUtil.drawRound(cx+4, fixedY, width-8, 0.5f, 0f, ColorProvider.rgba(255,255,255,(int)(25*anim)));
        fixedY += 1f + 2f;

        float fieldX = cx + 4f, fieldW = width - 8f;
        int accent    = ColorProvider.setAlpha(currentColors[1], (int)(55 * anim));
        int accentHov = ColorProvider.setAlpha(currentColors[1], (int)(90 * anim));

        DrawUtil.drawRound(fieldX, fixedY, fieldW, FIELD_H, 3f, accent);
        String displayName = themeName.isEmpty() ? "Name" : themeName;
        int nameColor = themeName.isEmpty()
            ? ColorProvider.rgba(200,200,200,(int)(160*anim))
            : ColorProvider.rgba(255,255,255,(int)(255*anim));
        DrawUtil.drawText(Fonts.SFREGULAR.get(), displayName, fieldX+4f, fixedY+4f, nameColor, 7f);
        fixedY += FIELD_H + 2f;

        boolean btnHov = HoverUtil.isHovered(mouseX, mouseY, fieldX, fixedY, fieldW, BTN_H);
        if (btnHov) CursorManager.requestHand();
        DrawUtil.drawRound(fieldX, fixedY, fieldW, BTN_H, 3f, btnHov ? accentHov : accent);
        String btnText = "Create Theme";
        float btnTextW = DrawUtil.textWidth(Fonts.SFREGULAR.get(), btnText, 7f);
        DrawUtil.drawText(Fonts.SFREGULAR.get(), btnText,
            fieldX + fieldW/2f - btnTextW/2f, fixedY+4f,
            ColorProvider.rgba(255,255,255,(int)(255*anim)), 7f);

        pickerAnim.run(editingSlot >= 0);
        if (pickerAnim.getValue() > 0.01f)
            renderPickerPopup(pickerPopupX, pickerPopupY, mouseX, mouseY,
                (float)pickerAnim.getValue() * anim);
    }

    private void renderRow(int slot, float rx, float ry, float rw,
                           int mouseX, int mouseY, float anim) {
        boolean hov = HoverUtil.isHovered(mouseX, mouseY, rx, ry, rw, ROW_H);
        boolean active = editingSlot == slot;
        if (hov || active) CursorManager.requestHand();
        if (active)
            DrawUtil.drawRound(rx, ry, rw, ROW_H, 2f, ColorProvider.rgba(60,60,80,(int)(60*anim)));
        DrawUtil.drawText(Fonts.SFREGULAR.get(), COLOR_NAMES[slot],
            rx+3f, ry+4f, ColorProvider.rgba(210,210,210,(int)(255*anim)), 7f);
        float cd = 8f;
        DrawUtil.drawRound(rx+rw-cd-3f, ry+ROW_H/2f-cd/2f, cd, cd, cd/2f - 1f,
            ColorProvider.setAlpha(currentColors[slot], (int)(255*anim)));
    }

    private void renderPickerPopup(float px, float py, int mouseX, int mouseY, float alphaAnim) {
        int ai = (int)(255 * alphaAnim);
        float p = PICKER_PAD;
        DrawUtil.drawRoundBlur(px-p, py-p, PICKER_W+p*2, PICKER_H_TOT+p*2, 5f,
            ColorProvider.rgba(75,75,75,(int)(255*alphaAnim)), 20f);
        DrawUtil.drawRound(px-p, py-p, PICKER_W+p*2, PICKER_H_TOT+p*2, 5f,
            ColorProvider.rgba(14,14,16,(int)(130*alphaAnim)));

        int cHue=ColorProvider.setAlpha(Color.HSBtoRGB(hsv[0],1F,1F),ai);
        int cW=ColorProvider.rgba(255,255,255,ai), cCW=ColorProvider.rgba(255,255,255,0);
        int cB=ColorProvider.rgba(0,0,0,ai),       cCB=ColorProvider.rgba(0,0,0,0);
        DrawUtil.drawRound(px,py,SV_SIZE,SV_SIZE,2f,cHue);
        DrawUtil.drawRound(px,py,SV_SIZE,SV_SIZE,2f,cW,cW,cCW,cCW);
        DrawUtil.drawRound(px,py,SV_SIZE,SV_SIZE,2f,cCB,cB,cB,cCB);

        float scx=px+hsv[1]*SV_SIZE, scy=py+(1-hsv[2])*SV_SIZE;
        DrawUtil.drawRound(scx-3f,scy-3f,6f,6f,3f,ColorProvider.rgba(0,0,0,(int)(180*alphaAnim)));
        DrawUtil.drawRound(scx-2f,scy-2f,4f,4f,2f,ColorProvider.rgba(255,255,255,ai));

        float hueX=px+SV_SIZE+4f;
        for (float i=0;i<=SV_SIZE;i+=0.5f)
            DrawUtil.drawRound(hueX,py+i,HUE_W,1f,0f,
                ColorProvider.setAlpha(Color.HSBtoRGB(i/SV_SIZE,1F,1F),ai));
        float hcy=py+hsv[0]*SV_SIZE;
        DrawUtil.drawRound(hueX-1.5f,hcy-2.5f,HUE_W+3f,5f,2f,ColorProvider.rgba(0,0,0,(int)(180*alphaAnim)));
        DrawUtil.drawRound(hueX-0.5f,hcy-1.5f,HUE_W+1f,3f,1f,ColorProvider.rgba(255,255,255,ai));

        if (draggingSV) {
            hsv[1]=Math.max(0,Math.min(1,(mouseX-px)/SV_SIZE));
            hsv[2]=1F-Math.max(0,Math.min(1,(mouseY-py)/SV_SIZE));
            applyHSV();
        } else if (draggingH) {
            hsv[0]=Math.max(0,Math.min(1,(mouseY-py)/SV_SIZE));
            applyHSV();
        }
    }

    private void applyHSV() {
        if (editingSlot < 0) return;
        currentColors[editingSlot] = Color.HSBtoRGB(hsv[0],hsv[1],hsv[2]) | 0xFF000000;
        applyColors();
    }

    private void loadHSV(int slot) {
        Color c = new Color(currentColors[slot], true);
        Color.RGBtoHSB(c.getRed(), c.getGreen(), c.getBlue(), hsv);
    }

    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (!open || openAnim.getValue() < 0.9f) return;

        float anim = (float) openAnim.getValue();
        float cx = x - (width * (1 - anim));

        if (editingSlot >= 0 && pickerAnim.getValue() > 0.5f) {
            float px = pickerPopupX, py = pickerPopupY;
            if (HoverUtil.isHovered(mouseX, mouseY, px, py, SV_SIZE, SV_SIZE) && button == 0) {
                draggingSV = true; return;
            }
            if (HoverUtil.isHovered(mouseX, mouseY, px+SV_SIZE+4, py, HUE_W+4, SV_SIZE) && button == 0) {
                draggingH = true; return;
            }
            if (!HoverUtil.isHovered(mouseX, mouseY, px-PICKER_PAD, py-PICKER_PAD, PICKER_W+PICKER_PAD*2, PICKER_H_TOT+PICKER_PAD*2)) {
                editingSlot = -1;
            }
        }

        float scrollZoneY = y + HEADER_H;
        float scrollZoneH = scrollAreaH();
        if (HoverUtil.isHovered(mouseX, mouseY, cx, scrollZoneY, width, scrollZoneH)) {
            float off = (float) scrollAnim.getValue();
            float curY = scrollZoneY + 2f + off;
            for (int i = 0; i < COLOR_COUNT; i++) {
                float rx = cx + 3.5f, rw = width - 7f;
                if (HoverUtil.isHovered(mouseX, mouseY, rx, curY, rw, ROW_H) && button == 0) {
                    editingSlot = (editingSlot == i) ? -1 : i;
                    if (editingSlot >= 0) {
                        loadHSV(i);
                        pickerPopupX = cx + width + 4f;
                        pickerPopupY = curY + ROW_H/2f - PICKER_H_TOT/2f;
                    }
                    return;
                }
                curY += ROW_H;
            }
        }

        float fixedY = y + height - FIXED_BOTTOM_H + 1f + 2f;

        float presetAreaX = cx + 4f;
        float presetAreaW = width - 8f;
        float presetOff = (float) presetScrollAnim.getValue();
        if (button == 0 && clickPresetRows(mouseX, mouseY, presetAreaX, fixedY, presetAreaW)) {
            return;
        }
        fixedY += PRESET_STRIP_H + 2f + 1f + 2f;

        float fieldX = cx + 4f, fieldW = width - 8f;
        nameFieldFocused = HoverUtil.isHovered(mouseX, mouseY, fieldX, fixedY, fieldW, FIELD_H) && button == 0;
        fixedY += FIELD_H + 2f;

        if (HoverUtil.isHovered(mouseX, mouseY, fieldX, fixedY, fieldW, BTN_H) && button == 0) {
            String name = themeName.trim().isEmpty() ? "Theme " + (savedThemes.size() + 1) : themeName.trim();
            savedThemes.add(new SavedTheme(name, currentColors.clone()));
            save();
            themeName = "";
            nameFieldFocused = false;
        }
    }

    public boolean mouseClickedPresetStrip(double mouseX, double mouseY, int button) {
        if (button != 0 || !HoverUtil.isHovered(mouseX, mouseY, stripX, stripY, stripW, stripH)) {
            return false;
        }

        return clickPresetRows(mouseX, mouseY, stripX, stripY, stripW);
    }

    private boolean clickPresetRows(double mouseX, double mouseY, float areaX, float areaY, float areaW) {
        float topX = rowStartX(areaX, areaW, DUAL_PRESETS.length + savedThemes.size());
        float bottomX = rowStartX(areaX, areaW, SOLID_PRESETS.length);
        float topY = areaY + (PRESET_ROW_H - PRESET_BOX) / 2f;
        float bottomY = areaY + PRESET_ROW_H + (PRESET_ROW_H - PRESET_BOX) / 2f;

        float circleX = topX;
        for (int[] preset : DUAL_PRESETS) {
            if (clickPresetBox(mouseX, mouseY, circleX, topY, areaX, areaW)) {
                currentColors = buildGradientColors(preset[0], preset[1]);
                applyColors();
                save();
                return true;
            }
            circleX += PRESET_BOX + PRESET_GAP;
        }
        for (SavedTheme st : savedThemes) {
            if (clickPresetBox(mouseX, mouseY, circleX, topY, areaX, areaW)) {
                currentColors = st.colors.clone();
                applyColors();
                save();
                return true;
            }
            circleX += PRESET_BOX + PRESET_GAP;
        }

        circleX = bottomX;
        for (int[] preset : SOLID_PRESETS) {
            if (clickPresetBox(mouseX, mouseY, circleX, bottomY, areaX, areaW)) {
                currentColors = buildDefaultColors(preset[0], preset[1]);
                applyColors();
                save();
                return true;
            }
            circleX += PRESET_BOX + PRESET_GAP;
        }

        return false;
    }

    private boolean clickPresetBox(double mouseX, double mouseY, float boxX, float boxY, float areaX, float areaW) {
        return HoverUtil.isHovered(mouseX, mouseY, boxX, boxY, PRESET_BOX, PRESET_BOX)
                && boxX >= areaX && boxX + PRESET_BOX <= areaX + areaW;
    }

    public void mouseReleased(double mouseX, double mouseY, int button) {
        if (draggingSV || draggingH) save();
        draggingSV = false; draggingH = false;
    }

    public void mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (!open) return;
        float anim = (float) openAnim.getValue();
        float cx = x - (width * (1 - anim));

        float presetFixedY = y + height - FIXED_BOTTOM_H + 1f + 2f;
        if (HoverUtil.isHovered(mouseX, mouseY, cx + 4f, presetFixedY, width - 8f, PRESET_STRIP_H)) {
            presetScroll += (float)(verticalAmount * 12f);
            clampPresetScroll();
            return;
        }

        if (HoverUtil.isHovered(mouseX, mouseY, cx, y + HEADER_H, width, scrollAreaH())) {
            scroll += (float)(verticalAmount * 20f);
            clampScroll();
        }
    }

    public boolean mouseScrolledPresetStrip(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (!HoverUtil.isHovered(mouseX, mouseY, stripX, stripY, stripW, stripH) || presetMaxScroll <= 0) {
            return false;
        }
        presetScroll += (float) (verticalAmount * 12f);
        clampPresetStripScroll(stripW);
        return true;
    }

    public void charTyped(char chr) {
        if (!nameFieldFocused) return;
        if (chr >= 32 && themeName.length() < 24) themeName += chr;
    }

    public void keyPressed(int keyCode) {
        if (!nameFieldFocused) return;
        if (keyCode == 259 && !themeName.isEmpty())
            themeName = themeName.substring(0, themeName.length() - 1);
        if (keyCode == 256) nameFieldFocused = false;
    }
}
