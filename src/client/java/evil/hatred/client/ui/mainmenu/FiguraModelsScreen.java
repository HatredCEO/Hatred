package evil.hatred.client.ui.mainmenu;

import evil.hatred.api.utils.clickgui.render.renderers.DrawUtil;
import evil.hatred.api.utils.clickgui.render.providers.ColorProvider;
import evil.hatred.api.utils.clickgui.render.math.Animation;
import evil.hatred.api.utils.clickgui.render.math.Easing;
import evil.hatred.client.cosmetics.CosmeticRenderState;
import evil.hatred.client.cosmetics.HeadCosmetics;
import evil.hatred.client.figura.FiguraAvatarInstaller;
import evil.hatred.client.figura.FiguraBridge;
import evil.hatred.client.modules.impl.render.FiguraModels;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.text.Text;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.glfw.GLFW;

import java.awt.Color;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Stream;

public final class FiguraModelsScreen extends Screen {
    private static final String CROSS_ICON = "\uE217";
    private static final float PANEL_WIDTH = 526.0f;
    private static final float PANEL_HEIGHT = 330.0f;
    private static final float SETTINGS_BODY_HEIGHT = 100.0f;
    private static final float PREVIEW_PANEL_WIDTH = 132.0f;
    private static final float PREVIEW_PANEL_HEIGHT = 214.0f;
    private static final float GLASS_BLUR = 24.0f;
    private static final float MODE_FONT_SIZE = 5.0f;
    private static final float MODE_OPTION_HEIGHT = 9.0f;
    private static final float MODE_EXPANSION = 11.0f;
    private static final float HEADER_HEIGHT = 26.5f;
    private static final float HEADER_GAP = 4.5f;
    private static final float TAB_HEIGHT = 15.5f;
    private static final float CARD_HEIGHT = 52.0f;
    private static final float GAP = 3.5f;
    private static final float TEXT_SCALE = 0.86f;
    private static final float HEAD_PREVIEW_Y_SHIFT_SCALE = 0.28f;
    private static final float HEAD_PREVIEW_MIN_Y_SHIFT = 4.0f;
    private static final int PREVIEW_LOADS_PER_STEP = 1;
    private static final long PREVIEW_LOAD_INTERVAL_MS = 35L;

    private final Screen parent;
    private final List<AvatarEntry> avatars = new ArrayList<>();
    private final List<AvatarEntry> previewLoadQueue = new ArrayList<>();
    private static String lastAppliedFolder = "";

    private Category selectedCategory = Category.ALL;
    private AvatarEntry selectedAvatar;
    private AvatarEntry hoveredAvatar;
    private String appliedFolder = lastAppliedFolder;
    private String search = "";
    private String status = "Preparing Figura avatars...";
    private boolean searchFocused;
    private boolean applying;
    private boolean draggingPetSize;
    private boolean cosmeticsVisibilityOpen;
    private boolean petsVisibilityOpen;
    private final Animation cosmeticsVisibilityAnimation = new Animation(Easing.QUINTIC_OUT, 250);
    private final Animation petsVisibilityAnimation = new Animation(Easing.QUINTIC_OUT, 250);
    private final Set<String> cosmeticsVisibility = new HashSet<>(List.of("Friends"));
    private final Set<String> petsVisibility = new HashSet<>(List.of("Friends"));
    private float petSize = 1.0f;
    private int scrollRow;
    private int previewLoadCursor;
    private long lastPreviewLoadMs;

    public FiguraModelsScreen(Screen parent) {
        super(Text.literal("Figura Models"));
        this.parent = parent;
    }

    public static void clearRememberedSelection() {
        lastAppliedFolder = "";
        CosmeticRenderState.clear();
        HeadCosmetics.clear();
    }

    @Override
    protected void init() {
        if (!FiguraBridge.isLoaded()) {
            status = "Limited mode: Head works without Figura";
        } else if (!FiguraModels.getInstance().isEnabled()) {
            status = "Enable Cosmetics to apply models";
        }
        FiguraAvatarInstaller.installAsync(this::refreshAvatars);
        if (FiguraAvatarInstaller.isFinished()) {
            refreshAvatars();
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0x22030A0F);

        Layout layout = layout();
        mainContainer(layout.x - 4.0f, layout.y - 4.0f,
                layout.mainWidth + 8.0f, layout.height + 8.0f);
        panel(layout.x, layout.bodyY, layout.mainWidth, layout.bodyHeight);
        previewPanel(layout.previewX, layout.y, layout.previewWidth, layout.previewHeight);
        renderHeader(context, layout, mouseX, mouseY);
        renderTabs(context, layout, mouseX, mouseY);
        hoveredAvatar = null;
        renderAvatarList(context, layout, mouseX, mouseY);
        updateHoveredModelPreview();
        loadPreviewQueueStep();
        renderPreview(context, layout, mouseX, mouseY);
    }

    private void renderHeader(DrawContext context, Layout layout, int mouseX, int mouseY) {
        HeaderLayout header = headerLayout(layout);
        headerPanel(header.leftX, layout.y, header.leftWidth, HEADER_HEIGHT);
        headerPanel(header.searchX, layout.y, header.searchWidth, HEADER_HEIGHT);
        headerPanel(header.actionX, layout.y, header.actionWidth, HEADER_HEIGHT);

        crossIcon(layout.x + 8.8f, layout.y + 10.35f, 4.2f);
        text(context, "Cosmetics", layout.x + 14.6f, layout.y + 10.0f, 7.2f, Color.WHITE);

        float fieldWidth = header.searchWidth;
        float fieldX = header.searchX;
        boolean fieldHovered = inside(mouseX, mouseY, fieldX, layout.y, fieldWidth, HEADER_HEIGHT);
        String shown = search.isEmpty() && !searchFocused ? "Search for elements..." : trim(search, fieldWidth - 10.0f, 7.1f);
        text(context, shown, fieldX + 8.8f, layout.y + 10.0f, 7.1f,
                search.isEmpty() ? new Color(145, 153, 163) : new Color(235, 238, 242));
        if (fieldHovered && !searchFocused) {
            DrawUtil.drawRound(fieldX, layout.y, fieldWidth, HEADER_HEIGHT, 9.4f,
                    rgba(255, 255, 255, 7));
        }

        float square = 2.2f;
        float iconGap = 1.65f;
        float iconX = header.actionX + (header.actionWidth - square * 2.0f - iconGap) * 0.5f;
        float iconY = layout.y + (HEADER_HEIGHT - square * 2.0f - iconGap) * 0.5f;
        int iconColor = rgba(215, 219, 224, 205);
        DrawUtil.drawRound(iconX, iconY, square, square, 0.5f, iconColor);
        DrawUtil.drawRound(iconX + square + iconGap, iconY, square, square, 0.5f, iconColor);
        DrawUtil.drawRound(iconX, iconY + square + iconGap, square, square, 0.5f, iconColor);
        DrawUtil.drawRound(iconX + square + iconGap, iconY + square + iconGap,
                square, square, 0.5f, iconColor);
    }

