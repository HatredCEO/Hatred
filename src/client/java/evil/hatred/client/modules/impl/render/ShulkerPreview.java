package evil.hatred.client.modules.impl.render;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.render.Render2DEvent;
import evil.hatred.api.event.events.render.ScreenRenderEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.utils.clickgui.render.math.ProjectionUtil;
import evil.hatred.mixins.client.IHandledScreen;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.Vector2f;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.List;

@ModuleRegister(name = "Shulker Preview", category = Category.RENDER, description = "Показывает содержимое шалкеров в инвентаре зажав ALT (и на земле, без зажатия, если античит слабый)")
public final class ShulkerPreview extends Module {
    private static final ShulkerPreview INSTANCE = new ShulkerPreview();
    private static final Identifier BACKGROUND = Identifier.of("hatred", "pictures/minecraft/3x9.png");
    private static final float WIDTH = 175.0f;
    private static final float HEIGHT = 70.0f;
    private static final float ITEM_SCALE = 1.0f;

    private ShulkerPreview() {
    }

    @Override
    public void onEvent() {
        EventListener screenRender = ScreenRenderEvent.INSTANCE.subscribe(new Listener<>(this::onScreenRender));
        EventListener render2D = Render2DEvent.INSTANCE.subscribe(new Listener<>(this::onRender2D));
        addEvents(screenRender, render2D);
    }

    private void onScreenRender(ScreenRenderEvent.Data event) {
        if (!(event.screen() instanceof HandledScreen<?> handledScreen)) {
            return;
        }

        Slot slot = ((IHandledScreen) handledScreen).hatred$getFocusedSlot();
        if (slot == null || !slot.hasStack()) {
            return;
        }

        ItemStack stack = slot.getStack();
        ContainerComponent container = getShulkerContainer(stack);
        if (container == null) {
            return;
        }

        List<ItemStack> stacks = container.stream().toList();
        if (stacks.isEmpty()) {
            return;
        }

        float x = event.mouseX() + 8.0f;
        float y = event.mouseY() - HEIGHT - 16.0f;
        drawPreview(event.graphics(), stack, stacks, x, y, 1.0f, true);
    }

    private void onRender2D(Render2DEvent.Data event) {
        if (mc.world == null || mc.player == null) {
            return;
        }

        float tickDelta = event.partialTick();
        for (ItemEntity entity : mc.world.getEntitiesByClass(
                ItemEntity.class,
                mc.player.getBoundingBox().expand(64.0),
                item -> getShulkerContainer(item.getStack()) != null
        )) {
            ItemStack stack = entity.getStack();
            ContainerComponent container = getShulkerContainer(stack);
            if (container == null) {
                continue;
            }

            List<ItemStack> stacks = container.stream().toList();
            if (stacks.isEmpty()) {
                continue;
            }

            double x = MathHelper.lerp(tickDelta, entity.lastRenderX, entity.getX());
            double y = MathHelper.lerp(tickDelta, entity.lastRenderY, entity.getY()) + 0.5;
            double z = MathHelper.lerp(tickDelta, entity.lastRenderZ, entity.getZ());
            Vector2f projected = ProjectionUtil.project(new Vec3d(x, y, z));
            if (projected.getX() == Float.MAX_VALUE || projected.getY() == Float.MAX_VALUE) {
                continue;
            }

            drawPreview(
                    event.graphics(),
                    stack,
                    stacks,
                    projected.getX() - (WIDTH * 0.5f) / 2.0f,
                    projected.getY() - HEIGHT * 0.5f,
                    0.5f,
                    false
            );
        }
    }

    private ContainerComponent getShulkerContainer(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !(stack.getItem() instanceof BlockItem blockItem)
                || !(blockItem.getBlock() instanceof ShulkerBoxBlock)) {
            return null;
        }
        return stack.get(DataComponentTypes.CONTAINER);
    }

    private void drawPreview(
            DrawContext context,
            ItemStack shulker,
            List<ItemStack> stacks,
            float x,
            float y,
            float scale,
            boolean overlay
    ) {
        MatrixStack matrices = context.getMatrices();
        matrices.push();
        matrices.translate(x, y, 500.0f);
        matrices.scale(scale, scale, 1.0f);
        context.drawTexture(
                RenderLayer::getGuiTextured,
                BACKGROUND,
                0,
                0,
                0.0f,
                0.0f,
                (int) WIDTH,
                (int) HEIGHT,
                256,
                256,
                ((BlockItem) shulker.getItem()).getBlock().getDefaultMapColor().color | 0xFF000000
        );

        for (int i = 0; i < Math.min(stacks.size(), 27); i++) {
            ItemStack stack = stacks.get(i);
            if (stack == null || stack.isEmpty()) {
                continue;
            }

            int slotX = 8 + (i % 9) * 18;
            int slotY = 8 + (i / 9) * 18;
            drawItem(context, stack, slotX, slotY, overlay);
        }
        matrices.pop();
    }

    private void drawItem(DrawContext context, ItemStack stack, int x, int y, boolean overlay) {
        MatrixStack matrices = context.getMatrices();
        matrices.push();
        matrices.translate(x, y, 0.0f);
        matrices.scale(ITEM_SCALE, ITEM_SCALE, 1.0f);
        context.drawItem(stack, 0, 0);
        if (overlay) {
            context.drawStackOverlay(mc.textRenderer, stack, 0, 0);
        }
        matrices.pop();
    }

    public static ShulkerPreview getInstance() {
        return INSTANCE;
    }
}
