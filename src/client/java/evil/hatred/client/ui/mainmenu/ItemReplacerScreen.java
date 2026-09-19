package evil.hatred.client.ui.mainmenu;

import evil.hatred.api.utils.clickgui.render.providers.ColorProvider;
import evil.hatred.api.utils.clickgui.render.renderers.DrawUtil;
import evil.hatred.client.modules.impl.render.ItemReplacer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class ItemReplacerScreen extends Screen {
    private static final float PANEL_WIDTH = 620.0f;
    private static final float PANEL_HEIGHT = 338.0f;
    private static final float HEADER_HEIGHT = 30.0f;
    private static final float GAP = 7.0f;
    private static final float ROW_HEIGHT = 24.0f;
    private static final float MODEL_ROW_HEIGHT = 17.0f;
    private static final float TEXT_SCALE = 0.88f;
    private static final float GLASS_BLUR = 20.0f;

    private final Screen parent;
    private final ItemReplacer replacer = ItemReplacer.getInstance();
    private final List<ItemEntry> items = new ArrayList<>();
    private String itemSearch = "";
    private String modelSearch = "";
    private Focus focus = Focus.NONE;
    private int itemScroll;
    private int modelScroll;

    public ItemReplacerScreen(Screen parent) {
        super(Text.literal("Item Replacer"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        items.clear();
        Registries.ITEM.stream()
                .filter(item -> item != Items.AIR)
                .map(item -> new ItemEntry(item, Registries.ITEM.getId(item), item.getName().getString()))
                .sorted(Comparator.comparing(entry -> entry.id.toString()))
                .forEach(items::add);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        drawBackground(context);

        Layout layout = layout();
        DrawUtil.drawRoundBlur(layout.x - 4.0f, layout.y - 4.0f,
                layout.width + 8.0f, layout.height + 8.0f, 8.0f, 0xFFFFFFFF, GLASS_BLUR);
        DrawUtil.drawRound(layout.x - 4.0f, layout.y - 4.0f,
                layout.width + 8.0f, layout.height + 8.0f, 8.0f, rgba(47, 54, 62, 76));

        header(context, layout, mouseX, mouseY);
        panel(layout.itemX, layout.bodyY, layout.itemWidth, layout.bodyHeight);
        panel(layout.modelX, layout.bodyY, layout.modelWidth, layout.bodyHeight);
        renderItemList(context, layout, mouseX, mouseY);
        renderModelList(context, layout, mouseX, mouseY);
        renderPreview(context, layout);
    }

    private void header(DrawContext context, Layout layout, int mouseX, int mouseY) {
        field(context, layout.itemX, layout.y, layout.itemWidth, HEADER_HEIGHT,
                itemSearch, "Search item", focus == Focus.ITEM_SEARCH,
                inside(mouseX, mouseY, layout.itemX, layout.y, layout.itemWidth, HEADER_HEIGHT));
        field(context, layout.modelX, layout.y, layout.modelWidth - 33.0f, HEADER_HEIGHT,
                modelSearch, "Search model", focus == Focus.MODEL_SEARCH,
                inside(mouseX, mouseY, layout.modelX, layout.y, layout.modelWidth - 33.0f, HEADER_HEIGHT));

        float closeX = layout.modelX + layout.modelWidth - 26.0f;
        boolean hovered = inside(mouseX, mouseY, closeX, layout.y, 26.0f, HEADER_HEIGHT);
        DrawUtil.drawRoundBlur(closeX, layout.y, 26.0f, HEADER_HEIGHT, 6.0f, 0xFFFFFFFF, GLASS_BLUR);
        DrawUtil.drawRound(closeX, layout.y, 26.0f, HEADER_HEIGHT, 6.0f,
                hovered ? rgba(117, 28, 42, 178) : rgba(25, 29, 34, 145));
        float closeSize = 8.5f;
        text(context, "X", closeX + (26.0f - textWidth("X", closeSize)) * 0.5f,
                centeredTextY(layout.y, HEADER_HEIGHT, closeSize), closeSize,
                hovered ? Color.WHITE : new Color(224, 228, 232));
    }

    private void renderItemList(DrawContext context, Layout layout, int mouseX, int mouseY) {
        List<ItemEntry> visible = filteredItems();
        int visibleRows = Math.max(1, (int) (layout.itemListHeight / ROW_HEIGHT));
        itemScroll = clamp(itemScroll, 0, Math.max(0, visible.size() - visibleRows));

        text(context, "Item", layout.itemX + 8.0f, layout.bodyY + 7.0f, 7.2f, Color.WHITE);
        String selectedSummary = selectedItemsSummary();
        text(context, selectedSummary,
                layout.itemX + layout.itemWidth - textWidth(selectedSummary, 5.8f) - 8.0f,
                layout.bodyY + 7.8f,
                5.8f,
                new Color(165, 174, 184));

        float listY = layout.bodyY + 24.0f;
        context.enableScissor(Math.round(layout.itemX), Math.round(listY),
                Math.round(layout.itemX + layout.itemWidth), Math.round(listY + layout.itemListHeight));
        for (int index = itemScroll; index < Math.min(visible.size(), itemScroll + visibleRows); index++) {
            float y = listY + (index - itemScroll) * ROW_HEIGHT;
            renderItemRow(context, visible.get(index), layout.itemX + 4.0f, y,
                    layout.itemWidth - 8.0f, mouseX, mouseY);
        }
        context.disableScissor();

        if (visible.isEmpty()) {
            String empty = "No items found";
            text(context, empty,
                    layout.itemX + (layout.itemWidth - textWidth(empty, 7.0f)) * 0.5f,
                    listY + 18.0f,
                    7.0f,
                    new Color(160, 174, 184));
        }
    }

    private void renderItemRow(
            DrawContext context,
            ItemEntry entry,
            float x,
            float y,
            float width,
            int mouseX,
            int mouseY
    ) {
        boolean selected = replacer.hasTargetItem(entry.id.toString());
        boolean hovered = inside(mouseX, mouseY, x, y, width, ROW_HEIGHT - 2.0f);
        int fill = selected ? rgba(60, 68, 76, 210) : rgba(18, 22, 27, hovered ? 190 : 138);
        DrawUtil.drawRound(x, y, width, ROW_HEIGHT - 2.0f, 3.5f, fill);
        drawItem(context, new ItemStack(entry.item), x + 4.0f, y + 3.0f, 0.92f);

        String name = trim(entry.name, width - 56.0f, 6.7f);
        text(context, name, x + 24.0f, y + 4.3f, 6.7f, new Color(232, 235, 238));
        String id = trim(entry.id.toString(), width - 56.0f, 5.2f);
        text(context, id, x + 24.0f, y + 13.1f, 5.2f, new Color(142, 152, 164));
    }

    private void renderModelList(DrawContext context, Layout layout, int mouseX, int mouseY) {
        List<String> visible = filteredModels();
        int visibleRows = Math.max(1, (int) (layout.modelListHeight / MODEL_ROW_HEIGHT));
        modelScroll = clamp(modelScroll, 0, Math.max(0, visible.size() - visibleRows));

        text(context, "Custom Asset", layout.modelX + 8.0f, layout.bodyY + 7.0f, 7.2f, Color.WHITE);
        float listY = layout.bodyY + 24.0f;
        context.enableScissor(Math.round(layout.modelX), Math.round(listY),
                Math.round(layout.modelX + layout.modelWidth), Math.round(listY + layout.modelListHeight));
        for (int index = modelScroll; index < Math.min(visible.size(), modelScroll + visibleRows); index++) {
            float y = listY + (index - modelScroll) * MODEL_ROW_HEIGHT;
            renderModelRow(context, visible.get(index), layout.modelX + 4.0f, y,
                    layout.modelWidth - 8.0f, mouseX, mouseY);
        }
        context.disableScissor();
    }

    private void renderModelRow(
            DrawContext context,
            String model,
            float x,
            float y,
            float width,
            int mouseX,
            int mouseY
    ) {
        boolean selected = model.equals(replacer.getSelectedModel());
        boolean hovered = inside(mouseX, mouseY, x, y, width, MODEL_ROW_HEIGHT - 2.0f);
        int fill = selected ? rgba(112, 37, 49, 218) : rgba(18, 22, 27, hovered ? 190 : 138);
        DrawUtil.drawRound(x, y, width, MODEL_ROW_HEIGHT - 2.0f, 3.0f, fill);
        DrawUtil.drawRound(x + 5.0f, y + 5.2f, 4.0f, 4.0f, 2.0f,
                selected ? ColorProvider.getColorButton() : rgba(117, 128, 142, 170));
        String shown = trim(model, width - 18.0f, 6.2f);
        text(context, shown, x + 14.0f, y + 4.3f, 6.2f, new Color(232, 235, 238));
    }

    private void renderPreview(DrawContext context, Layout layout) {
        ItemEntry selected = selectedItem();
        if (selected == null) {
            return;
        }

        float y = layout.bodyY + layout.bodyHeight - 58.0f;
        DrawUtil.drawRoundBlur(layout.modelX + 4.0f, y, layout.modelWidth - 8.0f, 52.0f,
                4.0f, 0xFFFFFFFF, GLASS_BLUR);
        DrawUtil.drawRound(layout.modelX + 4.0f, y, layout.modelWidth - 8.0f, 52.0f,
                4.0f, rgba(18, 22, 27, 150));
        text(context, "Preview", layout.modelX + 12.0f, y + 7.0f, 6.6f, Color.WHITE);
        text(context, trim(replacer.getSelectedModel(), layout.modelWidth - 66.0f, 5.6f),
                layout.modelX + 12.0f, y + 18.0f, 5.6f, new Color(160, 171, 184));
        drawItem(context, replacer.createPreviewStack(selected.item, replacer.getSelectedModel()),
                layout.modelX + layout.modelWidth - 42.0f, y + 14.0f, 1.55f);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return super.mouseClicked(mouseX, mouseY, button);
        }

        Layout layout = layout();
        if (inside(mouseX, mouseY, layout.itemX, layout.y, layout.itemWidth, HEADER_HEIGHT)) {
            focus = Focus.ITEM_SEARCH;
            return true;
        }
        if (inside(mouseX, mouseY, layout.modelX, layout.y, layout.modelWidth - 33.0f, HEADER_HEIGHT)) {
            focus = Focus.MODEL_SEARCH;
            return true;
        }
        if (inside(mouseX, mouseY, layout.modelX + layout.modelWidth - 26.0f, layout.y, 26.0f, HEADER_HEIGHT)) {
            close();
            return true;
        }

        focus = Focus.NONE;
        float itemListY = layout.bodyY + 24.0f;
        if (inside(mouseX, mouseY, layout.itemX, itemListY, layout.itemWidth, layout.itemListHeight)) {
            int index = itemScroll + (int) ((mouseY - itemListY) / ROW_HEIGHT);
            List<ItemEntry> visible = filteredItems();
            if (index >= 0 && index < visible.size()) {
                replacer.toggleTargetItemId(visible.get(index).id.toString());
                return true;
            }
        }

        float modelListY = layout.bodyY + 24.0f;
        if (inside(mouseX, mouseY, layout.modelX, modelListY, layout.modelWidth, layout.modelListHeight)) {
            int index = modelScroll + (int) ((mouseY - modelListY) / MODEL_ROW_HEIGHT);
            List<String> visible = filteredModels();
            if (index >= 0 && index < visible.size()) {
                replacer.setSelectedModel(visible.get(index));
                return true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        Layout layout = layout();
        if (verticalAmount == 0.0) {
            return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        }
        float listY = layout.bodyY + 24.0f;
        if (inside(mouseX, mouseY, layout.itemX, listY, layout.itemWidth, layout.itemListHeight)) {
            itemScroll = clamp(itemScroll - (int) Math.signum(verticalAmount) * 3,
                    0,
                    Math.max(0, filteredItems().size() - 1));
            return true;
        }
        if (inside(mouseX, mouseY, layout.modelX, listY, layout.modelWidth, layout.modelListHeight)) {
            modelScroll = clamp(modelScroll - (int) Math.signum(verticalAmount) * 3,
                    0,
                    Math.max(0, filteredModels().size() - 1));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            if (focus != Focus.NONE) {
                focus = Focus.NONE;
            } else {
                close();
            }
            return true;
        }
        if (focus == Focus.NONE) {
            return super.keyPressed(keyCode, scanCode, modifiers);
        }
        if (keyCode == GLFW.GLFW_KEY_BACKSPACE) {
            removeLastSearchCharacter();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_V && hasControlDown() && client != null) {
            appendSearch(client.keyboard.getClipboard());
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ENTER) {
            focus = Focus.NONE;
            return true;
        }
        return true;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (focus == Focus.NONE || Character.isISOControl(chr)) {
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

    private List<ItemEntry> filteredItems() {
        String query = normalized(itemSearch);
        if (query.isEmpty()) {
            return items;
        }
        return items.stream()
                .filter(entry -> normalized(entry.name).contains(query)
                        || normalized(entry.id.toString()).contains(query))
                .toList();
    }

    private List<String> filteredModels() {
        String query = normalized(modelSearch);
        if (query.isEmpty()) {
            return replacer.getAvailableModels();
        }
        return replacer.getAvailableModels().stream()
                .filter(model -> normalized(model).contains(query))
                .toList();
    }

    private ItemEntry selectedItem() {
        for (String selected : replacer.getTargetItemIds()) {
            for (ItemEntry entry : items) {
                if (entry.id.toString().equals(selected)) {
                    return entry;
                }
            }
        }
        return null;
    }

    private String selectedItemsSummary() {
        List<String> selected = replacer.getTargetItemIds();
        if (selected.isEmpty()) {
            return "No items selected";
        }
        if (selected.size() == 1) {
            return selected.getFirst();
        }
        return selected.size() + " items selected";
    }

    private void appendSearch(String value) {
        if (value == null || value.isEmpty()) {
            return;
        }
        if (focus == Focus.ITEM_SEARCH) {
            itemSearch += value;
            itemScroll = 0;
        } else if (focus == Focus.MODEL_SEARCH) {
            modelSearch += value;
            modelScroll = 0;
        }
    }

    private void removeLastSearchCharacter() {
        if (focus == Focus.ITEM_SEARCH && !itemSearch.isEmpty()) {
            itemSearch = itemSearch.substring(0, itemSearch.length() - 1);
            itemScroll = 0;
        } else if (focus == Focus.MODEL_SEARCH && !modelSearch.isEmpty()) {
            modelSearch = modelSearch.substring(0, modelSearch.length() - 1);
            modelScroll = 0;
        }
    }

    private Layout layout() {
        float panelWidth = Math.min(PANEL_WIDTH, width - 12.0f);
        float panelHeight = Math.min(PANEL_HEIGHT, height - 12.0f);
        float x = (width - panelWidth) * 0.5f;
        float y = (height - panelHeight) * 0.5f;
        float modelWidth = Math.max(190.0f, panelWidth * 0.36f);
        float itemWidth = panelWidth - modelWidth - GAP;
        float bodyY = y + HEADER_HEIGHT + GAP;
        float bodyHeight = panelHeight - HEADER_HEIGHT - GAP;
        float modelListHeight = bodyHeight - 88.0f;
        return new Layout(x, y, panelWidth, panelHeight,
                x, x + itemWidth + GAP, itemWidth, modelWidth,
                bodyY, bodyHeight, bodyHeight - 30.0f, modelListHeight);
    }

    private void drawBackground(DrawContext context) {
        context.fill(0, 0, width, height, 0x66040A0F);
    }

    private static void field(
            DrawContext context,
            float x,
            float y,
            float width,
            float height,
            String value,
            String placeholder,
            boolean focused,
            boolean hovered
    ) {
        DrawUtil.drawRoundBlur(x, y, width, height, 6.0f, 0xFFFFFFFF, GLASS_BLUR);
        DrawUtil.drawRound(x, y, width, height, 6.0f,
                focused ? rgba(34, 40, 47, 178) : rgba(25, 29, 34, hovered ? 160 : 138));
        String shown = value.isEmpty() ? placeholder : trim(value, width - 16.0f, 7.0f);
        Color color = value.isEmpty() ? new Color(145, 153, 163) : new Color(235, 238, 242);
        text(context, shown + (focused && System.currentTimeMillis() % 1000L > 500L ? "|" : ""),
                x + 8.0f, centeredTextY(y, height, 7.0f), 7.0f, color);
    }

    private static void panel(float x, float y, float width, float height) {
        DrawUtil.drawRoundBlur(x, y, width, height, 6.0f, 0xFFFFFFFF, GLASS_BLUR);
        DrawUtil.drawRound(x, y, width, height, 6.0f, rgba(27, 31, 35, 120));
    }

    private static void drawItem(DrawContext context, ItemStack stack, float x, float y, float scale) {
        MatrixStack matrices = context.getMatrices();
        matrices.push();
        matrices.translate(x, y, 0.0f);
        matrices.scale(scale, scale, 1.0f);
        context.drawItem(stack, 0, 0);
        matrices.pop();
    }

    private static void text(DrawContext context, String value, float x, float y, float size, Color color) {
        evil.hatred.api.utils.render.fonts.Fonts.SF_MEDIUM.drawText(
                context.getMatrices(), value, x, y, size * TEXT_SCALE, color
        );
    }

    private static float textWidth(String value, float size) {
        return evil.hatred.api.utils.render.fonts.Fonts.SF_MEDIUM.getWidth(value, size * TEXT_SCALE);
    }

    private static float centeredTextY(float y, float height, float size) {
        return y + (height - size * TEXT_SCALE) * 0.5f;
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

    private static boolean inside(double mouseX, double mouseY, float x, float y, float width, float height) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static String normalized(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT);
    }

    private static int rgba(int red, int green, int blue, int alpha) {
        return ColorProvider.rgba(red, green, blue, alpha);
    }

    private enum Focus {
        NONE,
        ITEM_SEARCH,
        MODEL_SEARCH
    }

    private record ItemEntry(Item item, Identifier id, String name) {
    }

    private record Layout(
            float x,
            float y,
            float width,
            float height,
            float itemX,
            float modelX,
            float itemWidth,
            float modelWidth,
            float bodyY,
            float bodyHeight,
            float itemListHeight,
            float modelListHeight
    ) {
    }
}