    private void renderTabs(DrawContext context, Layout layout, int mouseX, int mouseY) {
        HeaderLayout header = headerLayout(layout);
        float tabWidth = 24.0f;
        float x = header.leftX + header.leftWidth - tabWidth * Category.values().length - 8.8f;
        float y = layout.y + (HEADER_HEIGHT - TAB_HEIGHT) * 0.5f;
        for (Category category : Category.values()) {
            boolean selected = category == selectedCategory;
            boolean hovered = inside(mouseX, mouseY, x, y, tabWidth, TAB_HEIGHT);
            float labelWidth = textWidth(category.label, 6.5f);
            text(context, category.label, x + (tabWidth - labelWidth) * 0.5f, y + 5.0f, 6.5f,
                    selected ? Color.WHITE : new Color(157, 163, 171));
            if (hovered && !selected) {
                DrawUtil.drawRound(x + 2.75f, y + TAB_HEIGHT - 1.65f, tabWidth - 5.5f, 0.55f,
                        0.25f, rgba(255, 255, 255, 35));
            }
            if (category != Category.PETS) {
                DrawUtil.drawRound(x + tabWidth - 0.275f, y + 3.85f, 0.55f, 7.7f, 0.275f,
                        rgba(255, 255, 255, 18));
            }
            x += tabWidth;
        }
    }

    private void renderAvatarList(DrawContext context, Layout layout, int mouseX, int mouseY) {
        if (selectedCategory == Category.ALL) {
            renderGlobalSettings(context, layout, mouseX, mouseY);
            return;
        }

        List<AvatarEntry> visible = filteredAvatars();
        int rows = (visible.size() + 2) / 3;
        int visibleRows = Math.max(1, (int) ((layout.bodyHeight - 4.0f) / (CARD_HEIGHT + GAP)));
        scrollRow = clamp(scrollRow, 0, Math.max(0, rows - visibleRows));

        context.enableScissor(
                Math.round(layout.listX),
                Math.round(layout.bodyY),
                Math.round(layout.listX + layout.listWidth),
                Math.round(layout.bodyY + layout.bodyHeight)
        );
        float cardWidth = (layout.listWidth - GAP * 2.0f) / 3.0f;
        int startIndex = scrollRow * 3;
        int endIndex = Math.min(visible.size(), startIndex + visibleRows * 3);
        for (int index = startIndex; index < endIndex; index++) {
            int local = index - startIndex;
            float x = layout.listX + (local % 3) * (cardWidth + GAP);
            float y = layout.bodyY + (local / 3) * (CARD_HEIGHT + GAP);
            renderAvatarCard(context, visible.get(index), x, y, cardWidth, mouseX, mouseY);
        }
        context.disableScissor();

        if (visible.isEmpty()) {
            String message = FiguraAvatarInstaller.isRunning() ? "Installing avatars..." : "No models found";
            text(context, message,
                    layout.listX + (layout.listWidth - textWidth(message, 7.3f)) * 0.5f,
                    layout.bodyY + layout.bodyHeight * 0.5f,
                    7.3f,
                    new Color(155, 173, 182));
        }
    }

