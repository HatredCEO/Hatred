package evil.hatred.client.modules.impl.render;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.render.Render2DEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleManager;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.MultiBooleanSetting;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.api.system.backend.KeyStorage;
import evil.hatred.api.system.configs.StaffManager;
import evil.hatred.api.utils.clickgui.render.builders.Builder;
import evil.hatred.api.utils.clickgui.render.builders.states.QuadColorState;
import evil.hatred.api.utils.clickgui.render.builders.states.QuadRadiusState;
import evil.hatred.api.utils.clickgui.render.builders.states.SizeState;
import evil.hatred.api.utils.clickgui.render.math.Animation;
import evil.hatred.api.utils.clickgui.render.math.Easing;
import evil.hatred.api.utils.clickgui.render.math.Scissor;
import evil.hatred.api.utils.clickgui.render.msdf.Fonts;
import evil.hatred.api.utils.clickgui.render.providers.ColorProvider;
import evil.hatred.api.utils.clickgui.render.renderers.DrawUtil;
import evil.hatred.api.utils.clickgui.render.renderers.IRenderer;
import evil.hatred.api.utils.draggable.DragManager;
import evil.hatred.api.utils.draggable.Draggable;
import evil.hatred.client.modules.impl.combat.KillAura;
import evil.hatred.client.modules.impl.other.HPFixer;
import evil.hatred.client.modules.impl.other.NameProtect;
import com.mojang.blaze3d.systems.RenderSystem;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.GameMode;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;
import ru.metaculture.profile.Profile;

@ModuleRegister(name = "Interface", category = Category.RENDER, description = "đ×Đéđżđ▒ĐÇđ░đÂđ░đÁĐé đ▓Đőđ▒ĐÇđ░đŻđŻĐőđÁ ĐŹđ╗đÁđ╝đÁđŻĐéĐő đŞđŻĐéđÁĐÇĐäđÁđ╣Đüđ░ đŻđ░ ĐŹđ║ĐÇđ░đŻđÁ")
public class Interface extends Module {
    private static final Interface INSTANCE = new Interface();
    private static final String WATERMARK_TEXT = "Release";
    private static final Identifier TARGET_HUD_GLOW_TEXTURE = Identifier.of("mre", "images/glow.png");
    private static final float WATERMARK_HEIGHT = 15.0f;
    private static final float LOGO_SIZE = 11.0f;
    private static final float HOTKEYS_LEFT_PADDING = 3.5f;
    private static final float HOTKEYS_RIGHT_PADDING = 3.0f;
    private static final float HOTKEYS_COLUMN_GAP = 7.0f;
    private static final float HOTKEYS_BIND_TEXT_OFFSET_X = 0.5f;
    private static final float HOTKEYS_MODE_MENU_WIDTH = 118.0f;
    private static final float HOTKEYS_MODE_MENU_HEIGHT = 78.0f;
    private static final float HOTKEYS_MODE_MENU_OLD_HEIGHT = 41.0f;
    private static final float HOTKEYS_MODE_MENU_HATRED_HEIGHT = 121.0f;
    private static final float HOTKEYS_MODE_BUTTON_Y = 13.0f;
    private static final float HOTKEYS_MODE_BUTTON_HEIGHT = 11.0f;
    private static final float HOTKEYS_MODE_BUTTON_GAP = 2.0f;
    private static final float TARGET_MODE_MENU_WIDTH = 118.0f;
    private static final float TARGET_MODE_MENU_HEIGHT = 100.0f;
    private static final float TARGET_MODE_MENU_OLD_HEIGHT = 55.0f;
    private static final float TARGET_MODE_MENU_HATRED_HEIGHT = 121.0f;
    private static final float WATERMARK_MODE_MENU_WIDTH = 118.0f;
    private static final float WATERMARK_MODE_MENU_HEIGHT = 30.0f;
    private static final float WATERMARK_MODE_MENU_HATRED_HEIGHT = 121.0f;
    private static final float POTIONS_MODE_MENU_WIDTH = 118.0f;
    private static final float POTIONS_MODE_MENU_HEIGHT = 99.0f;
    private static final float POTIONS_MODE_MENU_DEFAULT_HEIGHT = 54.0f;
    private static final float POTIONS_MODE_MENU_OLD_HEIGHT = 41.0f;
    private static final float POTIONS_MODE_MENU_CELESTIAL_HEIGHT = 41.0f;
    private static final float POTIONS_MODE_MENU_HATRED_HEIGHT = 121.0f;
    private static final float STAFF_MODE_MENU_WIDTH = 86.0f;
    private static final float STAFF_MODE_MENU_HEIGHT = 28.0f;
    private static final float DRAG_SNAP_DISTANCE = 5.0f;

    private final MultiBooleanSetting elements = new MultiBooleanSetting("Elements").value(
            new BooleanSetting("Watermark").value(true),
            new BooleanSetting("Binds").value(true),
            new BooleanSetting("Target Hud").value(true),
            new BooleanSetting("Array List").value(true),
            new BooleanSetting("Coords").value(true),
            new BooleanSetting("Potions").value(true),
            new BooleanSetting("StaffList").value(true),
            new BooleanSetting("Server Helper").value(true),
            new BooleanSetting("Hotbar").value(true),
            new BooleanSetting("Media Player").value(true)
    );
    private final ModeSetting hotkeysModeSetting = new ModeSetting("Hotkeys Mode").value("Hatred").values("Hatred", "Pol", "Modern", "Old", "Celka").setVisible(() -> false);
    private final ModeSetting targetModeSetting = new ModeSetting("Target Hud Mode").value("Hatred").values("Hatred", "Pol", "Old", "Nurik", "Moonward", "Celka", "Akr").setVisible(() -> false);
    private final ModeSetting watermarkModeSetting = new ModeSetting("Watermark Mode").value("Hatred").values("Hatred", "Pol", "Old", "Celka").setVisible(() -> false);
    private final ModeSetting potionsModeSetting = new ModeSetting("Potions Mode").value("Hatred").values("Hatred", "Pol", "Old", "Weird", "Modern", "Celka").setVisible(() -> false);
    private final ModeSetting staffModeSetting = new ModeSetting("StaffList Mode").value("Default").values("Default", "Celka").setVisible(() -> false);
    private final BooleanSetting hotkeysBackgroundBlur = new BooleanSetting("Hotkeys Background Blur").value(true).setVisible(() -> false);
    private final SliderSetting hotkeysBackgroundOpacity = new SliderSetting("Hotkeys Background Opacity").value(0.5f).range(0.05f, 1.0f).step(0.01f).setVisible(() -> false);
    private final BooleanSetting hotkeysIconLeft = new BooleanSetting("Hotkeys Icon Left").value(false).setVisible(() -> false);
    private final BooleanSetting potionsIconLeft = new BooleanSetting("Potions Icon Left").value(false).setVisible(() -> false);
    private final BooleanSetting potionsPotionLeft = new BooleanSetting("Potions Potion Left").value(false).setVisible(() -> false);
    private final BooleanSetting potionsBackgroundBlur = new BooleanSetting("Potions Background Blur").value(true).setVisible(() -> false);
    private final SliderSetting potionsBackgroundOpacity = new SliderSetting("Potions Background Opacity").value(0.5f).range(0.05f, 1.0f).step(0.01f).setVisible(() -> false);
    private final BooleanSetting potionsDefaultShowIcon = new BooleanSetting("Potions Default Show Icon").value(true).setVisible(() -> false);
    private final BooleanSetting targetBackgroundBlur = new BooleanSetting("Target Hud Background Blur").value(true).setVisible(() -> false);
    private final SliderSetting targetBackgroundOpacity = new SliderSetting("Target Hud Background Opacity").value(0.5f).range(0.05f, 1.0f).step(0.01f).setVisible(() -> false);
    private final BooleanSetting targetShowEquipment = new BooleanSetting("Target Hud Show Equipment").value(true).setVisible(() -> false);
    private final SliderSetting targetHatredRounding = new SliderSetting("Target Hud Hatred Rounding").value(5.5f).range(0.0f, 15.0f).step(0.5f).setVisible(() -> false);
    private final BooleanSetting targetHatredGlow = new BooleanSetting("Target Hud Hatred Glow").value(true).setVisible(() -> false);
    private final SliderSetting targetHatredOpacity = new SliderSetting("Target Hud Hatred Opacity").value(1.0f).range(0.0f, 1.0f).step(0.01f).setVisible(() -> false);
    private final BooleanSetting targetHatredBlur = new BooleanSetting("Target Hud Hatred Blur").value(true).setVisible(() -> false);
    private final SliderSetting potionsHatredRounding = new SliderSetting("Potions Hatred Rounding").value(5.5f).range(0.0f, 15.0f).step(0.5f).setVisible(() -> false);
    private final BooleanSetting potionsHatredGlow = new BooleanSetting("Potions Hatred Glow").value(true).setVisible(() -> false);
    private final SliderSetting potionsHatredOpacity = new SliderSetting("Potions Hatred Opacity").value(1.0f).range(0.0f, 1.0f).step(0.01f).setVisible(() -> false);
    private final BooleanSetting potionsHatredBlur = new BooleanSetting("Potions Hatred Blur").value(true).setVisible(() -> false);
    private final SliderSetting hotkeysHatredRounding = new SliderSetting("Hotkeys Hatred Rounding").value(5.5f).range(0.0f, 15.0f).step(0.5f).setVisible(() -> false);
    private final SliderSetting hotkeysHatredOpacity = new SliderSetting("Hotkeys Hatred Opacity").value(1.0f).range(0.0f, 1.0f).step(0.01f).setVisible(() -> false);
    private final BooleanSetting hotkeysHatredGlow = new BooleanSetting("Hotkeys Hatred Glow").value(true).setVisible(() -> false);
    private final BooleanSetting hotkeysHatredBlur = new BooleanSetting("Hotkeys Hatred Blur").value(true).setVisible(() -> false);
    private final SliderSetting watermarkHatredRounding = new SliderSetting("Watermark Hatred Rounding").value(5.5f).range(0.0f, 15.0f).step(0.5f).setVisible(() -> false);
    private final SliderSetting watermarkHatredOpacity = new SliderSetting("Watermark Hatred Opacity").value(1.0f).range(0.0f, 1.0f).step(0.01f).setVisible(() -> false);
    private final BooleanSetting watermarkHatredGlow = new BooleanSetting("Watermark Hatred Glow").value(true).setVisible(() -> false);
    private final BooleanSetting watermarkHatredBlur = new BooleanSetting("Watermark Hatred Blur").value(true).setVisible(() -> false);

    private final Draggable logoDrag = DragManager.installDrag(this, "InterfaceLogo", 4.0f, 4.0f);
    private final Draggable releaseDrag = DragManager.installDrag(this, "InterfaceRelease", 24.0f, 4.0f);
    private final Draggable hotkeysDrag = DragManager.installDrag(this, "InterfaceHotkeys", 297.0f, 100.0f);
    private final Draggable targetDrag = DragManager.installDrag(this, "InterfaceTarget", 4.0f, 100.0f);
    private final Draggable potionsDrag = DragManager.installDrag(this, "InterfacePotions", 10.0f, 300.0f);
    private final Draggable staffDrag = DragManager.installDrag(this, "InterfaceStaffList", 200.0f, 100.0f);
    private final Draggable serverHelperDrag = DragManager.installDrag(this, "InterfaceServerHelper", 200.0f, 200.0f);
    private final Draggable arrayListDrag = DragManager.installDrag(this, "InterfaceArrayList", 720.0f, 6.0f);
    private final Draggable hotbarDrag = DragManager.installDrag(this, "InterfaceHotbar", -1.0f, -1.0f);
    private final Draggable mediaPlayerDrag = DragManager.installDrag(this, "InterfaceMediaPlayer", 225.0f, 215.0f);

    private Draggable dragging;
    private float dragOffsetX;
    private float dragOffsetY;
    private Float dragGuideX;
    private Float dragGuideY;
    private boolean wasLeftMouseDown;
    private boolean wasRightMouseDown;
    private boolean hotkeysModeMenuOpen;
    private final Animation hotkeysModeMenuAnimation = new Animation(Easing.EXPO_OUT, 220);
    private boolean targetModeMenuOpen;
    private final Animation targetModeMenuAnimation = new Animation(Easing.EXPO_OUT, 220);
    private boolean watermarkModeMenuOpen;
    private final Animation watermarkModeMenuAnimation = new Animation(Easing.EXPO_OUT, 220);
    private boolean potionsModeMenuOpen;
    private final Animation potionsModeMenuAnimation = new Animation(Easing.EXPO_OUT, 220);
    private boolean staffModeMenuOpen;
    private final Animation staffModeMenuAnimation = new Animation(Easing.EXPO_OUT, 220);
    private boolean draggingHotkeysOpacitySlider;
    private boolean draggingTargetOpacitySlider;
    private boolean draggingPotionsOpacitySlider;
    private boolean draggingTargetHatredRoundingSlider;
    private boolean draggingTargetHatredOpacitySlider;
    private boolean draggingPotionsHatredRoundingSlider;
    private boolean draggingPotionsHatredOpacitySlider;
    private boolean draggingHotkeysHatredRoundingSlider;
    private boolean draggingHotkeysHatredOpacitySlider;
    private boolean draggingWatermarkHatredRoundingSlider;
    private boolean draggingWatermarkHatredOpacitySlider;
    private String lastTargetHudMode = "";
    private final Animation targetHudAnimation = new Animation(Easing.EXPO_OUT, 300);
    private final Animation targetHudArmorAnimation = new Animation(Easing.EXPO_OUT, 300);
    private final Animation targetHudHpAnimation = new Animation(Easing.EXPO_OUT, 600);
    private final Animation targetHudOutdatedHpAnimation = new Animation(Easing.EXPO_OUT, 1200);
    private final Animation targetHudAbsorptionAnimation = new Animation(Easing.EXPO_OUT, 300);
    private final Animation targetHudAbsorptionTrailAnimation = new Animation(Easing.EXPO_OUT, 1200);
    private final Animation targetHudAkrArmorAnimation = new Animation(Easing.EXPO_OUT, 450);
    private final Animation potionsModernWidthAnimation = new Animation(Easing.EXPO_OUT, 200);
    private final Animation potionsModernAlphaAnimation = new Animation(Easing.EXPO_OUT, 200);
    private final Animation celestialHotkeysWidthAnimation = new Animation(Easing.EXPO_OUT, 200);
    private final Animation celestialHotkeysAlphaAnimation = new Animation(Easing.EXPO_OUT, 200);
    private final Animation celestialHotkeysEmptyAnimation = new Animation(Easing.EXPO_OUT, 233);
    private final Animation celestialPotionsWidthAnimation = new Animation(Easing.EXPO_OUT, 200);
    private final Animation celestialPotionsAlphaAnimation = new Animation(Easing.EXPO_OUT, 200);
    private final Animation celestialPotionsEmptyAnimation = new Animation(Easing.EXPO_OUT, 233);
    private final Animation celestialStaffWidthAnimation = new Animation(Easing.EXPO_OUT, 200);
    private final Animation celestialStaffAlphaAnimation = new Animation(Easing.EXPO_OUT, 200);
    private final Animation celestialStaffEmptyAnimation = new Animation(Easing.EXPO_OUT, 233);
    private Entity lastTarget;
    private float lastTargetHpRaw = -1.0f;
    private float oldTargetAlpha;
    private float oldTargetSmoothHealth = 1.0f;
    private float moonwardTrailHealthPercent = 1.0f;
    private float moonwardLastHealthPercent = 1.0f;
    private float moonwardLastAbsorptionPercent;
    private Entity akrTrailTarget;
    private float akrTrailHealthPercent = 1.0f;
    private long akrTrailUpdateNanos;
    private final List<TargetDamageParticle> targetDamageParticles = new ArrayList<>();
    private final List<TargetHeadParticle> targetHeadParticles = new ArrayList<>();
    private float coordsAlpha;
    private float potionsAlpha;
    private float staffAlpha;

    private Interface() {
        addSettings(elements,
                hotkeysModeSetting, targetModeSetting, watermarkModeSetting, potionsModeSetting, staffModeSetting,
                hotkeysBackgroundBlur, hotkeysBackgroundOpacity, hotkeysIconLeft,
                potionsIconLeft, potionsPotionLeft, potionsBackgroundBlur, potionsBackgroundOpacity, potionsDefaultShowIcon,
                targetBackgroundBlur, targetBackgroundOpacity, targetShowEquipment,
                targetHatredRounding, targetHatredGlow, targetHatredOpacity, targetHatredBlur,
                potionsHatredRounding, potionsHatredGlow, potionsHatredOpacity, potionsHatredBlur,
                hotkeysHatredRounding, hotkeysHatredOpacity, hotkeysHatredGlow, hotkeysHatredBlur,
                watermarkHatredRounding, watermarkHatredOpacity, watermarkHatredGlow, watermarkHatredBlur);
    }

    public String getInterface2Font() {
        return "Inter";
    }

    public float getRoundingSetting() {
        return 5.5f;
    }

    private void resetInterface2RenderDefaults() {
        evil.hatred.client.ui.interface2.Interface2Render.configure(true, 1.0f, true);
        evil.hatred.client.ui.interface2.Interface2Render.setRounding(5.5f);
    }

    public boolean isCustomHotbarEnabled() {
        return isEnabled() && elements.isEnabled("Hotbar");
    }

    @Override
    public void onEvent() {
        EventListener render2D = Render2DEvent.INSTANCE.subscribe(new Listener<Render2DEvent.Data>(this::onRender2D));
        addEvents(render2D);
    }

    private void onRender2D(Render2DEvent.Data event) {
        if (mc.player == null || mc.options.hudHidden || mc.getDebugHud().shouldShowDebugHud()) {
            return;
        }

        normalizeModes();
        DrawContext context = event.graphics();
        handleDragging();

        renderWatermark(context);
        renderHotkeys(context);
        if (elements.isEnabled("Target Hud")) {
            renderTargetHud(context);
        }
        if (elements.isEnabled("Array List")) {
            renderArrayList(context);
        }
        if (elements.isEnabled("Coords")) {
            renderCoords();
        }
        renderPotions(context);
        renderStaffList();
        if (elements.isEnabled("Server Helper") && evil.hatred.client.modules.impl.other.ServerHelper.getInstance().isEnabled()) {
            evil.hatred.client.ui.interface2.Interface2ServerHelper.getInstance().render(context, serverHelperDrag.getX(), serverHelperDrag.getY());
            serverHelperDrag.setWidth(evil.hatred.client.ui.interface2.Interface2ServerHelper.getInstance().getWidth());
            serverHelperDrag.setHeight(evil.hatred.client.ui.interface2.Interface2ServerHelper.getInstance().getHeight());
        } else {
            serverHelperDrag.setWidth(0.0f);
            serverHelperDrag.setHeight(0.0f);
        }
        if (elements.isEnabled("Hotbar")) {
            evil.hatred.client.ui.interface2.Interface2Hotbar.getInstance().render(context, hotbarDrag);
        } else {
            hotbarDrag.setWidth(0.0f);
            hotbarDrag.setHeight(0.0f);
        }
        if (elements.isEnabled("Media Player")) {
            evil.hatred.client.ui.interface2.Interface2MediaPlayer.getInstance().render(context, mediaPlayerDrag.getX(), mediaPlayerDrag.getY());
            mediaPlayerDrag.setWidth(evil.hatred.client.ui.interface2.Interface2MediaPlayer.getInstance().getWidth());
            mediaPlayerDrag.setHeight(evil.hatred.client.ui.interface2.Interface2MediaPlayer.getInstance().getHeight());
        } else {
            mediaPlayerDrag.setWidth(0.0f);
            mediaPlayerDrag.setHeight(0.0f);
        }
        renderPotionsModeMenu();
        renderDragGuides(context);
    }

    private void normalizeModes() {
        if ("Default".equals(hotkeysModeSetting.getValue())) {
            hotkeysModeSetting.setValue("Pol");
        }
        normalizeMode(hotkeysModeSetting, "Hatred");
        if ("Default".equals(targetModeSetting.getValue())) {
            targetModeSetting.setValue("Pol");
        }
        normalizeMode(targetModeSetting, "Hatred");
        if ("Default".equals(watermarkModeSetting.getValue())) {
            watermarkModeSetting.setValue("Pol");
        }
        normalizeMode(watermarkModeSetting, "Hatred");
        if ("Default".equals(potionsModeSetting.getValue())) {
            potionsModeSetting.setValue("Pol");
        }
        normalizeMode(potionsModeSetting, "Hatred");
        normalizeMode(staffModeSetting, "Default");
    }

    private void normalizeMode(ModeSetting setting, String fallback) {
        String value = setting.getValue();
        if ("Celestial".equals(value)) {
            setting.setValue("Celka");
            return;
        }
        if (value == null || !setting.getModes().contains(value)) {
            setting.setValue(fallback);
        }
    }

    private void renderWatermark(DrawContext context) {
        if (elements.isEnabled("Watermark")) {
            if (watermarkModeSetting.is("Hatred")) {
                renderWatermarkHatred(context);
            } else if (watermarkModeSetting.is("Pol")) {
                renderWatermarkDefault();
            } else if (watermarkModeSetting.is("Celka")) {
                renderWatermarkCelestial();
            } else if (watermarkModeSetting.is("Old")) {
                renderWatermarkOld();
            } else {
                renderWatermarkDefault();
            }
        } else {
            logoDrag.setWidth(0.0f);
            logoDrag.setHeight(0.0f);
            releaseDrag.setWidth(0.0f);
            releaseDrag.setHeight(0.0f);
        }

        watermarkModeMenuAnimation.run(watermarkModeMenuOpen);
        if (watermarkModeMenuAnimation.getValue() > 0.02f && mc.currentScreen instanceof ChatScreen) {
            renderWatermarkModeMenu();
        }
    }

    private void renderWatermarkHatred(DrawContext context) {
        if (!elements.isEnabled("Watermark")) {
            logoDrag.setWidth(0.0f);
            logoDrag.setHeight(0.0f);
            releaseDrag.setWidth(0.0f);
            releaseDrag.setHeight(0.0f);
            return;
        }

        evil.hatred.client.ui.interface2.Interface2Fonts.select(getInterface2Font());
        evil.hatred.client.ui.interface2.Interface2Render.configure(
                watermarkHatredGlow.getValue(),
                watermarkHatredOpacity.getValue(),
                watermarkHatredBlur.getValue()
        );
        evil.hatred.client.ui.interface2.Interface2Render.setRounding(watermarkHatredRounding.getValue());

        evil.hatred.client.ui.interface2.Interface2Watermark.getInstance().render(context, logoDrag.getX(), logoDrag.getY());
        logoDrag.setWidth(evil.hatred.client.ui.interface2.Interface2Watermark.getInstance().getWidth());
        logoDrag.setHeight(evil.hatred.client.ui.interface2.Interface2Watermark.getInstance().getHeight());
        releaseDrag.setWidth(0.0f);
        releaseDrag.setHeight(0.0f);

        resetInterface2RenderDefaults();
    }

    private void renderWatermarkDefault() {
        float logoX = logoDrag.getX();
        float logoY = logoDrag.getY();
        int themeColor = ColorProvider.getColorClient();
        float textWidth = Fonts.SFMEDIUM.get().getWidth(WATERMARK_TEXT, 7.0f);
        float logoPanelWidth = 18.0f;
        float panelGap = 2.0f;
        float textPanelWidth = textWidth + 7.5f;
        float releaseX = logoX + logoPanelWidth + panelGap;
        float releaseY = logoY;
        float pulse = (float) (Math.sin(System.currentTimeMillis() / 200.0) * 0.3 + 0.7);
        int logoColor = ColorProvider.setAlpha(themeColor, (int) (255 * pulse));
        int themeDark = ColorProvider.rgba(
                (int) (((themeColor >> 16) & 0xFF) * 0.55f),
                (int) (((themeColor >> 8) & 0xFF) * 0.55f),
                (int) ((themeColor & 0xFF) * 0.55f),
                255
        );

        drawInterfaceStylePanel(logoX, logoY, logoPanelWidth, WATERMARK_HEIGHT, 2.0f, 255);
        DrawUtil.drawText(
                Fonts.HATRED_LOGO.get(),
                "a",
                logoX + 5.8f,
                logoY + 3.3f,
                logoColor,
                LOGO_SIZE
        );

        drawInterfaceStylePanel(releaseX, releaseY, textPanelWidth, WATERMARK_HEIGHT, 2.0f, 255);

        float textX = releaseX + 4.0f;
        for (int i = 0; i < WATERMARK_TEXT.length(); i++) {
            String character = String.valueOf(WATERMARK_TEXT.charAt(i));
            int characterColor = colorLerp(themeColor, themeDark, 3.0f, i * 0.35f);
            DrawUtil.drawText(Fonts.SFMEDIUM.get(), character, textX, releaseY + 3.5f, characterColor, 7.0f);
            textX += Fonts.SFMEDIUM.get().getWidth(character, 7.0f);
        }

        logoDrag.setWidth(logoPanelWidth + panelGap + textPanelWidth);
        logoDrag.setHeight(WATERMARK_HEIGHT);
        releaseDrag.setWidth(0.0f);
        releaseDrag.setHeight(0.0f);
    }

    private void renderWatermarkOld() {
        float x = logoDrag.getX();
        float y = logoDrag.getY();
        String text = "Hatred [private] | alpha - 1.0";
        float textSize = 8.0f;
        float textSpacing = 0.04f;
        float textWidth = getOldWatermarkSpacedWidth(text, textSize, textSpacing);
        float innerWidth = textWidth + 7.0f;

        DrawUtil.drawRound(x - 3.2f, y, innerWidth + 7.0f, 21.0f, 0.0f, ColorProvider.rgb(28, 28, 28));
        DrawUtil.drawRound(x - 2.0f, y + 1.0f, innerWidth + 5.0f, 19.0f, 0.0f, ColorProvider.rgb(47, 48, 46));
        DrawUtil.drawRound(x, y + 3.0f, innerWidth, 15.0f, 0.0f, ColorProvider.rgb(21, 24, 21));
        drawMode3Line(x, y + 2.9f, innerWidth);
        drawOldWatermarkSpacedText(text, x + 3.5f, y + 6.2f, textSize, textSpacing);

        logoDrag.setWidth(innerWidth + 7.0f);
        logoDrag.setHeight(21.0f);
        releaseDrag.setWidth(0.0f);
        releaseDrag.setHeight(0.0f);
    }

    private void renderWatermarkCelestial() {
        String brandText = "Hatred";
        String userText = getLauncherUsername();
        String uidText = "UID: " + getLauncherUid();
        String timeText = LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a"));
        float separatorWidth = 10.4f;
        float fontSize = 7.5f;
        float x = logoDrag.getX();
        float y = logoDrag.getY();
        float height = 14.0f;
        float leftPadding = 6.0f;
        float rightPadding = leftPadding;
        float textWidth = Fonts.SFBOLD.get().getWidth(brandText, fontSize)
                + separatorWidth
                + Fonts.SFBOLD.get().getWidth(userText, fontSize)
                + separatorWidth
                + Fonts.SFBOLD.get().getWidth(uidText, fontSize)
                + separatorWidth
                + Fonts.SFBOLD.get().getWidth(timeText, fontSize);
        float width = textWidth + leftPadding + rightPadding;

        int[] glow = ColorProvider.getOrbitalRect(ColorProvider.getThemeColor(), ColorProvider.getThemeColorTwo(), 300.0, 110);
        drawCelestialGlow(IRenderer.DEFAULT_MATRIX, x, y, width, height, 4.0f, 1.0f);
        DrawUtil.drawRound(x - 0.5f, y - 0.5f, width + 1.0f, height + 1.0f, 4.0f, glow[0], glow[1], glow[2], glow[3]);
        DrawUtil.drawRound(x, y, width, height, 4.0f, ColorProvider.rgba(14, 10, 6, 255));
        float textX = x + leftPadding;
        float textY = y + (height - fontSize) / 2.0f - 0.6f;
        int textColor = ColorProvider.rgba(255, 255, 255, 255);
        textX = drawCelestialWatermarkSegment(brandText, textX, textY, textColor, fontSize);
        textX = drawCelestialWatermarkSeparator(textX, y);
        textX = drawCelestialWatermarkSegment(userText, textX, textY, textColor, fontSize);
        textX = drawCelestialWatermarkSeparator(textX, y);
        textX = drawCelestialWatermarkSegment(uidText, textX, textY, textColor, fontSize);
        textX = drawCelestialWatermarkSeparator(textX, y);
        drawCelestialWatermarkSegment(timeText, textX, textY, textColor, fontSize);

        logoDrag.setWidth(width);
        logoDrag.setHeight(height);
        releaseDrag.setWidth(0.0f);
        releaseDrag.setHeight(0.0f);
    }

    private float drawCelestialWatermarkSegment(String text, float x, float y, int color, float fontSize) {
        DrawUtil.drawText(Fonts.SFBOLD.get(), text, x, y, color, fontSize);
        return x + Fonts.SFBOLD.get().getWidth(text, fontSize);
    }

    private float drawCelestialWatermarkSeparator(float x, float y) {
        DrawUtil.drawText(Fonts.CELESTIAL_CHEVRON.get(), "\uE100", x + 2.0f, y + 4.6f,
                ColorProvider.rgba(190, 184, 188, 255), 6.4f);
        return x + 10.4f;
    }

    private String getLauncherUsername() {
        String username = Profile.getUsername();
        if (username != null && !username.isBlank()) {
            return username;
        }
        if (mc.getSession() != null && mc.getSession().getUsername() != null && !mc.getSession().getUsername().isBlank()) {
            return mc.getSession().getUsername();
        }
        if (mc.player != null) {
            return mc.player.getName().getString();
        }
        return WATERMARK_TEXT;
    }

    private int getLauncherUid() {
        return Profile.getUid();
    }

    private float getOldWatermarkSpacedWidth(String text, float size, float spacing) {
        float width = 0.0f;
        for (int i = 0; i < text.length(); i++) {
            width += Fonts.SIRIUS_NUNITO_BOLD.get().getWidth(String.valueOf(text.charAt(i)), size);
            if (i + 1 < text.length()) {
                width += spacing;
                if (text.charAt(i) == 't' && text.charAt(i + 1) == 'r') {
                    width += 0.25f;
                }
            }
        }
        return width;
    }

