package evil.hatred.client.ui.interface2;

import evil.hatred.api.utils.clickgui.render.providers.ColorProvider;
import evil.hatred.api.utils.other.TPSTracker;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.util.Identifier;
import ru.metaculture.profile.Profile;

public final class Interface2Watermark {
    private static final Interface2Watermark INSTANCE = new Interface2Watermark();

    private static final float HUD_SCALE = 1.05F;
    // Match the visual text scale used by Effects/Keybinds.  The old compounded
    // CONTENT_SCALE made watermark labels look heavier and slightly oversized.
    private static final float FONT_SIZE = 8.05F * HUD_SCALE;
    private static final float HEIGHT = 10.6F * HUD_SCALE;
    private static final float HORIZONTAL_PADDING = 2.4F * HUD_SCALE;
    private static final float SEGMENT_GAP = 3.5F * HUD_SCALE;
    private static final float ICON_TEXT_GAP = 1.6F * HUD_SCALE;
    private static final float CORNER_RADIUS = 5.5F * HUD_SCALE;
    private static final float SHADOW_SPREAD = 6.6F * HUD_SCALE;
    private static final int SHADOW_COLOR = 0x800A0A0D;
    private static final int BACKGROUND_COLOR = 0xE80A0A0D;

    private static final Identifier FONT_TEXTURE = Identifier.of("modid", "fonts/msdf/inter/font.png");
    private static final Identifier FONT_DATA = Identifier.of("modid", "fonts/msdf/inter/font.json");

    private static final Identifier LOGO_H_TEXTURE = Identifier.of("modid", "fonts/msdf/custom_logo_h/font.png");
    private static final Identifier LOGO_H_DATA = Identifier.of("modid", "fonts/msdf/custom_logo_h/font.json");

    private static final Identifier ICON_LAPTOP_TEXTURE = Identifier.of("modid", "fonts/msdf/custom_icon_laptop/font.png");
    private static final Identifier ICON_LAPTOP_DATA = Identifier.of("modid", "fonts/msdf/custom_icon_laptop/font.json");

    private static final Identifier ICON_WIFI_TEXTURE = Identifier.of("modid", "fonts/msdf/custom_icon_wifi/font.png");
    private static final Identifier ICON_WIFI_DATA = Identifier.of("modid", "fonts/msdf/custom_icon_wifi/font.json");

    private static final Identifier ICON_TPS_TEXTURE = Identifier.of("modid", "fonts/msdf/custom_icon_tps/font.png");
    private static final Identifier ICON_TPS_DATA = Identifier.of("modid", "fonts/msdf/custom_icon_tps/font.json");

    private Interface2Font font;
    private Interface2Font logoHFont;
    private Interface2Font laptopIconFont;
    private Interface2Font wifiIconFont;
    private Interface2Font tpsIconFont;

    private float fpsAnimation = 1.0F;
    private float pingAnimation = 1.0F;
    private float tpsAnimation = 1.0F;
    private float animatedWidth = 90.0F * HUD_SCALE;
    private String username = "Player";
    private String fpsText = "0 FPS";
    private String pingText = "0 ms";
    private String tpsText = "20.0 TPS";
    private float userWidth;
    private float fpsWidth;
    private float pingWidth;
    private float tpsWidth;
    private long nextInformationRefreshNanos;
    private long lastAnimationNanos = System.nanoTime();

    private Interface2Watermark() {
    }

    public static Interface2Watermark getInstance() {
        return INSTANCE;
    }

    public float getWidth() {
        return animatedWidth;
    }

    public float getHeight() {
        return HEIGHT;
    }

    private void ensureFonts() {
        if (MinecraftClient.getInstance().getResourceManager() == null) return;
        font = Interface2Fonts.text();
        if (logoHFont == null) {
            try { logoHFont = new Interface2Font(LOGO_H_TEXTURE, LOGO_H_DATA); } catch (Exception ignored) {}
        }
        if (laptopIconFont == null) {
            try { laptopIconFont = new Interface2Font(ICON_LAPTOP_TEXTURE, ICON_LAPTOP_DATA); } catch (Exception ignored) {}
        }
        if (wifiIconFont == null) {
            try { wifiIconFont = new Interface2Font(ICON_WIFI_TEXTURE, ICON_WIFI_DATA); } catch (Exception ignored) {}
        }
        if (tpsIconFont == null) {
            try { tpsIconFont = new Interface2Font(ICON_TPS_TEXTURE, ICON_TPS_DATA); } catch (Exception ignored) {}
        }
    }