    private void renderGlobalSettings(DrawContext context, Layout layout, int mouseX, int mouseY) {
        DrawUtil.drawRoundBlur(layout.x + 0.55f, layout.bodyY + 0.55f,
                layout.mainWidth - 1.1f, 26.5f, 6.0f, 0xFFFFFFFF, GLASS_BLUR);
        DrawUtil.drawRound(layout.x + 0.55f, layout.bodyY + 0.55f,
                layout.mainWidth - 1.1f, 26.5f, 6.0f, rgba(23, 26, 31, 120));
        crossIcon(layout.x + 8.8f, layout.bodyY + 10.35f, 4.2f);
        text(context, "Global Settings", layout.x + 14.6f, layout.bodyY + 10.0f,
                8.0f, new Color(230, 232, 235));

        float rowX = layout.x + 9.35f;
        float rowWidth = layout.mainWidth - 18.7f;
        float controlX = rowX + rowWidth * 0.5f;
        float controlWidth = rowWidth * 0.5f;
        float firstY = layout.bodyY + 39.5f;
        cosmeticsVisibilityAnimation.run(cosmeticsVisibilityOpen);
        petsVisibilityAnimation.run(petsVisibilityOpen);
        float cosmeticsExpansion = (float) cosmeticsVisibilityAnimation.getValue();
        float petsExpansion = (float) petsVisibilityAnimation.getValue();
        renderSettingRow(context, rowX, firstY, rowWidth, controlX, controlWidth,
                "Cosmetics rendering", selectedModes(cosmeticsVisibility),
                inside(mouseX, mouseY, controlX, firstY - 2.2f, controlWidth, 13.2f),
                cosmeticsExpansion);
        if (cosmeticsExpansion > 0.01f) {
            renderModeOptions(context, controlX + 3.3f, firstY + 9.9f, cosmeticsVisibility,
                    mouseX, mouseY, cosmeticsExpansion);
        }

        float petsY = firstY + 16.5f + MODE_EXPANSION * cosmeticsExpansion;
        renderSettingRow(context, rowX, petsY, rowWidth, controlX, controlWidth,
                "Pets rendering", selectedModes(petsVisibility),
                inside(mouseX, mouseY, controlX, petsY - 2.2f, controlWidth, 13.2f),
                petsExpansion);
        if (petsExpansion > 0.01f) {
            renderModeOptions(context, controlX + 3.3f, petsY + 9.9f, petsVisibility,
                    mouseX, mouseY, petsExpansion);
        }

        float sliderY = petsY + 16.5f + MODE_EXPANSION * petsExpansion;
        crossIcon(rowX - 0.55f, sliderY + 1.9f, 3.85f);
        text(context, "Pet size", rowX + 5.2f, sliderY + 1.65f, 6.7f, new Color(209, 212, 216));
        float trackX = controlX + 4.4f;
        float trackWidth = controlWidth - 31.9f;
        float progress = (petSize - 0.5f) / 1.0f;
        float trackY = sliderY + 4.1f;
        DrawUtil.drawRound(trackX - 0.275f, trackY - 1.9f, trackWidth + 0.55f, 2.2f, 0.55f,
                ColorProvider.setAlpha(ColorProvider.getColorSliderWindow(), 100));
        DrawUtil.drawRound(trackX, trackY - 1.65f, trackWidth, 1.65f, 0.55f,
                ColorProvider.getColorSliderWindow());
        int sliderColor = ColorProvider.getColorSlider();
        int sliderDark = ColorProvider.rgba(
                (int) (((sliderColor >> 16) & 0xFF) * 0.25f),
                (int) (((sliderColor >> 8) & 0xFF) * 0.25f),
                (int) ((sliderColor & 0xFF) * 0.25f),
                255
        );
        float fillWidth = trackWidth * progress;
        DrawUtil.drawRound(trackX, trackY - 1.9f, fillWidth, 2.2f, 0.55f,
                sliderDark, sliderColor);
        DrawUtil.drawRound(trackX + fillWidth - 1.4f, trackY - 2.2f,
                2.8f, 2.8f, 1.0f, ColorProvider.getColorSliderCircle());
        String percent = Math.round(petSize * 100.0f) + " %";
        text(context, percent, controlX + controlWidth - textWidth(percent, 6.5f),
                sliderY + 1.65f, 6.5f, new Color(219, 222, 225));
    }

    private void renderModeOptions(
            DrawContext context,
            float x,
            float y,
            Set<String> selected,
            int mouseX,
            int mouseY,
            float expansion
    ) {
        float optionX = x;
        for (String option : List.of("Self", "Friends", "Everyone")) {
            float optionWidth = modeTextWidth(option) + 6.0f;
            boolean active = selected.contains(option);
            boolean hovered = inside(mouseX, mouseY, optionX, y, optionWidth, MODE_OPTION_HEIGHT);
            int background = active || hovered
                    ? ColorProvider.getColorButton()
                    : ColorProvider.getColorInactiveButton();
            int alpha = Math.round(255.0f * expansion);
            float optionHeight = MODE_OPTION_HEIGHT * expansion;
            DrawUtil.drawRoundBlur(optionX, y, optionWidth, optionHeight,
                    1.2f, 0xFFFFFFFF, GLASS_BLUR);
            DrawUtil.drawRound(optionX, y, optionWidth, optionHeight, 1.2f,
                    ColorProvider.setAlpha(background, alpha));
            float labelWidth = modeTextWidth(option);
            DrawUtil.drawText(evil.hatred.api.utils.clickgui.render.msdf.Fonts.SFREGULAR.get(),
                    option, optionX + (optionWidth - labelWidth) * 0.5f, y + 1.8f,
                    ColorProvider.readableTextFor(background, alpha), MODE_FONT_SIZE);
            optionX += optionWidth + 1.5f;
        }
    }

    private void renderSettingRow(
            DrawContext context,
            float rowX,
            float y,
            float rowWidth,
            float controlX,
            float controlWidth,
            String label,
            String value,
            boolean hovered,
            float expansion
    ) {
        crossIcon(rowX - 0.55f, y + 1.9f, 3.85f);
        text(context, label, rowX + 5.2f, y + 1.65f, 6.7f, new Color(209, 212, 216));
        float controlHeight = 13.2f + MODE_EXPANSION * expansion;
        DrawUtil.drawRoundBlur(controlX, y - 2.2f, controlWidth, controlHeight,
                2.75f, 0xFFFFFFFF, GLASS_BLUR);
        DrawUtil.drawRound(controlX, y - 2.2f, controlWidth, controlHeight, 2.75f,
                rgba(hovered ? 40 : 29, hovered ? 45 : 34, hovered ? 51 : 40,
                        hovered ? 145 : 125));
        text(context, value, controlX + 5.0f, y + 1.65f, 6.4f, new Color(224, 226, 229));
    }

    private void renderAvatarCard(
            DrawContext context,
            AvatarEntry avatar,
            float x,
            float y,
            float width,
            int mouseX,
            int mouseY
    ) {
        boolean hovered = inside(mouseX, mouseY, x, y, width, CARD_HEIGHT);
        if (hovered) {
            hoveredAvatar = avatar;
        }
        boolean selected = avatar.equals(selectedAvatar);
        int fill = selected ? rgba(34, 38, 42, 228) : rgba(12, 15, 18, hovered ? 220 : 188);
        DrawUtil.drawRound(x, y, width, CARD_HEIGHT, 3.5f, fill);

        float imageSize = Math.min(30.5f, width - 10.0f);
        float imageX = x + (width - imageSize) * 0.5f;
        float imageY = y + 2.5f;
        renderFiguraPreviewAvatar(
                context,
                avatar,
                imageX,
                imageY,
                imageSize,
                imageSize,
                Math.max(14, Math.round(imageSize * 0.58f)),
                true
        );

        boolean applied = avatar.folder.equals(appliedFolder);
        String shownName = trim(avatar.name, width - 8.0f, 6.4f);
        text(context, shownName,
                x + (width - textWidth(shownName, 6.4f)) * 0.5f,
                y + 39.5f,
                6.4f,
                new Color(224, 226, 229));
        DrawUtil.drawRound(x + 2.5f, y + 39.0f, 1.5f, 1.5f, 0.75f,
                applied ? rgba(194, 25, 38, 255) : rgba(85, 22, 29, 220));
    }