    private void drawOldWatermarkSpacedText(String text, float x, float y, float size, float spacing) {
        float offset = x;
        for (int i = 0; i < text.length(); i++) {
            String character = String.valueOf(text.charAt(i));
            DrawUtil.drawText(Fonts.SIRIUS_NUNITO_BOLD.get(), character, offset, y, -1, size);
            offset += Fonts.SIRIUS_NUNITO_BOLD.get().getWidth(character, size);
            if (i + 1 < text.length()) {
                offset += spacing;
                if (text.charAt(i) == 't' && text.charAt(i + 1) == 'r') {
                    offset += 0.25f;
                }
            }
        }
    }

    private void renderWatermarkModeMenu() {
        float progress = (float) watermarkModeMenuAnimation.getValue();
        float x = getWatermarkModeMenuX();
        float y = getWatermarkModeMenuY() - 4.0f * (1.0f - progress);
        int alpha = (int) (255 * progress);
        float menuHeight = getWatermarkModeMenuHeight();
        drawHotkeysPanel(x, y, WATERMARK_MODE_MENU_WIDTH * progress, menuHeight * progress, 3.0f, alpha);
        if (progress <= 0.45f) {
            return;
        }

        int textAlpha = (int) (255 * Math.min(1.0f, (progress - 0.45f) / 0.55f));
        DrawUtil.drawText(Fonts.SFREGULAR.get(), "Mode", x + 5.0f, y + 2.0f,
                ColorProvider.rgba(235, 238, 245, textAlpha), 6.5f);
        float buttonX = x + 5.0f;
        float buttonY = y + 13.0f;
        for (String label : new String[]{"Hatred", "Pol", "Old", "Celka"}) {
            float buttonWidth = getHotkeysModeButtonWidth(label);
            if (buttonX + buttonWidth > x + WATERMARK_MODE_MENU_WIDTH - 5.0f) {
                buttonX = x + 5.0f;
                buttonY += HOTKEYS_MODE_BUTTON_HEIGHT + HOTKEYS_MODE_BUTTON_GAP;
            }
            drawWatermarkModeButton(label, buttonX, buttonY, textAlpha);
            buttonX += buttonWidth + HOTKEYS_MODE_BUTTON_GAP;
        }
        if (watermarkModeSetting.is("Hatred")) {
            drawWatermarkHatredRoundingSlider(x, y + 53.0f, textAlpha);
            drawWatermarkHatredOpacitySlider(x, y + 73.0f, textAlpha);
            drawWatermarkHatredGlowRow(x, y + 93.0f, textAlpha);
            drawWatermarkHatredBlurRow(x, y + 106.0f, textAlpha);
        }
    }

    private void drawWatermarkModeButton(String label, float x, float y, int alpha) {
        boolean selected = watermarkModeSetting.is(label);
        int background = selected
                ? ColorProvider.setAlpha(ColorProvider.getColorButton(), alpha)
                : ColorProvider.setAlpha(ColorProvider.getColorInactiveButton(), alpha);
        int textColor = selected
                ? ColorProvider.readableTextFor(background, alpha)
                : ColorProvider.setAlpha(ColorProvider.getColorInactiveText(), alpha);
        float width = getHotkeysModeButtonWidth(label);
        DrawUtil.drawRound(x, y, width, HOTKEYS_MODE_BUTTON_HEIGHT, 1.0f, background);
        float textWidth = Fonts.SFREGULAR.get().getWidth(label, 6.5f);
        DrawUtil.drawText(Fonts.SFREGULAR.get(), label, x + (width - textWidth) / 2.0f, y + 1.75f, textColor, 6.5f);
    }

    private void drawWatermarkHatredRoundingSlider(float x, float y, int alpha) {
        DrawUtil.drawText(Fonts.SFREGULAR.get(), "Rounding", x + 5.0f, y + 1.2f,
                ColorProvider.rgba(235, 238, 245, alpha), 6.0f);
        float val = watermarkHatredRounding.getValue();
        String valText = String.format(Locale.ROOT, "%.1f", val);
        float textCenterX = x + WATERMARK_MODE_MENU_WIDTH - 10.0f;
        DrawUtil.drawText(Fonts.SFREGULAR.get(), valText,
                textCenterX - Fonts.SFREGULAR.get().getWidth(valText, 6.0f) / 2.0f,
                y + 1.2f, ColorProvider.rgba(235, 238, 245, alpha), 6.0f);

        float sliderX = getWatermarkHatredRoundingSliderX();
        float sliderY = getWatermarkHatredRoundingSliderY();
        float sliderWidth = getWatermarkHatredRoundingSliderWidth();
        float filledWidth = sliderWidth * MathHelper.clamp(val / 15.0f, 0.0f, 1.0f);
        DrawUtil.drawRound(sliderX, sliderY, sliderWidth, 3.0f, 1.0f,
                ColorProvider.setAlpha(ColorProvider.getColorSliderWindow(), alpha));
        int sliderColor = ColorProvider.setAlpha(ColorProvider.getColorSlider(), alpha);
        int sliderDark = ColorProvider.rgba(
                (int) (((ColorProvider.getColorSlider() >> 16) & 0xFF) * 0.25f),
                (int) (((ColorProvider.getColorSlider() >> 8) & 0xFF) * 0.25f),
                (int) ((ColorProvider.getColorSlider() & 0xFF) * 0.25f),
                alpha
        );
        DrawUtil.drawRound(sliderX, sliderY - 0.5f, filledWidth, 4.0f, 1.0f, sliderDark, sliderColor);
        DrawUtil.drawRound(sliderX + filledWidth - 2.5f, sliderY - 1.0f, 5.0f, 5.0f, 1.75f,
                ColorProvider.setAlpha(ColorProvider.getColorSliderCircle(), alpha));
    }

    private void drawWatermarkHatredOpacitySlider(float x, float y, int alpha) {
        DrawUtil.drawText(Fonts.SFREGULAR.get(), "Opacity", x + 5.0f, y + 1.2f,
                ColorProvider.rgba(235, 238, 245, alpha), 6.0f);
        float opacity = watermarkHatredOpacity.getValue();
        String opacityText = Math.round(opacity * 100.0f) + "%";
        float textCenterX = x + WATERMARK_MODE_MENU_WIDTH - 10.0f;
        DrawUtil.drawText(Fonts.SFREGULAR.get(), opacityText,
                textCenterX - Fonts.SFREGULAR.get().getWidth(opacityText, 6.0f) / 2.0f,
                y + 1.2f, ColorProvider.rgba(235, 238, 245, alpha), 6.0f);

        float sliderX = getWatermarkHatredOpacitySliderX();
        float sliderY = getWatermarkHatredOpacitySliderY();
        float sliderWidth = getWatermarkHatredOpacitySliderWidth();
        float filledWidth = sliderWidth * opacity;
        DrawUtil.drawRound(sliderX, sliderY, sliderWidth, 3.0f, 1.0f,
                ColorProvider.setAlpha(ColorProvider.getColorSliderWindow(), alpha));
        int sliderColor = ColorProvider.setAlpha(ColorProvider.getColorSlider(), alpha);
        int sliderDark = ColorProvider.rgba(
                (int) (((ColorProvider.getColorSlider() >> 16) & 0xFF) * 0.25f),
                (int) (((ColorProvider.getColorSlider() >> 8) & 0xFF) * 0.25f),
                (int) ((ColorProvider.getColorSlider() & 0xFF) * 0.25f),
                alpha
        );
        DrawUtil.drawRound(sliderX, sliderY - 0.5f, filledWidth, 4.0f, 1.0f, sliderDark, sliderColor);
        DrawUtil.drawRound(sliderX + filledWidth - 2.5f, sliderY - 1.0f, 5.0f, 5.0f, 1.75f,
                ColorProvider.setAlpha(ColorProvider.getColorSliderCircle(), alpha));
    }

    private void drawWatermarkHatredGlowRow(float x, float y, int alpha) {
        DrawUtil.drawText(Fonts.SFREGULAR.get(), "Glow", x + 5.0f, y + 2.3f,
                ColorProvider.rgba(235, 238, 245, alpha), 6.5f);
        float switchWidth = 15.0f;
        float switchHeight = 8.0f;
        float switchX = x + WATERMARK_MODE_MENU_WIDTH - switchWidth - 2.5f;
        float switchY = y + 2.0f;
        boolean enabled = watermarkHatredGlow.getValue();
        int switchColor = enabled ? ColorProvider.getColorIndicator() : ColorProvider.getColorInactiveIndicator();
        DrawUtil.drawRound(switchX, switchY, switchWidth, switchHeight, 1.5f,
                ColorProvider.setAlpha(switchColor, alpha));
        float knobSize = switchHeight - 1.0f;
        float knobX = enabled ? switchX + switchWidth - knobSize - 0.5f : switchX + 0.5f;
        DrawUtil.drawRound(knobX, switchY + 0.5f, knobSize, knobSize, 1.5f,
                ColorProvider.setAlpha(ColorProvider.getColorSliderCircle(), alpha));
    }

    private void drawWatermarkHatredBlurRow(float x, float y, int alpha) {
        DrawUtil.drawText(Fonts.SFREGULAR.get(), "Blur", x + 5.0f, y + 2.3f,
                ColorProvider.rgba(235, 238, 245, alpha), 6.5f);
        float switchWidth = 15.0f;
        float switchHeight = 8.0f;
        float switchX = x + WATERMARK_MODE_MENU_WIDTH - switchWidth - 2.5f;
        float switchY = y + 2.0f;
        boolean enabled = watermarkHatredBlur.getValue();
        int switchColor = enabled ? ColorProvider.getColorIndicator() : ColorProvider.getColorInactiveIndicator();
        DrawUtil.drawRound(switchX, switchY, switchWidth, switchHeight, 1.5f,
                ColorProvider.setAlpha(switchColor, alpha));
        float knobSize = switchHeight - 1.0f;
        float knobX = enabled ? switchX + switchWidth - knobSize - 0.5f : switchX + 0.5f;
        DrawUtil.drawRound(knobX, switchY + 0.5f, knobSize, knobSize, 1.5f,
                ColorProvider.setAlpha(ColorProvider.getColorSliderCircle(), alpha));
    }

    private void renderHotkeys(DrawContext context) {
        if (elements.isEnabled("Binds")) {
            if (hotkeysModeSetting.is("Hatred")) {
                renderHotkeysHatred(context);
            } else if (hotkeysModeSetting.is("Pol")) {
                renderHotkeysMode1();
            } else if (hotkeysModeSetting.is("Modern")) {
                renderHotkeysMode2();
            } else if (hotkeysModeSetting.is("Old")) {
                renderHotkeysMode3();
            } else if (hotkeysModeSetting.is("Celka")) {
                renderHotkeysCelestial();
            } else {
                renderHotkeysMode1();
            }
        } else {
            hotkeysDrag.setWidth(0.0f);
            hotkeysDrag.setHeight(0.0f);
        }

        hotkeysModeMenuAnimation.run(hotkeysModeMenuOpen);
        if (hotkeysModeMenuAnimation.getValue() > 0.02f && mc.currentScreen instanceof ChatScreen) {
            renderHotkeysModeMenu();
        }
    }

    private void renderHotkeysHatred(DrawContext context) {
        if (!elements.isEnabled("Binds")) {
            hotkeysDrag.setWidth(0.0f);
            hotkeysDrag.setHeight(0.0f);
            return;
        }

        evil.hatred.client.ui.interface2.Interface2Fonts.select(getInterface2Font());
        evil.hatred.client.ui.interface2.Interface2Render.configure(
                hotkeysHatredGlow.getValue(),
                hotkeysHatredOpacity.getValue(),
                hotkeysHatredBlur.getValue()
        );
        evil.hatred.client.ui.interface2.Interface2Render.setRounding(hotkeysHatredRounding.getValue());

        evil.hatred.client.ui.interface2.Interface2Keybinds.getInstance().render(context, hotkeysDrag.getX(), hotkeysDrag.getY());
        hotkeysDrag.setWidth(evil.hatred.client.ui.interface2.Interface2Keybinds.getInstance().getWidth());
        hotkeysDrag.setHeight(evil.hatred.client.ui.interface2.Interface2Keybinds.getInstance().getHeight());

        resetInterface2RenderDefaults();
    }

    private record HotkeyEntry(String label, String bind, Category category) {}
    private record StaffHudEntry(String name, StaffHudStatus status) {}
    private enum StaffHudStatus {
        ACTIVE("Active", 70, 255, 110),
        SPECTATE("Spectate", 255, 170, 55),
        VANISH("Vanish", 255, 80, 80);

        private final String label;
        private final int red;
        private final int green;
        private final int blue;

        StaffHudStatus(String label, int red, int green, int blue) {
            this.label = label;
            this.red = red;
            this.green = green;
            this.blue = blue;
        }

        private int color(int alpha) {
            return ColorProvider.rgba(red, green, blue, alpha);
        }
    }

    private List<HotkeyEntry> getHotkeyEntries() {
        return ModuleManager.getInstance().getModules().stream()
                .filter(module -> module != this)
                .filter(Module::isEnabled)
                .filter(Module::hasBind)
                .sorted(Comparator.comparing(Module::getName, String.CASE_INSENSITIVE_ORDER))
                .map(module -> new HotkeyEntry(module.getName(), KeyStorage.getBind(module.getBind()), module.getCategory()))
                .toList();
    }

    private void renderHotkeysMode1() {
        List<HotkeyEntry> entries = getHotkeyEntries();

        float x = hotkeysDrag.getX();
        float y = hotkeysDrag.getY();
        String headerIcon = "C";
        float headerIconSize = 9.0f;
        float headerIconWidth = Fonts.ICONS_NURIK.get().getWidth(headerIcon, headerIconSize);
        float bindColumnWidth = Math.max(headerIconWidth, getMaxHotkeyBindWidth(entries));
        float width = getHotkeysWidth(entries, bindColumnWidth);
        float height = 15.0f + entries.size() * 10.0f;
        float bindColumnCenterX = x + width - HOTKEYS_RIGHT_PADDING - bindColumnWidth / 2.0f;
        float headerIconX = bindColumnCenterX - headerIconWidth / 2.0f;

        drawHotkeysPanel(x, y, width, height, 3.0f);
        DrawUtil.drawText(Fonts.SFBOLD.get(), "Binds", x + HOTKEYS_LEFT_PADDING, y + 3.4f, ColorProvider.rgba(255, 255, 255, 245), 7.0f);
        DrawUtil.drawText(Fonts.ICONS_NURIK.get(), headerIcon, headerIconX, y + 3.6f, ColorProvider.getColorIcons(), headerIconSize);

        float rowY = y + 13.2f;
        for (HotkeyEntry entry : entries) {
            String bind = entry.bind();
            float bindWidth = Fonts.SFREGULAR.get().getWidth(bind, 6.5f);
            DrawUtil.drawText(Fonts.SFREGULAR.get(), entry.label(), x + HOTKEYS_LEFT_PADDING, rowY + 1.4f, ColorProvider.rgba(235, 238, 245, 238), 6.5f);
            DrawUtil.drawText(Fonts.SFREGULAR.get(), bind, bindColumnCenterX - bindWidth / 2.0f + HOTKEYS_BIND_TEXT_OFFSET_X, rowY + 1.4f, ColorProvider.rgba(235, 238, 245, 238), 6.5f);
            rowY += 10.0f;
        }

        hotkeysDrag.setWidth(width);
        hotkeysDrag.setHeight(height);
    }

    private void renderHotkeysMode2() {
        List<HotkeyEntry> entries = getHotkeyEntries();

        float x = hotkeysDrag.getX();
        float y = hotkeysDrag.getY() - 0.5f;
        float defaultWidth = 55.0f;
        float headerHeight = 15.5f;
        float rowHeight = 12.0f;
        float height = headerHeight;
        float bindWidth = 0.0f;

        for (HotkeyEntry entry : entries) {
            bindWidth = Math.max(bindWidth, Fonts.SFREGULAR.get().getWidth(entry.bind(), 6.75f));
        }

        float iconSize = 8.0f;
        float iconWidth = Fonts.ICONS_NURIK.get().getWidth("C", iconSize);
        boolean iconLeft = hotkeysIconLeft.getValue();
        float iconRightExpansion = Math.max(0.0f, iconWidth - bindWidth + 3.0f);

        for (HotkeyEntry entry : entries) {
            float elementsWidth = Fonts.SFREGULAR.get().getWidth(entry.label(), 6.75f)
                    + Fonts.SFREGULAR.get().getWidth(entry.bind(), 6.75f) + 30.0f;
            defaultWidth = Math.max(defaultWidth, elementsWidth);
            height += rowHeight;
        }

        float width = defaultWidth + iconRightExpansion + 1.0f;
        float contentWidth = width - iconRightExpansion;
        float rowSeparatorX = x + contentWidth - 6.5f - bindWidth;
        float headerSeparatorX = iconLeft ? x + 15.0f : rowSeparatorX;
        float iconX = iconLeft ? x + 4.0f : x + width - 6.0f - iconWidth + 1.5f;
        float iconY = y + (headerHeight - iconSize) / 2.0f + 0.5f;
        float bindColumnCenterX = iconLeft
                ? rowSeparatorX + (width - (rowSeparatorX - x)) / 2.0f
                : iconX + iconWidth / 2.0f;
        float headerLabelX = iconLeft ? x + 20.0f : x + 4.25f;
        float rowLabelX = x + 4.25f;

        drawHotkeysPanel(x, y, width, headerHeight, 3.0f);
        DrawUtil.drawText(Fonts.SFMEDIUM.get(), "Binds", headerLabelX, y + 3.25f, ColorProvider.rgba(255, 255, 255, 255), 7.5f);
        DrawUtil.drawRound(headerSeparatorX, y + 2.0f, 0.5f, 10.5f, 0.0f, ColorProvider.rgba(125, 125, 125, 255));
        DrawUtil.drawText(Fonts.ICONS_NURIK.get(), "C", iconX, iconY, ColorProvider.rgba(255, 255, 255, 255), iconSize);

        float rowY = y + headerHeight;
        for (HotkeyEntry entry : entries) {
            float textY = rowY + (rowHeight / 2.0f) - 4.0f;

            drawHotkeysPanel(x, rowY, width, rowHeight, 3.0f);
            DrawUtil.drawRound(rowSeparatorX, rowY + 2.0f, 0.5f, rowHeight - 4.0f, 0.0f, ColorProvider.rgba(125, 125, 125, 255));
            DrawUtil.drawText(Fonts.SFREGULAR.get(), entry.label(), rowLabelX, textY, ColorProvider.rgba(255, 255, 255, 255), 6.5f);

            float bindX = bindColumnCenterX - Fonts.SFREGULAR.get().getWidth(entry.bind(), 6.75f) / 2.0f;
            DrawUtil.drawText(Fonts.SFREGULAR.get(), entry.bind(), bindX, textY, ColorProvider.rgba(255, 255, 255, 255), 6.5f);

            rowY += rowHeight;
        }

        hotkeysDrag.setWidth(width);
        hotkeysDrag.setHeight(height);
    }

    private void renderHotkeysMode3() {
        List<HotkeyEntry> entries = getHotkeyEntries();
        float contentWidth = 68.0f;
        for (HotkeyEntry entry : entries) {
            String row = getMode3HotkeyRow(entry);
            contentWidth = Math.max(contentWidth, Fonts.SIRIUS_MONTSERRAT_BOLD.get().getWidth(row, 6.5f) + 7.0f);
        }

        float offset = entries.isEmpty() ? -1.0f : entries.size() * 11.0f;
        float x = hotkeysDrag.getX();
        float y = hotkeysDrag.getY();

        drawMode3Frame(
                x - 3.5f, y - 5.0f, contentWidth + 15.9f, 26.0f + offset,
                x - 2.5f, y - 4.0f, contentWidth + 14.0f, 24.0f + offset,
                x - 0.5f, y - 2.0f, contentWidth + 10.0f, 20.0f + offset
        );
        drawMode3Line(x - 0.5f, y - 2.0f, contentWidth + 9.8f);

        String title = "keybinds";
        DrawUtil.drawText(
                Fonts.SIRIUS_MONTSERRAT_BOLD.get(),
                title,
                x + (contentWidth + 10.0f - Fonts.SIRIUS_MONTSERRAT_BOLD.get().getWidth(title, 6.5f)) / 2.0f,
                y + 2.5f,
                -1,
                6.5f
        );

        float rowY = y + 17.5f;
        for (HotkeyEntry entry : entries) {
            DrawUtil.drawText(Fonts.SIRIUS_MONTSERRAT_BOLD.get(), getMode3HotkeyRow(entry), x + 3.0f, rowY, -1, 6.5f);
            rowY += 11.0f;
        }

        hotkeysDrag.setWidth(contentWidth + 10.0f);
        hotkeysDrag.setHeight(21.0f + Math.max(0.0f, offset));
    }

    private void renderHotkeysCelestial() {
        List<HotkeyEntry> entries = getHotkeyEntries();
        boolean chatOpen = mc.currentScreen instanceof ChatScreen;
        boolean showPlaceholder = chatOpen && entries.isEmpty();
        celestialHotkeysEmptyAnimation.run(showPlaceholder ? 1.0f : 0.0f);
        celestialHotkeysAlphaAnimation.run(entries.isEmpty() && !chatOpen ? 0.0f : 1.0f);

        float globalAlpha = (float) celestialHotkeysAlphaAnimation.getValue();
        if (globalAlpha <= 0.05f) {
            hotkeysDrag.setWidth(0.0f);
            hotkeysDrag.setHeight(0.0f);
            return;
        }

        int alpha = MathHelper.clamp((int) (255.0f * globalAlpha), 0, 255);
        float emptyProgress = MathHelper.clamp((float) celestialHotkeysEmptyAnimation.getValue(), 0.0f, 1.0f);
        float fontSize = 7.5f;
        float headerHeight = 14.0f;
        float rowHeight = 9.5f;
        float targetWidth = 70.0f;

        for (HotkeyEntry entry : entries) {
            String key = "[" + entry.bind() + "]";
            targetWidth = Math.max(targetWidth, Fonts.SFBOLD.get().getWidth(entry.label(), fontSize)
                    + Fonts.SFBOLD.get().getWidth(key, fontSize) + 20.0f);
        }
        if (emptyProgress > 0.001f) {
            targetWidth = Math.max(targetWidth, Fonts.SFBOLD.get().getWidth("No active binds", fontSize) + 14.0f);
        }

        celestialHotkeysWidthAnimation.run(targetWidth);
        float width = Math.max(70.0f, (float) celestialHotkeysWidthAnimation.getValue());
        float rowsHeight = entries.size() * rowHeight + rowHeight * emptyProgress;
        float height = headerHeight + rowsHeight + (rowsHeight > 0.0f ? 3.0f : 1.0f);
        float x = hotkeysDrag.getX();
        float y = hotkeysDrag.getY();

        drawCelestialPanel(x, y, width, height, headerHeight, alpha, globalAlpha);
        DrawUtil.drawText(Fonts.SFBOLD.get(), "Keybinds",
                x + (width - Fonts.SFBOLD.get().getWidth("Keybinds", 10.0f)) / 2.0f,
                y + 1.0f, ColorProvider.rgba(255, 255, 255, alpha), 10.0f);

        float rowY = y + headerHeight + 1.0f;
        for (HotkeyEntry entry : entries) {
            String key = "[" + entry.bind() + "]";
            float textY = rowY + rowHeight / 2.0f - fontSize / 2.0f - 1.0f;
            DrawUtil.drawText(Fonts.SFBOLD.get(), entry.label(), x + 5.0f, textY,
                    ColorProvider.rgba(233, 233, 233, alpha), fontSize);
            DrawUtil.drawText(Fonts.SFBOLD.get(), key,
                    x + width - Fonts.SFBOLD.get().getWidth(key, fontSize) - 5.0f,
                    textY, ColorProvider.rgba(200, 200, 200, alpha), fontSize);
            rowY += rowHeight;
        }

        if (emptyProgress > 0.001f) {
            String placeholder = "No active binds";
            int itemAlpha = MathHelper.clamp((int) (alpha * emptyProgress), 0, 255);
            DrawUtil.drawText(Fonts.SFBOLD.get(), placeholder,
                    x + (width - Fonts.SFBOLD.get().getWidth(placeholder, fontSize)) / 2.0f,
                    rowY + rowHeight / 2.0f - fontSize / 2.0f,
                    ColorProvider.rgba(255, 205, 70, itemAlpha), fontSize);
        }

        hotkeysDrag.setWidth(width);
        hotkeysDrag.setHeight(height);
    }

    private String getMode3HotkeyRow(HotkeyEntry entry) {
        return entry.label().toLowerCase(Locale.ROOT) + " >> toggle [" + entry.bind() + "]";
    }

    private void drawMode3Frame(
            float outerX, float outerY, float outerWidth, float outerHeight,
            float middleX, float middleY, float middleWidth, float middleHeight,
            float innerX, float innerY, float innerWidth, float innerHeight
    ) {
        DrawUtil.drawRound(outerX, outerY, outerWidth, outerHeight, 0.0f, ColorProvider.rgb(28, 28, 28));
        DrawUtil.drawRound(middleX, middleY, middleWidth, middleHeight, 0.0f, ColorProvider.rgb(47, 48, 46));
        DrawUtil.drawRound(innerX, innerY, innerWidth, innerHeight, 0.0f, ColorProvider.rgb(28, 28, 28));
    }

    private void drawMode3Line(float x, float y, float width) {
        int color0 = ColorProvider.gradient(600, 0, ColorProvider.getThemeColor(), ColorProvider.getThemeColorTwo());
        int color90 = ColorProvider.gradient(600, 90, ColorProvider.getThemeColor(), ColorProvider.getThemeColorTwo());
        int color180 = ColorProvider.gradient(600, 180, ColorProvider.getThemeColor(), ColorProvider.getThemeColorTwo());
        int color270 = ColorProvider.gradient(600, 270, ColorProvider.getThemeColor(), ColorProvider.getThemeColorTwo());
        DrawUtil.drawRound(x, y, width, 1.5f, 0.0f, color0, color90, color180, color270);
    }

    private void renderHotkeysModeMenu() {
        float progress = (float) hotkeysModeMenuAnimation.getValue();
        float x = getHotkeysModeMenuX();
        float y = getHotkeysModeMenuY() - 4.0f * (1.0f - progress);
        float width = HOTKEYS_MODE_MENU_WIDTH * progress;
        float height = getHotkeysModeMenuHeight() * progress;
        int alpha = (int) (255 * progress);

        drawHotkeysPanel(x, y, width, height, 3.0f, alpha);
        if (progress > 0.45f) {
            float textProgress = Math.min(1.0f, (progress - 0.45f) / 0.55f);
            int textAlpha = (int) (255 * textProgress);
            DrawUtil.drawText(Fonts.SFREGULAR.get(), "Mode", x + 5.0f, y + 2.0f,
                    ColorProvider.rgba(235, 238, 245, textAlpha), 6.5f);
            drawHotkeysModeButtons(x, y + HOTKEYS_MODE_BUTTON_Y, textAlpha);
            if (hotkeysModeSetting.is("Hatred")) {
                drawHotkeysHatredRoundingSlider(x, y + 53.0f, textAlpha);
                drawHotkeysHatredOpacitySlider(x, y + 73.0f, textAlpha);
                drawHotkeysHatredGlowRow(x, y + 93.0f, textAlpha);
                drawHotkeysHatredBlurRow(x, y + 106.0f, textAlpha);
            } else if (getHotkeysMode() != 3 && getHotkeysMode() != 4) {
                float settingsY = y + 40.0f;
                if (getHotkeysMode() == 2) {
                    drawHotkeysIconLeftRow(x, settingsY, textAlpha);
                    settingsY += 13.0f;
                }
                drawHotkeysBlurRow(x, settingsY, textAlpha);
                drawHotkeysOpacitySlider(x, settingsY + 13.0f, textAlpha);
            }
        }
    }

    private void drawHotkeysModeButtons(float x, float y, int alpha) {
        String[] labels = {"Hatred", "Pol", "Modern", "Old", "Celka"};
        float buttonX = x + 5.0f;
        float buttonY = y;
        for (String label : labels) {
            float buttonWidth = getHotkeysModeButtonWidth(label);
            if (buttonX + buttonWidth > x + HOTKEYS_MODE_MENU_WIDTH - 5.0f) {
                buttonX = x + 5.0f;
                buttonY += HOTKEYS_MODE_BUTTON_HEIGHT + HOTKEYS_MODE_BUTTON_GAP;
            }
            boolean selected = hotkeysModeSetting.is(label);
            int background = selected
                    ? ColorProvider.setAlpha(ColorProvider.getColorButton(), alpha)
                    : ColorProvider.setAlpha(ColorProvider.getColorInactiveButton(), alpha);
            int textColor = selected
                    ? ColorProvider.readableTextFor(background, alpha)
                    : ColorProvider.setAlpha(ColorProvider.getColorInactiveText(), alpha);

            DrawUtil.drawRound(buttonX, buttonY, buttonWidth, HOTKEYS_MODE_BUTTON_HEIGHT, 1.0f, background);
            float textWidth = Fonts.SFREGULAR.get().getWidth(label, 6.5f);
            DrawUtil.drawText(Fonts.SFREGULAR.get(), label,
                    buttonX + (buttonWidth - textWidth) / 2.0f, buttonY + 1.75f, textColor, 6.5f);
            buttonX += buttonWidth + HOTKEYS_MODE_BUTTON_GAP;
        }
    }

    private float getHotkeysModeButtonWidth(String label) {
        return Fonts.SFREGULAR.get().getWidth(label, 6.5f) + 8.0f;
    }

