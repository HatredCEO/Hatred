package evil.hatred.client.modules.impl.player;

import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.player.other.UpdateEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.SliderSetting;
import net.minecraft.block.ButtonBlock;
import net.minecraft.block.LeverBlock;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@ModuleRegister(name = "Nemos Helper", category = Category.PLAYER)
public class NemosHelper extends Module {
    private static final NemosHelper INSTANCE = new NemosHelper();
    private static final int MAX_STAGE_WAIT_TICKS = 8;

    private final ModeSetting mode = new ModeSetting("Mode").value("Normal").values("Instant", "Normal");
    private final SliderSetting delay = new SliderSetting("Delay").value(1.0F).range(1.0F, 5.0F).step(1.0F).setVisible(() -> mode.is("Normal"));

    private boolean pending = false;
    private BlockHitResult savedHit = null;
    private int savedBlockSlot = -1;
    private int savedBucketSlot = -1;
    private int stage = 0;
    private int stageWaitTicks = 0;
    private int stageDelayTicks = 0;

    private NemosHelper() {
        addSettings(mode, delay);
    }

    @Override
    public void onDisable() {
        reset();
    }

    @Override
    public void onEvent() {
        addEvents(UpdateEvent.getInstance().subscribe(new Listener<>(event -> {
            if (mc.player == null || mc.world == null) return;
            if (!pending) return;

            if (mode.is("Instant")) {
                handleInstant();
                reset();
                return;
            }

            for (int i = 0; i < actionsPerTick(); i++) {
                if (waitForStageDelay() || !runNormalStage()) {
                    return;
                }
            }
        })));
    }

    private void handleInstant() {
        mc.player.getInventory().selectedSlot = savedBucketSlot;

        mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
        mc.player.swingHand(Hand.MAIN_HAND);

        mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
        mc.player.swingHand(Hand.MAIN_HAND);

        mc.player.getInventory().selectedSlot = savedBlockSlot;

        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, savedHit);
        mc.player.swingHand(Hand.MAIN_HAND);
    }

    private boolean runNormalStage() {
        if (stage == 0) {
            mc.player.getInventory().selectedSlot = savedBucketSlot;
            nextStage();
            return true;
        }

        if (stage == 1) {
            if (!waitForSelectedItem(Items.WATER_BUCKET)) return false;
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            mc.player.swingHand(Hand.MAIN_HAND);
            nextStage();
            return true;
        }

        if (stage == 2) {
            if (!waitForSelectedItem(Items.BUCKET)) return false;
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            mc.player.swingHand(Hand.MAIN_HAND);
            nextStage();
            return true;
        }

        if (stage == 3) {
            if (!waitForSelectedItem(Items.WATER_BUCKET)) return false;
            mc.player.getInventory().selectedSlot = savedBlockSlot;
            nextStage();
            return true;
        }

        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, savedHit);
        mc.player.swingHand(Hand.MAIN_HAND);
        reset();
        return false;
    }

    public ActionResult onUseBlock(ClientPlayerEntity player, Hand hand, BlockHitResult hit) {
        if (mc.player == null || mc.world == null) return ActionResult.PASS;
        if (pending) return ActionResult.PASS;
        if (hand != Hand.MAIN_HAND) return ActionResult.PASS;

        ItemStack heldStack = player.getMainHandStack();
        if (!isAllowedItem(heldStack)) return ActionResult.PASS;

        Direction face = hit.getSide();
        BlockPos targetPos = hit.getBlockPos().offset(face);
        if (!isInteractableRedstone(targetPos)) return ActionResult.PASS;

        int bucketSlot = findInHotbar(Items.WATER_BUCKET);
        if (bucketSlot == -1) return ActionResult.PASS;

        savedHit = hit;
        savedBlockSlot = player.getInventory().selectedSlot;
        savedBucketSlot = bucketSlot;
        stage = 0;
        stageWaitTicks = 0;
        stageDelayTicks = 0;
        pending = true;
        return ActionResult.SUCCESS;
    }

    private boolean isInteractableRedstone(BlockPos pos) {
        var block = mc.world.getBlockState(pos).getBlock();
        return block instanceof LeverBlock || block instanceof ButtonBlock;
    }

    private void reset() {
        pending = false;
        savedHit = null;
        savedBlockSlot = -1;
        savedBucketSlot = -1;
        stage = 0;
        stageWaitTicks = 0;
        stageDelayTicks = 0;
    }

    private void nextStage() {
        stage++;
        stageWaitTicks = 0;
        stageDelayTicks = stageDelay();
    }

    private int actionsPerTick() {
        return switch (Math.round(delay.getValue())) {
            case 1 -> 3;
            case 2 -> 2;
            default -> 1;
        };
    }

    private int stageDelay() {
        return switch (Math.round(delay.getValue())) {
            case 4 -> 1;
            case 5 -> 2;
            default -> 0;
        };
    }

    private boolean waitForStageDelay() {
        if (stageDelayTicks <= 0) {
            return false;
        }

        stageDelayTicks--;
        return true;
    }

    private boolean waitForSelectedItem(Item item) {
        if (mc.player.getMainHandStack().isOf(item)) {
            stageWaitTicks = 0;
            return true;
        }

        if (++stageWaitTicks > MAX_STAGE_WAIT_TICKS) {
            reset();
        }
        return false;
    }

    private int findInHotbar(Item item) {
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).isOf(item)) {
                return i;
            }
        }
        return -1;
    }

    private boolean isAllowedItem(ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (stack.isOf(Items.COBWEB)) return true;
        if (stack.isOf(Items.OBSIDIAN)) return true;
        if (!(stack.getItem() instanceof BlockItem blockItem)) return false;

        var entry = Registries.BLOCK.getEntry(blockItem.getBlock());
        return entry.isIn(BlockTags.LOGS)
                || entry.isIn(BlockTags.PLANKS)
                || entry.isIn(BlockTags.WOOL);
    }

    public static NemosHelper getInstance() {
        return INSTANCE;
    }
}