    public void render(DrawContext context, float x, float y) {
        ensureFonts();
        if (font == null) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        updateAnimations();
        updateInformation(font);

        float iconSize = 8.03F * HUD_SCALE;
        float pingIconSize = 8.03F * HUD_SCALE;
        float logoSize = FONT_SIZE * 1.45F;
        float avatarSize = 8.03F * HUD_SCALE;

        float logoWidth = logoHFont != null ? logoHFont.width("h", logoSize) : logoSize;
        float laptopWidth = laptopIconFont != null ? laptopIconFont.width("l", iconSize) : iconSize;
        float wifiWidth = wifiIconFont != null ? wifiIconFont.width("w", pingIconSize) : pingIconSize;
        float tpsIconWidth = tpsIconFont != null ? tpsIconFont.width("t", iconSize) : iconSize;

        float targetWidth = HORIZONTAL_PADDING * 2.0F + logoWidth + SEGMENT_GAP + avatarSize + ICON_TEXT_GAP + userWidth;
        if (fpsAnimation > 0.001F) {
            targetWidth += (SEGMENT_GAP + laptopWidth + ICON_TEXT_GAP + fpsWidth) * fpsAnimation;
        }
        if (pingAnimation > 0.001F) {
            targetWidth += (SEGMENT_GAP + wifiWidth + ICON_TEXT_GAP + pingWidth) * pingAnimation;
        }
        if (tpsAnimation > 0.001F) {
            targetWidth += (SEGMENT_GAP + tpsIconWidth + ICON_TEXT_GAP + tpsWidth) * tpsAnimation;
        }

        animatedWidth = animate(animatedWidth, targetWidth, 18.0F, frameDeltaSeconds());
        float width = animatedWidth;
        int accent = ColorProvider.getColorClient();
        if (accent == 0) {
            accent = 0xFFE97AF8;
        }

        float radius = Interface2Render.getRounding(CORNER_RADIUS);
        Interface2Render.softShadow(context, x, y, width, HEIGHT, radius, SHADOW_SPREAD, SHADOW_COLOR);
        Interface2Render.background(context, x, y, width, HEIGHT, radius, BACKGROUND_COLOR);
        // dissolve edge — grainy fade at panel boundary using a low-alpha accent color overlay
        Interface2Render.edgeDissolve(context, x, y, width, HEIGHT, radius, 5.0F,
                ColorProvider.setAlpha(accent, 55));

        float currentX = x + HORIZONTAL_PADDING;
        float centerY = y + HEIGHT * 0.5F;
        float commonBaseline = font.centeredBaseline("H", FONT_SIZE, centerY);

        // 1. "H" Logo in Accent Color
        if (logoHFont != null) {
            float baseline = logoHFont.centeredBaseline("h", logoSize, centerY);
            logoHFont.draw(context, "h", currentX, baseline, logoSize, accent, 0.0F, 0.05F);
        }
        currentX += logoWidth + SEGMENT_GAP;

        // 2. User Avatar Circle & Discord/Player Name in White
        float avatarY = centerY - avatarSize * 0.5F;
        if (mc.player != null) {
            Interface2Render.roundedRect(context, currentX, avatarY, avatarSize, avatarSize, avatarSize * 0.5F, 0xFF202025);
            try {
                PlayerSkinDrawer.draw(context, mc.player.getSkinTextures(), Math.round(currentX), Math.round(avatarY), Math.round(avatarSize));
            } catch (Exception ignored) {
            }
        } else {
            Interface2Render.roundedRect(context, currentX, avatarY, avatarSize, avatarSize, avatarSize * 0.5F, accent);
        }
        currentX += avatarSize + ICON_TEXT_GAP;

        font.draw(context, username, currentX, commonBaseline, FONT_SIZE, 0xFFFFFFFF, 0.0F, 0.05F);
        currentX += userWidth;

        // 3. FPS Segment
        if (fpsAnimation > 0.001F) {
            currentX += SEGMENT_GAP * fpsAnimation;
            if (laptopIconFont != null) {
                float baseline = laptopIconFont.centeredBaseline("l", iconSize, centerY);
                laptopIconFont.draw(context, "l", currentX, baseline, iconSize, withAlpha(accent, fpsAnimation), 0.0F, 0.05F);
            }
            currentX += (laptopWidth + ICON_TEXT_GAP) * fpsAnimation;
            font.draw(context, fpsText, currentX, commonBaseline, FONT_SIZE, withAlpha(0xFFFFFFFF, fpsAnimation), 0.0F, 0.05F);
            currentX += fpsWidth * fpsAnimation;
        }

        // 4. Ping Segment
        if (pingAnimation > 0.001F) {
            currentX += SEGMENT_GAP * pingAnimation;
            if (wifiIconFont != null) {
                float baseline = wifiIconFont.centeredBaseline("w", pingIconSize, centerY);
                wifiIconFont.draw(context, "w", currentX, baseline, pingIconSize, withAlpha(accent, pingAnimation), 0.0F, 0.05F);
            }
            currentX += (wifiWidth + ICON_TEXT_GAP) * pingAnimation;
            font.draw(context, pingText, currentX, commonBaseline, FONT_SIZE, withAlpha(0xFFFFFFFF, pingAnimation), 0.0F, 0.05F);
            currentX += pingWidth * pingAnimation;
        }

        // 5. TPS Segment
        if (tpsAnimation > 0.001F) {
            currentX += SEGMENT_GAP * tpsAnimation;
            if (tpsIconFont != null) {
                float baseline = tpsIconFont.centeredBaseline("t", iconSize, centerY);
                tpsIconFont.draw(context, "t", currentX, baseline, iconSize, withAlpha(accent, tpsAnimation), 0.0F, 0.05F);
            }
            currentX += (tpsIconWidth + ICON_TEXT_GAP) * tpsAnimation;
            font.draw(context, tpsText, currentX, commonBaseline, FONT_SIZE, withAlpha(0xFFFFFFFF, tpsAnimation), 0.0F, 0.05F);
        }

        Interface2Font.flushPending();
    }