    private void drawHotkeysBlurRow(float x, float y, int alpha) {
        DrawUtil.drawText(Fonts.SFREGULAR.get(), "Blur", x + 5.0f, y + 2.3f, ColorProvider.rgba(235, 238, 245, alpha), 6.5f);
        float switchWidth = 15.0f;
        float switchHeight = 8.0f;
        float switchX = x + HOTKEYS_MODE_MENU_WIDTH - switchWidth - 2.5f;
        float switchY = y + 2.0f;
        boolean enabled = hotkeysBackgroundBlur.getValue();
        int switchColor = enabled ? ColorProvider.getColorIndicator() : ColorProvider.getColorInactiveIndicator();
        DrawUtil.drawRound(switchX, switchY, switchWidth, switchHeight, 1.5f, ColorProvider.setAlpha(switchColor, alpha));

        float knobSize = switchHeight - 1.0f;
        float knobX = enabled ? switchX + switchWidth - knobSize - 0.5f : switchX + 0.5f;
        DrawUtil.drawRound(knobX, switchY + 0.5f, knobSize, knobSize, 1.5f, ColorProvider.setAlpha(ColorProvider.getColorSliderCircle(), alpha));
    }

    private void drawHotkeysIconLeftRow(float x, float y, int alpha) {
        DrawUtil.drawText(Fonts.SFREGULAR.get(), "Icon Left", x + 5.0f, y + 2.3f, ColorProvider.rgba(235, 238, 245, alpha), 6.5f);
        float switchWidth = 15.0f;
        float switchHeight = 8.0f;
        float switchX = x + HOTKEYS_MODE_MENU_WIDTH - switchWidth - 2.5f;
        float switchY = y + 2.0f;
        boolean enabled = hotkeysIconLeft.getValue();
        int switchColor = enabled ? ColorProvider.getColorIndicator() : ColorProvider.getColorInactiveIndicator();
        DrawUtil.drawRound(switchX, switchY, switchWidth, switchHeight, 1.5f, ColorProvider.setAlpha(switchColor, alpha));

        float knobSize = switchHeight - 1.0f;
        float knobX = enabled ? switchX + switchWidth - knobSize - 0.5f : switchX + 0.5f;
        DrawUtil.drawRound(knobX, switchY + 0.5f, knobSize, knobSize, 1.5f, ColorProvider.setAlpha(ColorProvider.getColorSliderCircle(), alpha));
    }

    private void drawHotkeysOpacitySlider(float x, float y, int alpha) {
        DrawUtil.drawText(Fonts.SFREGULAR.get(), "Opacity", x + 5.0f, y + 1.2f, ColorProvider.rgba(235, 238, 245, alpha), 6.0f);
        float opacity = hotkeysBackgroundOpacity.getValue();
        String opacityText = Math.round(opacity * 100.0f) + "%";
        float blurSwitchCenterX = x + HOTKEYS_MODE_MENU_WIDTH - 2.5f - 15.0f / 2.0f;
        float opacityTextX = blurSwitchCenterX - Fonts.SFREGULAR.get().getWidth(opacityText, 6.0f) / 2.0f;
        DrawUtil.drawText(Fonts.SFREGULAR.get(), opacityText, opacityTextX, y + 1.2f, ColorProvider.rgba(235, 238, 245, alpha), 6.0f);

        float sliderX = getHotkeysOpacitySliderX();
        float sliderY = getHotkeysOpacitySliderY();
        float sliderWidth = getHotkeysOpacitySliderWidth();
        float filledWidth = sliderWidth * opacity;
        DrawUtil.drawRound(sliderX - 0.5f, sliderY - 0.5f, sliderWidth + 1.0f, 4.0f, 1.0f, ColorProvider.setAlpha(ColorProvider.getColorSliderWindow(), (int)(100.0f * alpha / 255.0f)));
        DrawUtil.drawRound(sliderX, sliderY, sliderWidth, 3.0f, 1.0f, ColorProvider.setAlpha(ColorProvider.getColorSliderWindow(), alpha));

        int sliderColor = ColorProvider.setAlpha(ColorProvider.getColorSlider(), alpha);
        int sliderDark = ColorProvider.rgba(
                (int)(((ColorProvider.getColorSlider() >> 16) & 0xFF) * 0.25f),
                (int)(((ColorProvider.getColorSlider() >> 8) & 0xFF) * 0.25f),
                (int)((ColorProvider.getColorSlider() & 0xFF) * 0.25f),
                alpha
        );
        DrawUtil.drawRound(sliderX, sliderY - 0.5f, filledWidth, 4.0f, 1.0f, sliderDark, sliderColor);
        DrawUtil.drawRound(sliderX + filledWidth - 2.5f, sliderY - 1.0f, 5.0f, 5.0f, 1.75f, ColorProvider.setAlpha(ColorProvider.getColorSliderCircle(), alpha));
    }

    private void drawHotkeysHatredRoundingSlider(float x, float y, int alpha) {
        DrawUtil.drawText(Fonts.SFREGULAR.get(), "Rounding", x + 5.0f, y + 1.2f,
                ColorProvider.rgba(235, 238, 245, alpha), 6.0f);
        float val = hotkeysHatredRounding.getValue();
        String valText = String.format(Locale.ROOT, "%.1f", val);
        float textCenterX = x + HOTKEYS_MODE_MENU_WIDTH - 10.0f;
        DrawUtil.drawText(Fonts.SFREGULAR.get(), valText,
                textCenterX - Fonts.SFREGULAR.get().getWidth(valText, 6.0f) / 2.0f,
                y + 1.2f, ColorProvider.rgba(235, 238, 245, alpha), 6.0f);

        float sliderX = getHotkeysHatredRoundingSliderX();
        float sliderY = getHotkeysHatredRoundingSliderY();
        float sliderWidth = getHotkeysHatredRoundingSliderWidth();
        float filledWidth = sliderWidth * MathHelper.clamp(val / 15.0f, 0.0f, 1.0f);
        DrawUtil.drawRound(sliderX, sliderY, sliderWidth, 3.0f, 1.0f,
                ColorProvider.setAlpha(ColorProvider.getColorSliderWindow(), alpha));
        int sliderColor = ColorProvider.setAlpha(ColorProvider.getColorSlider(), alpha);
        int sliderDark = ColorProvider.rgba(
                (int) (((ColorProvider.getColorSlider() >> 16) & 0xFF) * 0.25f),
                (int) (((ColorProvider.getColorSlider() >> 8) & 0xFF) * 0.25f),
                (int) ((ColorProvider.getColorSlider() & 0xFF) * 0.25f),
                alpha
        );
        DrawUtil.drawRound(sliderX, sliderY - 0.5f, filledWidth, 4.0f, 1.0f, sliderDark, sliderColor);
        DrawUtil.drawRound(sliderX + filledWidth - 2.5f, sliderY - 1.0f, 5.0f, 5.0f, 1.75f,
                ColorProvider.setAlpha(ColorProvider.getColorSliderCircle(), alpha));
    }

    private void drawHotkeysHatredOpacitySlider(float x, float y, int alpha) {
        DrawUtil.drawText(Fonts.SFREGULAR.get(), "Opacity", x + 5.0f, y + 1.2f,
                ColorProvider.rgba(235, 238, 245, alpha), 6.0f);
        float opacity = hotkeysHatredOpacity.getValue();
        String opacityText = Math.round(opacity * 100.0f) + "%";
        float textCenterX = x + HOTKEYS_MODE_MENU_WIDTH - 10.0f;
        DrawUtil.drawText(Fonts.SFREGULAR.get(), opacityText,
                textCenterX - Fonts.SFREGULAR.get().getWidth(opacityText, 6.0f) / 2.0f,
                y + 1.2f, ColorProvider.rgba(235, 238, 245, alpha), 6.0f);

        float sliderX = getHotkeysHatredOpacitySliderX();
        float sliderY = getHotkeysHatredOpacitySliderY();
        float sliderWidth = getHotkeysHatredOpacitySliderWidth();
        float filledWidth = sliderWidth * opacity;
        DrawUtil.drawRound(sliderX, sliderY, sliderWidth, 3.0f, 1.0f,
                ColorProvider.setAlpha(ColorProvider.getColorSliderWindow(), alpha));
        int sliderColor = ColorProvider.setAlpha(ColorProvider.getColorSlider(), alpha);
        int sliderDark = ColorProvider.rgba(
                (int) (((ColorProvider.getColorSlider() >> 16) & 0xFF) * 0.25f),
                (int) (((ColorProvider.getColorSlider() >> 8) & 0xFF) * 0.25f),
                (int) ((ColorProvider.getColorSlider() & 0xFF) * 0.25f),
                alpha
        );
        DrawUtil.drawRound(sliderX, sliderY - 0.5f, filledWidth, 4.0f, 1.0f, sliderDark, sliderColor);
        DrawUtil.drawRound(sliderX + filledWidth - 2.5f, sliderY - 1.0f, 5.0f, 5.0f, 1.75f,
                ColorProvider.setAlpha(ColorProvider.getColorSliderCircle(), alpha));
    }

    private void drawHotkeysHatredGlowRow(float x, float y, int alpha) {
        DrawUtil.drawText(Fonts.SFREGULAR.get(), "Glow", x + 5.0f, y + 2.3f,
                ColorProvider.rgba(235, 238, 245, alpha), 6.5f);
        float switchWidth = 15.0f;
        float switchHeight = 8.0f;
        float switchX = x + HOTKEYS_MODE_MENU_WIDTH - switchWidth - 2.5f;
        float switchY = y + 2.0f;
        boolean enabled = hotkeysHatredGlow.getValue();
        int switchColor = enabled ? ColorProvider.getColorIndicator() : ColorProvider.getColorInactiveIndicator();
        DrawUtil.drawRound(switchX, switchY, switchWidth, switchHeight, 1.5f,
                ColorProvider.setAlpha(switchColor, alpha));
        float knobSize = switchHeight - 1.0f;
        float knobX = enabled ? switchX + switchWidth - knobSize - 0.5f : switchX + 0.5f;
        DrawUtil.drawRound(knobX, switchY + 0.5f, knobSize, knobSize, 1.5f,
                ColorProvider.setAlpha(ColorProvider.getColorSliderCircle(), alpha));
    }

    private void drawHotkeysHatredBlurRow(float x, float y, int alpha) {
        DrawUtil.drawText(Fonts.SFREGULAR.get(), "Blur", x + 5.0f, y + 2.3f,
                ColorProvider.rgba(235, 238, 245, alpha), 6.5f);
        float switchWidth = 15.0f;
        float switchHeight = 8.0f;
        float switchX = x + HOTKEYS_MODE_MENU_WIDTH - switchWidth - 2.5f;
        float switchY = y + 2.0f;
        boolean enabled = hotkeysHatredBlur.getValue();
        int switchColor = enabled ? ColorProvider.getColorIndicator() : ColorProvider.getColorInactiveIndicator();
        DrawUtil.drawRound(switchX, switchY, switchWidth, switchHeight, 1.5f,
                ColorProvider.setAlpha(switchColor, alpha));
        float knobSize = switchHeight - 1.0f;
        float knobX = enabled ? switchX + switchWidth - knobSize - 0.5f : switchX + 0.5f;
        DrawUtil.drawRound(knobX, switchY + 0.5f, knobSize, knobSize, 1.5f,
                ColorProvider.setAlpha(ColorProvider.getColorSliderCircle(), alpha));
    }

    private float getHotkeysWidth(List<HotkeyEntry> entries, float bindColumnWidth) {
        float width = 50.0f;
        for (HotkeyEntry entry : entries) {
            float nameWidth = Fonts.SFREGULAR.get().getWidth(entry.label(), 6.5f);
            width = Math.max(width, HOTKEYS_LEFT_PADDING + nameWidth + HOTKEYS_COLUMN_GAP + bindColumnWidth + HOTKEYS_RIGHT_PADDING);
        }
        return width;
    }

    private float getMaxHotkeyBindWidth(List<HotkeyEntry> entries) {
        float width = 0.0f;
        for (HotkeyEntry entry : entries) {
            width = Math.max(width, Fonts.SFREGULAR.get().getWidth(entry.bind(), 6.5f));
        }
        return width;
    }

    private void renderTargetHud(DrawContext context) {
        resetTargetHudStateOnModeChange();
        if (targetModeSetting.is("Old")) {
            renderTargetHudOld(context);
        } else if (targetModeSetting.is("Nurik")) {
            renderTargetHudNurik(context);
        } else if (targetModeSetting.is("Moonward")) {
            renderTargetHudMoonward(context);
        } else if (targetModeSetting.is("Celka")) {
            renderTargetHudCelka(context);
        } else if (targetModeSetting.is("Akr")) {
            renderTargetHudAkr(context);
        } else if (targetModeSetting.is("Hatred")) {
            renderTargetHudHatred(context);
        } else {
            renderTargetHudPol(context);
        }

        targetModeMenuAnimation.run(targetModeMenuOpen);
        if (targetModeMenuAnimation.getValue() > 0.02f && mc.currentScreen instanceof ChatScreen) {
            renderTargetModeMenu();
        }
    }

    private void renderTargetHudHatred(DrawContext context) {
        evil.hatred.client.ui.interface2.Interface2Fonts.select(getInterface2Font());
        evil.hatred.client.ui.interface2.Interface2Render.configure(
                targetHatredGlow.getValue(),
                targetHatredOpacity.getValue(),
                targetHatredBlur.getValue()
        );
        evil.hatred.client.ui.interface2.Interface2Render.setRounding(targetHatredRounding.getValue());

        evil.hatred.client.ui.interface2.Interface2TargetHud.getInstance().render(context, targetDrag.getX(), targetDrag.getY());
        targetDrag.setWidth(evil.hatred.client.ui.interface2.Interface2TargetHud.getInstance().getWidth());
        targetDrag.setHeight(evil.hatred.client.ui.interface2.Interface2TargetHud.getInstance().getHeight());

        resetInterface2RenderDefaults();
    }

    private void resetTargetHudStateOnModeChange() {
        String mode = targetModeSetting.getValue();
        if (mode.equals(lastTargetHudMode)) {
            return;
        }
        lastTargetHudMode = mode;
        targetHudAnimation.reset();
        targetHudArmorAnimation.reset();
        targetHudHpAnimation.reset();
        targetHudOutdatedHpAnimation.reset();
        targetHudAbsorptionAnimation.reset();
        targetHudAbsorptionTrailAnimation.reset();
        targetHudAkrArmorAnimation.reset();
        oldTargetAlpha = 0.0f;
        oldTargetSmoothHealth = 1.0f;
        lastTargetHpRaw = -1.0f;
        moonwardTrailHealthPercent = 1.0f;
        moonwardLastHealthPercent = 1.0f;
        moonwardLastAbsorptionPercent = 0.0f;
        akrTrailTarget = null;
        akrTrailHealthPercent = 1.0f;
        akrTrailUpdateNanos = 0L;
        targetDamageParticles.clear();
        targetHeadParticles.clear();
        IRenderer.DEFAULT_MATRIX.identity();
    }

    private void renderTargetHudAkr(DrawContext context) {
        LivingEntity target = getTarget();
        if (target == null && mc.currentScreen instanceof ChatScreen) {
            target = mc.player;
        }

        if (target != null) {
            lastTarget = target;
            targetHudAnimation.run(1.0f);
        } else {
            targetHudAnimation.run(0.0f);
        }

        if (targetHudAnimation.getValue() <= 0.05f || !(lastTarget instanceof LivingEntity livingEntity)) {
            return;
        }

        float anim = (float) targetHudAnimation.getValue();
        int alpha = MathHelper.clamp((int) (255.0f * anim), 0, 255);
        float x = targetDrag.getX();
        float y = targetDrag.getY();
        float width = 100.0f;
        float height = 36.0f;

        DrawUtil.drawRound(x, y, width, height, 0.5f, ColorProvider.rgba(59, 59, 59, alpha));
        DrawUtil.drawRound(x + 0.5f, y + 0.5f, width - 1.0f, height - 1.0f, 0.0f,
                ColorProvider.rgba(18, 17, 18, alpha));
        DrawUtil.drawRound(x + 2.0f, y + 0.5f, 15.0f, 0.5f, 0.0f,
                ColorProvider.rgba(185, 116, 151, alpha));

        AbstractClientPlayerEntity player = livingEntity instanceof AbstractClientPlayerEntity clientPlayer
                ? clientPlayer : null;
        drawTargetHead(context, livingEntity, player, x + 3.0f, y + 3.0f, 15.0f, 0.0f, alpha);

        String name = getProtectedTargetName(livingEntity);
        Scissor.push();
        Scissor.setFromComponentCoordinates(x + 20.0f, y + 1.0f, width - 22.0f, 11.0f);
        DrawUtil.drawText(Fonts.SFMEDIUM.get(), name, x + 20.0f, y + 1.5f,
                ColorProvider.rgba(245, 245, 245, alpha), 8.5f);
        Scissor.unset();
        Scissor.pop();

        float health = Math.max(0.0f, getHealth(livingEntity, false));
        float maxHealth = Math.max(1.0f, livingEntity.getMaxHealth());
        float healthRatio = MathHelper.clamp(health / maxHealth, 0.0f, 1.0f);
        float armorRatio = MathHelper.clamp(livingEntity.getArmor() / 20.0f, 0.0f, 1.0f);
        long trailUpdateNanos = System.nanoTime();
        if (akrTrailTarget != livingEntity) {
            akrTrailTarget = livingEntity;
            targetHudHpAnimation.setValue(healthRatio);
            akrTrailHealthPercent = healthRatio;
            akrTrailUpdateNanos = trailUpdateNanos;
        } else {
            targetHudHpAnimation.run(healthRatio);
            float displayedHealth = (float) targetHudHpAnimation.getValue();
            if (akrTrailHealthPercent < displayedHealth) {
                akrTrailHealthPercent = displayedHealth;
            } else {
                float deltaSeconds = Math.min((trailUpdateNanos - akrTrailUpdateNanos) / 1_000_000_000.0f, 0.05f);
                akrTrailHealthPercent = Math.max(displayedHealth,
                        akrTrailHealthPercent - 0.25f * deltaSeconds);
            }
            akrTrailUpdateNanos = trailUpdateNanos;
        }
        targetHudAkrArmorAnimation.run(armorRatio);

        String hpText = String.format(Locale.US, "%.1f HP", health);
        DrawUtil.drawText(Fonts.SFREGULAR.get(), hpText, x + 20.0f, y + 11.0f,
                ColorProvider.rgba(225, 225, 225, alpha), 6.5f);

        float barX = x + 11.0f;
        float barWidth = width - 13.0f;
        drawAkrHealthBar(barX, y + 22.0f, barWidth,
                (float) targetHudHpAnimation.getValue(), akrTrailHealthPercent, alpha);
        drawAkrStatusBar(barX, y + 29.0f, barWidth, (float) targetHudAkrArmorAnimation.getValue(),
                ColorProvider.rgba(21, 174, 222, alpha), alpha);
        int iconColor = ColorProvider.rgba(255, 255, 255, alpha);
        DrawUtil.drawText(Fonts.AKR_ICONS.get(), "\uE100", x + 3.75f, y + 20.55f, iconColor, 8.5f);
        DrawUtil.drawText(Fonts.AKR_ICONS.get(), "\uE101", x + 3.75f, y + 27.8f, iconColor, 8.5f);

        targetDrag.setWidth(width);
        targetDrag.setHeight(height);
    }

    private void drawAkrHealthBar(float x, float y, float width, float health, float trail, int alpha) {
        DrawUtil.drawRound(x, y, width, 4.0f, 0.5f, ColorProvider.rgba(51, 51, 51, alpha));
        float healthWidth = Math.max(0.0f, width * MathHelper.clamp(health, 0.0f, 1.0f) - 1.0f);
        float trailWidth = Math.max(0.0f, width * MathHelper.clamp(trail, 0.0f, 1.0f) - 1.0f);
        if (trailWidth > healthWidth + 0.25f) {
            DrawUtil.drawRound(x + 0.5f, y + 0.5f, trailWidth, 3.0f, 0.25f,
                    ColorProvider.rgba(245, 139, 38, alpha));
        }
        if (healthWidth > 0.0f) {
            DrawUtil.drawRound(x + 0.5f, y + 0.5f, healthWidth, 3.0f, 0.25f,
                    ColorProvider.rgba(0, 224, 105, alpha));
        }
    }

    private void drawAkrStatusBar(float x, float y, float width, float progress, int color, int alpha) {
        DrawUtil.drawRound(x, y, width, 4.0f, 0.5f, ColorProvider.rgba(51, 51, 51, alpha));
        float filled = width * MathHelper.clamp(progress, 0.0f, 1.0f);
        if (filled > 0.0f) {
            DrawUtil.drawRound(x + 0.5f, y + 0.5f, Math.max(0.5f, filled - 1.0f), 3.0f, 0.25f, color);
        }
    }

    private void renderTargetHudPol(DrawContext context) {
        LivingEntity target = getTarget();
        boolean chatOpen = mc.currentScreen instanceof ChatScreen;
        if (target == null && chatOpen) {
            target = mc.player;
        }

        if (target != null) {
            lastTarget = target;
            targetHudAnimation.run(1.0f);
            targetHudArmorAnimation.run(1.0f);
        } else {
            targetHudAnimation.run(0.0f);
            targetHudArmorAnimation.run(0.0f);
        }

        if (targetHudAnimation.getValue() <= 0.05f || !(lastTarget instanceof LivingEntity livingEntity)) {
            return;
        }

        AbstractClientPlayerEntity playerEntity = lastTarget instanceof AbstractClientPlayerEntity player ? player : null;
        float anim = (float) targetHudAnimation.getValue();
        int alphaInt = (int) (255 * anim);

        float width = 95.0f;
        float height = 36.0f;
        float x = targetDrag.getX();
        float y = targetDrag.getY();

        drawTargetHudDefaultBackground(x, y, width, height, 4.0f, alphaInt);

        float headSize = 22.0f;
        float headX = x + 3.0f;
        float headY = y + 2.0f;
        float currentHpRaw = getHealth(livingEntity, false);

        if (lastTargetHpRaw == -1.0f || lastTarget != livingEntity) {
            lastTargetHpRaw = currentHpRaw;
        }

        if (currentHpRaw != lastTargetHpRaw) {
            lastTargetHpRaw = currentHpRaw;
        }

        float hurtPercent = livingEntity.hurtTime / 10.0f;
        int headColor = ColorProvider.rgba(255, (int)(255 * (1.0f - hurtPercent)), (int)(255 * (1.0f - hurtPercent)), alphaInt);

        if (playerEntity != null) {
            try {
                net.minecraft.util.Identifier skin = playerEntity.getSkinTextures().texture();
                int texId = mc.getTextureManager().getTexture(skin).getGlId();

                evil.hatred.api.utils.clickgui.render.renderers.impl.BuiltTexture headTexture = Builder.texture()
                        .size(new SizeState(headSize, headSize))
                        .radius(new QuadRadiusState(5.0f))
                        .color(new QuadColorState(headColor))
                        .texture(8.0f / 64.0f, 8.0f / 64.0f, 8.0f / 64.0f, 8.0f / 64.0f, texId)
                        .smoothness(1.0f)
                        .build();

                headTexture.render(context.getMatrices().peek().getPositionMatrix(), headX, headY);
            } catch (Exception ignored) {
            }
        } else {
            DrawUtil.drawText(Fonts.ICONS_NURIK.get(), "N", headX + 1.0f, headY + 8.0f, headColor, 26.0f);
        }

        float textX = x + 26.0f;
        NameProtect nameProtect = NameProtect.getInstance();
        String name = nameProtect.isEnabled() ? nameProtect.getCustomName(livingEntity.getName().getString()) : livingEntity.getName().getString();

        Scissor.push();
        Scissor.setFromComponentCoordinates(textX, y, width - 42.0f, height);
        DrawUtil.drawText(Fonts.SFMEDIUM.get(), name, textX + 0.5f, y + 4.0f, ColorProvider.rgba(255, 255, 255, alphaInt), 8.0f);
        Scissor.unset();
        Scissor.pop();

        float currentHp = getHealth(livingEntity, false);
        if (Float.isNaN(currentHp) || currentHp < 0.0f) {
            currentHp = 0.0f;
        }

        String hpText = String.format(java.util.Locale.US, "HP: %.1f", currentHp);
        DrawUtil.drawText(Fonts.SFMEDIUM.get(), hpText, textX + 1.0f, y + 14.5f, ColorProvider.rgba(255, 255, 255, alphaInt), 6.75f);

        float absorption = livingEntity.getAbsorptionAmount();
        if (absorption > 0.0f) {
            String absText = String.format(java.util.Locale.US, "(+ %.1f)", absorption);
            float offset = Fonts.SFMEDIUM.get().getWidth(hpText, 6.5f) + 3.0f;
            DrawUtil.drawText(Fonts.SFMEDIUM.get(), absText, textX + offset + 3.0f, y + 14.5f, ColorProvider.rgba(255, 215, 0, alphaInt), 6.5f);
        }

        float barX = x + 3.0f;
        float barY = y + 26.0f;
        float barWidth = width - 6.0f;
        float barHeight = 7.0f;
        float maxHealth = Math.max(1.0f, livingEntity.getMaxHealth());
        float hpPercent = MathHelper.clamp(currentHp / maxHealth, 0.0f, 1.0f);

        targetHudHpAnimation.run(hpPercent);
        targetHudOutdatedHpAnimation.run(hpPercent);

        float hpWNow = barWidth * (float) targetHudHpAnimation.getValue();
        float hpWOld = barWidth * (float) targetHudOutdatedHpAnimation.getValue();

        int c1 = ColorProvider.getColorClient();
        int c1dark = ColorProvider.rgba((int)(((c1 >> 16) & 0xFF) * 0.25f), (int)(((c1 >> 8) & 0xFF) * 0.25f), (int)((c1 & 0xFF) * 0.25f), 255);
        int hpRightFull = ColorProvider.setAlpha(c1, alphaInt);
        int hpLeftFull = ColorProvider.setAlpha(c1dark, alphaInt);
        int backColor = ColorProvider.rgba(20, 20, 20, (int)(120 * anim));

        DrawUtil.drawRound(barX, barY, barWidth, barHeight, 1.5f, backColor);

        if (hpWOld > hpWNow + 0.5f) {
            DrawUtil.drawRound(barX, barY, hpWOld, barHeight, 1.5f, ColorProvider.setAlpha(c1, (int)(135 * anim)));
        }

        if (hpWNow > 0.5f) {
            DrawUtil.drawRound(barX, barY, hpWNow, barHeight, 1.5f, hpLeftFull, hpLeftFull, hpRightFull, hpRightFull);
        }

        float absPercent = MathHelper.clamp(livingEntity.getAbsorptionAmount() / maxHealth, 0.0f, 1.0f);
        targetHudAbsorptionAnimation.run(barWidth * absPercent);
        targetHudAbsorptionTrailAnimation.run(barWidth * absPercent);
        float abWNow = (float) targetHudAbsorptionAnimation.getValue();
        float abWOld = (float) targetHudAbsorptionTrailAnimation.getValue();

        if (abWNow > 0.5f) {
            int absLeftColor = ColorProvider.rgba(140, 120, 0, (int)(200 * anim));
            int absRightColor = ColorProvider.rgba(255, 215, 0, (int)(255 * anim));
            if (abWOld > abWNow + 0.5f) {
                DrawUtil.drawRound(barX - 0.25f, barY, abWOld, barHeight, 1.5f,
                        ColorProvider.rgba(200, 170, 0, (int)(190 * anim)), ColorProvider.rgba(200, 170, 0, (int)(190 * anim)),
                        ColorProvider.rgba(255, 215, 0, (int)(190 * anim)), ColorProvider.rgba(255, 215, 0, (int)(190 * anim)));
            }
            DrawUtil.drawRound(barX - 0.25f, barY, abWNow, barHeight, 1.5f, absLeftColor, absLeftColor, absRightColor, absRightColor);
        }

        float armorAlpha = targetShowEquipment.getValue() ? (float) targetHudArmorAnimation.getValue() : 0.0f;
        if (armorAlpha > 0.05f) {
            List<ItemStack> items = new ArrayList<>();
            items.add(livingEntity.getMainHandStack());
            for (ItemStack stack : livingEntity.getArmorItems()) {
                items.add(stack);
            }
            items.add(livingEntity.getOffHandStack());
            Collections.reverse(items);

            float itemScale = 0.65f;
            float slotSize = 16.0f * itemScale;
            float itemX = x + width - (slotSize * 6.0f) - 5.0f;
            float itemY = y - slotSize - 2.0f;

            context.getMatrices().push();
            context.getMatrices().translate(0.0f, 0.0f, 100.0f);
            TextRenderer textRenderer = MinecraftClient.getInstance().textRenderer;
            for (ItemStack stack : items) {
                if (stack.isEmpty()) {
                    itemX += slotSize;
                    continue;
                }
                context.getMatrices().push();
                context.getMatrices().translate(itemX, itemY, 0.0f);
                context.getMatrices().scale(armorAlpha * itemScale, armorAlpha * itemScale, 1.0f);
                context.drawItem(stack, 0, 0);
                context.drawStackOverlay(textRenderer, stack, 0, 0);
                context.getMatrices().pop();
                itemX += slotSize;
            }
            context.getMatrices().pop();
        }

        targetDrag.setWidth(width);
        targetDrag.setHeight(height);
    }

