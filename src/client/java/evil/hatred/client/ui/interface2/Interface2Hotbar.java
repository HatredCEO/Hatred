package evil.hatred.client.ui.interface2;

import com.mojang.blaze3d.systems.RenderSystem;
import evil.hatred.api.utils.clickgui.render.builders.Builder;
import evil.hatred.api.utils.clickgui.render.builders.states.QuadColorState;
import evil.hatred.api.utils.clickgui.render.builders.states.QuadRadiusState;
import evil.hatred.api.utils.clickgui.render.builders.states.SizeState;
import evil.hatred.api.utils.clickgui.render.providers.ColorProvider;
import evil.hatred.api.utils.draggable.Draggable;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.math.MathHelper;

public final class Interface2Hotbar {
    private static final Interface2Hotbar INSTANCE = new Interface2Hotbar();

    public static final float HOTBAR_WIDTH = 182.0f;
    public static final float HOTBAR_HEIGHT = 22.0f;
    public static final float SLOT_SIZE = 20.0f;
    private static final float ITEM_Z = 150.0f;
    private static final float OVERLAY_Z = 350.0f;
    private static final int PANEL_COLOR = 0xD00A0A0D;
    private static final int SHADOW_COLOR = 0x800A0A0D;

    private float animatedSelectedX = Float.NaN;
    private long lastFrameNanos = System.nanoTime();
    private boolean customPlaced;
    private int lastScreenWidth;
    private int lastScreenHeight;

    private Interface2Hotbar() {
    }

    public static Interface2Hotbar getInstance() {
        return INSTANCE;
    }

    public float getWidth() {
        return HOTBAR_WIDTH;
    }

    public float getHeight() {
        return HOTBAR_HEIGHT;
    }