    private void updateInformation(Interface2Font font) {
        long now = System.nanoTime();
        if (now < nextInformationRefreshNanos) {
            return;
        }
        nextInformationRefreshNanos = now + 100_000_000L;
        MinecraftClient mc = MinecraftClient.getInstance();

        String profName = Profile.getUsername();
        if (profName != null && !profName.isBlank()) {
            username = profName;
        } else if (mc.getSession() != null && mc.getSession().getUsername() != null && !mc.getSession().getUsername().isBlank()) {
            username = mc.getSession().getUsername();
        } else if (mc.player != null) {
            username = mc.player.getName().getString();
        } else {
            username = "Player";
        }

        fpsText = mc.getCurrentFps() + " FPS";

        int ping = 0;
        if (mc.getNetworkHandler() != null && mc.player != null) {
            PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null) {
                ping = entry.getLatency();
            }
        }
        pingText = ping + " ms";

        TPSTracker tracker = TPSTracker.getInstance();
        float roundedTps = tracker != null ? Math.round(tracker.getTps() * 10.0F) / 10.0F : 20.0F;
        tpsText = roundedTps + " TPS";

        userWidth = font.width(username, FONT_SIZE);
        fpsWidth = font.width(fpsText, FONT_SIZE);
        pingWidth = font.width(pingText, FONT_SIZE);
        tpsWidth = font.width(tpsText, FONT_SIZE);
    }

    private void updateAnimations() {
        float deltaSeconds = animationDeltaSeconds();
        fpsAnimation = animate(fpsAnimation, 1.0F, 15.0F, deltaSeconds);
        pingAnimation = animate(pingAnimation, 1.0F, 15.0F, deltaSeconds);
        tpsAnimation = animate(tpsAnimation, 1.0F, 15.0F, deltaSeconds);
    }

    private float animationDeltaSeconds() {
        long now = System.nanoTime();
        float deltaSeconds = Math.min(0.05F, Math.max(0.0F, (now - lastAnimationNanos) / 1_000_000_000.0F));
        lastAnimationNanos = now;
        return deltaSeconds;
    }

    private float frameDeltaSeconds() {
        return Math.min(0.05F, 1.0F / Math.max(20.0F, MinecraftClient.getInstance().getCurrentFps()));
    }

    private static float animate(float current, float target, float speed, float deltaSeconds) {
        float value = current + (target - current) * (1.0F - (float) Math.exp(-speed * deltaSeconds));
        return Math.abs(value - target) < 0.001F ? target : value;
    }

    private static int withAlpha(int color, float multiplier) {
        int alpha = Math.round((color >>> 24) * Math.max(0.0F, Math.min(1.0F, multiplier)));
        return alpha << 24 | color & 0x00FFFFFF;
    }
}