    private void renderPreview(DrawContext context, Layout layout, int mouseX, int mouseY) {
        AvatarEntry previewAvatar = hoveredAvatar != null ? hoveredAvatar : selectedAvatar;
        String name = previewAvatar == null ? "No model selected" : previewAvatar.name;
        float titleSize = 6.8f;
        String shownName = trim(name, layout.previewWidth - 12.0f, titleSize);
        float titleX = layout.previewX + (layout.previewWidth - textWidth(shownName, titleSize)) * 0.5f;
        float titleY = layout.y + (21.0f - titleSize * TEXT_SCALE) * 0.5f;
        text(context, shownName, titleX, titleY, titleSize, new Color(232, 233, 236));

        float areaX = layout.previewX + 2.0f;
        float areaY = layout.y + 21.5f;
        float areaWidth = layout.previewWidth - 4.0f;
        float areaHeight = layout.previewHeight - 24.5f;
        if (previewAvatar != null) {
            renderFiguraPreviewAvatar(
                context,
                previewAvatar,
                areaX + 1.0f,
                areaY + 1.0f,
                areaWidth - 2.0f,
                areaHeight - 2.0f,
                Math.max(17, Math.round(Math.min(areaWidth, areaHeight) * 0.42f)),
                false
            );
        }

    }

    private boolean renderFiguraPreviewAvatar(
            DrawContext context,
            AvatarEntry avatar,
            float x,
            float y,
            float width,
            float height,
            int entitySize,
            boolean freezeAnimations
    ) {
        if (client == null || client.player == null || avatar == null
                || !FiguraBridge.isLoaded()
                || !FiguraModels.getInstance().isEnabled()) {
            return false;
        }

        int left = Math.round(x);
        int top = Math.round(y);
        int right = Math.round(x + width);
        int bottom = Math.round(y + height);
        if (right <= left || bottom <= top) {
            return false;
        }
        if (!FiguraBridge.isPreviewReady(avatar.path)) {
            return false;
        }

        context.enableScissor(left, top, right, bottom);
        try {
            float previewYOffset = avatar.category == Category.ACCESSORIES
                    ? Math.max(HEAD_PREVIEW_MIN_Y_SHIFT, entitySize * HEAD_PREVIEW_Y_SHIFT_SCALE)
                    : 0.0f;
            return FiguraBridge.withPreviewAvatar(avatar.path, freezeAnimations, () -> {
                CosmeticRenderState.withHiddenVanillaPlayerModel(
                        avatar.category == Category.AVATARS,
                        () -> drawStaticEntity(context, left, top, right, bottom, entitySize,
                                0.0625f, client.player, previewYOffset, freezeAnimations)
                );
            });
        } catch (Throwable ignored) {
            return false;
        } finally {
            context.disableScissor();
        }
    }

    private static void drawStaticEntity(
            DrawContext context,
            int left,
            int top,
            int right,
            int bottom,
            int entitySize,
            float entityOffset,
            LivingEntity entity,
            float yOffset,
            boolean freezeEntityAnimation
    ) {
        float centerX = (left + right) * 0.5f;
        float centerY = (top + bottom) * 0.5f + yOffset;
        Quaternionf rotation = new Quaternionf().rotateZ((float) Math.PI);
        Quaternionf pitchRotation = new Quaternionf();
        rotation.mul(pitchRotation);

        float bodyYaw = entity.bodyYaw;
        float prevBodyYaw = entity.prevBodyYaw;
        float yaw = entity.getYaw();
        float prevYaw = entity.prevYaw;
        float pitch = entity.getPitch();
        float prevPitch = entity.prevPitch;
        float prevHeadYaw = entity.prevHeadYaw;
        float headYaw = entity.headYaw;
        int age = entity.age;

        try {
            entity.bodyYaw = 180.0f;
            entity.prevBodyYaw = 180.0f;
            entity.setYaw(180.0f);
            entity.prevYaw = 180.0f;
            entity.setPitch(0.0f);
            entity.prevPitch = 0.0f;
            entity.headYaw = entity.getYaw();
            entity.prevHeadYaw = entity.getYaw();
            if (freezeEntityAnimation) {
                entity.age = 0;
            }

            float scale = entity.getScale();
            Vector3f offset = new Vector3f(0.0f, entity.getHeight() / 2.0f + entityOffset * scale, 0.0f);
            InventoryScreen.drawEntity(context, centerX, centerY, entitySize / scale,
                    offset, rotation, pitchRotation, entity);
        } finally {
            entity.bodyYaw = bodyYaw;
            entity.prevBodyYaw = prevBodyYaw;
            entity.setYaw(yaw);
            entity.prevYaw = prevYaw;
            entity.setPitch(pitch);
            entity.prevPitch = prevPitch;
            entity.prevHeadYaw = prevHeadYaw;
            entity.headYaw = headYaw;
            entity.age = age;
        }
    }

    private void renderStatus(DrawContext context, Layout layout) {
        String count = filteredAvatars().size() + " / " + avatars.size();
        text(context, trim(status, layout.contentWidth - 75.0f, 5.9f),
                layout.contentX, layout.statusY, 5.9f, new Color(157, 178, 187));
        text(context, count, layout.contentX + layout.contentWidth - textWidth(count, 5.9f),
                layout.statusY, 5.9f, new Color(157, 178, 187));
    }

