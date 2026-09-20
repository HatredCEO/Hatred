package evil.hatred.mixins.render;

import evil.hatred.api.utils.clickgui.render.builders.Builder;
import evil.hatred.api.utils.clickgui.render.renderers.LiquidGlassRenderer;
import evil.hatred.api.utils.render.RenderUtil;
import evil.hatred.client.ui.mainmenu.AccountsScreen;
import evil.hatred.client.ui.mainmenu.MainMenuTheme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerWarningScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.awt.Color;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Mixin(TitleScreen.class)
public class MixinTitleScreen {
    private static final DateTimeFormatter HATRED_TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    @Unique
    private static final float HATRED_MENU_WIDTH = 150.0f;
    @Unique
    private static final float HATRED_BUTTON_HEIGHT = 22.0f;
    @Unique
    private static final float HATRED_BUTTON_GAP = 4.0f;
    @Unique
    private static final float HATRED_ICON_ZONE_WIDTH = 26.0f;
    @Unique
    private static final String HATRED_SINGLEPLAYER_ICON = "\uE200";
    @Unique
    private static final String HATRED_MULTIPLAYER_ICON = "\uE201";
    @Unique
    private static final String HATRED_ACCOUNT_ICON = "d";
    @Unique
    private boolean hatred$themesOpen;
    @Unique
    private MainMenuTheme.Season hatred$activeSeason = MainMenuTheme.getSelected().getSeason();
    @Unique
    private float hatred$themesAnimation;
    @Unique
    private long hatred$lastFrameNanos;
    @Unique
    private final Map<String, Float> hatred$hoverAnimations = new HashMap<>();

    @Inject(method = "init", at = @At("TAIL"))
    private void replaceVanillaWidgets(CallbackInfo ci) {
        ((ScreenAccessor) this).hatred$clearChildren();
        hatred$themesOpen = false;
        hatred$activeSeason = MainMenuTheme.getSelected().getSeason();
        hatred$themesAnimation = 0.0f;
        hatred$lastFrameNanos = System.nanoTime();
        hatred$hoverAnimations.clear();
    }