    public void render(DrawContext context, Draggable draggable) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.getWindow() == null || mc.options.hudHidden) {
            return;
        }

        float delta = frameDelta();
        MatrixStack matrices = context.getMatrices();
        int sw = mc.getWindow().getScaledWidth();
        int sh = mc.getWindow().getScaledHeight();

        float defaultX = (sw - HOTBAR_WIDTH) * 0.5f;
        float defaultY = sh - HOTBAR_HEIGHT;

        if (draggable != null) {
            draggable.setWidth(HOTBAR_WIDTH);
            draggable.setHeight(HOTBAR_HEIGHT);

            if (draggable.getX() < 0.0f || draggable.getY() < 0.0f) {
                draggable.setX(defaultX);
                draggable.setY(defaultY);
            } else if (!customPlaced) {
                if (sw != lastScreenWidth || sh != lastScreenHeight) {
                    draggable.setX(defaultX);
                    draggable.setY(defaultY);
                }
            }
        }

        lastScreenWidth = sw;
        lastScreenHeight = sh;

        float x = draggable != null ? draggable.getX() : defaultX;
        float y = draggable != null ? draggable.getY() : defaultY;
        int selectedSlot = MathHelper.clamp(mc.player.getInventory().selectedSlot, 0, 8);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();

        // 182x22 panel matching exact vanilla Minecraft hotbar dimensions
        float radius = Interface2Render.getRounding(4.5f);
        Interface2Render.softShadow(context, x, y, HOTBAR_WIDTH, HOTBAR_HEIGHT, radius, 5.0f, SHADOW_COLOR);
        Interface2Render.background(context, x, y, HOTBAR_WIDTH, HOTBAR_HEIGHT, radius, PANEL_COLOR);

        // Selected slot animated highlight: a rounded square matching the user's Rounding setting
        drawSelectedSlot(context, x, y, selectedSlot, delta);

        // Draw items in each slot
        for (int slot = 0; slot < 9; slot++) {
            float slotX = x + 1.0f + slot * SLOT_SIZE;
            float slotY = y + 1.0f;
            drawSlot(context, matrices, slotX, slotY, mc.player.getInventory().getStack(slot));
        }

        // Draw offhand slot if holding an item
        drawOffhandSlot(context, matrices, x, y);

        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
    }

    private void drawSelectedSlot(DrawContext context, float panelX, float panelY, int selectedSlot, float delta) {
        float targetSelectedX = panelX + 1.0f + selectedSlot * SLOT_SIZE;
        if (Float.isNaN(animatedSelectedX) || Math.abs(animatedSelectedX - targetSelectedX) > 300.0f) {
            animatedSelectedX = targetSelectedX;
        } else {
            float factor = 1.0F - (float) Math.exp(-22.0F * delta);
            animatedSelectedX += (targetSelectedX - animatedSelectedX) * factor;
        }

        // Full slot-sized highlight with 1px margin around slot (20x20 matching SLOT_SIZE, slightly larger so 16x16 item fits with 2px padding on all sides)
        float selX = animatedSelectedX;
        float selY = panelY + 1.0f;
        float selSize = SLOT_SIZE; // 20x20
        float selRadius = Math.min(Interface2Render.getRounding(4.0f), selSize * 0.5f);

        int accent = ColorProvider.getColorClient();
        if (accent == 0) {
            accent = ColorProvider.getThemeColor();
        }
        if (accent == 0) {
            accent = 0xFFE97AF8;
        }

        // Full rounded square filled with the exact same accent color
        int slotColor = ColorProvider.setAlpha(accent, 225);
        Builder.rectangle()
                .size(new SizeState(selSize, selSize))
                .radius(new QuadRadiusState(selRadius))
                .color(new QuadColorState(slotColor, slotColor, slotColor, slotColor))
                .smoothness(1.0f)
                .build()
                .render(context.getMatrices().peek().getPositionMatrix(), selX, selY, 0);
    }

    private static void drawOffhandSlot(DrawContext context, MatrixStack matrices, float panelX, float panelY) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ItemStack offhand = mc.player.getOffHandStack();
        if (offhand.isEmpty()) {
            return;
        }

        float offhandSize = HOTBAR_HEIGHT; // 22x22 matching hotbar height
        float offhandX = mc.player.getMainArm() == Arm.RIGHT
                ? panelX - offhandSize - 4.0f
                : panelX + HOTBAR_WIDTH + 4.0f;
        float offhandY = panelY;
        float radius = Interface2Render.getRounding(4.5f);

        Interface2Render.softShadow(context, offhandX, offhandY, offhandSize, offhandSize, radius, 4.0f, SHADOW_COLOR);
        Interface2Render.background(context, offhandX, offhandY, offhandSize, offhandSize, radius, PANEL_COLOR);

        drawSlot(context, matrices, offhandX + 1.0f, offhandY + 1.0f, offhand);
    }

    private static void drawSlot(DrawContext context, MatrixStack matrices, float x, float y, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }

        int itemX = Math.round(x + (SLOT_SIZE - 16.0f) * 0.5f);
        int itemY = Math.round(y + (SLOT_SIZE - 16.0f) * 0.5f);
        drawItem(context, matrices, stack, itemX, itemY);
        drawItemOverlay(context, matrices, stack, itemX, itemY);
    }

    private static void drawItem(DrawContext context, MatrixStack matrices, ItemStack stack, int x, int y) {
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);

        matrices.push();
        matrices.translate(x, y, ITEM_Z);
        context.drawItem(stack, 0, 0);
        matrices.pop();

        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
    }

    private static void drawItemOverlay(DrawContext context, MatrixStack matrices, ItemStack stack, int x, int y) {
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);

        matrices.push();
        matrices.translate(0.0f, 0.0f, OVERLAY_Z);
        context.drawStackOverlay(MinecraftClient.getInstance().textRenderer, stack, x, y);
        matrices.pop();

        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
    }

    public void markCustomPlaced() {
        this.customPlaced = true;
    }

    private float frameDelta() {
        long now = System.nanoTime();
        float delta = Math.min(0.05F, Math.max(0.0F, (now - lastFrameNanos) / 1_000_000_000.0F));
        lastFrameNanos = now;
        return delta;
    }
}