    private void button(
            DrawContext context,
            float x,
            float y,
            float width,
            float height,
            String label,
            boolean hovered,
            boolean enabled
    ) {
        int outer = rgba(210, 235, 241, enabled ? (hovered ? 75 : 43) : 21);
        int inner = enabled
                ? rgba(hovered ? 49 : 23, hovered ? 79 : 38, hovered ? 89 : 48, 215)
                : rgba(13, 20, 27, 170);
        DrawUtil.drawRound(x, y, width, height, 5.0f, outer);
        DrawUtil.drawRound(x + 0.7f, y + 0.7f, width - 1.4f, height - 1.4f, 4.4f, inner);
        float size = height <= 18.0f ? 5.8f : 6.3f;
        float labelWidth = textWidth(label, size);
        text(context, label, x + (width - labelWidth) * 0.5f, y + (height - size * TEXT_SCALE) * 0.5f,
                size, enabled ? Color.WHITE : new Color(115, 126, 134));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        Layout layout = layout();
        if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            if (selectedCategory == Category.ALL && toggleVisibilityMenu(mouseX, mouseY, layout)) {
                return true;
            }
            return super.mouseClicked(mouseX, mouseY, button);
        }
        if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            return super.mouseClicked(mouseX, mouseY, button);
        }

        HeaderLayout header = headerLayout(layout);
        if (inside(mouseX, mouseY, header.actionX, layout.y, header.actionWidth, HEADER_HEIGHT)) {
            close();
            return true;
        }
        if (inside(mouseX, mouseY, header.searchX, layout.y, header.searchWidth, HEADER_HEIGHT)) {
            searchFocused = true;
            return true;
        }
        searchFocused = false;

        float tabWidth = 24.0f;
        float tabX = header.leftX + header.leftWidth - tabWidth * Category.values().length - 8.8f;
        float tabY = layout.y + (HEADER_HEIGHT - TAB_HEIGHT) * 0.5f;
        for (Category category : Category.values()) {
            if (inside(mouseX, mouseY, tabX, tabY, tabWidth, TAB_HEIGHT)) {
                selectedCategory = category;
                scrollRow = 0;
                resetPreviewLoadQueue();
                return true;
            }
            tabX += tabWidth;
        }

        if (selectedCategory == Category.ALL) {
            float rowX = layout.x + 9.35f;
            float rowWidth = layout.mainWidth - 18.7f;
            float controlX = rowX + rowWidth * 0.5f;
            float controlWidth = rowWidth * 0.5f;
            float firstY = layout.bodyY + 39.5f;
            float cosmeticsExpansion = (float) cosmeticsVisibilityAnimation.getValue();
            float petsExpansion = (float) petsVisibilityAnimation.getValue();
            if (cosmeticsExpansion > 0.5f) {
                String option = clickedModeOption(mouseX, mouseY, controlX + 3.3f, firstY + 9.9f);
                if (option != null) {
                    toggleMode(cosmeticsVisibility, option);
                    return true;
                }
            }
            float petsY = firstY + 16.5f + MODE_EXPANSION * cosmeticsExpansion;
            if (petsExpansion > 0.5f) {
                String option = clickedModeOption(mouseX, mouseY, controlX + 3.3f, petsY + 9.9f);
                if (option != null) {
                    toggleMode(petsVisibility, option);
                    return true;
                }
            }
            float sliderY = petsY + 16.5f + MODE_EXPANSION * petsExpansion;
            float trackX = controlX + 4.4f;
            float trackWidth = controlWidth - 31.9f;
            if (inside(mouseX, mouseY, trackX - 2.2f, sliderY - 1.65f,
                    trackWidth + 4.4f, 9.35f)) {
                draggingPetSize = true;
                updatePetSize(mouseX, trackX, trackWidth);
                return true;
            }
            return super.mouseClicked(mouseX, mouseY, button);
        }

        List<AvatarEntry> visible = filteredAvatars();
        int visibleRows = Math.max(1, (int) ((layout.bodyHeight - 4.0f) / (CARD_HEIGHT + GAP)));
        float cardWidth = (layout.listWidth - GAP * 2.0f) / 3.0f;
        int startIndex = scrollRow * 3;
        int endIndex = Math.min(visible.size(), startIndex + visibleRows * 3);
        for (int index = startIndex; index < endIndex; index++) {
            int local = index - startIndex;
            float cardX = layout.listX + (local % 3) * (cardWidth + GAP);
            float cardY = layout.bodyY + (local / 3) * (CARD_HEIGHT + GAP);
            if (inside(mouseX, mouseY, cardX, cardY, cardWidth, CARD_HEIGHT)) {
                selectedAvatar = visible.get(index);
                if (!FiguraModels.getInstance().isEnabled()) {
                    status = "Enable Cosmetics to apply models";
                    return true;
                }
                if (selectedAvatar.folder.equals(appliedFolder)) {
                    if (FiguraBridge.clear() || HeadCosmetics.isApplied(selectedAvatar.folder)) {
                        CosmeticRenderState.clear();
                        HeadCosmetics.clear();
                        appliedFolder = "";
                        lastAppliedFolder = "";
                        status = "Disabled: " + selectedAvatar.name;
                    }
                } else {
                    status = "Selected: " + selectedAvatar.name;
                    applySelected();
                }
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean toggleVisibilityMenu(double mouseX, double mouseY, Layout layout) {
        float rowX = layout.x + 9.35f;
        float rowWidth = layout.mainWidth - 18.7f;
        float controlX = rowX + rowWidth * 0.5f;
        float controlWidth = rowWidth * 0.5f;
        float firstY = layout.bodyY + 39.5f;
        if (inside(mouseX, mouseY, controlX, firstY - 2.2f, controlWidth, 13.2f)) {
            cosmeticsVisibilityOpen = !cosmeticsVisibilityOpen;
            petsVisibilityOpen = false;
            return true;
        }

        float cosmeticsExpansion = (float) cosmeticsVisibilityAnimation.getValue();
        float petsY = firstY + 16.5f + MODE_EXPANSION * cosmeticsExpansion;
        if (inside(mouseX, mouseY, controlX, petsY - 2.2f, controlWidth, 13.2f)) {
            petsVisibilityOpen = !petsVisibilityOpen;
            cosmeticsVisibilityOpen = false;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (draggingPetSize && button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            Layout layout = layout();
            float rowWidth = layout.mainWidth - 18.7f;
            float controlX = layout.x + 9.35f + rowWidth * 0.5f;
            float controlWidth = rowWidth * 0.5f;
            updatePetSize(mouseX, controlX + 4.4f, controlWidth - 31.9f);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && draggingPetSize) {
            draggingPetSize = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private void updatePetSize(double mouseX, float trackX, float trackWidth) {
        float progress = Math.max(0.0f, Math.min(1.0f, ((float) mouseX - trackX) / trackWidth));
        petSize = 0.5f + progress;
    }

    private static String clickedModeOption(double mouseX, double mouseY, float x, float y) {
        float optionX = x;
        for (String option : List.of("Self", "Friends", "Everyone")) {
            float optionWidth = modeTextWidth(option) + 6.0f;
            if (inside(mouseX, mouseY, optionX, y, optionWidth, MODE_OPTION_HEIGHT)) {
                return option;
            }
            optionX += optionWidth + 1.5f;
        }
        return null;
    }

    private static float modeTextWidth(String value) {
        return evil.hatred.api.utils.clickgui.render.msdf.Fonts.SFREGULAR.get()
                .getWidth(value, MODE_FONT_SIZE);
    }

    private static void toggleMode(Set<String> selected, String option) {
        if (!selected.remove(option)) {
            selected.add(option);
        }
    }

    private static String selectedModes(Set<String> selected) {
        List<String> ordered = List.of("Self", "Friends", "Everyone").stream()
                .filter(selected::contains)
                .toList();
        return ordered.isEmpty() ? "None" : String.join(", ", ordered);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        Layout layout = layout();
        if (inside(mouseX, mouseY, layout.listX, layout.bodyY, layout.listWidth, layout.bodyHeight)
                && verticalAmount != 0.0) {
            int rows = (filteredAvatars().size() + 2) / 3;
            int visibleRows = Math.max(1, (int) ((layout.bodyHeight - 4.0f) / (CARD_HEIGHT + GAP)));
            scrollRow = clamp(scrollRow - (int) Math.signum(verticalAmount), 0, Math.max(0, rows - visibleRows));
            resetPreviewLoadQueue();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            if (searchFocused) {
                searchFocused = false;
            } else {
                close();
            }
            return true;
        }
        if (!searchFocused) {
            return super.keyPressed(keyCode, scanCode, modifiers);
        }
        if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            scrollRow = 0;
            resetPreviewLoadQueue();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_V && hasControlDown()) {
            appendSearch(client.keyboard.getClipboard());
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ENTER) {
            searchFocused = false;
            return true;
        }
        return true;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (!searchFocused || Character.isISOControl(chr)) {
            return super.charTyped(chr, modifiers);
        }
        appendSearch(String.valueOf(chr));
        return true;
    }

    @Override
    public void close() {
        if (client != null) {
            client.setScreen(parent);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void removed() {
        previewLoadQueue.clear();
        previewLoadCursor = 0;
        FiguraBridge.clearPreviewCache();
    }

    private void applySelected() {
        AvatarEntry avatar = selectedAvatar;
        if (avatar == null || applying) {
            return;
        }
        if (!FiguraModels.getInstance().isEnabled()) {
            status = "Enable Cosmetics to apply models";
            return;
        }

        if (!FiguraBridge.isLoaded()) {
            applyHeadFallback(avatar);
            return;
        }

        applying = true;
        status = "Applying: " + avatar.name;
        client.execute(() -> {
            boolean success = FiguraBridge.apply(avatar.path);
            if (success) {
                CosmeticRenderState.setHideVanillaPlayerModel(avatar.category == Category.AVATARS);
                HeadCosmetics.clear();
                appliedFolder = avatar.folder;
                lastAppliedFolder = avatar.folder;
                status = "Applied: " + avatar.name;
            } else {
                status = "Figura could not apply this avatar";
            }
            applying = false;
        });
    }

    private void applyHeadFallback(AvatarEntry avatar) {
        if (avatar.category != Category.ACCESSORIES) {
            status = "This cosmetic needs Figura runtime";
            return;
        }

        applying = true;
        status = "Applying locally: " + avatar.name;
        client.execute(() -> {
            boolean success = HeadCosmetics.apply(avatar.path, avatar.folder);
            if (success) {
                CosmeticRenderState.clear();
                appliedFolder = avatar.folder;
                lastAppliedFolder = avatar.folder;
                status = "Applied locally: " + avatar.name;
            } else {
                status = "Could not load this head model";
            }
            applying = false;
        });
    }

    private void updateHoveredModelPreview() {
        if (!canLoadPreviewModels()) {
            return;
        }

        AvatarEntry avatar = hoveredAvatar != null ? hoveredAvatar : selectedAvatar;
        if (avatar != null) {
            FiguraBridge.requestPreview(avatar.path);
        }
    }

    private void refreshAvatars() {
        avatars.clear();
        resetPreviewLoadQueue();
        Path root = avatarsRoot();
        if (root == null || !Files.isDirectory(root)) {
            status = "Figura avatars folder was not created";
            return;
        }

        try (Stream<Path> directories = Files.list(root)) {
            directories
                    .filter(Files::isDirectory)
                    .filter(path -> Files.isRegularFile(path.resolve("avatar.json")))
                    .map(path -> {
                        String folder = path.getFileName().toString();
                        return new AvatarEntry(cleanName(folder), folder, detectCategory(folder), path);
                    })
                    .sorted(Comparator.comparing(entry -> entry.name.toLowerCase(Locale.ROOT)))
                    .forEach(avatars::add);
            if (!lastAppliedFolder.isBlank()) {
                selectedAvatar = avatars.stream()
                        .filter(entry -> entry.folder.equals(lastAppliedFolder))
                        .findFirst()
                        .orElse(selectedAvatar);
            }
            Throwable error = FiguraAvatarInstaller.getLastError();
            status = error == null
                    ? "Ready · " + avatars.size() + " avatars"
                    : "Installer error: " + error.getClass().getSimpleName();
            resetPreviewLoadQueue();
        } catch (Exception exception) {
            status = "Avatar scan error: " + exception.getClass().getSimpleName();
        }
    }

    private List<AvatarEntry> filteredAvatars() {
        String query = normalize(search);
        List<AvatarEntry> result = new ArrayList<>();
        for (AvatarEntry avatar : avatars) {
            if (selectedCategory != Category.ALL && avatar.category != selectedCategory) {
                continue;
            }
            if (!query.isEmpty() && !normalize(avatar.name + " " + avatar.folder).contains(query)) {
                continue;
            }
            result.add(avatar);
        }
        return result;
    }

    private void resetPreviewLoadQueue() {
        previewLoadQueue.clear();
        addPreviewLoadCandidates(filteredAvatars());
        addPreviewLoadCandidates(avatars);
        previewLoadCursor = 0;
        lastPreviewLoadMs = 0L;
    }

    private void addPreviewLoadCandidates(List<AvatarEntry> candidates) {
        for (AvatarEntry avatar : candidates) {
            if (!previewLoadQueue.contains(avatar)) {
                previewLoadQueue.add(avatar);
            }
        }
    }

    private void loadPreviewQueueStep() {
        if (!canLoadPreviewModels() || previewLoadCursor >= previewLoadQueue.size()) {
            return;
        }

        long now = System.currentTimeMillis();
        if (now - lastPreviewLoadMs < PREVIEW_LOAD_INTERVAL_MS) {
            return;
        }
        lastPreviewLoadMs = now;

        int loadedThisStep = 0;
        while (previewLoadCursor < previewLoadQueue.size()
                && loadedThisStep < PREVIEW_LOADS_PER_STEP) {
            AvatarEntry avatar = previewLoadQueue.get(previewLoadCursor++);
            if (avatar == null || FiguraBridge.isPreviewReady(avatar.path)) {
                continue;
            }
            try {
                FiguraBridge.requestPreview(avatar.path);
            } catch (Throwable ignored) {
            }
            loadedThisStep++;
        }
    }

    private boolean canLoadPreviewModels() {
        return FiguraBridge.isLoaded()
                && FiguraModels.getInstance().isEnabled()
                && client != null
                && client.player != null;
    }

    private Path avatarsRoot() {
        if (client == null || client.runDirectory == null) {
            return null;
        }
        return client.runDirectory.toPath().resolve("figura").resolve("avatars").normalize();
    }

    private void appendSearch(String value) {
        if (value == null || value.isEmpty()) {
            return;
        }
        StringBuilder result = new StringBuilder(search);
        value.codePoints()
                .filter(codePoint -> !Character.isISOControl(codePoint))
                .limit(Math.max(0, 64 - result.length()))
                .forEach(result::appendCodePoint);
        search = result.toString();
        scrollRow = 0;
        resetPreviewLoadQueue();
    }

    private Layout layout() {
        float panelWidth = Math.min(PANEL_WIDTH, width - 12.0f);
        float panelHeight = Math.min(PANEL_HEIGHT, height - 12.0f);
        float previewOuterHeight = Math.min(PREVIEW_PANEL_HEIGHT, height - 12.0f);
        float outerX = (width - panelWidth) * 0.5f;
        float outerY = (height - Math.min(PANEL_HEIGHT, height - 12.0f)) * 0.5f;
        float panelGap = 8.0f;
        float inset = 4.0f;
        float previewOuterWidth = Math.min(PREVIEW_PANEL_WIDTH, (panelWidth - panelGap) * 0.30f);
        float mainOuterWidth = panelWidth - previewOuterWidth - panelGap;
        float x = outerX + inset;
        float y = outerY + inset;
        float mainWidth = mainOuterWidth - inset * 2.0f;
        float panelInnerHeight = panelHeight - inset * 2.0f;
        float contentX = x + 9.0f;
        float contentWidth = mainWidth - 18.0f;
        float tabsY = y + (HEADER_HEIGHT - TAB_HEIGHT) * 0.5f;
        float bodyY = y + HEADER_HEIGHT + HEADER_GAP;
        float availableBodyHeight = y + panelInnerHeight - bodyY;
        float bodyHeight = selectedCategory == Category.ALL
                ? Math.min(SETTINGS_BODY_HEIGHT, availableBodyHeight)
                : availableBodyHeight;
        float statusY = y + panelInnerHeight - 6.0f;
        float previewWidth = previewOuterWidth - inset * 2.0f;
        float previewHeight = previewOuterHeight - inset * 2.0f;
        float listWidth = contentWidth;
        float previewX = outerX + mainOuterWidth + panelGap + inset;
        return new Layout(x, y, panelWidth, mainWidth, panelInnerHeight, contentX, contentWidth, tabsY,
                contentX, listWidth, previewX, previewWidth, previewHeight, bodyY, bodyHeight, statusY);
    }

    private static HeaderLayout headerLayout(Layout layout) {
        float actionWidth = 26.5f;
        float searchWidth = Math.min(106.0f, layout.mainWidth * 0.255f);
        float leftWidth = layout.mainWidth - searchWidth - actionWidth - HEADER_GAP * 2.0f;
        float searchX = layout.x + leftWidth + HEADER_GAP;
        float actionX = searchX + searchWidth + HEADER_GAP;
        return new HeaderLayout(layout.x, leftWidth, searchX, searchWidth, actionX, actionWidth);
    }

    private void drawBackground(DrawContext context) {
        MainMenuTheme theme = MainMenuTheme.getSelected();
        int textureWidth = theme.getTextureWidth();
        int textureHeight = theme.getTextureHeight();
        float screenAspect = (float) width / height;
        float imageAspect = (float) textureWidth / textureHeight;
        float sourceX = 0.0f;
        float sourceY = 0.0f;
        float sourceWidth = textureWidth;
        float sourceHeight = textureHeight;
        if (imageAspect > screenAspect) {
            sourceWidth = textureHeight * screenAspect;
            sourceX = (textureWidth - sourceWidth) * 0.5f;
        } else if (imageAspect < screenAspect) {
            sourceHeight = textureWidth / screenAspect;
            sourceY = (textureHeight - sourceHeight) * 0.5f;
        }
        context.drawTexture(
                RenderLayer::getGuiTextured,
                theme.getBackground(),
                0,
                0,
                sourceX,
                sourceY,
                width,
                height,
                Math.round(sourceWidth),
                Math.round(sourceHeight),
                textureWidth,
                textureHeight
        );
        context.fill(0, 0, width, height, 0x3D071017);
    }

    private static void mainContainer(float x, float y, float width, float height) {
        DrawUtil.drawRoundBlur(x, y, width, height, 8.0f, 0xFFFFFFFF, GLASS_BLUR);
        DrawUtil.drawRound(x, y, width, height, 8.0f, rgba(48, 55, 64, 70));
    }

    private static void panel(float x, float y, float width, float height) {
        DrawUtil.drawRoundBlur(x, y, width, height, 6.0f, 0xFFFFFFFF, GLASS_BLUR);
        DrawUtil.drawRound(x, y, width, height, 6.0f, rgba(27, 31, 35, 86));
    }

    private static void headerPanel(float x, float y, float width, float height) {
        DrawUtil.drawRoundBlur(x, y, width, height, 6.5f, 0xFFFFFFFF, GLASS_BLUR);
        DrawUtil.drawRound(x, y, width, height, 6.5f, rgba(25, 29, 34, 138));
    }

    private static void previewPanel(float x, float y, float width, float height) {
        DrawUtil.drawRoundBlur(x, y, width, height, 6.0f, 0xFFFFFFFF, 24.0f);
        DrawUtil.drawRound(x, y, width, height, 6.0f, rgba(205, 224, 231, 58));
        DrawUtil.drawRound(x + 0.4f, y + 0.4f, width - 0.8f, height - 0.8f, 5.65f,
                rgba(54, 56, 61, 145));
        Vector4f headerRadius = new Vector4f(5.65f, 0.0f, 0.0f, 5.65f);
        DrawUtil.drawRoundBlur(x + 0.4f, y + 0.4f, width - 0.8f, 21.0f,
                headerRadius, 0xFFFFFFFF, 32.0f);
        DrawUtil.drawRound(x + 0.4f, y + 0.4f, width - 0.8f, 21.0f, headerRadius,
                rgba(24, 26, 30, 158));
    }

    private static void crossIcon(float x, float y, float size) {
        DrawUtil.drawText(
                evil.hatred.api.utils.clickgui.render.msdf.Fonts.CROSS_ICON.get(),
                CROSS_ICON,
                x,
                y,
                ColorProvider.getColorButton(),
                size
        );
    }

    private static void text(DrawContext context, String value, float x, float y, float size, Color color) {
        evil.hatred.api.utils.render.fonts.Fonts.SF_MEDIUM.drawText(
                context.getMatrices(), value, x, y, size * TEXT_SCALE, color
        );
    }

    private static float textWidth(String value, float size) {
        return evil.hatred.api.utils.render.fonts.Fonts.SF_MEDIUM.getWidth(value, size * TEXT_SCALE);
    }

    private static String trim(String value, float maxWidth, float size) {
        if (textWidth(value, size) <= maxWidth) {
            return value;
        }
        String result = value;
        while (!result.isEmpty() && textWidth(result + "...", size) > maxWidth) {
            result = result.substring(0, result.length() - 1);
        }
        return result + "...";
    }

    private static String cleanName(String folder) {
        String cleaned = folder.replaceFirst("^\\d+[a-zA-Z]?[_ -]*", "")
                .replace('_', ' ')
                .replace('-', ' ')
                .replaceAll("\\s+", " ")
                .strip();
        if (cleaned.isEmpty()) {
            return folder;
        }
        StringBuilder result = new StringBuilder();
        for (String word : cleaned.split(" ")) {
            if (!result.isEmpty()) {
                result.append(' ');
            }
            result.append(Character.toUpperCase(word.charAt(0)));
            if (word.length() > 1) {
                result.append(word.substring(1));
            }
        }
        return result.toString();
    }

    private static Category detectCategory(String value) {
        String words = value.toLowerCase(Locale.ROOT);
        if (containsAny(words, "wing", "elytra", "cape", "cloak")) {
            return Category.ALL;
        }
        if (containsAny(words, "script", "lua", "bends", "shader")) {
            return Category.ALL;
        }
        if (containsAny(words, "sword", "blade", "katana", "scythe", "axe", "weapon", "wrench")) {
            return Category.ALL;
        }
        if (containsAny(words, "pet", "companion", "axolotl", "turtle", "cat", "dog", "fox",
                "wolf", "fish", "rabbit", "bunny")) {
            return Category.PETS;
        }
        if (containsAny(words, "hat", "cap", "crown", "head", "beret", "leaf", "mushroom",
                "flower", "coat", "asset")) {
            return Category.ACCESSORIES;
        }
        return Category.AVATARS;
    }

    private static boolean containsAny(String value, String... needles) {
        for (String needle : needles) {
            if (value.contains(needle)) {
                return true;
            }
        }
        return false;
    }

    private static String normalize(String value) {
        return value.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]+", "");
    }

    private static boolean inside(double mouseX, double mouseY, float x, float y, float width, float height) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    private static int rgba(int red, int green, int blue, int alpha) {
        return (alpha & 0xFF) << 24 | (red & 0xFF) << 16 | (green & 0xFF) << 8 | blue & 0xFF;
    }

    private static int clamp(int value, int minimum, int maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    private enum Category {
        ALL("Settings"),
        ACCESSORIES("Head"),
        AVATARS("Models"),
        PETS("Pets");

        private final String label;

        Category(String label) {
            this.label = label;
        }
    }

    private record AvatarEntry(String name, String folder, Category category, Path path) {
    }

    private record HeaderLayout(
            float leftX,
            float leftWidth,
            float searchX,
            float searchWidth,
            float actionX,
            float actionWidth
    ) {
    }

    private record Layout(
            float x,
            float y,
            float width,
            float mainWidth,
            float height,
            float contentX,
            float contentWidth,
            float tabsY,
            float listX,
            float listWidth,
            float previewX,
            float previewWidth,
            float previewHeight,
            float bodyY,
            float bodyHeight,
            float statusY
    ) {
    }
}
