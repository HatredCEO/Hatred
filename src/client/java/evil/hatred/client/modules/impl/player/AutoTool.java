package evil.hatred.client.modules.impl.player;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.player.other.UpdateEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.AxeItem;
import net.minecraft.item.HoeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ShearsItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.hit.BlockHitResult;

import java.util.Comparator;
import java.util.stream.IntStream;

@ModuleRegister(name = "Auto Tool", category = Category.PLAYER, description = "Автоматически выбирает подходящий инструмент для блока")
public final class AutoTool extends Module {
    private static final AutoTool INSTANCE = new AutoTool();

    private int previousSlot = -1;
    private int swappedInventorySlot = -1;

    private AutoTool() {
    }

    @Override
    public void onEvent() {
        EventListener updateEvent = UpdateEvent.getInstance().subscribe(new Listener<>(event -> updateTool()));
        addEvents(updateEvent);
    }

    @Override
    public void onDisable() {
        restoreSlot();
    }

    private void updateTool() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) {
            restoreSlot();
            return;
        }

        if (mc.currentScreen == null
                && mc.options.attackKey.isPressed()
                && mc.crosshairTarget instanceof BlockHitResult hit) {
            useBestTool(mc.world.getBlockState(hit.getBlockPos()));
            return;
        }

        restoreSlot();
    }

    private void useBestTool(BlockState state) {
        if (previousSlot != -1) {
            return;
        }

        int bestSlot = findBestToolSlot(state);
        if (bestSlot == -1) {
            return;
        }

        previousSlot = mc.player.getInventory().selectedSlot;
        if (bestSlot > 8) {
            swappedInventorySlot = bestSlot;
            mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, bestSlot, previousSlot, SlotActionType.SWAP, mc.player);
            mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.currentScreenHandler.syncId));
            return;
        }

        mc.player.getInventory().selectedSlot = bestSlot;
        mc.interactionManager.syncSelectedSlot();
    }

    private void restoreSlot() {
        if (previousSlot == -1 || mc.player == null || mc.interactionManager == null) {
            previousSlot = -1;
            swappedInventorySlot = -1;
            return;
        }

        if (swappedInventorySlot == -1) {
            mc.player.getInventory().selectedSlot = previousSlot;
            mc.interactionManager.syncSelectedSlot();
        } else {
            mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, swappedInventorySlot, previousSlot, SlotActionType.SWAP, mc.player);
            mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.currentScreenHandler.syncId));
        }

        previousSlot = -1;
        swappedInventorySlot = -1;
    }

    private int findBestToolSlot(BlockState state) {
        PlayerInventory inventory = mc.player.getInventory();
        if (state.isOf(Blocks.COBWEB)) {
            int shears = IntStream.range(0, inventory.main.size())
                    .filter(slot -> inventory.getStack(slot).isOf(Items.SHEARS))
                    .findFirst()
                    .orElse(-1);
            if (shears != -1) {
                return shears;
            }
        }

        return IntStream.range(0, inventory.main.size())
                .filter(slot -> {
                    ItemStack stack = inventory.getStack(slot);
                    return stack.getMiningSpeedMultiplier(state) > 1.0F && isSuitableTool(stack, state);
                })
                .boxed()
                .max(Comparator.comparingDouble(slot -> inventory.getStack(slot).getMiningSpeedMultiplier(state)))
                .orElse(-1);
    }

    private boolean isSuitableTool(ItemStack stack, BlockState state) {
        if (state.isIn(BlockTags.AXE_MINEABLE)) {
            return stack.getItem() instanceof AxeItem;
        }
        if (state.isIn(BlockTags.PICKAXE_MINEABLE)) {
            return stack.getItem() instanceof PickaxeItem;
        }
        if (state.isIn(BlockTags.SHOVEL_MINEABLE)) {
            return stack.getItem() instanceof ShovelItem;
        }
        if (state.isIn(BlockTags.HOE_MINEABLE)) {
            return stack.getItem() instanceof HoeItem;
        }
        return stack.getItem() instanceof ShearsItem || stack.getMiningSpeedMultiplier(state) > 1.0F;
    }

    public static AutoTool getInstance() {
        return INSTANCE;
    }
}
