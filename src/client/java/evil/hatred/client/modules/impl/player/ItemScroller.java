package evil.hatred.client.modules.impl.player;

import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.render.Render2DEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.mixins.client.IHandledScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.Set;

@ModuleRegister(name = "Item Scroller", category = Category.PLAYER, description = "Позволяет быстро перекладывать предметы в окнах прокруткой")
public class ItemScroller extends Module {
    private static final ItemScroller INSTANCE = new ItemScroller();

    private final Set<String> processed = new HashSet<>();
    private boolean dragging;

    private ItemScroller() {
    }

    @Override
    public void onEvent() {
        addEvents(Render2DEvent.INSTANCE.subscribe(new Listener<>(this::onRender2D)));
    }

    private void onRender2D(Render2DEvent.Data event) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) {
            endDrag();
            return;
        }
        if (!(mc.currentScreen instanceof HandledScreen<?> screen)) {
            endDrag();
            return;
        }

        long window = mc.getWindow().getHandle();
        boolean shift = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_LEFT_SHIFT) == GLFW.GLFW_PRESS
                || GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
        boolean leftMouse = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        if (!shift || !leftMouse) {
            endDrag();
            return;
        }

        ScreenHandler handler = screen.getScreenHandler();
        Slot focused = ((IHandledScreen) screen).hatred$getFocusedSlot();
        dragging = true;
        if (focused == null || !focused.hasStack()) {
            return;
        }

        String key = handler.syncId + ":" + focused.id;
        if (!processed.add(key)) {
            return;
        }

        mc.interactionManager.clickSlot(
                handler.syncId,
                focused.id,
                0,
                SlotActionType.QUICK_MOVE,
                mc.player
        );
    }

    private void endDrag() {
        if (dragging) {
            processed.clear();
            dragging = false;
        }
    }

    @Override
    public void onDisable() {
        endDrag();
    }

    public static ItemScroller getInstance() {
        return INSTANCE;
    }
}