    @Inject(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screen/TitleScreen;renderPanoramaBackground(Lnet/minecraft/client/gui/DrawContext;F)V",
                    shift = At.Shift.AFTER
            ),
            cancellable = true
    )
    private void renderCustomMenu(
            DrawContext context,
            int mouseX,
            int mouseY,
            float delta,
            CallbackInfo ci
    ) {
        TitleScreen screen = (TitleScreen) (Object) this;
        float x = screen.width / 2.0f - HATRED_MENU_WIDTH / 2.0f;
        float y = screen.height / 2.0f - 33.0f;

        hatred$updateAnimations();
        hatred$drawThemeBackground(context, screen, mouseX, mouseY);
        LiquidGlassRenderer.captureBackground();
        hatred$drawClock(context, screen.width / 2.0f, y - 22.0f);
        hatred$drawWideButton(context, x, y, "Singleplayer", HATRED_SINGLEPLAYER_ICON, false, mouseX, mouseY);
        hatred$drawWideButton(
                context,
                x,
                y + HATRED_BUTTON_HEIGHT + HATRED_BUTTON_GAP,
                "Multiplayer",
                HATRED_MULTIPLAYER_ICON,
                false,
                mouseX,
                mouseY
        );
        hatred$drawWideButton(
                context,
                x,
                y + (HATRED_BUTTON_HEIGHT + HATRED_BUTTON_GAP) * 2.0f,
                "Accounts",
                HATRED_ACCOUNT_ICON,
                true,
                mouseX,
                mouseY
        );
        float bottomY = y + (HATRED_BUTTON_HEIGHT + HATRED_BUTTON_GAP) * 3.0f;
        float halfWidth = (HATRED_MENU_WIDTH - HATRED_BUTTON_GAP) / 2.0f;
        hatred$drawButton(context, x, bottomY, halfWidth, HATRED_BUTTON_HEIGHT, "Settings", mouseX, mouseY);
        hatred$drawButton(
                context,
                x + halfWidth + HATRED_BUTTON_GAP,
                bottomY,
                halfWidth,
                HATRED_BUTTON_HEIGHT,
                "Quit",
                mouseX,
                mouseY
        );

        hatred$drawThemes(context, screen, mouseX, mouseY);
        ci.cancel();
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void handleCustomButtons(
            double mouseX,
            double mouseY,
            int button,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (button != 0) {
            return;
        }

        TitleScreen screen = (TitleScreen) (Object) this;
        MinecraftClient client = MinecraftClient.getInstance();
        float x = screen.width / 2.0f - HATRED_MENU_WIDTH / 2.0f;
        float y = screen.height / 2.0f - 33.0f;
        float row = HATRED_BUTTON_HEIGHT + HATRED_BUTTON_GAP;

        if (hatred$inside(mouseX, mouseY, x, y, HATRED_MENU_WIDTH, HATRED_BUTTON_HEIGHT)) {
            client.setScreen(new SelectWorldScreen(screen));
            cir.setReturnValue(true);
            return;
        }
        if (hatred$inside(mouseX, mouseY, x, y + row, HATRED_MENU_WIDTH, HATRED_BUTTON_HEIGHT)) {
            Screen multiplayer = client.options.skipMultiplayerWarning
                    ? new MultiplayerScreen(screen)
                    : new MultiplayerWarningScreen(screen);
            client.setScreen(multiplayer);
            cir.setReturnValue(true);
            return;
        }
        if (hatred$inside(mouseX, mouseY, x, y + row * 2.0f, HATRED_MENU_WIDTH, HATRED_BUTTON_HEIGHT)) {
            hatred$openAccounts(client, screen);
            cir.setReturnValue(true);
            return;
        }
        float bottomY = y + row * 3.0f;
        float halfWidth = (HATRED_MENU_WIDTH - HATRED_BUTTON_GAP) / 2.0f;
        if (hatred$inside(mouseX, mouseY, x, bottomY, halfWidth, HATRED_BUTTON_HEIGHT)) {
            client.setScreen(new OptionsScreen(screen, client.options));
            cir.setReturnValue(true);
            return;
        }
        if (hatred$inside(
                mouseX,
                mouseY,
                x + halfWidth + HATRED_BUTTON_GAP,
                bottomY,
                halfWidth,
                HATRED_BUTTON_HEIGHT
        )) {
            client.scheduleStop();
            cir.setReturnValue(true);
            return;
        }

        float themesX = screen.width - 116.0f;
        float themesY = screen.height - 28.0f;
        if (hatred$inside(mouseX, mouseY, themesX, themesY, 110.0f, HATRED_BUTTON_HEIGHT)) {
            hatred$themesOpen = !hatred$themesOpen;
            cir.setReturnValue(true);
            return;
        }

        if (hatred$themesOpen && hatred$themesAnimation > 0.35f) {
            MainMenuTheme.Season[] seasons = MainMenuTheme.Season.values();
            float eased = hatred$smoothStep(hatred$themesAnimation);
            for (int i = 0; i < seasons.length; i++) {
                float distance = (seasons.length - i) * (HATRED_BUTTON_HEIGHT + 2.0f);
                float itemY = themesY - distance * eased;
                if (hatred$inside(mouseX, mouseY, themesX, itemY, 110.0f, HATRED_BUTTON_HEIGHT)) {
                    hatred$activeSeason = seasons[i];
                    cir.setReturnValue(true);
                    return;
                }
            }

            float themeX = themesX - 112.0f * eased;
            int themeIndex = 0;
            for (MainMenuTheme theme : MainMenuTheme.values()) {
                if (theme.getSeason() != hatred$activeSeason) {
                    continue;
                }

                float distance = (++themeIndex) * (HATRED_BUTTON_HEIGHT + 2.0f);
                float itemY = themesY - distance * eased;
                if (hatred$inside(mouseX, mouseY, themeX, itemY, 110.0f, HATRED_BUTTON_HEIGHT)) {
                    MainMenuTheme.setSelected(theme);
                    hatred$themesOpen = false;
                    cir.setReturnValue(true);
                    return;
                }
            }
        }
    }

    @Unique
    private void hatred$drawClock(DrawContext context, float centerX, float y) {
        String time = LocalTime.now().format(HATRED_TIME_FORMAT);
        float size = 10.0f;
        float width = evil.hatred.api.utils.render.fonts.Fonts.SF_SEMIBOLD.getWidth(time, size);
        evil.hatred.api.utils.render.fonts.Fonts.SF_SEMIBOLD.drawText(
                context.getMatrices(),
                time,
                centerX - width / 2.0f,
                y,
                size,
                new Color(245, 245, 248, 240)
        );
    }

    @Unique
    private void hatred$drawThemeBackground(DrawContext context, TitleScreen screen, double mouseX, double mouseY) {
        MainMenuTheme theme = MainMenuTheme.getSelected();
        int textureWidth = theme.getTextureWidth();
        int textureHeight = theme.getTextureHeight();

        float screenAspect = (float) screen.width / screen.height;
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
                screen.width,
                screen.height,
                Math.round(sourceWidth),
                Math.round(sourceHeight),
                textureWidth,
                textureHeight
        );
        context.fill(0, 0, screen.width, screen.height, 0x22000000);
    }

    @Unique
    private void hatred$drawWideButton(
            DrawContext context,
            float x,
            float y,
            String label,
            String icon,
            boolean categoryIcon,
            double mouseX,
            double mouseY
    ) {
        boolean hovered = hatred$inside(mouseX, mouseY, x, y, HATRED_MENU_WIDTH, HATRED_BUTTON_HEIGHT);
        float hover = hatred$animateHover("main:" + label, hovered);
        hatred$drawButtonSurface(context, x, y, HATRED_MENU_WIDTH, HATRED_BUTTON_HEIGHT, hover);

        float textX = x + HATRED_ICON_ZONE_WIDTH + 7.0f;
        float iconSize = categoryIcon ? 14.0f : 11.0f;
        float visualIconWidth = categoryIcon ? 8.944f : 10.389f;
        float iconX = x + (HATRED_ICON_ZONE_WIDTH - visualIconWidth) / 2.0f;
        float iconY = categoryIcon ? y + 4.0f : y + 5.3f;
        Builder.text()
                    .font(categoryIcon
                            ? evil.hatred.api.utils.clickgui.render.msdf.Fonts.CATEGORY_ICONS.get()
                            : evil.hatred.api.utils.clickgui.render.msdf.Fonts.MAIN_MENU_ICONS.get())
                    .text(icon)
                    .size(iconSize)
                    .thickness(0.05f)
                    .smoothness(0.45f)
                    .color(hatred$mixColor(
                            new Color(220, 220, 228, 205),
                            new Color(91, 218, 235, 255),
                            hover
                    ))
                    .build()
                    .render(
                            context.getMatrices().peek().getPositionMatrix(),
                            iconX,
                            iconY
                    );

        context.fill(
                Math.round(x + HATRED_ICON_ZONE_WIDTH),
                Math.round(y + 4.0f),
                Math.round(x + HATRED_ICON_ZONE_WIDTH + 1.0f),
                Math.round(y + HATRED_BUTTON_HEIGHT - 4.0f),
                hatred$mixColor(
                        new Color(255, 255, 255, 48),
                        new Color(255, 255, 255, 92),
                        hover
                ).getRGB()
        );
        hatred$drawLabel(
                context,
                label,
                textX,
                y,
                HATRED_MENU_WIDTH - HATRED_ICON_ZONE_WIDTH - 7.0f,
                hover,
                false
        );
    }

    @Unique
    private void hatred$drawButton(
            DrawContext context,
            float x,
            float y,
            float width,
            float height,
            String label,
            double mouseX,
            double mouseY
    ) {
        boolean hovered = hatred$inside(mouseX, mouseY, x, y, width, height);
        float hover = hatred$animateHover("button:" + label, hovered);
        hatred$drawButtonSurface(context, x, y, width, height, hover);
        hatred$drawLabel(context, label, x, y, width, hover, true);
    }

    @Unique
    private void hatred$drawButtonSurface(
            DrawContext context,
            float x,
            float y,
            float width,
            float height,
            float hover
    ) {
        hatred$drawButtonGlass(context, x, y, width, height);
        RenderUtil.RECT.draw(
                context.getMatrices(),
                x,
                y,
                width,
                height,
                5.0f,
                hatred$mixColor(
                        new Color(255, 255, 255, 42),
                        new Color(180, 188, 211, 92),
                        hover
                )
        );
        RenderUtil.RECT.draw(
                context.getMatrices(),
                x + 0.8f,
                y + 0.8f,
                width - 1.6f,
                height - 1.6f,
                4.4f,
                hatred$mixColor(
                        new Color(13, 12, 19, 96),
                        new Color(69, 74, 91, 132),
                        hover
                )
        );
    }

    @Unique
    private void hatred$drawButtonGlass(
            DrawContext context,
            float x,
            float y,
            float width,
            float height
    ) {
        LiquidGlassRenderer.draw(
                context.getMatrices().peek().getPositionMatrix(),
                x,
                y,
                width,
                height,
                5.0f,
                0.94f
        );
    }

    @Unique
    private void hatred$drawLabel(
            DrawContext context,
            String label,
            float x,
            float y,
            float width,
            float hover,
            boolean centered
    ) {
        float size = 7.4f;
        float textWidth = evil.hatred.api.utils.render.fonts.Fonts.SF_MEDIUM.getWidth(label, size);
        float textX = centered ? x + (width - textWidth) / 2.0f : x;
        evil.hatred.api.utils.render.fonts.Fonts.SF_MEDIUM.drawText(
                context.getMatrices(),
                label,
                textX,
                y + 7.2f,
                size,
                hatred$mixColor(
                        new Color(242, 242, 246, 225),
                        new Color(255, 255, 255, 255),
                        hover
                )
        );
    }

    @Unique
    private void hatred$drawThemes(DrawContext context, TitleScreen screen, double mouseX, double mouseY) {
        float x = screen.width - 116.0f;
        float y = screen.height - 28.0f;
        if (hatred$themesAnimation > 0.01f) {
            MainMenuTheme.Season[] seasons = MainMenuTheme.Season.values();
            float eased = hatred$smoothStep(hatred$themesAnimation);
            for (int i = 0; i < seasons.length; i++) {
                MainMenuTheme.Season season = seasons[i];
                float distance = (seasons.length - i) * (HATRED_BUTTON_HEIGHT + 2.0f);
                float itemY = y - distance * eased;
                hatred$drawSeasonButton(context, x, itemY, season, mouseX, mouseY);
            }

            float themeX = x - 112.0f * eased;
            int themeIndex = 0;
            for (MainMenuTheme theme : MainMenuTheme.values()) {
                if (theme.getSeason() != hatred$activeSeason) {
                    continue;
                }

                float distance = (++themeIndex) * (HATRED_BUTTON_HEIGHT + 2.0f);
                float itemY = y - distance * eased;
                hatred$drawThemeButton(
                        context,
                        themeX,
                        itemY,
                        theme,
                        mouseX,
                        mouseY
                );
            }
        }
        hatred$drawButton(context, x, y, 110.0f, HATRED_BUTTON_HEIGHT, "Themes", mouseX, mouseY);
    }

    @Unique
    private void hatred$drawSeasonButton(
            DrawContext context,
            float x,
            float y,
            MainMenuTheme.Season season,
            double mouseX,
            double mouseY
    ) {
        boolean selected = season == hatred$activeSeason;
        boolean hovered = hatred$inside(mouseX, mouseY, x, y, 110.0f, HATRED_BUTTON_HEIGHT);
        float hover = hatred$animateHover("season:" + season.name(), hovered);

        if (selected) {
            hatred$drawButtonGlass(context, x, y, 110.0f, HATRED_BUTTON_HEIGHT);
            RenderUtil.RECT.draw(
                    context.getMatrices(),
                    x,
                    y,
                    110.0f,
                    HATRED_BUTTON_HEIGHT,
                    5.0f,
                    hatred$mixColor(
                            new Color(35, 145, 148, 125),
                            new Color(46, 164, 167, 155),
                            hover
                    )
            );
        } else {
            hatred$drawButtonSurface(context, x, y, 110.0f, HATRED_BUTTON_HEIGHT, hover);
        }

        Color textColor = selected
                ? new Color(235, 255, 255, 255)
                : hatred$mixColor(new Color(242, 242, 246, 225), Color.WHITE, hover);
        evil.hatred.api.utils.render.fonts.Fonts.SF_MEDIUM.drawText(
                context.getMatrices(),
                season.getDisplayName(),
                x + 8.0f,
                y + 7.2f,
                7.4f,
                textColor
        );
    }

    @Unique
    private void hatred$drawThemeButton(
            DrawContext context,
            float x,
            float y,
            MainMenuTheme theme,
            double mouseX,
            double mouseY
    ) {
        boolean selected = theme == MainMenuTheme.getSelected();
        boolean hovered = hatred$inside(mouseX, mouseY, x, y, 110.0f, HATRED_BUTTON_HEIGHT);
        float hover = hatred$animateHover("theme:" + theme.name(), hovered);

        if (selected) {
            hatred$drawButtonGlass(context, x, y, 110.0f, HATRED_BUTTON_HEIGHT);
            RenderUtil.RECT.draw(
                    context.getMatrices(),
                    x,
                    y,
                    110.0f,
                    HATRED_BUTTON_HEIGHT,
                    5.0f,
                    hatred$mixColor(
                            new Color(35, 145, 148, 125),
                            new Color(46, 164, 167, 155),
                            hover
                    )
            );
            RenderUtil.RECT.draw(
                    context.getMatrices(),
                    x + 0.8f,
                    y + 0.8f,
                    108.4f,
                    HATRED_BUTTON_HEIGHT - 1.6f,
                    4.4f,
                    hatred$mixColor(
                            new Color(42, 153, 155, 108),
                            new Color(53, 174, 176, 145),
                            hover
                    )
            );
        } else {
            hatred$drawButtonSurface(context, x, y, 110.0f, HATRED_BUTTON_HEIGHT, hover);
        }

        float size = 7.4f;
        Color textColor = selected
                ? new Color(235, 255, 255, 255)
                : hatred$mixColor(new Color(242, 242, 246, 225), Color.WHITE, hover);
        evil.hatred.api.utils.render.fonts.Fonts.SF_MEDIUM.drawText(
                context.getMatrices(),
                theme.getDisplayName(),
                x + 8.0f,
                y + 7.2f,
                size,
                textColor
        );

        if (selected) {
            String check = "✓";
            float checkWidth = evil.hatred.api.utils.render.fonts.Fonts.SF_MEDIUM.getWidth(check, 8.0f);
            evil.hatred.api.utils.render.fonts.Fonts.SF_MEDIUM.drawText(
                    context.getMatrices(),
                    check,
                    x + 102.0f - checkWidth,
                    y + 6.5f,
                    8.0f,
                    new Color(193, 244, 246, 255)
            );
        }
    }

    @Unique
    private void hatred$updateAnimations() {
        long now = System.nanoTime();
        float deltaSeconds = hatred$lastFrameNanos == 0L
                ? 0.0f
                : Math.min((now - hatred$lastFrameNanos) / 1_000_000_000.0f, 0.05f);
        hatred$lastFrameNanos = now;

        float target = hatred$themesOpen ? 1.0f : 0.0f;
        float factor = 1.0f - (float) Math.exp(-12.0f * deltaSeconds);
        hatred$themesAnimation += (target - hatred$themesAnimation) * factor;
        if (Math.abs(target - hatred$themesAnimation) < 0.002f) {
            hatred$themesAnimation = target;
        }
    }

    @Unique
    private float hatred$animateHover(String key, boolean hovered) {
        float current = hatred$hoverAnimations.getOrDefault(key, 0.0f);
        float target = hovered ? 1.0f : 0.0f;
        float next = current + (target - current) * 0.22f;
        if (Math.abs(target - next) < 0.01f) {
            next = target;
        }
        hatred$hoverAnimations.put(key, next);
        return hatred$smoothStep(next);
    }

    @Unique
    private static float hatred$smoothStep(float value) {
        float clamped = Math.max(0.0f, Math.min(1.0f, value));
        return clamped * clamped * (3.0f - 2.0f * clamped);
    }

    @Unique
    private static Color hatred$mixColor(Color from, Color to, float progress) {
        float value = Math.max(0.0f, Math.min(1.0f, progress));
        return new Color(
                Math.round(from.getRed() + (to.getRed() - from.getRed()) * value),
                Math.round(from.getGreen() + (to.getGreen() - from.getGreen()) * value),
                Math.round(from.getBlue() + (to.getBlue() - from.getBlue()) * value),
                Math.round(from.getAlpha() + (to.getAlpha() - from.getAlpha()) * value)
        );
    }

    @Unique
    private void hatred$openAccounts(MinecraftClient client, Screen parent) {
        client.setScreen(new AccountsScreen(parent));
    }

    @Unique
    private static boolean hatred$inside(
            double mouseX,
            double mouseY,
            float x,
            float y,
            float width,
            float height
    ) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }
}
