package evil.hatred.client.ui.interface2;

import evil.hatred.api.utils.clickgui.render.providers.ColorProvider;
import evil.hatred.client.modules.impl.other.ServerHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class Interface2ServerHelper {
    private static final Interface2ServerHelper INSTANCE = new Interface2ServerHelper();

    private static final float HUD_SCALE = 1.05F;
    private static final float HEIGHT = 14.0F * HUD_SCALE;
    private static final float FONT_SIZE = 6.3F * HUD_SCALE;
    private static final float ICON_SIZE = 10.0F * HUD_SCALE;
    private static final float PADDING = 3.5F * HUD_SCALE;
    private static final float ICON_GAP = 2.5F * HUD_SCALE;
    private static final float ITEM_GAP = 6.0F * HUD_SCALE;
    private static final float CORNER_RADIUS = 5.5F * HUD_SCALE;
    private static final float SHADOW_SPREAD = 6.0F * HUD_SCALE;
    private static final int SHADOW_COLOR = 0x800A0A0D;
    private static final int BACKGROUND_COLOR = 0xE80A0A0D;

    private static final Identifier FONT_TEXTURE = Identifier.of("modid", "fonts/msdf/inter/font.png");
    private static final Identifier FONT_DATA = Identifier.of("modid", "fonts/msdf/inter/font.json");

    private Interface2Font font;
    private float animatedWidth = 0.0F;
    private float animatedHeight = HEIGHT;
    private long lastFrameNanos = System.nanoTime();

    private Interface2ServerHelper() {
    }

    public static Interface2ServerHelper getInstance() {
        return INSTANCE;
    }

    public float getWidth() {
        return Math.max(animatedWidth, 40.0F);
    }

    public float getHeight() {
        return HEIGHT;
    }

    private void ensureFont() {
        font = Interface2Fonts.text();
    }

    public void render(DrawContext context, float x, float y) {
        ensureFont();
        if (font == null) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        float delta = frameDelta();
        List<DisplayItem> displayItems = getDisplayItems(mc);

        float targetWidth = calculateTargetWidth(displayItems);
        animatedWidth = animate(animatedWidth, targetWidth, 16.0F, delta);

        if (animatedWidth < 2.0F && displayItems.isEmpty()) {
            return;
        }

        float renderWidth = Math.max(animatedWidth, targetWidth);
        if (renderWidth < 10.0F) return;

        int accent = ColorProvider.getColorClient();
        if (accent == 0) {
            accent = 0xFFE97AF8;
        }

        float radius = Interface2Render.getRounding(CORNER_RADIUS);
        Interface2Render.softShadow(context, x, y, renderWidth, HEIGHT, radius, SHADOW_SPREAD, SHADOW_COLOR);
        Interface2Render.background(context, x, y, renderWidth, HEIGHT, radius, BACKGROUND_COLOR);

        float centerY = y + HEIGHT * 0.5F;
        float itemX = x + PADDING;

        for (DisplayItem item : displayItems) {
            ItemStack stack = new ItemStack(item.item);

            // Draw item icon centered vertically
            float scale = ICON_SIZE / 16.0F;
            context.getMatrices().push();
            context.getMatrices().translate(itemX + ICON_SIZE * 0.5F, centerY, 0.0F);
            context.getMatrices().scale(scale, scale, 1.0F);
            context.getMatrices().translate(-8.0F, -8.0F, 0.0F);
            context.drawItem(stack, 0, 0);
            context.getMatrices().pop();

            // Draw label
            float textX = itemX + ICON_SIZE + ICON_GAP;
            float baseline = font.centeredBaseline(item.label, FONT_SIZE, centerY);
            font.draw(context, item.label, textX, baseline, FONT_SIZE, item.color, 0.0F, 0.025F);

            itemX += item.width + ITEM_GAP;
        }

        Interface2Font.flushPending();
    }

    private List<DisplayItem> getDisplayItems(MinecraftClient mc) {
        List<DisplayItem> list = new ArrayList<>();
        ServerHelper helper = ServerHelper.getInstance();
        List<ServerHelper.HudItem> hudItems = helper.hudItems();

        int accent = ColorProvider.getColorClient();
        if (accent == 0) {
            accent = 0xFFE97AF8;
        }

        List<ServerHelper.HudItem> activeBinds = new ArrayList<>();
        for (ServerHelper.HudItem h : hudItems) {
            if (h.key() > 0) {
                activeBinds.add(h);
            }
        }

        if (activeBinds.isEmpty() && mc.currentScreen instanceof ChatScreen) {
            // Preview in chat when no keys are configured
            addPreviewItem(list, new ServerHelper.HudItem("Trap", Items.NETHERITE_SCRAP, -1), "KEY", 0xFFD3D3D8);
            addPreviewItem(list, new ServerHelper.HudItem("Snowball", Items.SNOWBALL, -1), "KEY", 0xFFD3D3D8);
            addPreviewItem(list, new ServerHelper.HudItem("Plast", Items.DRIED_KELP, -1), "KEY", 0xFFD3D3D8);
            return list;
        }

        for (ServerHelper.HudItem item : activeBinds) {
            int remainingTicks = ServerHelper.remainingCooldownTicks(mc, item.item(), item.name());
            boolean onCooldown = remainingTicks > 0;
            boolean inInventory = helper.hasInventoryItem(item.item());

            String label;
            int color;
            if (onCooldown) {
                label = String.format(Locale.ROOT, "%.1fs", remainingTicks / 20.0F);
                color = accent;
            } else {
                label = Interface2Keybinds.keyName(item.key());
                color = inInventory ? 0xFFD3D3D8 : 0xFF7A7A82;
            }

            float textWidth = font != null ? font.width(label, FONT_SIZE) : 10.0F;
            float totalItemWidth = ICON_SIZE + ICON_GAP + textWidth;
            list.add(new DisplayItem(item.item(), label, color, totalItemWidth));
        }

        return list;
    }

    private void addPreviewItem(List<DisplayItem> list, ServerHelper.HudItem item, String label, int color) {
        float textWidth = font != null ? font.width(label, FONT_SIZE) : 10.0F;
        float totalItemWidth = ICON_SIZE + ICON_GAP + textWidth;
        list.add(new DisplayItem(item.item(), label, color, totalItemWidth));
    }

    private float calculateTargetWidth(List<DisplayItem> items) {
        if (items.isEmpty()) return 0.0F;
        float width = PADDING * 2.0F;
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) width += ITEM_GAP;
            width += items.get(i).width;
        }
        return width;
    }

    private float frameDelta() {
        long now = System.nanoTime();
        float delta = Math.min(0.05F, Math.max(0.0F, (now - lastFrameNanos) / 1_000_000_000.0F));
        lastFrameNanos = now;
        return delta;
    }

    private static float animate(float current, float target, float speed, float delta) {
        float result = current + (target - current) * (1.0F - (float) Math.exp(-speed * delta));
        return Math.abs(result - target) < 0.001F ? target : result;
    }

    private record DisplayItem(net.minecraft.item.Item item, String label, int color, float width) {}
}