    private void renderTargetHudOld(DrawContext context) {
        LivingEntity target = getTarget();
        if (target == null && mc.currentScreen instanceof ChatScreen) {
            target = mc.player;
        }

        oldTargetAlpha += ((target != null ? 1.0f : 0.0f) - oldTargetAlpha) * 0.16f;
        if (target != null) {
            lastTarget = target;
        }
        if (!(lastTarget instanceof LivingEntity shown) || oldTargetAlpha < 0.02f) {
            return;
        }

        float x = targetDrag.getX();
        float y = targetDrag.getY();
        float width = 135.0f;
        float height = 46.0f;
        float scale = 1.0f - (float) Math.pow(1.0f - oldTargetAlpha, 3.0);
        float centerX = x + 64.6f;
        float centerY = y + 18.4f;
        int alpha = (int) (255 * oldTargetAlpha);

        IRenderer.DEFAULT_MATRIX.identity()
                .translate(centerX, centerY, 0.0f)
                .scale(scale, scale, 1.0f)
                .translate(-centerX, -centerY, 0.0f);
        context.getMatrices().push();
        context.getMatrices().translate(centerX, centerY, 0.0f);
        context.getMatrices().scale(scale, scale, 1.0f);
        context.getMatrices().translate(-centerX, -centerY, 0.0f);

        int outerDark = ColorProvider.rgba(0, 0, 0, alpha);
        int outerMid = ColorProvider.rgba(44, 44, 44, alpha);
        int inner = ColorProvider.rgba(21, 24, 21, alpha);
        DrawUtil.drawRound(x - 7.8f, y - 6.5f, 144.8f, 49.8f, 0.0f, outerDark);
        DrawUtil.drawRound(x - 7.3f, y - 6.0f, 143.8f, 49.0f, 0.0f, outerMid);
        DrawUtil.drawRound(x - 3.0f, y - 2.0f, 135.0f, 41.0f, 0.0f, inner);
        DrawUtil.drawRound(x + 2.0f, y + 1.0f, 33.0f, 35.5f, 0.0f, outerMid);
        DrawUtil.drawRound(x + 3.0f, y + 2.0f, 31.0f, 33.5f, 0.0f, inner);

        float modelX = centerX + (x + 19.0f - centerX) * scale;
        float modelY = centerY + (y + 35.5f - centerY) * scale;
        float clipX = centerX + (x + 3.0f - centerX) * scale;
        float clipY = centerY + (y + 2.0f - centerY) * scale;
        if (shown instanceof AbstractClientPlayerEntity) {
            context.draw();
            Scissor.push();
            Scissor.setFromComponentCoordinates(clipX, clipY, 31.0f * scale, 33.5f * scale);
            drawOldTargetEntity(modelX, modelY, 15.5f * scale, shown);
            Scissor.unset();
            Scissor.pop();
        } else {
            float hurtPercent = shown.hurtTime / 10.0f;
            int headColor = ColorProvider.rgba(255, (int)(255 * (1.0f - hurtPercent)), (int)(255 * (1.0f - hurtPercent)), alpha);
            DrawUtil.drawText(Fonts.ICONS_NURIK.get(), "N", x + 6.0f, y + 26.0f, headColor, 28.0f);
        }

        String name = shown.getName().getString();
        DrawUtil.drawText(Fonts.SIRIUS_TENACITY_BOLD.get(), name, x + 41.0f, y + 2.0f,
                ColorProvider.rgba(255, 255, 255, alpha), 8.0f);
        float shownHp = Math.max(0.0f, getHealth(shown, false));
        float hpRatio = MathHelper.clamp(shownHp / Math.max(1.0f, shown.getMaxHealth()), 0.0f, 1.0f);
        oldTargetSmoothHealth += (hpRatio - oldTargetSmoothHealth) * 0.14f;
        float barX = x + 41.0f;
        float barY = y + 13.5f;
        float barWidth = 79.0f;
        DrawUtil.drawRound(x + 38.0f, y + 11.0f, 82.0f, 2.0f, 0.0f, ColorProvider.rgb(22, 22, 22));
        DrawUtil.drawRound(x + 38.0f, y + 18.0f, 82.0f, 2.0f, 0.0f, ColorProvider.rgb(22, 22, 22));
        int hpColor = hpRatio >= 0.7f ? ColorProvider.rgb(65, 220, 90)
                : hpRatio >= 0.3f ? ColorProvider.rgb(255, 165, 0) : ColorProvider.rgb(245, 65, 65);
        int segments = 10;
        float gap = 0.35f;
        float segmentWidth = (barWidth - gap * (segments - 1)) / segments;
        float filledSegments = oldTargetSmoothHealth * segments;
        for (int i = 0; i < segments; i++) {
            float segmentX = barX + i * (segmentWidth + gap);
            DrawUtil.drawRound(segmentX, barY, segmentWidth, 5.0f, 0.0f, ColorProvider.rgba(0, 0, 0, alpha));
            float fill = MathHelper.clamp(filledSegments - i, 0.0f, 1.0f);
            if (fill > 0.0f) {
                DrawUtil.drawRound(segmentX, barY, segmentWidth * fill, 5.0f, 0.0f,
                        ColorProvider.setAlpha(hpColor, alpha));
            }
        }

        int hp = Math.round(getHealth(shown, true));
        int distance = (int) mc.player.distanceTo(shown);
        DrawUtil.drawText(Fonts.SIRIUS_TENACITY_BOLD.get(), "HP:" + hp + " | Dist:" + distance,
                x + 41.0f, y + 19.0f, ColorProvider.rgba(255, 255, 255, alpha), 7.5f);

        float itemX = x + 41.0f;
        float itemY = y + 28.0f;
        List<ItemStack> items = List.of(
                shown.getEquippedStack(EquipmentSlot.FEET),
                shown.getEquippedStack(EquipmentSlot.LEGS),
                shown.getEquippedStack(EquipmentSlot.CHEST),
                shown.getEquippedStack(EquipmentSlot.HEAD),
                shown.getMainHandStack(),
                shown.getOffHandStack()
        );
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) {
                context.getMatrices().push();
                context.getMatrices().translate(itemX, itemY, 0);
                context.getMatrices().scale(0.65f, 0.65f, 1.0f);
                context.drawItem(stack, 0, 0);
                context.getMatrices().pop();
            }
            itemX += 13.0f;
        }

        context.getMatrices().pop();
        IRenderer.DEFAULT_MATRIX.identity();
        targetDrag.setWidth(width);
        targetDrag.setHeight(height);
    }

    private void renderTargetHudCelka(DrawContext context) {
        LivingEntity target = getTarget();
        if (target == null && mc.currentScreen instanceof ChatScreen) {
            target = mc.player;
        }

        if (target != null) {
            lastTarget = target;
            targetHudAnimation.run(1.0f);
        } else {
            targetHudAnimation.run(0.0f);
        }

        if (targetHudAnimation.getValue() <= 0.05f || !(lastTarget instanceof LivingEntity livingEntity)) {
            return;
        }

        AbstractClientPlayerEntity playerEntity = lastTarget instanceof AbstractClientPlayerEntity player ? player : null;
        float anim = (float) targetHudAnimation.getValue();
        int alphaInt = (int) (255 * anim);
        float width = 100.0f;
        float height = 37.0f;
        float x = targetDrag.getX();
        float y = targetDrag.getY();
        Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();

        drawCelestialGlow(matrix, x, y, width, height, 5.0f, anim);
        int theme1 = ColorProvider.getThemeColor();
        int theme2 = ColorProvider.getThemeColorTwo();
        int[] glow = ColorProvider.getOrbitalRect(theme1, theme2, 300.0, (int)(110.0f * anim));
        DrawUtil.drawRound(x - 0.5f, y - 0.5f, width + 1.0f, height + 1.0f, 5.0f, glow[0], glow[1], glow[2], glow[3]);
        DrawUtil.drawRound(x, y, width, height, 5.0f, ColorProvider.rgba(14, 10, 6, alphaInt));

        float headSize = 30.0f;
        float headX = x + 2.5f;
        float headY = y + 3.75f;
        drawTargetHead(context, livingEntity, playerEntity, headX, headY, headSize, 3.0f, alphaInt);

        float textX = headX + headSize + 2.0f;
        String name = getProtectedTargetName(livingEntity);
        DrawUtil.drawText(Fonts.SFBOLD.get(), name, textX, y + 7.0f, ColorProvider.rgba(230, 230, 230, alphaInt), 9.0f, 0.3f, 0.7f, width);

        float currentHp = Math.max(0.0f, getHealth(livingEntity, false));
        float absHp = Math.max(0.0f, livingEntity.getAbsorptionAmount());
        float maxHealth = Math.max(1.0f, livingEntity.getMaxHealth());
        float barX = textX - 1.0f;
        float barY = y + 25.0f;
        float barHeight = 7.5f;
        float barWidth = width - headSize - 10.0f;

        targetHudHpAnimation.run(MathHelper.clamp(currentHp / maxHealth, 0.0f, 1.0f));
        float hpWNow = barWidth * (float) targetHudHpAnimation.getValue();
        float animatedHp = (float) targetHudHpAnimation.getValue() * maxHealth;
        String hpText = String.format(Locale.US, "HP: %.1f", animatedHp);
        DrawUtil.drawText(Fonts.SFBOLD.get(), hpText, textX + 0.5f, y + 15.5f, ColorProvider.rgba(230, 230, 230, alphaInt), 6.5f);
        if (absHp > 0.05f) {
            String absText = String.format(Locale.US, "%.1f AB", absHp);
            float hpW = Fonts.SFBOLD.get().getWidth(hpText, 6.5f);
            float plusW = Fonts.SFBOLD.get().getWidth("  + ", 6.5f);
            DrawUtil.drawText(Fonts.SFBOLD.get(), "  + ", textX + hpW, y + 15.5f, ColorProvider.rgba(160, 160, 160, alphaInt), 6.5f);
            DrawUtil.drawText(Fonts.SFBOLD.get(), absText, textX + hpW + plusW, y + 15.5f, ColorProvider.rgba(255, 205, 70, alphaInt), 6.5f);
        }

        DrawUtil.drawRound(barX, barY, barWidth, barHeight, 2.0f, ColorProvider.rgba(45, 45, 45, (int)(255 * anim)));
        if (hpWNow > 0.5f) {
            int[] colors = ColorProvider.getOrbitalRect(theme1, theme2, 300.0, alphaInt);
            float rightRadius = (hpWNow >= barWidth - 1.0f || hpWNow <= barHeight) ? 2.0f : 0.0f;
            Builder.rectangle().size(new SizeState(hpWNow, barHeight)).radius(new QuadRadiusState(2.0f, 2.0f, rightRadius, rightRadius)).color(new QuadColorState(colors[0], colors[1], colors[2], colors[3])).build().render(matrix, barX, barY);
        }

        targetDrag.setWidth(width);
        targetDrag.setHeight(height);
    }

    private void renderTargetHudNurik(DrawContext context) {
        LivingEntity target = getTarget();
        if (target == null && mc.currentScreen instanceof ChatScreen) {
            target = mc.player;
        }

        if (target != null) {
            lastTarget = target;
            targetHudAnimation.run(1.0f);
            targetHudArmorAnimation.run(1.0f);
        } else {
            targetHudAnimation.run(0.0f);
            targetHudArmorAnimation.run(0.0f);
        }

        if (targetHudAnimation.getValue() <= 0.05f || !(lastTarget instanceof LivingEntity livingEntity)) {
            return;
        }

        AbstractClientPlayerEntity playerEntity = lastTarget instanceof AbstractClientPlayerEntity player ? player : null;
        float anim = (float) targetHudAnimation.getValue();
        int alphaInt = (int) (255 * anim);
        float width = 100.0f;
        float height = 36.0f;
        float x = targetDrag.getX();
        float y = targetDrag.getY();
        drawTargetHudDefaultBackground(x, y, width, height, 7.0f, alphaInt);

        float headSize = 30.0f;
        float headX = x + 3.0f;
        float headY = y + (height - headSize) / 2.0f;
        float currentHpRaw = getHealth(livingEntity, false);
        if (lastTargetHpRaw == -1.0f || lastTarget != livingEntity) {
            lastTargetHpRaw = currentHpRaw;
            targetHeadParticles.clear();
        }
        if (currentHpRaw < lastTargetHpRaw) {
            int count = MathHelper.clamp((int)((lastTargetHpRaw - currentHpRaw) * 4.0f), 5, 15);
            for (int i = 0; i < count; i++) {
                targetHeadParticles.add(new TargetHeadParticle(headX + headSize / 2.0f, headY + headSize / 2.0f, ColorProvider.getThemeColor()));
            }
            lastTargetHpRaw = currentHpRaw;
        } else if (currentHpRaw > lastTargetHpRaw) {
            lastTargetHpRaw = currentHpRaw;
        }
        targetHeadParticles.removeIf(p -> p.getAlpha() <= 0.0f);
        for (TargetHeadParticle particle : targetHeadParticles) {
            particle.update();
            int particleAlpha = (int)(particle.getAlpha() * alphaInt);
            if (particleAlpha > 5) {
                DrawUtil.drawRound(particle.x - particle.size / 2.0f, particle.y - particle.size / 2.0f, particle.size, particle.size, particle.size / 2.0f, ColorProvider.setAlpha(particle.color, particleAlpha));
            }
        }
        drawTargetHead(context, livingEntity, playerEntity, headX, headY, headSize, 5.0f, alphaInt);

        float textX = x + 35.0f;
        String name = getProtectedTargetName(livingEntity);
        Scissor.push();
        Scissor.setFromComponentCoordinates(textX, y, width - 42.0f, height);
        DrawUtil.drawText(Fonts.SFMEDIUM.get(), name, textX + 1.0f, y + 5.0f, ColorProvider.rgba(255, 255, 255, alphaInt), 8.0f);
        Scissor.unset();
        Scissor.pop();

        float currentHp = Math.max(0.0f, getHealth(livingEntity, false));
        String hpText = String.format(Locale.US, "HP: %.1f", currentHp);
        DrawUtil.drawText(Fonts.SFMEDIUM.get(), hpText, textX + 1.0f, y + 15.5f, ColorProvider.rgba(255, 255, 255, alphaInt), 6.75f);
        float absorption = livingEntity.getAbsorptionAmount();
        if (absorption > 0.0f) {
            String absText = String.format(Locale.US, "(+ %.1f)", absorption);
            float offset = Fonts.SFMEDIUM.get().getWidth(hpText, 6.5f) + 3.0f;
            DrawUtil.drawText(Fonts.SFMEDIUM.get(), absText, textX + offset + 3.0f, y + 15.5f, ColorProvider.rgba(255, 215, 0, alphaInt), 6.5f);
        }

        float barX = textX;
        float barY = y + 25.0f;
        float barWidth = width - 42.0f;
        float barHeight = 7.0f;
        float maxHealth = Math.max(1.0f, livingEntity.getMaxHealth());
        float hpPercent = MathHelper.clamp(currentHp / maxHealth, 0.0f, 1.0f);
        targetHudHpAnimation.run(hpPercent);
        targetHudOutdatedHpAnimation.run(hpPercent);

        int hpColor = ColorProvider.setAlpha(ColorProvider.getThemeColor(), alphaInt);
        int hpDark = ColorProvider.rgba((int)(((hpColor >> 16) & 0xFF) * 0.35f), (int)(((hpColor >> 8) & 0xFF) * 0.35f), (int)((hpColor & 0xFF) * 0.35f), alphaInt);
        DrawUtil.drawRound(barX, barY, barWidth, barHeight, 1.5f, ColorProvider.rgba(20, 20, 20, (int)(120 * anim)));
        float hpWNow = barWidth * (float) targetHudHpAnimation.getValue();
        if (hpWNow > 0.5f) {
            DrawUtil.drawRound(barX, barY, hpWNow, barHeight, 1.5f, hpDark, hpDark, hpColor, hpColor);
        }

        drawTargetEquipment(context, livingEntity, x + width - (16.0f * 0.65f * 6.0f) - 5.0f, y - 16.0f * 0.65f - 2.0f, 0.65f, targetShowEquipment.getValue() ? (float) targetHudArmorAnimation.getValue() : 0.0f, true);

        targetDrag.setWidth(width);
        targetDrag.setHeight(height);
    }

    private void renderTargetHudMoonward(DrawContext context) {
        LivingEntity target = getTarget();
        if (target == null && mc.currentScreen instanceof ChatScreen) {
            target = mc.player;
        }

        if (target != null) {
            lastTarget = target;
            targetHudAnimation.run(1.0f);
            targetHudArmorAnimation.run(1.0f);
        } else {
            targetHudAnimation.run(0.0f);
            targetHudArmorAnimation.run(0.0f);
        }

        float animAlpha = (float) targetHudAnimation.getValue();
        if (animAlpha <= 0.05f || !(lastTarget instanceof LivingEntity livingEntity)) {
            return;
        }

        float x = targetDrag.getX();
        float y = targetDrag.getY();
        float width = 105.0f;
        float height = 36.5f;
        int alphaInt = (int)(255 * animAlpha);
        drawTargetHudDefaultBackground(x, y, width, height, 6.0f, alphaInt);

        float headSize = 28.0f;
        float headX = x + width - headSize - 4.0f;
        float headY = y + (height - headSize) / 2.0f;
        if (livingEntity instanceof AbstractClientPlayerEntity) {
            context.draw();
            evil.hatred.api.utils.clickgui.render.stencil.StencilUtil.push();
            DrawUtil.drawRound(headX, headY, headSize, headSize, headSize / 2.0f, -1);
            evil.hatred.api.utils.clickgui.render.stencil.StencilUtil.read(1);
            float entityScale = (headSize / 1.3f) * (float) targetHudArmorAnimation.getValue();
            if (entityScale > 0.1f) {
                float entityX = headX + headSize / 2.0f;
                float entityY = headY + headSize + 15.0f * (float) targetHudArmorAnimation.getValue();
                float elytra = livingEntity.isGliding() ? -10.0f : 0.0f;
                if (livingEntity.isGliding()) {
                    entityY -= 20.0f * (float) targetHudArmorAnimation.getValue();
                }
                drawTargetEntity(entityX - elytra, entityY + elytra, entityScale, -33.0f, 0.0f, livingEntity);
            }
            context.draw();
            evil.hatred.api.utils.clickgui.render.stencil.StencilUtil.pop();
        } else {
            float hurtPercent = livingEntity.hurtTime / 10.0f;
            int headColor = ColorProvider.rgba(255, (int)(255 * (1.0f - hurtPercent)), (int)(255 * (1.0f - hurtPercent)), alphaInt);
            DrawUtil.drawText(Fonts.ICONS_NURIK.get(), "N", headX + 1.0f, headY + headSize * 0.75f, headColor, headSize * 1.1f);
        }
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        net.minecraft.client.render.DiffuseLighting.disableGuiDepthLighting();
        Builder.border().size(new SizeState(headSize + 1.5f, headSize + 1.5f)).radius(new QuadRadiusState(headSize / 2.0f)).color(new QuadColorState(ColorProvider.rgba(60, 60, 60, alphaInt))).thickness(1.0f).smoothness(1.0f, 0.5f).build().render(context.getMatrices().peek().getPositionMatrix(), headX - 0.75f, headY - 0.75f);

        float textX = x + 6.0f;
        float textY = y + 7.0f;
        String name = getProtectedTargetName(livingEntity);
        int textColor = ColorProvider.rgba(222, 222, 222, alphaInt);
        Scissor.push();
        Scissor.setFromComponentCoordinates(textX, y, headX - 3.0f - textX, height);
        DrawUtil.drawText(Fonts.SFMEDIUM.get(), name, textX, textY - 2.0f, textColor, 8.25f);
        Scissor.unset();
        Scissor.pop();

        float currentHp = Math.max(0.0f, getHealth(livingEntity, false));
        float absorptionHp = Math.max(0.0f, livingEntity.getAbsorptionAmount());
        float maxHealth = Math.max(1.0f, livingEntity.getMaxHealth());
        DrawUtil.drawText(Fonts.SFMEDIUM.get(), "HP: " + String.format(Locale.US, "%.1f", currentHp), textX, textY + 10.0f, textColor, 7.5f);
        if (absorptionHp > 0.0f) {
            DrawUtil.drawText(Fonts.SFMEDIUM.get(), "(+" + String.format(Locale.US, "%.1f", absorptionHp) + ")", textX + 35.0f, textY + 10.0f, ColorProvider.rgba(222, 222, 0, alphaInt), 7.5f);
        }

        String topText = mc.player.getHealth() + mc.player.getAbsorptionAmount() >= currentHp + absorptionHp ? "WINNING" : "LOSING";
        int topColor = topText.equals("WINNING") ? ColorProvider.rgba(255, 255, 255, alphaInt) : ColorProvider.rgba(255, 95, 95, alphaInt);
        float topTextWidth = Fonts.SFMEDIUM.get().getWidth(topText, 7.0f);
        DrawUtil.drawText(Fonts.SFMEDIUM.get(), topText, x + width / 2.0f - topTextWidth / 2.0f, y - 20.0f, topColor, 8.0f);

        float barX = textX - 1.0f;
        float barY = y + 27.0f;
        float barWidth = width - headSize - 12.0f;
        float barHeight = 5.0f;
        if (lastTargetHpRaw == -1.0f || lastTarget != livingEntity) {
            lastTargetHpRaw = currentHp;
            targetDamageParticles.clear();
        }
        if (currentHp < lastTargetHpRaw) {
            java.awt.Color particleColor = getTargetHealthBarColor(currentHp, maxHealth);
            float lostHpWidth = barWidth * MathHelper.clamp((lastTargetHpRaw - currentHp) / maxHealth, 0.0f, 1.0f);
            float currentHpWidth = barWidth * MathHelper.clamp(currentHp / maxHealth, 0.0f, 1.0f);
            int count = MathHelper.clamp((int)((lastTargetHpRaw - currentHp) * 4.0f), 10, 25);
            for (int i = 0; i < count; i++) {
                targetDamageParticles.add(new TargetDamageParticle(barX + currentHpWidth + (float)(Math.random() * lostHpWidth), barY + barHeight / 2.0f, particleColor.getRGB()));
            }
            lastTargetHpRaw = currentHp;
        } else if (currentHp > lastTargetHpRaw) {
            lastTargetHpRaw = currentHp;
        }
        drawTargetDamageParticles(context, animAlpha);

        DrawUtil.drawRound(barX, barY, barWidth, barHeight, 1.5f, ColorProvider.rgba(60, 60, 60, alphaInt));
        float hpPercent = MathHelper.clamp(currentHp / maxHealth, 0.0f, 1.0f);
        float absorptionPercent = MathHelper.clamp(absorptionHp / maxHealth, 0.0f, 1.0f);
        moonwardLastHealthPercent += (hpPercent - moonwardLastHealthPercent) * 0.25f;
        moonwardLastAbsorptionPercent += (absorptionPercent - moonwardLastAbsorptionPercent) * 0.15f;
        moonwardTrailHealthPercent += (moonwardLastHealthPercent - moonwardTrailHealthPercent) * 0.008f;
        float hpWidth = barWidth * moonwardLastHealthPercent;
        float trailWidth = barWidth * moonwardTrailHealthPercent;
        float absWidth = barWidth * moonwardLastAbsorptionPercent;
        int hpRight = ColorProvider.setAlpha(ColorProvider.getThemeColor(), alphaInt);
        int hpLeft = ColorProvider.setAlpha(ColorProvider.getThemeColorTwo(), alphaInt);
        if (trailWidth > hpWidth) {
            DrawUtil.drawRound(barX, barY, trailWidth, barHeight, 1.5f, ColorProvider.setAlpha(ColorProvider.getThemeColor(), (int)(135 * animAlpha)));
        }
        if (hpWidth > 0.0f) {
            DrawUtil.drawRound(barX, barY, hpWidth, barHeight, 1.5f, hpLeft, hpLeft, hpRight, hpRight);
        }
        if (absWidth > 0.0f) {
            DrawUtil.drawRound(barX, barY, absWidth, barHeight, 1.5f, ColorProvider.rgba(180, 155, 0, alphaInt), ColorProvider.rgba(180, 155, 0, alphaInt), ColorProvider.rgba(255, 222, 0, alphaInt), ColorProvider.rgba(255, 222, 0, alphaInt));
        }

        if (targetShowEquipment.getValue()) {
            List<ItemStack> items = new ArrayList<>();
            items.add(livingEntity.getEquippedStack(EquipmentSlot.HEAD));
            items.add(livingEntity.getEquippedStack(EquipmentSlot.CHEST));
            items.add(livingEntity.getEquippedStack(EquipmentSlot.LEGS));
            items.add(livingEntity.getEquippedStack(EquipmentSlot.FEET));
            items.add(livingEntity.getMainHandStack());
            items.add(livingEntity.getOffHandStack());
            items.removeIf(ItemStack::isEmpty);
            if (!items.isEmpty()) {
                float itemScale = 0.7f;
                float slotSize = 14.0f * itemScale;
                float padding = 2.0f;
                float totalArmorWidth = items.size() * slotSize + (items.size() - 1) * padding;
                drawTargetEquipmentList(context, items, x + (width - totalArmorWidth) / 2.0f - 18.0f, y - slotSize - 2.0f, itemScale, (float) targetHudArmorAnimation.getValue(), padding);
            }
        }

        targetDrag.setWidth(width);
        targetDrag.setHeight(height);
    }

    private String getProtectedTargetName(LivingEntity entity) {
        NameProtect nameProtect = NameProtect.getInstance();
        return nameProtect.isEnabled() ? nameProtect.getCustomName(entity.getName().getString()) : entity.getName().getString();
    }

    private void drawTargetHead(DrawContext context, LivingEntity entity, AbstractClientPlayerEntity playerEntity,
                                float x, float y, float size, float radius, int alpha) {
        float hurtPercent = entity.hurtTime / 10.0f;
        int headColor = ColorProvider.rgba(255, (int)(255 * (1.0f - hurtPercent)), (int)(255 * (1.0f - hurtPercent)), alpha);
        if (playerEntity != null) {
            try {
                Identifier skin = playerEntity.getSkinTextures().texture();
                int texId = mc.getTextureManager().getTexture(skin).getGlId();
                Builder.texture()
                        .size(new SizeState(size, size))
                        .radius(new QuadRadiusState(radius))
                        .color(new QuadColorState(headColor))
                        .texture(8.0f / 64.0f, 8.0f / 64.0f, 8.0f / 64.0f, 8.0f / 64.0f, texId)
                        .smoothness(1.0f)
                        .build()
                        .render(context.getMatrices().peek().getPositionMatrix(), x, y);
            } catch (Exception ignored) {
            }
        } else {
            DrawUtil.drawText(Fonts.ICONS_NURIK.get(), "N", x + 1.0f, y + 8.0f, headColor, 26.0f);
        }
    }

    private void drawTargetEquipment(DrawContext context, LivingEntity entity, float x, float y, float scale, float alpha, boolean reversed) {
        if (alpha <= 0.05f) {
            return;
        }
        List<ItemStack> items = new ArrayList<>();
        items.add(entity.getMainHandStack());
        for (ItemStack stack : entity.getArmorItems()) {
            items.add(stack);
        }
        items.add(entity.getOffHandStack());
        if (reversed) {
            Collections.reverse(items);
        }
        drawTargetEquipmentList(context, items, x, y, scale, alpha, 0.0f);
    }

    private void drawTargetEquipmentList(DrawContext context, List<ItemStack> items, float x, float y, float scale, float alpha, float padding) {
        if (alpha <= 0.05f) {
            return;
        }
        float itemX = x;
        context.getMatrices().push();
        context.getMatrices().translate(0.0f, 0.0f, 100.0f);
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) {
                context.getMatrices().push();
                context.getMatrices().translate(itemX, y, 0.0f);
                context.getMatrices().scale(alpha * scale, alpha * scale, 1.0f);
                context.drawItem(stack, 0, 0);
                context.drawStackOverlay(mc.textRenderer, stack, 0, 0);
                context.getMatrices().pop();
            }
            itemX += 16.0f * scale + padding;
        }
        context.getMatrices().pop();
    }

    private void drawTargetEntity(float x, float y, float scale, float yawAngle, float pitchAngle, LivingEntity entity) {
        MatrixStack matrices = new MatrixStack();
        matrices.push();
        matrices.translate(x, y, 50.0);
        matrices.scale(-scale, scale, scale);
        matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotationDegrees(180.0f));
        matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Y.rotationDegrees(yawAngle));
        matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_X.rotationDegrees(pitchAngle));

        float bodyYaw = entity.bodyYaw;
        float prevBodyYaw = entity.prevBodyYaw;
        float headYaw = entity.headYaw;
        float prevHeadYaw = entity.prevHeadYaw;
        float yaw = entity.getYaw();
        float prevYaw = entity.prevYaw;
        float pitch = entity.getPitch();
        float prevPitch = entity.prevPitch;
        entity.bodyYaw = 0.0f;
        entity.prevBodyYaw = 0.0f;
        entity.headYaw = 0.0f;
        entity.prevHeadYaw = 0.0f;
        entity.setYaw(0.0f);
        entity.prevYaw = 0.0f;
        entity.setPitch(0.0f);
        entity.prevPitch = 0.0f;

        net.minecraft.client.render.DiffuseLighting.disableGuiDepthLighting();
        net.minecraft.client.render.VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
        float tickDelta = mc.getRenderTickCounter().getTickDelta(true);
        mc.getEntityRenderDispatcher().render(entity, 0.0, 0.0, 0.0, tickDelta, matrices, immediate, 0x00F000F0);
        immediate.draw();
        net.minecraft.client.render.DiffuseLighting.enableGuiDepthLighting();

        entity.bodyYaw = bodyYaw;
        entity.prevBodyYaw = prevBodyYaw;
        entity.headYaw = headYaw;
        entity.prevHeadYaw = prevHeadYaw;
        entity.setYaw(yaw);
        entity.prevYaw = prevYaw;
        entity.setPitch(pitch);
        entity.prevPitch = prevPitch;
        matrices.pop();
    }

    private void drawTargetDamageParticles(DrawContext context, float alpha) {
        targetDamageParticles.removeIf(p -> p.getAlpha() <= 0.0f);
        if (targetDamageParticles.isEmpty()) {
            return;
        }
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(com.mojang.blaze3d.platform.GlStateManager.SrcFactor.SRC_ALPHA, com.mojang.blaze3d.platform.GlStateManager.DstFactor.ONE);
        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
        RenderSystem.setShaderTexture(0, TARGET_HUD_GLOW_TEXTURE);
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();
        for (TargetDamageParticle particle : targetDamageParticles) {
            particle.update();
            int color = ColorProvider.setAlpha(particle.color, (int)(particle.getAlpha() * alpha * 255.0f));
            float half = particle.getSize() / 2.0f;
            buffer.vertex(matrix, particle.x - half, particle.y - half, 0.0f).texture(0.0f, 0.0f).color(color);
            buffer.vertex(matrix, particle.x - half, particle.y + half, 0.0f).texture(0.0f, 1.0f).color(color);
            buffer.vertex(matrix, particle.x + half, particle.y + half, 0.0f).texture(1.0f, 1.0f).color(color);
            buffer.vertex(matrix, particle.x + half, particle.y - half, 0.0f).texture(1.0f, 0.0f).color(color);
        }
        BufferRenderer.drawWithGlobalProgram(buffer.end());
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableBlend();
    }

    private java.awt.Color getTargetHealthBarColor(float currentHp, float maxHp) {
        float ratio = MathHelper.clamp(currentHp / maxHp, 0.0f, 1.0f);
        java.awt.Color colorAtMax = new java.awt.Color(44, 246, 53);
        java.awt.Color colorAt56 = new java.awt.Color(160, 228, 69);
        java.awt.Color colorAt38 = new java.awt.Color(222, 191, 79);
        java.awt.Color colorAt32 = new java.awt.Color(233, 150, 87);
        java.awt.Color colorAt11 = new java.awt.Color(255, 125, 98);
        if (ratio >= 0.56f) {
            return lerpTargetColor(colorAtMax, colorAt56, MathHelper.clamp((1.0f - ratio) / 0.44f, 0.0f, 1.0f));
        }
        if (ratio >= 0.38f) {
            return lerpTargetColor(colorAt56, colorAt38, MathHelper.clamp((0.56f - ratio) / 0.18f, 0.0f, 1.0f));
        }
        if (ratio >= 0.32f) {
            return lerpTargetColor(colorAt38, colorAt32, MathHelper.clamp((0.38f - ratio) / 0.06f, 0.0f, 1.0f));
        }
        return lerpTargetColor(colorAt32, colorAt11, MathHelper.clamp((0.32f - ratio) / 0.32f, 0.0f, 1.0f));
    }

    private java.awt.Color lerpTargetColor(java.awt.Color start, java.awt.Color end, float progress) {
        return new java.awt.Color(
                (int)(start.getRed() + (end.getRed() - start.getRed()) * progress),
                (int)(start.getGreen() + (end.getGreen() - start.getGreen()) * progress),
                (int)(start.getBlue() + (end.getBlue() - start.getBlue()) * progress)
        );
    }

    private static class TargetHeadParticle {
        float x;
        float y;
        float vx;
        float vy;
        float size;
        long spawnTime;
        int color;

        TargetHeadParticle(float startX, float startY, int color) {
            this.x = startX;
            this.y = startY;
            double angle = Math.random() * Math.PI * 2.0;
            double speed = Math.random() * 0.4 + 0.1;
            this.vx = (float)(Math.cos(angle) * speed);
            this.vy = (float)(Math.sin(angle) * speed);
            this.size = (float)(Math.random() * 8.0 + 2.0);
            this.spawnTime = System.currentTimeMillis();
            this.color = color;
        }

        void update() {
            x += vx;
            y += vy;
        }

        float getAlpha() {
            long elapsed = System.currentTimeMillis() - spawnTime;
            if (elapsed >= 2000L) {
                return 0.0f;
            }
            return 1.0f - elapsed / 2000.0f;
        }
    }

    private static class TargetDamageParticle {
        float x;
        float y;
        float vx;
        float vy;
        float baseSize;
        long spawnTime;
        long maxLife;
        int color;

        TargetDamageParticle(float x, float y, int color) {
            this.x = x;
            this.y = y;
            double angle = Math.random() * Math.PI * 2.0;
            double speed = Math.random() * 2.0 + 0.5;
            this.vx = (float)(Math.cos(angle) * speed);
            this.vy = (float)(Math.sin(angle) * speed);
            this.baseSize = (float)(Math.random() * 7.0 + 6.0);
            this.spawnTime = System.currentTimeMillis();
            this.maxLife = (long)(Math.random() * 700.0 + 800.0);
            this.color = color;
        }

        void update() {
            x += vx;
            y += vy;
            vx *= 0.85f;
            vy *= 0.85f;
        }

        float getAlpha() {
            long elapsed = System.currentTimeMillis() - spawnTime;
            if (elapsed >= maxLife) {
                return 0.0f;
            }
            return 1.0f - (float)elapsed / maxLife;
        }

        float getSize() {
            return baseSize * getAlpha();
        }
    }

    private void renderTargetModeMenu() {
        float progress = (float) targetModeMenuAnimation.getValue();
        float x = getTargetModeMenuX();
        float y = targetDrag.getY() - 4.0f * (1.0f - progress);
        int alpha = (int) (255 * progress);
        float menuHeight = getTargetModeMenuHeight();
        drawHotkeysPanel(x, y, TARGET_MODE_MENU_WIDTH * progress, menuHeight * progress, 3.0f, alpha);
        if (progress <= 0.45f) {
            return;
        }

        int textAlpha = (int) (255 * Math.min(1.0f, (progress - 0.45f) / 0.55f));
        DrawUtil.drawText(Fonts.SFREGULAR.get(), "Mode", x + 5.0f, y + 2.0f,
                ColorProvider.rgba(235, 238, 245, textAlpha), 6.5f);
        String[] labels = {"Hatred", "Pol", "Old", "Nurik", "Moonward", "Celka", "Akr"};
        float buttonX = x + 5.0f;
        float buttonY = y + 13.0f;
        for (String label : labels) {
            float buttonWidth = getHotkeysModeButtonWidth(label);
            if (buttonX + buttonWidth > x + TARGET_MODE_MENU_WIDTH - 5.0f) {
                buttonX = x + 5.0f;
                buttonY += HOTKEYS_MODE_BUTTON_HEIGHT + HOTKEYS_MODE_BUTTON_GAP;
            }
            drawTargetModeButton(label, buttonX, buttonY, textAlpha);
            buttonX += buttonWidth + HOTKEYS_MODE_BUTTON_GAP;
        }
        if (targetModeSetting.is("Hatred")) {
            drawTargetHatredRoundingSlider(x, y + 53.0f, textAlpha);
            drawTargetHatredOpacitySlider(x, y + 73.0f, textAlpha);
            drawTargetHatredGlowRow(x, y + 93.0f, textAlpha);
            drawTargetHatredBlurRow(x, y + 106.0f, textAlpha);
        } else if (hasTargetExtraSettings()) {
            drawTargetBlurRow(x, y + 53.0f, textAlpha);
            drawTargetShowEquipmentRow(x, y + 66.0f, textAlpha);
            drawTargetOpacitySlider(x, y + 79.0f, textAlpha);
        }
    }

    private void drawTargetHatredRoundingSlider(float x, float y, int alpha) {
        DrawUtil.drawText(Fonts.SFREGULAR.get(), "Rounding", x + 5.0f, y + 1.2f,
                ColorProvider.rgba(235, 238, 245, alpha), 6.0f);
        float val = targetHatredRounding.getValue();
        String valText = String.format(Locale.ROOT, "%.1f", val);
        float textCenterX = x + TARGET_MODE_MENU_WIDTH - 10.0f;
        DrawUtil.drawText(Fonts.SFREGULAR.get(), valText,
                textCenterX - Fonts.SFREGULAR.get().getWidth(valText, 6.0f) / 2.0f,
                y + 1.2f, ColorProvider.rgba(235, 238, 245, alpha), 6.0f);

        float sliderX = getTargetHatredRoundingSliderX();
        float sliderY = getTargetHatredRoundingSliderY();
        float sliderWidth = getTargetHatredRoundingSliderWidth();
        float filledWidth = sliderWidth * MathHelper.clamp(val / 15.0f, 0.0f, 1.0f);
        DrawUtil.drawRound(sliderX, sliderY, sliderWidth, 3.0f, 1.0f,
                ColorProvider.setAlpha(ColorProvider.getColorSliderWindow(), alpha));
        int sliderColor = ColorProvider.setAlpha(ColorProvider.getColorSlider(), alpha);
        int sliderDark = ColorProvider.rgba(
                (int) (((ColorProvider.getColorSlider() >> 16) & 0xFF) * 0.25f),
                (int) (((ColorProvider.getColorSlider() >> 8) & 0xFF) * 0.25f),
                (int) ((ColorProvider.getColorSlider() & 0xFF) * 0.25f),
                alpha
        );
        DrawUtil.drawRound(sliderX, sliderY - 0.5f, filledWidth, 4.0f, 1.0f, sliderDark, sliderColor);
        DrawUtil.drawRound(sliderX + filledWidth - 2.5f, sliderY - 1.0f, 5.0f, 5.0f, 1.75f,
                ColorProvider.setAlpha(ColorProvider.getColorSliderCircle(), alpha));
    }

    private void drawTargetHatredGlowRow(float x, float y, int alpha) {
        DrawUtil.drawText(Fonts.SFREGULAR.get(), "Glow", x + 5.0f, y + 2.3f,
                ColorProvider.rgba(235, 238, 245, alpha), 6.5f);
        float switchWidth = 15.0f;
        float switchHeight = 8.0f;
        float switchX = x + TARGET_MODE_MENU_WIDTH - switchWidth - 2.5f;
        float switchY = y + 2.0f;
        boolean enabled = targetHatredGlow.getValue();
        int switchColor = enabled ? ColorProvider.getColorIndicator() : ColorProvider.getColorInactiveIndicator();
        DrawUtil.drawRound(switchX, switchY, switchWidth, switchHeight, 1.5f,
                ColorProvider.setAlpha(switchColor, alpha));
        float knobSize = switchHeight - 1.0f;
        float knobX = enabled ? switchX + switchWidth - knobSize - 0.5f : switchX + 0.5f;
        DrawUtil.drawRound(knobX, switchY + 0.5f, knobSize, knobSize, 1.5f,
                ColorProvider.setAlpha(ColorProvider.getColorSliderCircle(), alpha));
    }

    private void drawTargetHatredOpacitySlider(float x, float y, int alpha) {
        DrawUtil.drawText(Fonts.SFREGULAR.get(), "Opacity", x + 5.0f, y + 1.2f,
                ColorProvider.rgba(235, 238, 245, alpha), 6.0f);
        float opacity = targetHatredOpacity.getValue();
        String opacityText = Math.round(opacity * 100.0f) + "%";
        float textCenterX = x + TARGET_MODE_MENU_WIDTH - 10.0f;
        DrawUtil.drawText(Fonts.SFREGULAR.get(), opacityText,
                textCenterX - Fonts.SFREGULAR.get().getWidth(opacityText, 6.0f) / 2.0f,
                y + 1.2f, ColorProvider.rgba(235, 238, 245, alpha), 6.0f);

        float sliderX = getTargetHatredOpacitySliderX();
        float sliderY = getTargetHatredOpacitySliderY();
        float sliderWidth = getTargetHatredOpacitySliderWidth();
        float filledWidth = sliderWidth * opacity;
        DrawUtil.drawRound(sliderX, sliderY, sliderWidth, 3.0f, 1.0f,
                ColorProvider.setAlpha(ColorProvider.getColorSliderWindow(), alpha));
        int sliderColor = ColorProvider.setAlpha(ColorProvider.getColorSlider(), alpha);
        int sliderDark = ColorProvider.rgba(
                (int) (((ColorProvider.getColorSlider() >> 16) & 0xFF) * 0.25f),
                (int) (((ColorProvider.getColorSlider() >> 8) & 0xFF) * 0.25f),
                (int) ((ColorProvider.getColorSlider() & 0xFF) * 0.25f),
                alpha
        );
        DrawUtil.drawRound(sliderX, sliderY - 0.5f, filledWidth, 4.0f, 1.0f, sliderDark, sliderColor);
        DrawUtil.drawRound(sliderX + filledWidth - 2.5f, sliderY - 1.0f, 5.0f, 5.0f, 1.75f,
                ColorProvider.setAlpha(ColorProvider.getColorSliderCircle(), alpha));
    }

    private void drawTargetHatredBlurRow(float x, float y, int alpha) {
        DrawUtil.drawText(Fonts.SFREGULAR.get(), "Blur", x + 5.0f, y + 2.3f,
                ColorProvider.rgba(235, 238, 245, alpha), 6.5f);
        float switchWidth = 15.0f;
        float switchHeight = 8.0f;
        float switchX = x + TARGET_MODE_MENU_WIDTH - switchWidth - 2.5f;
        float switchY = y + 2.0f;
        boolean enabled = targetHatredBlur.getValue();
        int switchColor = enabled ? ColorProvider.getColorIndicator() : ColorProvider.getColorInactiveIndicator();
        DrawUtil.drawRound(switchX, switchY, switchWidth, switchHeight, 1.5f,
                ColorProvider.setAlpha(switchColor, alpha));
        float knobSize = switchHeight - 1.0f;
        float knobX = enabled ? switchX + switchWidth - knobSize - 0.5f : switchX + 0.5f;
        DrawUtil.drawRound(knobX, switchY + 0.5f, knobSize, knobSize, 1.5f,
                ColorProvider.setAlpha(ColorProvider.getColorSliderCircle(), alpha));
    }

    private void drawTargetModeButton(String label, float x, float y, int alpha) {
        boolean selected = targetModeSetting.is(label);
        int background = selected
                ? ColorProvider.setAlpha(ColorProvider.getColorButton(), alpha)
                : ColorProvider.setAlpha(ColorProvider.getColorInactiveButton(), alpha);
        int textColor = selected
                ? ColorProvider.setAlpha(ColorProvider.getColorText(), alpha)
                : ColorProvider.setAlpha(ColorProvider.getColorInactiveText(), alpha);
        float width = getHotkeysModeButtonWidth(label);
        DrawUtil.drawRound(x, y, width, HOTKEYS_MODE_BUTTON_HEIGHT, 1.0f, background);
        float textWidth = Fonts.SFREGULAR.get().getWidth(label, 6.5f);
        DrawUtil.drawText(Fonts.SFREGULAR.get(), label, x + (width - textWidth) / 2.0f, y + 1.75f, textColor, 6.5f);
    }

    private void drawTargetBlurRow(float x, float y, int alpha) {
        DrawUtil.drawText(Fonts.SFREGULAR.get(), "Blur", x + 5.0f, y + 2.3f,
                ColorProvider.rgba(235, 238, 245, alpha), 6.5f);
        float switchWidth = 15.0f;
        float switchHeight = 8.0f;
        float switchX = x + TARGET_MODE_MENU_WIDTH - switchWidth - 2.5f;
        float switchY = y + 2.0f;
        boolean enabled = targetBackgroundBlur.getValue();
        int switchColor = enabled ? ColorProvider.getColorIndicator() : ColorProvider.getColorInactiveIndicator();
        DrawUtil.drawRound(switchX, switchY, switchWidth, switchHeight, 1.5f,
                ColorProvider.setAlpha(switchColor, alpha));
        float knobSize = switchHeight - 1.0f;
        float knobX = enabled ? switchX + switchWidth - knobSize - 0.5f : switchX + 0.5f;
        DrawUtil.drawRound(knobX, switchY + 0.5f, knobSize, knobSize, 1.5f,
                ColorProvider.setAlpha(ColorProvider.getColorSliderCircle(), alpha));
    }

    private void drawTargetShowEquipmentRow(float x, float y, int alpha) {
        DrawUtil.drawText(Fonts.SFREGULAR.get(), "Show Equipment", x + 5.0f, y + 2.3f,
                ColorProvider.rgba(235, 238, 245, alpha), 6.5f);
        float switchWidth = 15.0f;
        float switchHeight = 8.0f;
        float switchX = x + TARGET_MODE_MENU_WIDTH - switchWidth - 2.5f;
        float switchY = y + 2.0f;
        int switchColor = targetShowEquipment.getValue() ? ColorProvider.getColorIndicator() : ColorProvider.getColorInactiveIndicator();
        DrawUtil.drawRound(switchX, switchY, switchWidth, switchHeight, 1.5f,
                ColorProvider.setAlpha(switchColor, alpha));
        float knobSize = switchHeight - 1.0f;
        float knobX = targetShowEquipment.getValue() ? switchX + switchWidth - knobSize - 0.5f : switchX + 0.5f;
        DrawUtil.drawRound(knobX, switchY + 0.5f, knobSize, knobSize, 1.5f,
                ColorProvider.setAlpha(ColorProvider.getColorSliderCircle(), alpha));
    }

    private void drawTargetOpacitySlider(float x, float y, int alpha) {
        DrawUtil.drawText(Fonts.SFREGULAR.get(), "Opacity", x + 5.0f, y + 1.2f,
                ColorProvider.rgba(235, 238, 245, alpha), 6.0f);
        float opacity = targetBackgroundOpacity.getValue();
        String opacityText = Math.round(opacity * 100.0f) + "%";
        float textCenterX = x + TARGET_MODE_MENU_WIDTH - 10.0f;
        DrawUtil.drawText(Fonts.SFREGULAR.get(), opacityText,
                textCenterX - Fonts.SFREGULAR.get().getWidth(opacityText, 6.0f) / 2.0f,
                y + 1.2f, ColorProvider.rgba(235, 238, 245, alpha), 6.0f);

        float sliderX = getTargetOpacitySliderX();
        float sliderY = getTargetOpacitySliderY();
        float sliderWidth = getTargetOpacitySliderWidth();
        float filledWidth = sliderWidth * opacity;
        DrawUtil.drawRound(sliderX, sliderY, sliderWidth, 3.0f, 1.0f,
                ColorProvider.setAlpha(ColorProvider.getColorSliderWindow(), alpha));
        int sliderColor = ColorProvider.setAlpha(ColorProvider.getColorSlider(), alpha);
        int sliderDark = ColorProvider.rgba(
                (int) (((ColorProvider.getColorSlider() >> 16) & 0xFF) * 0.25f),
                (int) (((ColorProvider.getColorSlider() >> 8) & 0xFF) * 0.25f),
                (int) ((ColorProvider.getColorSlider() & 0xFF) * 0.25f),
                alpha
        );
        DrawUtil.drawRound(sliderX, sliderY - 0.5f, filledWidth, 4.0f, 1.0f, sliderDark, sliderColor);
        DrawUtil.drawRound(sliderX + filledWidth - 2.5f, sliderY - 1.0f, 5.0f, 5.0f, 1.75f,
                ColorProvider.setAlpha(ColorProvider.getColorSliderCircle(), alpha));
    }

    private void drawTargetHudDefaultBackground(float x, float y, float width, float height, float radius, int alpha) {
        if (targetBackgroundBlur.getValue()) {
            DrawUtil.drawRoundBlur(x, y, width, height, radius, ColorProvider.rgba(200, 200, 200, alpha), 12.0f);
        }
        DrawUtil.drawRound(x, y, width, height, radius,
                ColorProvider.rgba(25, 25, 25, alpha * targetBackgroundOpacity.getValue()));
    }

    private LivingEntity getTarget() {
        KillAura aura = KillAura.getInstance();
        if (aura.isEnabled() && aura.getTarget() != null && aura.getTarget().isAlive()) {
            return aura.getTarget();
        }
        if (mc.targetedEntity instanceof LivingEntity living && living.isAlive() && living != mc.player) {
            return living;
        }
        return null;
    }

    private static float getHealth(LivingEntity entity, boolean absorption) {
        return HPFixer.getInstance().getHealth(entity, absorption);
    }

    private void renderArrayList(DrawContext context) {
        evil.hatred.client.ui.interface2.Interface2ArrayList.getInstance().render(context, arrayListDrag);
    }

    private void renderCoords() {
        coordsAlpha = approach(coordsAlpha, elements.isEnabled("Coords"));
        if (coordsAlpha <= 0.01f) {
            return;
        }

        double speed = Math.hypot(mc.player.getX() - mc.player.prevX, mc.player.getZ() - mc.player.prevZ) * 20.0;
        String bps = "BPS:" + String.format(Locale.US, "%.2f", speed);
        String coords = "XYZ:" + (int) mc.player.getX() + ", " + (int) mc.player.getY() + ", " + (int) mc.player.getZ();
        int screenHeight = mc.getWindow().getScaledHeight();

        beginHudScale(35.0f, screenHeight - 12.0f, easeOutScale(coordsAlpha));
        DrawUtil.drawText(Fonts.SIRIUS_MONTSERRAT_BOLD.get(), bps, 5.0f, screenHeight - 19.0f, -1, 7.5f);
        DrawUtil.drawText(Fonts.SIRIUS_MONTSERRAT_BOLD.get(), coords, 5.0f, screenHeight - 11.0f, -1, 7.5f);
        endHudScale();
    }

    private void renderPotions(DrawContext context) {
        if (potionsModeSetting.is("Hatred")) {
            renderPotionsHatred(context);
            return;
        }
        if (potionsModeSetting.is("Pol")) {
            renderPotionsPol(context);
            return;
        }
        if (potionsModeSetting.is("Celka")) {
            renderPotionsCelestial(context);
            return;
        }
        if (potionsModeSetting.is("Modern")) {
            renderPotionsModern(context);
            return;
        }
        if (potionsModeSetting.is("Weird")) {
            renderPotionsWeird(context);
            return;
        }

        renderPotionsOld();
    }

    private void renderPotionsHatred(DrawContext context) {
        if (!elements.isEnabled("Potions")) {
            potionsDrag.setWidth(0.0f);
            potionsDrag.setHeight(0.0f);
            return;
        }

        evil.hatred.client.ui.interface2.Interface2Fonts.select(getInterface2Font());
        evil.hatred.client.ui.interface2.Interface2Render.configure(
                potionsHatredGlow.getValue(),
                potionsHatredOpacity.getValue(),
                potionsHatredBlur.getValue()
        );
        evil.hatred.client.ui.interface2.Interface2Render.setRounding(potionsHatredRounding.getValue());

        evil.hatred.client.ui.interface2.Interface2PotionList.getInstance().render(context, potionsDrag.getX(), potionsDrag.getY());
        potionsDrag.setWidth(evil.hatred.client.ui.interface2.Interface2PotionList.getInstance().getWidth());
        potionsDrag.setHeight(evil.hatred.client.ui.interface2.Interface2PotionList.getInstance().getHeight());

        resetInterface2RenderDefaults();
    }

    private void renderPotionsPol(DrawContext context) {
        List<StatusEffectInstance> effects = new ArrayList<>(mc.player.getStatusEffects());
        boolean visible = elements.isEnabled("Potions") && (!effects.isEmpty() || mc.currentScreen instanceof ChatScreen);
        potionsModernAlphaAnimation.run(visible ? 1.0f : 0.0f);

        float globalAlpha = (float) potionsModernAlphaAnimation.getValue();
        if (globalAlpha <= 0.05f) {
            potionsDrag.setWidth(0.0f);
            potionsDrag.setHeight(0.0f);
            return;
        }

        effects.sort(Comparator.comparing(effect -> effect.getEffectType().value().getName().getString()));

        float x = potionsDrag.getX();
        float y = potionsDrag.getY();
        String headerIcon = "E";
        float headerIconSize = 9.0f;
        float headerIconWidth = Fonts.ICONS_NURIK.get().getWidth(headerIcon, headerIconSize);
        float timeColumnWidth = headerIconWidth;
        float width = 82.0f;
        boolean showIcon = potionsDefaultShowIcon.getValue();
        float effectIconSize = 12.0f;
        float effectIconSpace = showIcon ? effectIconSize + 4.0f : 0.0f;

        for (StatusEffectInstance effect : effects) {
            String nameText = getPotionNameText(effect);
            String timeText = formatTicks(effect.getDuration());
            float nameWidth = Fonts.SFREGULAR.get().getWidth(nameText, 6.5f);
            timeColumnWidth = Math.max(timeColumnWidth, Fonts.SFREGULAR.get().getWidth(timeText, 6.5f));
            width = Math.max(width, HOTKEYS_LEFT_PADDING + effectIconSpace + nameWidth + HOTKEYS_COLUMN_GAP + timeColumnWidth + HOTKEYS_RIGHT_PADDING + 8.0f);
        }

        float height = 15.0f + effects.size() * 10.0f;
        float timeColumnCenterX = x + width - 9.0f;
        float headerIconX = timeColumnCenterX - headerIconWidth / 2.0f;
        int alpha = MathHelper.clamp((int) (255.0f * globalAlpha), 0, 255);

        drawHotkeysPanel(x, y, width, height, 3.0f, alpha);
        DrawUtil.drawText(Fonts.SFBOLD.get(), "Potion", x + HOTKEYS_LEFT_PADDING, y + 3.4f,
                ColorProvider.rgba(255, 255, 255, (int)(245.0f * globalAlpha)), 7.0f);
        DrawUtil.drawText(Fonts.ICONS_NURIK.get(), headerIcon, headerIconX, y + 3.6f,
                ColorProvider.setAlpha(ColorProvider.getColorIcons(), alpha), headerIconSize);

        float rowY = y + 13.2f;
        for (StatusEffectInstance effect : effects) {
            String nameText = getPotionNameText(effect);
            String timeText = formatTicks(effect.getDuration());
            float timeWidth = Fonts.SFREGULAR.get().getWidth(timeText, 6.5f);
            float nameX = x + HOTKEYS_LEFT_PADDING + effectIconSpace;
            if (showIcon) {
                net.minecraft.client.texture.Sprite sprite = mc.getStatusEffectSpriteManager().getSprite(effect.getEffectType());
                if (sprite != null) {
                    float iconX = x + HOTKEYS_LEFT_PADDING;
                    float iconY = rowY - 1.2f;
                    RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, globalAlpha);
                    context.drawSpriteStretched(net.minecraft.client.render.RenderLayer::getGuiTextured, sprite,
                            (int) iconX, (int) iconY, (int) effectIconSize, (int) effectIconSize, (alpha << 24) | 0xFFFFFF);
                    RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
                }
            }
            DrawUtil.drawText(Fonts.SFREGULAR.get(), nameText, nameX, rowY + 1.4f,
                    ColorProvider.rgba(235, 238, 245, (int)(238.0f * globalAlpha)), 6.5f);
            DrawUtil.drawText(Fonts.SFREGULAR.get(), timeText,
                    timeColumnCenterX - timeWidth / 2.0f, rowY + 1.4f,
                    ColorProvider.rgba(235, 238, 245, (int)(238.0f * globalAlpha)), 6.5f);
            rowY += 10.0f;
        }

        potionsDrag.setWidth(width);
        potionsDrag.setHeight(height);
    }

    private void renderPotionsCelestial(DrawContext context) {
        List<StatusEffectInstance> effects = new ArrayList<>(mc.player.getStatusEffects());
        boolean chatOpen = mc.currentScreen instanceof ChatScreen;
        boolean enabled = elements.isEnabled("Potions");
        boolean showPlaceholder = enabled && chatOpen && effects.isEmpty();
        celestialPotionsEmptyAnimation.run(showPlaceholder ? 1.0f : 0.0f);
        celestialPotionsAlphaAnimation.run(enabled && (!effects.isEmpty() || chatOpen) ? 1.0f : 0.0f);

        float globalAlpha = (float) celestialPotionsAlphaAnimation.getValue();
        if (globalAlpha <= 0.05f) {
            potionsDrag.setWidth(0.0f);
            potionsDrag.setHeight(0.0f);
            return;
        }

        effects.sort(Comparator.comparing(effect -> effect.getEffectType().value().getName().getString()));

        int alpha = MathHelper.clamp((int) (255.0f * globalAlpha), 0, 255);
        float emptyProgress = MathHelper.clamp((float) celestialPotionsEmptyAnimation.getValue(), 0.0f, 1.0f);
        float fontSize = 7.5f;
        float headerHeight = 14.0f;
        float rowHeight = 9.5f;
        float padLeft = 5.0f;
        float padRight = 5.0f;
        float targetWidth = 70.0f;

        for (StatusEffectInstance effect : effects) {
            String name = getPotionNameText(effect);
            String time = formatTicks(effect.getDuration());
            targetWidth = Math.max(targetWidth, padLeft + Fonts.SFBOLD.get().getWidth(name, fontSize)
                    + 10.0f + Fonts.SFBOLD.get().getWidth(time, fontSize) + padRight);
        }
        if (emptyProgress > 0.001f) {
            targetWidth = Math.max(targetWidth, Fonts.SFBOLD.get().getWidth("No active effects", fontSize) + 14.0f);
        }

        celestialPotionsWidthAnimation.run(targetWidth);
        float width = Math.max(70.0f, (float) celestialPotionsWidthAnimation.getValue());
        float rowsHeight = effects.size() * rowHeight + rowHeight * emptyProgress;
        float height = headerHeight + rowsHeight + (rowsHeight > 0.0f ? 3.0f : 1.0f);
        float x = potionsDrag.getX();
        float y = potionsDrag.getY();

        drawCelestialPanel(x, y, width, height, headerHeight, alpha, globalAlpha);
        DrawUtil.drawText(Fonts.SFBOLD.get(), "Potions",
                x + (width - Fonts.SFBOLD.get().getWidth("Potions", 10.0f)) / 2.0f,
                y + 1.0f, ColorProvider.rgba(255, 255, 255, alpha), 10.0f);

        float rowY = y + headerHeight + 1.0f;
        for (StatusEffectInstance effect : effects) {
            String name = getPotionNameText(effect);
            String time = formatTicks(effect.getDuration());
            float timeWidth = Fonts.SFBOLD.get().getWidth(time, fontSize);
            float timeX = x + width - timeWidth - padRight;
            float textY = rowY + rowHeight / 2.0f - fontSize / 2.0f - 1.0f;
            float clipWidth = Math.max(0.0f, timeX - 6.0f - (x + padLeft));

            Scissor.push();
            Scissor.setFromComponentCoordinates(x + padLeft, rowY, clipWidth, rowHeight);
            DrawUtil.drawText(Fonts.SFBOLD.get(), name, x + padLeft, textY,
                    ColorProvider.rgba(233, 233, 233, alpha), fontSize);
            Scissor.unset();
            Scissor.pop();

            DrawUtil.drawText(Fonts.SFBOLD.get(), time, timeX, textY,
                    ColorProvider.rgba(200, 200, 200, alpha), fontSize);
            rowY += rowHeight;
        }

        if (emptyProgress > 0.001f) {
            String placeholder = "No active effects";
            int itemAlpha = MathHelper.clamp((int) (alpha * emptyProgress), 0, 255);
            DrawUtil.drawText(Fonts.SFBOLD.get(), placeholder,
                    x + (width - Fonts.SFBOLD.get().getWidth(placeholder, fontSize)) / 2.0f,
                    rowY + rowHeight / 2.0f - fontSize / 2.0f,
                    ColorProvider.rgba(255, 205, 70, itemAlpha), fontSize);
        }

        potionsDrag.setWidth(width);
        potionsDrag.setHeight(height);
    }

    private void renderPotionsModern(DrawContext context) {
        List<StatusEffectInstance> effects = new ArrayList<>(mc.player.getStatusEffects());
        boolean visible = elements.isEnabled("Potions") && (!effects.isEmpty() || mc.currentScreen instanceof ChatScreen);
        potionsModernAlphaAnimation.run(visible ? 1.0f : 0.0f);

        float globalAlpha = (float) potionsModernAlphaAnimation.getValue();
        if (globalAlpha <= 0.05f) {
            potionsDrag.setWidth(0.0f);
            potionsDrag.setHeight(0.0f);
            return;
        }

        effects.sort(Comparator.comparing(effect -> effect.getEffectType().value().getName().getString()));

        float x = potionsDrag.getX();
        float y = potionsDrag.getY();
        float headerHeight = 14.5f;
        float rowHeight = 12.0f;
        float minWidth = 90.0f;
        float width = minWidth;
        boolean headerIconLeft = potionsIconLeft.getValue();
        boolean effectIconLeft = potionsPotionLeft.getValue();

        for (StatusEffectInstance effect : effects) {
            String nameText = getPotionNameText(effect);
            String timeText = formatTicks(effect.getDuration());
            float nameWidth = Fonts.SFREGULAR.get().getWidth(nameText, 6.5f);
            float timeWidth = Fonts.SFREGULAR.get().getWidth(timeText, 6.75f);
            width = Math.max(width, nameWidth + timeWidth + (effectIconLeft ? 50.0f : 42.0f));
        }

        float headerTextWidth = Fonts.SFMEDIUM.get().getWidth("Potions", 7.5f);
        width = Math.max(width, headerTextWidth + 36.0f);
        potionsModernWidthAnimation.run(width);
        float currentWidth = Math.max(minWidth, (float) potionsModernWidthAnimation.getValue());
        int alpha = MathHelper.clamp((int) (255.0f * globalAlpha), 0, 255);
        float iconColumnWidth = 22.0f;
        float leftSeparatorX = x + iconColumnWidth;
        float rightSeparatorX = x + currentWidth - iconColumnWidth;

        drawPotionsPanel(x, y, currentWidth, headerHeight, 3.0f, alpha);
        float headerSeparatorX = headerIconLeft ? leftSeparatorX : rightSeparatorX;
        float headerIconX = headerIconLeft ? x + 7.0f : headerSeparatorX + 7.0f;
        float headerTextX = headerIconLeft ? headerSeparatorX + 5.0f : x + 5.0f;
        DrawUtil.drawText(Fonts.SFMEDIUM.get(), "Potions", headerTextX, y + 3.25f,
                ColorProvider.rgba(255, 255, 255, alpha), 7.5f);
        DrawUtil.drawRound(headerSeparatorX, y + 2.0f, 0.5f, 10.5f, 0.0f,
                ColorProvider.rgba(88, 88, 88, alpha));
        DrawUtil.drawText(Fonts.ICONS_NURIK.get(), "E", headerIconX, y + 3.75f,
                ColorProvider.rgba(255, 255, 255, alpha), 8.0f);

        float rowY = y + headerHeight;
        for (StatusEffectInstance effect : effects) {
            String nameText = getPotionNameText(effect);
            String timeText = formatTicks(effect.getDuration());
            float textY = rowY + rowHeight / 2.0f - 4.0f;
            float separatorX = effectIconLeft ? leftSeparatorX : rightSeparatorX;
            float nameX = effectIconLeft ? separatorX + 5.0f : x + 4.0f;
            float timeWidth = Fonts.SFREGULAR.get().getWidth(timeText, 6.75f);

            drawPotionsPanel(x, rowY, currentWidth, rowHeight, 3.0f, alpha);
            DrawUtil.drawText(Fonts.SFREGULAR.get(), nameText, nameX, textY,
                    ColorProvider.rgba(255, 255, 255, alpha), 6.5f);
            float timeX = effectIconLeft ? x + currentWidth - timeWidth - 4.0f : separatorX - timeWidth - 3.0f;
            DrawUtil.drawText(Fonts.SFREGULAR.get(), timeText, timeX, textY,
                    ColorProvider.rgba(255, 255, 255, alpha), 6.75f);
            DrawUtil.drawRound(separatorX, rowY + 2.0f, 0.5f, rowHeight - 4.0f, 0.0f,
                    ColorProvider.rgba(88, 88, 88, alpha));

            net.minecraft.client.texture.Sprite sprite = mc.getStatusEffectSpriteManager().getSprite(effect.getEffectType());
            if (sprite != null) {
                float iconSize = 12.0f;
                float iconX = effectIconLeft ? x + 5.0f : separatorX + 5.0f;
                float iconY = rowY + (rowHeight - iconSize) / 2.0f;
                RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, alpha / 255.0f);
                context.drawSpriteStretched(net.minecraft.client.render.RenderLayer::getGuiTextured, sprite,
                        (int) iconX, (int) iconY, (int) iconSize, (int) iconSize, (alpha << 24) | 0xFFFFFF);
                RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
            }

            rowY += rowHeight;
        }

        potionsDrag.setWidth(currentWidth);
        potionsDrag.setHeight(headerHeight + effects.size() * rowHeight);
    }

    private void renderPotionsWeird(DrawContext context) {
        List<StatusEffectInstance> effects = new ArrayList<>(mc.player.getStatusEffects());
        boolean visible = elements.isEnabled("Potions") && (!effects.isEmpty() || mc.currentScreen instanceof ChatScreen);
        potionsModernAlphaAnimation.run(visible ? 1.0f : 0.0f);

        float globalAlpha = (float) potionsModernAlphaAnimation.getValue();
        if (globalAlpha <= 0.05f) {
            potionsDrag.setWidth(0.0f);
            potionsDrag.setHeight(0.0f);
            return;
        }

        effects.sort(Comparator.comparing(effect -> effect.getEffectType().value().getName().getString()));

        float x = potionsDrag.getX();
        float y = potionsDrag.getY();
        float gap = 1.5f;
        float headerHeight = 15.0f;
        float itemHeight = 12.0f;
        float minWidth = 55.0f;
        float innerGap = 1.0f;
        float maxNameBoxWidth = minWidth;

        for (StatusEffectInstance effect : effects) {
            String name = effect.getEffectType().value().getName().getString();
            String amp = effect.getAmplifier() >= 1 ? " " + (effect.getAmplifier() + 1) : "";
            maxNameBoxWidth = Math.max(maxNameBoxWidth, Fonts.SFMEDIUM.get().getWidth(name + amp, 6.75f) + 20.0f);
        }

        potionsModernWidthAnimation.run(maxNameBoxWidth);
        float headerWidth = Math.max(minWidth, (float) potionsModernWidthAnimation.getValue());
        int headerAlpha = MathHelper.clamp((int) (255.0f * globalAlpha), 0, 255);

        drawHotkeysPanel(x, y, headerWidth, headerHeight, 3.0f, headerAlpha);
        DrawUtil.drawText(Fonts.ICONS_NURIK.get(), "E", x + 4.0f, y + 3.75f,
                ColorProvider.rgba(255, 255, 255, headerAlpha), 7.5f);
        DrawUtil.drawRound(x + 13.75f, y + 2.0f, 0.5f, 10.5f, 0.0f,
                ColorProvider.rgba(88, 88, 88, headerAlpha));
        DrawUtil.drawText(Fonts.SFMEDIUM.get(), "Potions", x + 18.0f, y + 3.0f,
                ColorProvider.rgba(255, 255, 255, headerAlpha), 7.5f);
        DrawUtil.drawText(Fonts.ICONS_NURIK.get(), "f", x + headerWidth - 12.0f, y + 3.5f,
                ColorProvider.setAlpha(ColorProvider.getColorIcons(), headerAlpha), 9.0f);

        float totalHeight = headerHeight;
        float rowY = y + headerHeight + gap;
        for (StatusEffectInstance effect : effects) {
            int itemAlpha = MathHelper.clamp((int) (255.0f * globalAlpha), 0, 255);
            String name = effect.getEffectType().value().getName().getString();
            String amp = effect.getAmplifier() >= 1 ? " " + (effect.getAmplifier() + 1) : "";
            String nameText = name + amp;
            String timeText = formatTicks(effect.getDuration());
            float nameBoxWidth = Fonts.SFMEDIUM.get().getWidth(nameText, 6.75f) + 20.0f;
            float timeWidth = Fonts.SFMEDIUM.get().getWidth(timeText, 6.75f);
            float timeBoxWidth = timeWidth + 8.0f;

            drawHotkeysPanel(x, rowY, nameBoxWidth, itemHeight, 2.5f, itemAlpha);
            net.minecraft.client.texture.Sprite sprite = mc.getStatusEffectSpriteManager().getSprite(effect.getEffectType());
            if (sprite != null) {
                float iconSize = 8.0f;
                float iconX = x + 2.0f;
                float iconY = rowY + (itemHeight - iconSize) / 2.0f;
                RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, itemAlpha / 255.0f);
                context.drawSpriteStretched(net.minecraft.client.render.RenderLayer::getGuiTextured, sprite,
                        (int) iconX, (int) iconY, (int) iconSize, (int) iconSize, (itemAlpha << 24) | 0xFFFFFF);
                RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
            }
            DrawUtil.drawText(Fonts.SFMEDIUM.get(), nameText, x + 14.0f, rowY + itemHeight / 2.0f - 4.0f,
                    ColorProvider.rgba(255, 255, 255, itemAlpha), 6.75f);

            drawHotkeysPanel(x + nameBoxWidth + innerGap, rowY, timeBoxWidth, itemHeight, 2.5f, itemAlpha);
            DrawUtil.drawText(Fonts.SFMEDIUM.get(), timeText,
                    x + nameBoxWidth + innerGap + (timeBoxWidth - timeWidth) / 2.0f + 1.0f,
                    rowY + itemHeight / 2.0f - 4.0f, ColorProvider.rgba(255, 255, 255, itemAlpha), 6.75f);

            rowY += itemHeight + gap;
            totalHeight += itemHeight + gap;
        }

        potionsDrag.setWidth(headerWidth);
        potionsDrag.setHeight(totalHeight);
    }

    private void renderPotionsOld() {
        List<StatusEffectInstance> effects = new ArrayList<>(mc.player.getStatusEffects());
        potionsAlpha = approach(potionsAlpha, elements.isEnabled("Potions")
                && (!effects.isEmpty() || mc.currentScreen instanceof ChatScreen));
        if (potionsAlpha <= 0.01f) {
            potionsDrag.setWidth(0.0f);
            potionsDrag.setHeight(0.0f);
            return;
        }

        effects.sort(Comparator.comparing(effect -> effect.getEffectType().value().getName().getString()));
        float offset = effects.isEmpty() ? -3.0f : effects.size() * 10.0f;
        float x = potionsDrag.getX();
        float y = potionsDrag.getY();
        float width = 105.0f;
        float scale = easeOutScale(potionsAlpha);

        beginHudScale(x + width / 2.0f, y + (21.0f + Math.max(0.0f, offset)) / 2.0f, scale);
        drawSiriusFrame(x - 5.0f, y - 5.0f, width + 6.0f, 28.0f + offset,
                x - 4.0f, y - 4.0f, width + 4.0f, 26.0f + offset,
                x - 2.0f, y - 2.0f, width, 22.0f + offset);
        DrawUtil.drawRound(x - 2.0f, y - 2.0f, width, 22.0f + offset, 0.0f,
                ColorProvider.rgb(21, 24, 21));
        drawMode3Line(x - 2.0f, y - 2.0f, width);

        String title = "potions";
        DrawUtil.drawText(Fonts.SIRIUS_NUNITO_BOLD.get(), title,
                x - 2.0f + (width - Fonts.SIRIUS_NUNITO_BOLD.get().getWidth(title, 8.0f)) / 2.0f,
                y + 2.5f, -1, 8.0f);

        float rowY = y + 18.5f;
        for (StatusEffectInstance effect : effects) {
            String name = effect.getEffectType().value().getName().getString().toLowerCase(Locale.ROOT)
                    + " > " + romanNumeral(effect.getAmplifier() + 1);
            String duration = formatTicks(effect.getDuration());
            DrawUtil.drawText(Fonts.SIRIUS_NUNITO_BOLD.get(), name, x + 1.5f, rowY, -1, 9.0f);
            DrawUtil.drawText(Fonts.SIRIUS_NUNITO_BOLD.get(), duration,
                    x - 5.0f + width - Fonts.SIRIUS_NUNITO_BOLD.get().getWidth(duration, 8.0f), rowY,
                    potionDurationColor(effect.getDuration()), 8.0f);
            rowY += 10.0f;
        }

        endHudScale();
        potionsDrag.setWidth(width);
        potionsDrag.setHeight(21.0f + Math.max(0.0f, offset));
    }

    private void renderStaffList() {
        List<StaffHudEntry> staff = getStaffEntries();
        if (staffModeSetting.is("Celka")) {
            renderStaffListCelestial(staff);
        } else {
            renderStaffListDefault(staff);
        }

        staffModeMenuAnimation.run(staffModeMenuOpen);
        if (staffModeMenuAnimation.getValue() > 0.02f && mc.currentScreen instanceof ChatScreen) {
            renderStaffModeMenu();
        }
    }

    private List<StaffHudEntry> getStaffEntries() {
        if (mc.getNetworkHandler() == null) {
            return List.of();
        }

        List<PlayerListEntry> playerList = new ArrayList<>(mc.getNetworkHandler().getPlayerList());
        List<String> seenStaff = new ArrayList<>();
        List<StaffHudEntry> staff = new ArrayList<>();
        for (PlayerListEntry entry : playerList) {
            if (!isStaffEntry(entry)) {
                continue;
            }
            String name = entry.getProfile().getName();
            seenStaff.add(name.toLowerCase(Locale.ROOT));
            StaffHudStatus status = entry.getGameMode() == GameMode.SPECTATOR
                    ? StaffHudStatus.SPECTATE
                    : StaffHudStatus.ACTIVE;
            staff.add(new StaffHudEntry(name, status));
        }
        for (String name : StaffManager.getInstance().getData()) {
            if (!seenStaff.contains(name.toLowerCase(Locale.ROOT))) {
                staff.add(new StaffHudEntry(name, StaffHudStatus.VANISH));
            }
        }
        staff.sort(Comparator.comparing(entry -> entry.name().toLowerCase(Locale.ROOT)));
        return staff;
    }

    private void renderStaffListDefault(List<StaffHudEntry> staff) {
        staffAlpha = approach(staffAlpha, elements.isEnabled("StaffList")
                && (!staff.isEmpty() || mc.currentScreen instanceof ChatScreen));
        if (staffAlpha <= 0.01f) {
            staffDrag.setWidth(0.0f);
            staffDrag.setHeight(0.0f);
            return;
        }

        float width = 135.0f;
        float offset = Math.max(1, staff.size()) * 11.0f;
        float x = staffDrag.getX();
        float y = staffDrag.getY();
        beginHudScale(x + width / 2.0f, y + (19.0f + offset) / 2.0f, easeOutScale(staffAlpha));
        drawSiriusFrame(x - 3.0f, y - 4.0f, width + 6.0f, 26.0f + offset,
                x - 2.0f, y - 3.0f, width + 4.0f, 24.0f + offset,
                x, y, width, 19.0f + offset);
        drawMode3Line(x, y - 1.0f, width);

        String title = "staff's";
        DrawUtil.drawText(Fonts.SIRIUS_NUNITO_BOLD.get(), title,
                x + (width - Fonts.SIRIUS_NUNITO_BOLD.get().getWidth(title, 8.0f)) / 2.0f,
                y + 2.5f, -1, 8.0f);

        float rowY = y + 17.5f;
        if (staff.isEmpty()) {
            String empty = "No staff online";
            DrawUtil.drawText(Fonts.SIRIUS_NUNITO_BOLD.get(), empty, x + 3.0f, rowY, -1, 7.0f);
        } else {
            for (StaffHudEntry entry : staff) {
                String status = entry.status().label;
                DrawUtil.drawText(Fonts.SIRIUS_NUNITO_BOLD.get(), entry.name(),
                        x + 2.0f, rowY, -1, 7.5f);
                DrawUtil.drawText(Fonts.SIRIUS_NUNITO_BOLD.get(), status,
                        x + width - Fonts.SIRIUS_NUNITO_BOLD.get().getWidth(status, 7.0f) - 3.0f, rowY + 0.5f,
                        entry.status().color(255), 7.0f);
                rowY += 11.0f;
            }
        }

        endHudScale();
        staffDrag.setWidth(width);
        staffDrag.setHeight(19.0f + offset);
    }

    private void renderStaffListCelestial(List<StaffHudEntry> staff) {
        boolean enabled = elements.isEnabled("StaffList");
        boolean chatOpen = mc.currentScreen instanceof ChatScreen;
        boolean showPlaceholder = enabled && chatOpen && staff.isEmpty();
        celestialStaffEmptyAnimation.run(showPlaceholder ? 1.0f : 0.0f);
        celestialStaffAlphaAnimation.run(enabled && (!staff.isEmpty() || chatOpen) ? 1.0f : 0.0f);

        float globalAlpha = (float) celestialStaffAlphaAnimation.getValue();
        if (globalAlpha <= 0.05f) {
            staffDrag.setWidth(0.0f);
            staffDrag.setHeight(0.0f);
            return;
        }

        int alpha = MathHelper.clamp((int) (255.0f * globalAlpha), 0, 255);
        float emptyProgress = MathHelper.clamp((float) celestialStaffEmptyAnimation.getValue(), 0.0f, 1.0f);
        float fontSize = 7.5f;
        float headerHeight = 14.0f;
        float rowHeight = 9.5f;
        float targetWidth = 70.0f;

        for (StaffHudEntry entry : staff) {
            targetWidth = Math.max(targetWidth,
                    Fonts.SFBOLD.get().getWidth(entry.name(), fontSize)
                            + Fonts.SFBOLD.get().getWidth(entry.status().label, fontSize) + 20.0f);
        }
        if (emptyProgress > 0.001f) {
            targetWidth = Math.max(targetWidth, Fonts.SFBOLD.get().getWidth("No active staff", fontSize) + 14.0f);
        }

        celestialStaffWidthAnimation.run(targetWidth);
        float width = Math.max(70.0f, (float) celestialStaffWidthAnimation.getValue());
        float rowsHeight = staff.size() * rowHeight + rowHeight * emptyProgress;
        float height = headerHeight + rowsHeight + (rowsHeight > 0.0f ? 3.0f : 1.0f);
        float x = staffDrag.getX();
        float y = staffDrag.getY();

        drawCelestialPanel(x, y, width, height, headerHeight, alpha, globalAlpha);
        DrawUtil.drawText(Fonts.SFBOLD.get(), "Staff Online",
                x + (width - Fonts.SFBOLD.get().getWidth("Staff Online", 10.0f)) / 2.0f,
                y + 1.0f, ColorProvider.rgba(255, 255, 255, alpha), 10.0f);

        float rowY = y + headerHeight + 1.0f;
        for (StaffHudEntry entry : staff) {
            float textY = rowY + rowHeight / 2.0f - fontSize / 2.0f - 1.0f;
            DrawUtil.drawText(Fonts.SFBOLD.get(), entry.name(), x + 5.0f, textY,
                    ColorProvider.rgba(233, 233, 233, alpha), fontSize);
            DrawUtil.drawText(Fonts.SFBOLD.get(), entry.status().label,
                    x + width - Fonts.SFBOLD.get().getWidth(entry.status().label, fontSize) - 5.0f,
                    textY, entry.status().color(alpha), fontSize);
            rowY += rowHeight;
        }

        if (emptyProgress > 0.001f) {
            String placeholder = "No active staff";
            int itemAlpha = MathHelper.clamp((int) (alpha * emptyProgress), 0, 255);
            DrawUtil.drawText(Fonts.SFBOLD.get(), placeholder,
                    x + (width - Fonts.SFBOLD.get().getWidth(placeholder, fontSize)) / 2.0f,
                    rowY + rowHeight / 2.0f - fontSize / 2.0f,
                    ColorProvider.rgba(255, 205, 70, itemAlpha), fontSize);
        }

        staffDrag.setWidth(width);
        staffDrag.setHeight(height);
    }

    private boolean isStaffEntry(PlayerListEntry entry) {
        String name = entry.getProfile().getName();
        if (StaffManager.isStaff(name)) {
            return true;
        }
        String display = entry.getDisplayName() == null
                ? ""
                : entry.getDisplayName().getString().toLowerCase(Locale.ROOT);
        return display.contains("helper")
                || display.contains("moder")
                || display.contains("admin")
                || display.contains("owner")
                || display.contains("curator")
                || display.contains("├âÔÇś├óÔéČ┬Ž├â┬É├é┬Á├â┬É├é┬╗├â┬É├é┬┐├â┬É├é┬Á├âÔÇś├óÔÇÜ┬Č")
                || display.contains("├â┬É├é┬╝├â┬É├é┬ż├â┬É├é┬┤├â┬É├é┬Á├âÔÇś├óÔÇÜ┬Č")
                || display.contains("├â┬É├é┬░├â┬É├é┬┤├â┬É├é┬╝├â┬É├é┬Ş├â┬É├é┬Ż")
                || display.contains("yt+");
    }

    private void renderStaffModeMenu() {
        float progress = (float) staffModeMenuAnimation.getValue();
        float x = getStaffModeMenuX();
        float y = getStaffModeMenuY() - 4.0f * (1.0f - progress);
        int alpha = (int) (255 * progress);
        drawHotkeysPanel(x, y, STAFF_MODE_MENU_WIDTH * progress, STAFF_MODE_MENU_HEIGHT * progress, 3.0f, alpha);
        if (progress <= 0.45f) {
            return;
        }

        int textAlpha = (int) (255 * Math.min(1.0f, (progress - 0.45f) / 0.55f));
        DrawUtil.drawText(Fonts.SFREGULAR.get(), "Mode", x + 5.0f, y + 2.0f,
                ColorProvider.rgba(235, 238, 245, textAlpha), 6.5f);
        drawStaffModeButton("Default", x + 5.0f, y + 13.0f, textAlpha);
        drawStaffModeButton("Celka", x + 7.0f + getHotkeysModeButtonWidth("Default"), y + 13.0f, textAlpha);
    }

    private void drawStaffModeButton(String label, float x, float y, int alpha) {
        boolean selected = staffModeSetting.is(label);
        int background = selected
                ? ColorProvider.setAlpha(ColorProvider.getColorButton(), alpha)
                : ColorProvider.setAlpha(ColorProvider.getColorInactiveButton(), alpha);
        int textColor = selected
                ? ColorProvider.setAlpha(ColorProvider.getColorText(), alpha)
                : ColorProvider.setAlpha(ColorProvider.getColorInactiveText(), alpha);
        float width = getHotkeysModeButtonWidth(label);
        DrawUtil.drawRound(x, y, width, HOTKEYS_MODE_BUTTON_HEIGHT, 1.0f, background);
        float textWidth = Fonts.SFREGULAR.get().getWidth(label, 6.5f);
        DrawUtil.drawText(Fonts.SFREGULAR.get(), label, x + (width - textWidth) / 2.0f, y + 1.75f, textColor, 6.5f);
    }

    private void renderPotionsModeMenu() {
        potionsModeMenuAnimation.run(potionsModeMenuOpen);
        if (potionsModeMenuAnimation.getValue() <= 0.02f || !(mc.currentScreen instanceof ChatScreen)) {
            return;
        }

        float progress = (float) potionsModeMenuAnimation.getValue();
        float x = getPotionsModeMenuX();
        float y = getPotionsModeMenuY() - 4.0f * (1.0f - progress);
        int alpha = (int) (255 * progress);
        float menuHeight = getPotionsModeMenuHeight();
        drawHotkeysPanel(x, y, POTIONS_MODE_MENU_WIDTH * progress, menuHeight * progress, 3.0f, alpha);

        if (progress <= 0.45f) {
            return;
        }

        int textAlpha = (int) (255 * Math.min(1.0f, (progress - 0.45f) / 0.55f));
        DrawUtil.drawText(Fonts.SFREGULAR.get(), "Mode", x + 5.0f, y + 2.0f,
                ColorProvider.rgba(235, 238, 245, textAlpha), 6.5f);
        drawPotionsModeButtons(x, y + HOTKEYS_MODE_BUTTON_Y, textAlpha);
        if (potionsModeSetting.is("Hatred")) {
            drawPotionsHatredRoundingSlider(x, y + 53.0f, textAlpha);
            drawPotionsHatredOpacitySlider(x, y + 73.0f, textAlpha);
            drawPotionsHatredGlowRow(x, y + 93.0f, textAlpha);
            drawPotionsHatredBlurRow(x, y + 106.0f, textAlpha);
        } else if (potionsModeSetting.is("Pol")) {
            drawPotionsToggleRow("Show Icon", potionsDefaultShowIcon.getValue(), x, y + 41.0f, textAlpha);
        } else if (potionsModeSetting.is("Modern")) {
            drawPotionsToggleRow("Icon Left", potionsIconLeft.getValue(), x, y + 41.0f, textAlpha);
            drawPotionsToggleRow("Potion Left", potionsPotionLeft.getValue(), x, y + 54.0f, textAlpha);
            drawPotionsToggleRow("Blur", potionsBackgroundBlur.getValue(), x, y + 67.0f, textAlpha);
            drawPotionsOpacitySlider(x, y + 80.0f, textAlpha);
        }
    }

    private void drawPotionsHatredRoundingSlider(float x, float y, int alpha) {
        DrawUtil.drawText(Fonts.SFREGULAR.get(), "Rounding", x + 5.0f, y + 1.2f,
                ColorProvider.rgba(235, 238, 245, alpha), 6.0f);
        float val = potionsHatredRounding.getValue();
        String valText = String.format(Locale.ROOT, "%.1f", val);
        float textCenterX = x + POTIONS_MODE_MENU_WIDTH - 10.0f;
        DrawUtil.drawText(Fonts.SFREGULAR.get(), valText,
                textCenterX - Fonts.SFREGULAR.get().getWidth(valText, 6.0f) / 2.0f,
                y + 1.2f, ColorProvider.rgba(235, 238, 245, alpha), 6.0f);

        float sliderX = getPotionsHatredRoundingSliderX();
        float sliderY = getPotionsHatredRoundingSliderY();
        float sliderWidth = getPotionsHatredRoundingSliderWidth();
        float filledWidth = sliderWidth * MathHelper.clamp(val / 15.0f, 0.0f, 1.0f);
        DrawUtil.drawRound(sliderX, sliderY, sliderWidth, 3.0f, 1.0f,
                ColorProvider.setAlpha(ColorProvider.getColorSliderWindow(), alpha));
        int sliderColor = ColorProvider.setAlpha(ColorProvider.getColorSlider(), alpha);
        int sliderDark = ColorProvider.rgba(
                (int) (((ColorProvider.getColorSlider() >> 16) & 0xFF) * 0.25f),
                (int) (((ColorProvider.getColorSlider() >> 8) & 0xFF) * 0.25f),
                (int) ((ColorProvider.getColorSlider() & 0xFF) * 0.25f),
                alpha
        );
        DrawUtil.drawRound(sliderX, sliderY - 0.5f, filledWidth, 4.0f, 1.0f, sliderDark, sliderColor);
        DrawUtil.drawRound(sliderX + filledWidth - 2.5f, sliderY - 1.0f, 5.0f, 5.0f, 1.75f,
                ColorProvider.setAlpha(ColorProvider.getColorSliderCircle(), alpha));
    }

    private void drawPotionsHatredOpacitySlider(float x, float y, int alpha) {
        DrawUtil.drawText(Fonts.SFREGULAR.get(), "Opacity", x + 5.0f, y + 1.2f,
                ColorProvider.rgba(235, 238, 245, alpha), 6.0f);
        float opacity = potionsHatredOpacity.getValue();
        String opacityText = Math.round(opacity * 100.0f) + "%";
        float textCenterX = x + POTIONS_MODE_MENU_WIDTH - 10.0f;
        DrawUtil.drawText(Fonts.SFREGULAR.get(), opacityText,
                textCenterX - Fonts.SFREGULAR.get().getWidth(opacityText, 6.0f) / 2.0f,
                y + 1.2f, ColorProvider.rgba(235, 238, 245, alpha), 6.0f);

        float sliderX = getPotionsHatredOpacitySliderX();
        float sliderY = getPotionsHatredOpacitySliderY();
        float sliderWidth = getPotionsHatredOpacitySliderWidth();
        float filledWidth = sliderWidth * opacity;
        DrawUtil.drawRound(sliderX, sliderY, sliderWidth, 3.0f, 1.0f,
                ColorProvider.setAlpha(ColorProvider.getColorSliderWindow(), alpha));
        int sliderColor = ColorProvider.setAlpha(ColorProvider.getColorSlider(), alpha);
        int sliderDark = ColorProvider.rgba(
                (int) (((ColorProvider.getColorSlider() >> 16) & 0xFF) * 0.25f),
                (int) (((ColorProvider.getColorSlider() >> 8) & 0xFF) * 0.25f),
                (int) ((ColorProvider.getColorSlider() & 0xFF) * 0.25f),
                alpha
        );
        DrawUtil.drawRound(sliderX, sliderY - 0.5f, filledWidth, 4.0f, 1.0f, sliderDark, sliderColor);
        DrawUtil.drawRound(sliderX + filledWidth - 2.5f, sliderY - 1.0f, 5.0f, 5.0f, 1.75f,
                ColorProvider.setAlpha(ColorProvider.getColorSliderCircle(), alpha));
    }

    private void drawPotionsHatredGlowRow(float x, float y, int alpha) {
        DrawUtil.drawText(Fonts.SFREGULAR.get(), "Glow", x + 5.0f, y + 2.3f,
                ColorProvider.rgba(235, 238, 245, alpha), 6.5f);
        float switchWidth = 15.0f;
        float switchHeight = 8.0f;
        float switchX = x + POTIONS_MODE_MENU_WIDTH - switchWidth - 2.5f;
        float switchY = y + 2.0f;
        boolean enabled = potionsHatredGlow.getValue();
        int switchColor = enabled ? ColorProvider.getColorIndicator() : ColorProvider.getColorInactiveIndicator();
        DrawUtil.drawRound(switchX, switchY, switchWidth, switchHeight, 1.5f,
                ColorProvider.setAlpha(switchColor, alpha));
        float knobSize = switchHeight - 1.0f;
        float knobX = enabled ? switchX + switchWidth - knobSize - 0.5f : switchX + 0.5f;
        DrawUtil.drawRound(knobX, switchY + 0.5f, knobSize, knobSize, 1.5f,
                ColorProvider.setAlpha(ColorProvider.getColorSliderCircle(), alpha));
    }

    private void drawPotionsHatredBlurRow(float x, float y, int alpha) {
        DrawUtil.drawText(Fonts.SFREGULAR.get(), "Blur", x + 5.0f, y + 2.3f,
                ColorProvider.rgba(235, 238, 245, alpha), 6.5f);
        float switchWidth = 15.0f;
        float switchHeight = 8.0f;
        float switchX = x + POTIONS_MODE_MENU_WIDTH - switchWidth - 2.5f;
        float switchY = y + 2.0f;
        boolean enabled = potionsHatredBlur.getValue();
        int switchColor = enabled ? ColorProvider.getColorIndicator() : ColorProvider.getColorInactiveIndicator();
        DrawUtil.drawRound(switchX, switchY, switchWidth, switchHeight, 1.5f,
                ColorProvider.setAlpha(switchColor, alpha));
        float knobSize = switchHeight - 1.0f;
        float knobX = enabled ? switchX + switchWidth - knobSize - 0.5f : switchX + 0.5f;
        DrawUtil.drawRound(knobX, switchY + 0.5f, knobSize, knobSize, 1.5f,
                ColorProvider.setAlpha(ColorProvider.getColorSliderCircle(), alpha));
    }

    private void drawPotionsModeButtons(float x, float y, int alpha) {
        String[] labels = {"Hatred", "Pol", "Old", "Weird", "Modern", "Celka"};
        float buttonX = x + 5.0f;
        float buttonY = y;
        for (String label : labels) {
            float buttonWidth = getHotkeysModeButtonWidth(label);
            if (buttonX + buttonWidth > x + POTIONS_MODE_MENU_WIDTH - 5.0f) {
                buttonX = x + 5.0f;
                buttonY += HOTKEYS_MODE_BUTTON_HEIGHT + HOTKEYS_MODE_BUTTON_GAP;
            }
            drawPotionsModeButton(label, buttonX, buttonY, alpha);
            buttonX += buttonWidth + HOTKEYS_MODE_BUTTON_GAP;
        }
    }

    private void drawPotionsModeButton(String label, float x, float y, int alpha) {
        boolean selected = potionsModeSetting.is(label);
        int background = selected
                ? ColorProvider.setAlpha(ColorProvider.getColorButton(), alpha)
                : ColorProvider.setAlpha(ColorProvider.getColorInactiveButton(), alpha);
        int textColor = selected
                ? ColorProvider.readableTextFor(background, alpha)
                : ColorProvider.setAlpha(ColorProvider.getColorInactiveText(), alpha);
        float width = getHotkeysModeButtonWidth(label);
        DrawUtil.drawRound(x, y, width, HOTKEYS_MODE_BUTTON_HEIGHT, 1.0f, background);
        float textWidth = Fonts.SFREGULAR.get().getWidth(label, 6.5f);
        DrawUtil.drawText(Fonts.SFREGULAR.get(), label, x + (width - textWidth) / 2.0f, y + 1.75f, textColor, 6.5f);
    }

    private void drawPotionsToggleRow(String label, boolean enabled, float x, float y, int alpha) {
        DrawUtil.drawText(Fonts.SFREGULAR.get(), label, x + 5.0f, y + 2.3f,
                ColorProvider.rgba(235, 238, 245, alpha), 6.5f);
        float switchWidth = 15.0f;
        float switchHeight = 8.0f;
        float switchX = x + POTIONS_MODE_MENU_WIDTH - switchWidth - 2.5f;
        float switchY = y + 2.0f;
        int switchColor = enabled ? ColorProvider.getColorIndicator() : ColorProvider.getColorInactiveIndicator();
        DrawUtil.drawRound(switchX, switchY, switchWidth, switchHeight, 1.5f, ColorProvider.setAlpha(switchColor, alpha));

        float knobSize = switchHeight - 1.0f;
        float knobX = enabled ? switchX + switchWidth - knobSize - 0.5f : switchX + 0.5f;
        DrawUtil.drawRound(knobX, switchY + 0.5f, knobSize, knobSize, 1.5f,
                ColorProvider.setAlpha(ColorProvider.getColorSliderCircle(), alpha));
    }

    private void drawPotionsOpacitySlider(float x, float y, int alpha) {
        DrawUtil.drawText(Fonts.SFREGULAR.get(), "Opacity", x + 5.0f, y + 1.2f,
                ColorProvider.rgba(235, 238, 245, alpha), 6.0f);
        float opacity = potionsBackgroundOpacity.getValue();
        String opacityText = Math.round(opacity * 100.0f) + "%";
        float switchCenterX = x + POTIONS_MODE_MENU_WIDTH - 2.5f - 15.0f / 2.0f;
        float opacityTextX = switchCenterX - Fonts.SFREGULAR.get().getWidth(opacityText, 6.0f) / 2.0f;
        DrawUtil.drawText(Fonts.SFREGULAR.get(), opacityText, opacityTextX, y + 1.2f,
                ColorProvider.rgba(235, 238, 245, alpha), 6.0f);

        float sliderX = getPotionsOpacitySliderX();
        float sliderY = getPotionsOpacitySliderY();
        float sliderWidth = getPotionsOpacitySliderWidth();
        float filledWidth = sliderWidth * opacity;
        DrawUtil.drawRound(sliderX - 0.5f, sliderY - 0.5f, sliderWidth + 1.0f, 4.0f, 1.0f,
                ColorProvider.setAlpha(ColorProvider.getColorSliderWindow(), (int)(100.0f * alpha / 255.0f)));
        DrawUtil.drawRound(sliderX, sliderY, sliderWidth, 3.0f, 1.0f,
                ColorProvider.setAlpha(ColorProvider.getColorSliderWindow(), alpha));

        int sliderColor = ColorProvider.setAlpha(ColorProvider.getColorSlider(), alpha);
        int sliderDark = ColorProvider.rgba(
                (int)(((ColorProvider.getColorSlider() >> 16) & 0xFF) * 0.25f),
                (int)(((ColorProvider.getColorSlider() >> 8) & 0xFF) * 0.25f),
                (int)((ColorProvider.getColorSlider() & 0xFF) * 0.25f),
                alpha
        );
        DrawUtil.drawRound(sliderX, sliderY - 0.5f, filledWidth, 4.0f, 1.0f, sliderDark, sliderColor);
        DrawUtil.drawRound(sliderX + filledWidth - 2.5f, sliderY - 1.0f, 5.0f, 5.0f, 1.75f,
                ColorProvider.setAlpha(ColorProvider.getColorSliderCircle(), alpha));
    }

    private void drawSiriusFrame(
            float outerX, float outerY, float outerWidth, float outerHeight,
            float middleX, float middleY, float middleWidth, float middleHeight,
            float innerX, float innerY, float innerWidth, float innerHeight
    ) {
        DrawUtil.drawRound(outerX, outerY, outerWidth, outerHeight, 0.0f, ColorProvider.rgb(28, 28, 28));
        DrawUtil.drawRound(middleX, middleY, middleWidth, middleHeight, 0.0f, ColorProvider.rgb(47, 48, 46));
        DrawUtil.drawRound(innerX, innerY, innerWidth, innerHeight, 0.0f, ColorProvider.rgb(28, 28, 28));
    }

    private int potionDurationColor(int ticks) {
        if (ticks < 200) {
            return ColorProvider.rgb(255, 13, 32);
        }
        if (ticks < 400) {
            return ColorProvider.rgb(231, 143, 32);
        }
        return -1;
    }

    private String getPotionNameText(StatusEffectInstance effect) {
        String name = effect.getEffectType().value().getName().getString();
        return effect.getAmplifier() >= 1 ? name + " " + (effect.getAmplifier() + 1) : name;
    }

    private String romanNumeral(int value) {
        return switch (value) {
            case 1 -> "I";
            case 2 -> "II";
            case 3 -> "III";
            case 4 -> "IV";
            case 5 -> "V";
            case 6 -> "VI";
            case 7 -> "VII";
            case 8 -> "VIII";
            case 9 -> "IX";
            case 10 -> "X";
            default -> String.valueOf(value);
        };
    }

    private String formatTicks(int ticks) {
        if (ticks < 0 || ticks >= 20 * 60 * 30) {
            return "**:**";
        }
        int seconds = Math.max(0, ticks / 20);
        return String.format(Locale.US, "%d:%02d", seconds / 60, seconds % 60);
    }

    private float approach(float current, boolean visible) {
        float target = visible ? 1.0f : 0.0f;
        float next = current + (target - current) * 0.16f;
        return Math.abs(next - target) < 0.001f ? target : next;
    }

    private float easeOutScale(float value) {
        return 1.0f - (float) Math.pow(1.0f - MathHelper.clamp(value, 0.0f, 1.0f), 3.0);
    }

    private void beginHudScale(float centerX, float centerY, float scale) {
        IRenderer.DEFAULT_MATRIX.identity()
                .translate(centerX, centerY, 0.0f)
                .scale(scale, scale, 1.0f)
                .translate(-centerX, -centerY, 0.0f);
    }

    private void endHudScale() {
        IRenderer.DEFAULT_MATRIX.identity();
    }

    private float drawIconText(String icon, String text, float x, float y, float textWidth) {
        DrawUtil.drawText(Fonts.ICONS_NURIK.get(), icon, x, y + 0.15f, ColorProvider.getColorIcons(), 7.0f);
        DrawUtil.drawText(Fonts.SFREGULAR.get(), text, x + 9.0f, y, ColorProvider.rgba(235, 238, 245, 245), 7.0f);
        return x + textWidth + 20.0f;
    }

    private void handleDragging() {
        if (!(mc.currentScreen instanceof ChatScreen)) {
            dragging = null;
            clearDragGuides();
            wasLeftMouseDown = false;
            wasRightMouseDown = false;
            hotkeysModeMenuOpen = false;
            targetModeMenuOpen = false;
            watermarkModeMenuOpen = false;
            potionsModeMenuOpen = false;
            staffModeMenuOpen = false;
            draggingHotkeysOpacitySlider = false;
            draggingTargetOpacitySlider = false;
            draggingPotionsOpacitySlider = false;
            draggingTargetHatredRoundingSlider = false;
            draggingTargetHatredOpacitySlider = false;
            draggingPotionsHatredRoundingSlider = false;
            draggingPotionsHatredOpacitySlider = false;
            draggingHotkeysHatredRoundingSlider = false;
            draggingHotkeysHatredOpacitySlider = false;
            draggingWatermarkHatredRoundingSlider = false;
            draggingWatermarkHatredOpacitySlider = false;
            hotkeysModeMenuAnimation.setValue(0.0f);
            targetModeMenuAnimation.setValue(0.0f);
            watermarkModeMenuAnimation.setValue(0.0f);
            potionsModeMenuAnimation.setValue(0.0f);
            staffModeMenuAnimation.setValue(0.0f);
            return;
        }

        long handle = mc.getWindow().getHandle();
        boolean leftMouseDown = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean rightMouseDown = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        float mouseX = (float)(mc.mouse.getX() * mc.getWindow().getScaledWidth() / mc.getWindow().getWidth());
        float mouseY = (float)(mc.mouse.getY() * mc.getWindow().getScaledHeight() / mc.getWindow().getHeight());

        if (rightMouseDown && !wasRightMouseDown) {
            if (hotkeysModeMenuOpen && (isHovered(hotkeysDrag, mouseX, mouseY) || isHotkeysModeMenuHovered(mouseX, mouseY))) {
                hotkeysModeMenuOpen = false;
            } else if (targetModeMenuOpen && (isHovered(targetDrag, mouseX, mouseY) || isTargetModeMenuHovered(mouseX, mouseY))) {
                targetModeMenuOpen = false;
            } else if (watermarkModeMenuOpen && (isWatermarkHovered(mouseX, mouseY) || isWatermarkModeMenuHovered(mouseX, mouseY))) {
                watermarkModeMenuOpen = false;
            } else if (potionsModeMenuOpen && (isHovered(potionsDrag, mouseX, mouseY) || isPotionsModeMenuHovered(mouseX, mouseY))) {
                potionsModeMenuOpen = false;
            } else if (staffModeMenuOpen && (isHovered(staffDrag, mouseX, mouseY) || isStaffModeMenuHovered(mouseX, mouseY))) {
                staffModeMenuOpen = false;
            } else if (isHovered(hotkeysDrag, mouseX, mouseY)) {
                hotkeysModeMenuOpen = true;
                targetModeMenuOpen = false;
                watermarkModeMenuOpen = false;
                potionsModeMenuOpen = false;
                staffModeMenuOpen = false;
            } else if (isHovered(targetDrag, mouseX, mouseY)) {
                targetModeMenuOpen = true;
                hotkeysModeMenuOpen = false;
                watermarkModeMenuOpen = false;
                potionsModeMenuOpen = false;
                staffModeMenuOpen = false;
            } else if (isWatermarkHovered(mouseX, mouseY)) {
                watermarkModeMenuOpen = true;
                hotkeysModeMenuOpen = false;
                targetModeMenuOpen = false;
                potionsModeMenuOpen = false;
                staffModeMenuOpen = false;
            } else if (isHovered(potionsDrag, mouseX, mouseY)) {
                potionsModeMenuOpen = true;
                hotkeysModeMenuOpen = false;
                targetModeMenuOpen = false;
                watermarkModeMenuOpen = false;
                staffModeMenuOpen = false;
            } else if (isHovered(staffDrag, mouseX, mouseY)) {
                staffModeMenuOpen = true;
                hotkeysModeMenuOpen = false;
                targetModeMenuOpen = false;
                watermarkModeMenuOpen = false;
                potionsModeMenuOpen = false;
            }
        }

        if (leftMouseDown && !wasLeftMouseDown) {
            if (hotkeysModeMenuOpen && handleHotkeysModeMenuClick(mouseX, mouseY)) {
                dragging = null;
            } else if (targetModeMenuOpen && handleTargetModeMenuClick(mouseX, mouseY)) {
                dragging = null;
            } else if (watermarkModeMenuOpen && handleWatermarkModeMenuClick(mouseX, mouseY)) {
                dragging = null;
            } else if (potionsModeMenuOpen && handlePotionsModeMenuClick(mouseX, mouseY)) {
                dragging = null;
            } else if (staffModeMenuOpen && handleStaffModeMenuClick(mouseX, mouseY)) {
                dragging = null;
            } else if (elements.isEnabled("Media Player") && evil.hatred.client.ui.interface2.Interface2MediaPlayer.getInstance().handleClick(mouseX, mouseY)) {
                dragging = null;
            } else {
                if (hotkeysModeMenuOpen && !isHovered(hotkeysDrag, mouseX, mouseY) && !isHotkeysModeMenuHovered(mouseX, mouseY)) {
                    hotkeysModeMenuOpen = false;
                }
                if (targetModeMenuOpen && !isHovered(targetDrag, mouseX, mouseY) && !isTargetModeMenuHovered(mouseX, mouseY)) {
                    targetModeMenuOpen = false;
                }
                if (watermarkModeMenuOpen && !isWatermarkHovered(mouseX, mouseY) && !isWatermarkModeMenuHovered(mouseX, mouseY)) {
                    watermarkModeMenuOpen = false;
                }
                if (potionsModeMenuOpen && !isHovered(potionsDrag, mouseX, mouseY) && !isPotionsModeMenuHovered(mouseX, mouseY)) {
                    potionsModeMenuOpen = false;
                }
                if (staffModeMenuOpen && !isHovered(staffDrag, mouseX, mouseY) && !isStaffModeMenuHovered(mouseX, mouseY)) {
                    staffModeMenuOpen = false;
                }
                dragging = findHovered(mouseX, mouseY);
            }

            if (dragging != null) {
                dragOffsetX = mouseX - dragging.getX();
                dragOffsetY = mouseY - dragging.getY();
            }
        }

        if (leftMouseDown && draggingHotkeysOpacitySlider) {
            updateHotkeysOpacityFromMouse(mouseX);
        }
        if (leftMouseDown && draggingTargetOpacitySlider) {
            updateTargetOpacityFromMouse(mouseX);
        }
        if (leftMouseDown && draggingPotionsOpacitySlider) {
            updatePotionsOpacityFromMouse(mouseX);
        }
        if (leftMouseDown && draggingTargetHatredRoundingSlider) {
            updateTargetHatredRoundingFromMouse(mouseX);
        }
        if (leftMouseDown && draggingTargetHatredOpacitySlider) {
            updateTargetHatredOpacityFromMouse(mouseX);
        }
        if (leftMouseDown && draggingPotionsHatredRoundingSlider) {
            updatePotionsHatredRoundingFromMouse(mouseX);
        }
        if (leftMouseDown && draggingPotionsHatredOpacitySlider) {
            updatePotionsHatredOpacityFromMouse(mouseX);
        }
        if (leftMouseDown && draggingHotkeysHatredRoundingSlider) {
            updateHotkeysHatredRoundingFromMouse(mouseX);
        }
        if (leftMouseDown && draggingHotkeysHatredOpacitySlider) {
            updateHotkeysHatredOpacityFromMouse(mouseX);
        }
        if (leftMouseDown && draggingWatermarkHatredRoundingSlider) {
            updateWatermarkHatredRoundingFromMouse(mouseX);
        }
        if (leftMouseDown && draggingWatermarkHatredOpacitySlider) {
            updateWatermarkHatredOpacityFromMouse(mouseX);
        }

        if (!leftMouseDown) {
            dragging = null;
            clearDragGuides();
            draggingHotkeysOpacitySlider = false;
            draggingTargetOpacitySlider = false;
            draggingPotionsOpacitySlider = false;
            draggingTargetHatredRoundingSlider = false;
            draggingTargetHatredOpacitySlider = false;
            draggingPotionsHatredRoundingSlider = false;
            draggingPotionsHatredOpacitySlider = false;
            draggingHotkeysHatredRoundingSlider = false;
            draggingHotkeysHatredOpacitySlider = false;
            draggingWatermarkHatredRoundingSlider = false;
            draggingWatermarkHatredOpacitySlider = false;
        } else if (dragging != null) {
            updateDragPosition(mouseX - dragOffsetX, mouseY - dragOffsetY, dragging);
        }

        wasLeftMouseDown = leftMouseDown;
        wasRightMouseDown = rightMouseDown;
    }

    private void updateDragPosition(float x, float y, Draggable draggable) {
        if (draggable == hotbarDrag) {
            evil.hatred.client.ui.interface2.Interface2Hotbar.getInstance().markCustomPlaced();
        }
        float maxX = Math.max(0.0f, mc.getWindow().getScaledWidth() - draggable.getWidth());
        float maxY = Math.max(0.0f, mc.getWindow().getScaledHeight() - draggable.getHeight());
        float nextX = MathHelper.clamp(x, 0.0f, maxX);
        float nextY = MathHelper.clamp(y, 0.0f, maxY);

        nextX = snapToGuide(DragAxis.X, nextX, draggable);
        nextY = snapToGuide(DragAxis.Y, nextY, draggable);

        draggable.setX(MathHelper.clamp(nextX, 0.0f, maxX));
        draggable.setY(MathHelper.clamp(nextY, 0.0f, maxY));
    }

    private float snapToGuide(DragAxis axis, float position, Draggable draggable) {
        float size = axis.size(draggable);
        float[] points = {position, position + size / 2.0f, position + size};
        float bestDistance = 25.0f;
        Float bestGuide = null;
        float snappedPosition = position;

        for (float guide : getGuidePoints(axis, draggable)) {
            for (int i = 0; i < points.length; i++) {
                float distance = Math.abs(points[i] - guide);
                if (distance < bestDistance) {
                    bestDistance = distance;
                    bestGuide = guide;
                    float offset = i == 0 ? 0.0f : i == 1 ? size / 2.0f : size;
                    snappedPosition = guide - offset;
                }
            }
        }

        if (bestGuide != null && bestDistance < DRAG_SNAP_DISTANCE) {
            setDragGuide(axis, bestGuide);
            return snappedPosition;
        }

        setDragGuide(axis, null);
        return position;
    }

    private List<Float> getGuidePoints(DragAxis axis, Draggable current) {
        List<Float> guides = new ArrayList<>();
        float screenSize = axis.screenSize();
        guides.add(0.0f);
        guides.add(screenSize / 2.0f);
        guides.add(screenSize);

        for (Draggable draggable : DragManager.getDraggables()) {
            if (draggable == current || draggable.getWidth() <= 0.0f || draggable.getHeight() <= 0.0f) {
                continue;
            }

            float position = axis.position(draggable);
            float size = axis.size(draggable);
            guides.add(position);
            guides.add(position + size / 2.0f);
            guides.add(position + size);
        }
        return guides;
    }

    private void setDragGuide(DragAxis axis, Float value) {
        if (axis == DragAxis.X) {
            dragGuideX = value;
        } else {
            dragGuideY = value;
        }
    }

    private void clearDragGuides() {
        dragGuideX = null;
        dragGuideY = null;
    }

    private void renderDragGuides(DrawContext context) {
        if (!(mc.currentScreen instanceof ChatScreen) || dragging == null) {
            return;
        }

        int color = ColorProvider.rgba(255, 255, 255, 200);
        float screenWidth = context.getScaledWindowWidth();
        float screenHeight = context.getScaledWindowHeight();

        if (dragGuideX != null) {
            DrawUtil.drawRound(dragGuideX - 0.5f, 0.0f, 0.5f, screenHeight, 0.0f, color);
        }
        if (dragGuideY != null) {
            DrawUtil.drawRound(0.0f, dragGuideY - 0.5f, screenWidth, 0.5f, 0.0f, color);
        }
    }

    private Draggable findHovered(float mouseX, float mouseY) {
        Draggable[] draggables = {staffDrag, potionsDrag, targetDrag, hotkeysDrag, logoDrag, arrayListDrag, serverHelperDrag, hotbarDrag, mediaPlayerDrag};
        for (Draggable draggable : draggables) {
            if (isHovered(draggable, mouseX, mouseY)) {
                return draggable;
            }
        }
        return null;
    }

    private enum DragAxis {
        X,
        Y;

        float screenSize() {
            return this == X
                    ? MinecraftClient.getInstance().getWindow().getScaledWidth()
                    : MinecraftClient.getInstance().getWindow().getScaledHeight();
        }

        float position(Draggable draggable) {
            return this == X ? draggable.getX() : draggable.getY();
        }

        float size(Draggable draggable) {
            return this == X ? draggable.getWidth() : draggable.getHeight();
        }
    }

    private boolean handleHotkeysModeMenuClick(float mouseX, float mouseY) {
        if (!isHotkeysModeMenuHovered(mouseX, mouseY)) {
            return false;
        }

        float menuX = getHotkeysModeMenuX();
        float menuY = getHotkeysModeMenuY();
        String[] labels = {"Hatred", "Pol", "Modern", "Old", "Celka"};
        float buttonX = menuX + 5.0f;
        float buttonY = menuY + HOTKEYS_MODE_BUTTON_Y;
        for (String label : labels) {
            float buttonWidth = getHotkeysModeButtonWidth(label);
            if (buttonX + buttonWidth > menuX + HOTKEYS_MODE_MENU_WIDTH - 5.0f) {
                buttonX = menuX + 5.0f;
                buttonY += HOTKEYS_MODE_BUTTON_HEIGHT + HOTKEYS_MODE_BUTTON_GAP;
            }
            if (mouseX >= buttonX && mouseX <= buttonX + buttonWidth
                    && mouseY >= buttonY && mouseY <= buttonY + HOTKEYS_MODE_BUTTON_HEIGHT) {
                hotkeysModeSetting.setValue(label);
                hotkeysModeMenuOpen = false;
                return true;
            }
            buttonX += buttonWidth + HOTKEYS_MODE_BUTTON_GAP;
        }

        boolean insideSettingsX = mouseX >= menuX && mouseX <= menuX + HOTKEYS_MODE_MENU_WIDTH;
        if (hotkeysModeSetting.is("Hatred")) {
            if (isHotkeysHatredRoundingSliderHovered(mouseX, mouseY)) {
                draggingHotkeysHatredRoundingSlider = true;
                updateHotkeysHatredRoundingFromMouse(mouseX);
            } else if (isHotkeysHatredOpacitySliderHovered(mouseX, mouseY)) {
                draggingHotkeysHatredOpacitySlider = true;
                updateHotkeysHatredOpacityFromMouse(mouseX);
            } else if (insideSettingsX && mouseY >= menuY + 93.0f && mouseY <= menuY + 105.0f) {
                hotkeysHatredGlow.setValue(!hotkeysHatredGlow.getValue());
            } else if (insideSettingsX && mouseY >= menuY + 106.0f && mouseY <= menuY + 118.0f) {
                hotkeysHatredBlur.setValue(!hotkeysHatredBlur.getValue());
            }
            return true;
        }

        if (getHotkeysMode() == 3 || getHotkeysMode() == 4) {
            return true;
        }

        float settingsY = menuY + 40.0f;
        if (insideSettingsX && getHotkeysMode() == 2 && mouseY >= settingsY && mouseY <= settingsY + 12.0f) {
            hotkeysIconLeft.setValue(!hotkeysIconLeft.getValue());
        } else {
            if (getHotkeysMode() == 2) {
                settingsY += 13.0f;
            }
            if (insideSettingsX && mouseY >= settingsY && mouseY <= settingsY + 12.0f) {
                hotkeysBackgroundBlur.setValue(!hotkeysBackgroundBlur.getValue());
            } else if (isHotkeysOpacitySliderHovered(mouseX, mouseY)) {
                draggingHotkeysOpacitySlider = true;
                updateHotkeysOpacityFromMouse(mouseX);
            }
        }
        return true;
    }

    private boolean isHotkeysModeMenuHovered(float mouseX, float mouseY) {
        float x = getHotkeysModeMenuX();
        float y = getHotkeysModeMenuY();
        return mouseX >= x && mouseX <= x + HOTKEYS_MODE_MENU_WIDTH
                && mouseY >= y && mouseY <= y + getHotkeysModeMenuHeight();
    }

    private boolean handleTargetModeMenuClick(float mouseX, float mouseY) {
        if (!isTargetModeMenuHovered(mouseX, mouseY)) {
            return false;
        }

        float x = getTargetModeMenuX() + 5.0f;
        float y = targetDrag.getY() + 13.0f;
        String[] modes = {"Hatred", "Pol", "Old", "Nurik", "Moonward", "Celka", "Akr"};
        for (String mode : modes) {
            float width = getHotkeysModeButtonWidth(mode);
            if (x + width > getTargetModeMenuX() + TARGET_MODE_MENU_WIDTH - 5.0f) {
                x = getTargetModeMenuX() + 5.0f;
                y += HOTKEYS_MODE_BUTTON_HEIGHT + HOTKEYS_MODE_BUTTON_GAP;
            }
            if (mouseX >= x && mouseX <= x + width
                    && mouseY >= y && mouseY <= y + HOTKEYS_MODE_BUTTON_HEIGHT) {
                targetModeSetting.setValue(mode);
                targetModeMenuOpen = false;
                return true;
            }
            x += width + 2.0f;
        }

        if (targetModeSetting.is("Hatred")) {
            if (isTargetHatredRoundingSliderHovered(mouseX, mouseY)) {
                draggingTargetHatredRoundingSlider = true;
                updateTargetHatredRoundingFromMouse(mouseX);
            } else if (isTargetHatredOpacitySliderHovered(mouseX, mouseY)) {
                draggingTargetHatredOpacitySlider = true;
                updateTargetHatredOpacityFromMouse(mouseX);
            } else if (mouseY >= targetDrag.getY() + 93.0f && mouseY <= targetDrag.getY() + 105.0f) {
                targetHatredGlow.setValue(!targetHatredGlow.getValue());
            } else if (mouseY >= targetDrag.getY() + 106.0f && mouseY <= targetDrag.getY() + 118.0f) {
                targetHatredBlur.setValue(!targetHatredBlur.getValue());
            }
            return true;
        }

        if (!hasTargetExtraSettings()) {
            return true;
        }
        if (mouseY >= targetDrag.getY() + 53.0f && mouseY <= targetDrag.getY() + 65.0f) {
            targetBackgroundBlur.setValue(!targetBackgroundBlur.getValue());
        } else if (mouseY >= targetDrag.getY() + 66.0f && mouseY <= targetDrag.getY() + 78.0f) {
            targetShowEquipment.setValue(!targetShowEquipment.getValue());
        } else if (isTargetOpacitySliderHovered(mouseX, mouseY)) {
            draggingTargetOpacitySlider = true;
            updateTargetOpacityFromMouse(mouseX);
        }
        return true;
    }

    private boolean isTargetModeMenuHovered(float mouseX, float mouseY) {
        float x = getTargetModeMenuX();
        float y = targetDrag.getY();
        return mouseX >= x && mouseX <= x + TARGET_MODE_MENU_WIDTH
                && mouseY >= y && mouseY <= y
                + getTargetModeMenuHeight();
    }

    private float getTargetModeMenuX() {
        return targetDrag.getX() + targetDrag.getWidth() + 3.0f;
    }

    private float getTargetModeMenuHeight() {
        if (targetModeSetting.is("Old") || targetModeSetting.is("Celka")) {
            return TARGET_MODE_MENU_OLD_HEIGHT;
        }
        if (targetModeSetting.is("Hatred")) {
            return TARGET_MODE_MENU_HATRED_HEIGHT;
        }
        return TARGET_MODE_MENU_HEIGHT;
    }

    private boolean hasTargetExtraSettings() {
        return !targetModeSetting.is("Old") && !targetModeSetting.is("Celka") && !targetModeSetting.is("Hatred");
    }

    private boolean isTargetHatredRoundingSliderHovered(float mouseX, float mouseY) {
        float sliderX = getTargetHatredRoundingSliderX();
        float sliderY = getTargetHatredRoundingSliderY();
        return mouseX >= sliderX - 2.0f && mouseX <= sliderX + getTargetHatredRoundingSliderWidth() + 2.0f
                && mouseY >= sliderY - 4.0f && mouseY <= sliderY + 7.0f;
    }

    private void updateTargetHatredRoundingFromMouse(float mouseX) {
        float percent = MathHelper.clamp((mouseX - getTargetHatredRoundingSliderX()) / getTargetHatredRoundingSliderWidth(), 0.0f, 1.0f);
        float value = Math.round(percent * 15.0f * 2.0f) / 2.0f;
        targetHatredRounding.setValue(value);
    }

    private float getTargetHatredRoundingSliderX() {
        return getTargetOpacitySliderX();
    }

    private float getTargetHatredRoundingSliderY() {
        return targetDrag.getY() + 64.0f;
    }

    private float getTargetHatredRoundingSliderWidth() {
        return getTargetOpacitySliderWidth();
    }

    private boolean isTargetHatredOpacitySliderHovered(float mouseX, float mouseY) {
        float sliderX = getTargetHatredOpacitySliderX();
        float sliderY = getTargetHatredOpacitySliderY();
        return mouseX >= sliderX - 2.0f && mouseX <= sliderX + getTargetHatredOpacitySliderWidth() + 2.0f
                && mouseY >= sliderY - 4.0f && mouseY <= sliderY + 7.0f;
    }

    private void updateTargetHatredOpacityFromMouse(float mouseX) {
        float percent = MathHelper.clamp((mouseX - getTargetHatredOpacitySliderX()) / getTargetHatredOpacitySliderWidth(), 0.0f, 1.0f);
        float value = Math.round(percent * 100.0f) / 100.0f;
        targetHatredOpacity.setValue(value);
    }

    private float getTargetHatredOpacitySliderX() {
        return getTargetOpacitySliderX();
    }

    private float getTargetHatredOpacitySliderY() {
        return targetDrag.getY() + 84.0f;
    }

    private float getTargetHatredOpacitySliderWidth() {
        return getTargetOpacitySliderWidth();
    }

    private boolean handleWatermarkModeMenuClick(float mouseX, float mouseY) {
        if (!isWatermarkModeMenuHovered(mouseX, mouseY)) {
            return false;
        }
        float menuX = getWatermarkModeMenuX();
        float menuY = getWatermarkModeMenuY();
        float x = menuX + 5.0f;
        float y = menuY + 13.0f;
        for (String mode : new String[]{"Hatred", "Pol", "Old", "Celka"}) {
            float width = getHotkeysModeButtonWidth(mode);
            if (x + width > menuX + WATERMARK_MODE_MENU_WIDTH - 5.0f) {
                x = menuX + 5.0f;
                y += HOTKEYS_MODE_BUTTON_HEIGHT + HOTKEYS_MODE_BUTTON_GAP;
            }
            if (mouseX >= x && mouseX <= x + width
                    && mouseY >= y && mouseY <= y + HOTKEYS_MODE_BUTTON_HEIGHT) {
                watermarkModeSetting.setValue(mode);
                watermarkModeMenuOpen = false;
                return true;
            }
            x += width + HOTKEYS_MODE_BUTTON_GAP;
        }
        boolean insideSettingsX = mouseX >= menuX && mouseX <= menuX + WATERMARK_MODE_MENU_WIDTH;
        if (watermarkModeSetting.is("Hatred")) {
            if (isWatermarkHatredRoundingSliderHovered(mouseX, mouseY)) {
                draggingWatermarkHatredRoundingSlider = true;
                updateWatermarkHatredRoundingFromMouse(mouseX);
            } else if (isWatermarkHatredOpacitySliderHovered(mouseX, mouseY)) {
                draggingWatermarkHatredOpacitySlider = true;
                updateWatermarkHatredOpacityFromMouse(mouseX);
            } else if (insideSettingsX && mouseY >= menuY + 93.0f && mouseY <= menuY + 105.0f) {
                watermarkHatredGlow.setValue(!watermarkHatredGlow.getValue());
            } else if (insideSettingsX && mouseY >= menuY + 106.0f && mouseY <= menuY + 118.0f) {
                watermarkHatredBlur.setValue(!watermarkHatredBlur.getValue());
            }
            return true;
        }
        return true;
    }

    private boolean handleStaffModeMenuClick(float mouseX, float mouseY) {
        if (!isStaffModeMenuHovered(mouseX, mouseY)) {
            return false;
        }

        float x = getStaffModeMenuX() + 5.0f;
        float y = getStaffModeMenuY() + 13.0f;
        for (String mode : new String[]{"Default", "Celka"}) {
            float width = getHotkeysModeButtonWidth(mode);
            if (mouseX >= x && mouseX <= x + width
                    && mouseY >= y && mouseY <= y + HOTKEYS_MODE_BUTTON_HEIGHT) {
                staffModeSetting.setValue(mode);
                staffModeMenuOpen = false;
                return true;
            }
            x += width + 2.0f;
        }
        return true;
    }

    private boolean handlePotionsModeMenuClick(float mouseX, float mouseY) {
        if (!isPotionsModeMenuHovered(mouseX, mouseY)) {
            return false;
        }

        float x = getPotionsModeMenuX() + 5.0f;
        float y = getPotionsModeMenuY() + HOTKEYS_MODE_BUTTON_Y;
        float menuX = getPotionsModeMenuX();
        float menuY = getPotionsModeMenuY();
        for (String mode : new String[]{"Hatred", "Pol", "Old", "Weird", "Modern", "Celka"}) {
            float width = getHotkeysModeButtonWidth(mode);
            if (x + width > menuX + POTIONS_MODE_MENU_WIDTH - 5.0f) {
                x = menuX + 5.0f;
                y += HOTKEYS_MODE_BUTTON_HEIGHT + HOTKEYS_MODE_BUTTON_GAP;
            }
            if (mouseX >= x && mouseX <= x + width
                    && mouseY >= y && mouseY <= y + HOTKEYS_MODE_BUTTON_HEIGHT) {
                potionsModeSetting.setValue(mode);
                potionsModeMenuOpen = false;
                return true;
            }
            x += width + 2.0f;
        }
        boolean insideSettingsX = mouseX >= menuX && mouseX <= menuX + POTIONS_MODE_MENU_WIDTH;
        if (potionsModeSetting.is("Hatred")) {
            if (isPotionsHatredRoundingSliderHovered(mouseX, mouseY)) {
                draggingPotionsHatredRoundingSlider = true;
                updatePotionsHatredRoundingFromMouse(mouseX);
            } else if (isPotionsHatredOpacitySliderHovered(mouseX, mouseY)) {
                draggingPotionsHatredOpacitySlider = true;
                updatePotionsHatredOpacityFromMouse(mouseX);
            } else if (insideSettingsX && mouseY >= menuY + 93.0f && mouseY <= menuY + 105.0f) {
                potionsHatredGlow.setValue(!potionsHatredGlow.getValue());
            } else if (insideSettingsX && mouseY >= menuY + 106.0f && mouseY <= menuY + 118.0f) {
                potionsHatredBlur.setValue(!potionsHatredBlur.getValue());
            }
            return true;
        }
        if (potionsModeSetting.is("Pol")) {
            if (insideSettingsX && mouseY >= menuY + 41.0f && mouseY <= menuY + 53.0f) {
                potionsDefaultShowIcon.setValue(!potionsDefaultShowIcon.getValue());
            }
        } else if (potionsModeSetting.is("Modern")) {
            if (insideSettingsX && mouseY >= menuY + 41.0f && mouseY <= menuY + 53.0f) {
                potionsIconLeft.setValue(!potionsIconLeft.getValue());
            } else if (insideSettingsX && mouseY >= menuY + 54.0f && mouseY <= menuY + 66.0f) {
                potionsPotionLeft.setValue(!potionsPotionLeft.getValue());
            } else if (insideSettingsX && mouseY >= menuY + 67.0f && mouseY <= menuY + 79.0f) {
                potionsBackgroundBlur.setValue(!potionsBackgroundBlur.getValue());
            } else if (isPotionsOpacitySliderHovered(mouseX, mouseY)) {
                draggingPotionsOpacitySlider = true;
                updatePotionsOpacityFromMouse(mouseX);
            }
        }
        return true;
    }

    private boolean isWatermarkHovered(float mouseX, float mouseY) {
        return isHovered(logoDrag, mouseX, mouseY);
    }

    private boolean isWatermarkModeMenuHovered(float mouseX, float mouseY) {
        float x = getWatermarkModeMenuX();
        float y = getWatermarkModeMenuY();
        return mouseX >= x && mouseX <= x + WATERMARK_MODE_MENU_WIDTH
                && mouseY >= y && mouseY <= y + getWatermarkModeMenuHeight();
    }

    private boolean isPotionsModeMenuHovered(float mouseX, float mouseY) {
        float x = getPotionsModeMenuX();
        float y = getPotionsModeMenuY();
        return mouseX >= x && mouseX <= x + POTIONS_MODE_MENU_WIDTH
                && mouseY >= y && mouseY <= y + getPotionsModeMenuHeight();
    }

    private boolean isStaffModeMenuHovered(float mouseX, float mouseY) {
        float x = getStaffModeMenuX();
        float y = getStaffModeMenuY();
        return mouseX >= x && mouseX <= x + STAFF_MODE_MENU_WIDTH
                && mouseY >= y && mouseY <= y + STAFF_MODE_MENU_HEIGHT;
    }

    private float getWatermarkModeMenuX() {
        return logoDrag.getX() + logoDrag.getWidth() + 3.0f;
    }

    private float getWatermarkModeMenuY() {
        return logoDrag.getY();
    }

    private float getWatermarkModeMenuHeight() {
        if (watermarkModeSetting.is("Hatred")) {
            return WATERMARK_MODE_MENU_HATRED_HEIGHT;
        }
        return areWatermarkButtonsWrapped() ? 41.0f : WATERMARK_MODE_MENU_HEIGHT;
    }

    private boolean areWatermarkButtonsWrapped() {
        float width = 5.0f;
        for (String label : new String[]{"Hatred", "Pol", "Old", "Celka"}) {
            width += getHotkeysModeButtonWidth(label) + HOTKEYS_MODE_BUTTON_GAP;
        }
        return width - HOTKEYS_MODE_BUTTON_GAP > WATERMARK_MODE_MENU_WIDTH - 5.0f;
    }

    private boolean isWatermarkHatredRoundingSliderHovered(float mouseX, float mouseY) {
        float sliderX = getWatermarkHatredRoundingSliderX();
        float sliderY = getWatermarkHatredRoundingSliderY();
        return mouseX >= sliderX - 2.0f && mouseX <= sliderX + getWatermarkHatredRoundingSliderWidth() + 2.0f
                && mouseY >= sliderY - 4.0f && mouseY <= sliderY + 7.0f;
    }

    private void updateWatermarkHatredRoundingFromMouse(float mouseX) {
        float percent = MathHelper.clamp((mouseX - getWatermarkHatredRoundingSliderX()) / getWatermarkHatredRoundingSliderWidth(), 0.0f, 1.0f);
        float value = Math.round(percent * 15.0f * 2.0f) / 2.0f;
        watermarkHatredRounding.setValue(value);
    }

    private float getWatermarkHatredRoundingSliderX() {
        return getWatermarkModeMenuX() + 3.5f;
    }

    private float getWatermarkHatredRoundingSliderY() {
        return getWatermarkModeMenuY() + 64.0f;
    }

    private float getWatermarkHatredRoundingSliderWidth() {
        return WATERMARK_MODE_MENU_WIDTH - 9.0f;
    }

    private boolean isWatermarkHatredOpacitySliderHovered(float mouseX, float mouseY) {
        float sliderX = getWatermarkHatredOpacitySliderX();
        float sliderY = getWatermarkHatredOpacitySliderY();
        return mouseX >= sliderX - 2.0f && mouseX <= sliderX + getWatermarkHatredOpacitySliderWidth() + 2.0f
                && mouseY >= sliderY - 4.0f && mouseY <= sliderY + 7.0f;
    }

    private void updateWatermarkHatredOpacityFromMouse(float mouseX) {
        float percent = MathHelper.clamp((mouseX - getWatermarkHatredOpacitySliderX()) / getWatermarkHatredOpacitySliderWidth(), 0.0f, 1.0f);
        float value = Math.round(percent * 100.0f) / 100.0f;
        watermarkHatredOpacity.setValue(value);
    }

    private float getWatermarkHatredOpacitySliderX() {
        return getWatermarkModeMenuX() + 3.5f;
    }

    private float getWatermarkHatredOpacitySliderY() {
        return getWatermarkModeMenuY() + 84.0f;
    }

    private float getWatermarkHatredOpacitySliderWidth() {
        return WATERMARK_MODE_MENU_WIDTH - 9.0f;
    }

    private float getPotionsModeMenuX() {
        return potionsDrag.getX() + potionsDrag.getWidth() + 3.0f;
    }

    private float getPotionsModeMenuY() {
        return potionsDrag.getY();
    }

    private float getStaffModeMenuX() {
        return staffDrag.getX() + staffDrag.getWidth() + 3.0f;
    }

    private float getStaffModeMenuY() {
        return staffDrag.getY();
    }

    private float getPotionsModeMenuHeight() {
        if (potionsModeSetting.is("Hatred")) {
            return POTIONS_MODE_MENU_HATRED_HEIGHT;
        }
        if (potionsModeSetting.is("Modern")) {
            return POTIONS_MODE_MENU_HEIGHT;
        }
        if (potionsModeSetting.is("Celka")) {
            return POTIONS_MODE_MENU_CELESTIAL_HEIGHT;
        }
        if (potionsModeSetting.is("Pol")) {
            return POTIONS_MODE_MENU_DEFAULT_HEIGHT;
        }
        return POTIONS_MODE_MENU_OLD_HEIGHT;
    }

    private boolean isPotionsHatredRoundingSliderHovered(float mouseX, float mouseY) {
        float sliderX = getPotionsHatredRoundingSliderX();
        float sliderY = getPotionsHatredRoundingSliderY();
        return mouseX >= sliderX - 2.0f && mouseX <= sliderX + getPotionsHatredRoundingSliderWidth() + 2.0f
                && mouseY >= sliderY - 4.0f && mouseY <= sliderY + 7.0f;
    }

    private void updatePotionsHatredRoundingFromMouse(float mouseX) {
        float percent = MathHelper.clamp((mouseX - getPotionsHatredRoundingSliderX()) / getPotionsHatredRoundingSliderWidth(), 0.0f, 1.0f);
        float value = Math.round(percent * 15.0f * 2.0f) / 2.0f;
        potionsHatredRounding.setValue(value);
    }

    private float getPotionsHatredRoundingSliderX() {
        return getPotionsOpacitySliderX();
    }

    private float getPotionsHatredRoundingSliderY() {
        return getPotionsModeMenuY() + 64.0f;
    }

    private float getPotionsHatredRoundingSliderWidth() {
        return getPotionsOpacitySliderWidth();
    }

    private boolean isPotionsHatredOpacitySliderHovered(float mouseX, float mouseY) {
        float sliderX = getPotionsHatredOpacitySliderX();
        float sliderY = getPotionsHatredOpacitySliderY();
        return mouseX >= sliderX - 2.0f && mouseX <= sliderX + getPotionsHatredOpacitySliderWidth() + 2.0f
                && mouseY >= sliderY - 4.0f && mouseY <= sliderY + 7.0f;
    }

    private void updatePotionsHatredOpacityFromMouse(float mouseX) {
        float percent = MathHelper.clamp((mouseX - getPotionsHatredOpacitySliderX()) / getPotionsHatredOpacitySliderWidth(), 0.0f, 1.0f);
        float value = Math.round(percent * 100.0f) / 100.0f;
        potionsHatredOpacity.setValue(value);
    }

    private float getPotionsHatredOpacitySliderX() {
        return getPotionsOpacitySliderX();
    }

    private float getPotionsHatredOpacitySliderY() {
        return getPotionsModeMenuY() + 84.0f;
    }

    private float getPotionsHatredOpacitySliderWidth() {
        return getPotionsOpacitySliderWidth();
    }

    private boolean isTargetOpacitySliderHovered(float mouseX, float mouseY) {
        return mouseX >= getTargetOpacitySliderX() - 2.0f
                && mouseX <= getTargetOpacitySliderX() + getTargetOpacitySliderWidth() + 2.0f
                && mouseY >= getTargetOpacitySliderY() - 4.0f
                && mouseY <= getTargetOpacitySliderY() + 7.0f;
    }

    private void updateTargetOpacityFromMouse(float mouseX) {
        float value = (mouseX - getTargetOpacitySliderX()) / getTargetOpacitySliderWidth();
        targetBackgroundOpacity.setValue(MathHelper.clamp(value, 0.05f, 1.0f));
    }

    private float getTargetOpacitySliderX() {
        return getTargetModeMenuX() + 3.5f;
    }

    private float getTargetOpacitySliderY() {
        return targetDrag.getY() + 92.0f;
    }

    private float getTargetOpacitySliderWidth() {
        return TARGET_MODE_MENU_WIDTH - 9.0f;
    }

    private boolean isPotionsOpacitySliderHovered(float mouseX, float mouseY) {
        float sliderX = getPotionsOpacitySliderX();
        float sliderY = getPotionsOpacitySliderY();
        return mouseX >= sliderX - 2.0f && mouseX <= sliderX + getPotionsOpacitySliderWidth() + 2.0f
                && mouseY >= sliderY - 4.0f && mouseY <= sliderY + 7.0f;
    }

    private void updatePotionsOpacityFromMouse(float mouseX) {
        float value = (mouseX - getPotionsOpacitySliderX()) / getPotionsOpacitySliderWidth();
        potionsBackgroundOpacity.setValue(MathHelper.clamp(value, 0.05f, 1.0f));
    }

    private float getPotionsOpacitySliderX() {
        return getPotionsModeMenuX() + 3.5f;
    }

    private float getPotionsOpacitySliderY() {
        return getPotionsModeMenuY() + 89.0f;
    }

    private float getPotionsOpacitySliderWidth() {
        return POTIONS_MODE_MENU_WIDTH - 9.0f;
    }

    private boolean isHotkeysOpacitySliderHovered(float mouseX, float mouseY) {
        float sliderX = getHotkeysOpacitySliderX();
        float sliderY = getHotkeysOpacitySliderY();
        return mouseX >= sliderX - 2.0f && mouseX <= sliderX + getHotkeysOpacitySliderWidth() + 2.0f
                && mouseY >= sliderY - 4.0f && mouseY <= sliderY + 7.0f;
    }

    private void updateHotkeysOpacityFromMouse(float mouseX) {
        float sliderX = getHotkeysOpacitySliderX();
        float value = (mouseX - sliderX) / getHotkeysOpacitySliderWidth();
        hotkeysBackgroundOpacity.setValue(MathHelper.clamp(value, 0.05f, 1.0f));
    }

    private float getHotkeysModeMenuX() {
        return hotkeysDrag.getX() + hotkeysDrag.getWidth() + 3.0f;
    }

    private float getHotkeysModeMenuY() {
        return hotkeysDrag.getY();
    }

    private float getHotkeysModeMenuHeight() {
        if (hotkeysModeSetting.is("Hatred")) {
            return HOTKEYS_MODE_MENU_HATRED_HEIGHT;
        }
        if (getHotkeysMode() == 3 || getHotkeysMode() == 4) {
            return HOTKEYS_MODE_MENU_OLD_HEIGHT;
        }
        return getHotkeysMode() == 2 ? HOTKEYS_MODE_MENU_HEIGHT + 13.0f : HOTKEYS_MODE_MENU_HEIGHT;
    }

    private boolean isHotkeysHatredRoundingSliderHovered(float mouseX, float mouseY) {
        float sliderX = getHotkeysHatredRoundingSliderX();
        float sliderY = getHotkeysHatredRoundingSliderY();
        return mouseX >= sliderX - 2.0f && mouseX <= sliderX + getHotkeysHatredRoundingSliderWidth() + 2.0f
                && mouseY >= sliderY - 4.0f && mouseY <= sliderY + 7.0f;
    }

    private void updateHotkeysHatredRoundingFromMouse(float mouseX) {
        float percent = MathHelper.clamp((mouseX - getHotkeysHatredRoundingSliderX()) / getHotkeysHatredRoundingSliderWidth(), 0.0f, 1.0f);
        float value = Math.round(percent * 15.0f * 2.0f) / 2.0f;
        hotkeysHatredRounding.setValue(value);
    }

    private float getHotkeysHatredRoundingSliderX() {
        return getHotkeysOpacitySliderX();
    }

    private float getHotkeysHatredRoundingSliderY() {
        return getHotkeysModeMenuY() + 64.0f;
    }

    private float getHotkeysHatredRoundingSliderWidth() {
        return getHotkeysOpacitySliderWidth();
    }

    private boolean isHotkeysHatredOpacitySliderHovered(float mouseX, float mouseY) {
        float sliderX = getHotkeysHatredOpacitySliderX();
        float sliderY = getHotkeysHatredOpacitySliderY();
        return mouseX >= sliderX - 2.0f && mouseX <= sliderX + getHotkeysHatredOpacitySliderWidth() + 2.0f
                && mouseY >= sliderY - 4.0f && mouseY <= sliderY + 7.0f;
    }

    private void updateHotkeysHatredOpacityFromMouse(float mouseX) {
        float percent = MathHelper.clamp((mouseX - getHotkeysHatredOpacitySliderX()) / getHotkeysHatredOpacitySliderWidth(), 0.0f, 1.0f);
        float value = Math.round(percent * 100.0f) / 100.0f;
        hotkeysHatredOpacity.setValue(value);
    }

    private float getHotkeysHatredOpacitySliderX() {
        return getHotkeysOpacitySliderX();
    }

    private float getHotkeysHatredOpacitySliderY() {
        return getHotkeysModeMenuY() + 84.0f;
    }

    private float getHotkeysHatredOpacitySliderWidth() {
        return getHotkeysOpacitySliderWidth();
    }

    private float getHotkeysOpacitySliderX() {
        return getHotkeysModeMenuX() + 3.5f;
    }

    private float getHotkeysOpacitySliderY() {
        return getHotkeysModeMenuY() + (getHotkeysMode() == 2 ? 79.0f : 66.0f);
    }

    private float getHotkeysOpacitySliderWidth() {
        return HOTKEYS_MODE_MENU_WIDTH - 9.0f;
    }

    private boolean isHovered(Draggable draggable, float mouseX, float mouseY) {
        return mouseX >= draggable.getX() && mouseX <= draggable.getX() + draggable.getWidth()
                && mouseY >= draggable.getY() && mouseY <= draggable.getY() + draggable.getHeight();
    }

    private int getHotkeysMode() {
        return switch (hotkeysModeSetting.getValue()) {
            case "Hatred" -> 0;
            case "Modern", "2-Modern", "Mode 2" -> 2;
            case "Old", "3-Old", "Mode 3" -> 3;
            case "Celka" -> 4;
            default -> 1;
        };
    }

    private void drawOldTargetEntity(float x, float y, float scale, LivingEntity entity) {
        net.minecraft.client.util.math.MatrixStack matrices = new net.minecraft.client.util.math.MatrixStack();
        matrices.push();
        matrices.translate(x, y, 50.0);
        matrices.scale(-scale, scale, scale);
        matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotationDegrees(180.0f));
        matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Y.rotationDegrees(25.0f));

        float bodyYaw = entity.bodyYaw;
        float prevBodyYaw = entity.prevBodyYaw;
        float headYaw = entity.headYaw;
        float prevHeadYaw = entity.prevHeadYaw;
        float yaw = entity.getYaw();
        float prevYaw = entity.prevYaw;
        float pitch = entity.getPitch();
        float prevPitch = entity.prevPitch;
        entity.bodyYaw = 0;
        entity.prevBodyYaw = 0;
        entity.headYaw = 0;
        entity.prevHeadYaw = 0;
        entity.setYaw(0);
        entity.prevYaw = 0;
        entity.setPitch(0);
        entity.prevPitch = 0;

        net.minecraft.client.render.DiffuseLighting.disableGuiDepthLighting();
        net.minecraft.client.render.VertexConsumerProvider.Immediate consumers =
                mc.getBufferBuilders().getEntityVertexConsumers();
        float tickDelta = mc.getRenderTickCounter().getTickDelta(true);
        mc.getEntityRenderDispatcher().render(entity, 0, 0, 0, tickDelta, matrices, consumers, 0x00F000F0);
        consumers.draw();
        net.minecraft.client.render.DiffuseLighting.enableGuiDepthLighting();

        entity.bodyYaw = bodyYaw;
        entity.prevBodyYaw = prevBodyYaw;
        entity.headYaw = headYaw;
        entity.prevHeadYaw = prevHeadYaw;
        entity.setYaw(yaw);
        entity.prevYaw = prevYaw;
        entity.setPitch(pitch);
        entity.prevPitch = prevPitch;
        matrices.pop();
    }

    private void drawCelestialPanel(float x, float y, float width, float height, float headerHeight, int alpha, float glowAlpha) {
        int themeOne = ColorProvider.getThemeColor();
        int themeTwo = ColorProvider.getThemeColorTwo();
        int[] orbital = ColorProvider.getOrbitalRect(themeOne, themeTwo, 300.0, alpha);
        int[] glow = ColorProvider.getOrbitalRect(themeOne, themeTwo, 300.0, (int) (110.0f * glowAlpha));

        drawCelestialGlow(IRenderer.DEFAULT_MATRIX, x, y, width, height, 4.0f, glowAlpha);
        DrawUtil.drawRound(x - 0.5f, y - 0.5f, width + 1.0f, height + 1.0f, 4.0f,
                glow[0], glow[1], glow[2], glow[3]);
        DrawUtil.drawRound(x, y, width, height, 4.0f, ColorProvider.rgba(14, 10, 6, alpha));
        Builder.rectangle()
                .size(new SizeState(width + 0.5f, headerHeight))
                .radius(new QuadRadiusState(4.0f, 0.0f, 0.0f, 4.0f))
                .color(new QuadColorState(orbital[0], orbital[1], orbital[2], orbital[3]))
                .build()
                .render(IRenderer.DEFAULT_MATRIX, x, y);
    }

    private void drawCelestialGlow(Matrix4f matrix, float x, float y, float width, float height, float radius, float alpha) {
        int[] color = ColorProvider.getOrbitalRect(ColorProvider.getThemeColor(), ColorProvider.getThemeColorTwo(),
                300.0, (int) (110.0f * alpha));
        float glow = 7.0f;
        Builder.glow()
                .size(new SizeState(width + glow * 2.0f - 6.0f, height + glow * 2.0f - 6.0f))
                .radius(new QuadRadiusState(radius))
                .color(new QuadColorState(color[0], color[1], color[2], color[3]))
                .glowRadius(glow)
                .softness(0.0f)
                .intensity(2.0f)
                .additive(true)
                .build()
                .render(matrix, x - glow + 3.0f, y - glow + 3.0f, 0);
    }

    private void drawPanel(float x, float y, float width, float height, float radius) {
        DrawUtil.drawRoundBlur(x - 0.5f, y - 0.5f, width + 1.0f, height + 1.0f, radius, ColorProvider.rgba(0, 0, 0, 65), 10.0f);
        DrawUtil.drawRound(
                x,
                y,
                width,
                height,
                radius,
                ColorProvider.rgba(12, 14, 19, 210),
                ColorProvider.rgba(18, 20, 27, 196)
        );
    }

    private void drawInterfaceStylePanel(float x, float y, float width, float height, float radius, int alpha) {
        DrawUtil.drawRoundBlur(x, y, width, height, radius, ColorProvider.rgba(200, 200, 200, alpha), 12.0f);
        DrawUtil.drawRound(x, y, width, height, radius, ColorProvider.rgba(25, 25, 25, alpha * 0.5f));
    }

    private void drawHotkeysPanel(float x, float y, float width, float height, float radius) {
        drawHotkeysPanel(x, y, width, height, radius, 255);
    }

    private void drawHotkeysPanel(float x, float y, float width, float height, float radius, int alpha) {
        if (hotkeysBackgroundBlur.getValue()) {
            DrawUtil.drawRoundBlur(x, y, width, height, radius, ColorProvider.rgba(200, 200, 200, alpha), 12.0f);
        }
        DrawUtil.drawRound(x, y, width, height, radius, ColorProvider.rgba(25, 25, 25, alpha * hotkeysBackgroundOpacity.getValue()));
    }

    private void drawPotionsPanel(float x, float y, float width, float height, float radius, int alpha) {
        if (potionsBackgroundBlur.getValue()) {
            DrawUtil.drawRoundBlur(x, y, width, height, radius, ColorProvider.rgba(200, 200, 200, alpha), 12.0f);
        }
        DrawUtil.drawRound(x, y, width, height, radius, ColorProvider.rgba(25, 25, 25, alpha * potionsBackgroundOpacity.getValue()));
    }

    private int colorLerp(int start, int end, float speed, float offset) {
        long time = System.currentTimeMillis();
        double phase = time * (speed / 1000.0) + offset;
        float progress = (float) (Math.sin(phase) * 0.5 + 0.5);

        int startRed = (start >> 16) & 0xFF;
        int startGreen = (start >> 8) & 0xFF;
        int startBlue = start & 0xFF;
        int endRed = (end >> 16) & 0xFF;
        int endGreen = (end >> 8) & 0xFF;
        int endBlue = end & 0xFF;

        int red = (int) (startRed * (1.0f - progress) + endRed * progress);
        int green = (int) (startGreen * (1.0f - progress) + endGreen * progress);
        int blue = (int) (startBlue * (1.0f - progress) + endBlue * progress);

        return (0xFF << 24) | (red << 16) | (green << 8) | blue;
    }

    public static Interface getInstance() {
        return INSTANCE;
    }
}
