package evil.hatred.client.modules.impl.combat;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.PacketEvent;
import evil.hatred.api.event.events.player.other.UpdateEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.utils.player.InventoryUtil;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@ModuleRegister(name = "Auto Anchor", category = Category.COMBAT)
public final class AutoAnchor extends Module {
    private static final AutoAnchor INSTANCE = new AutoAnchor();
    private static final int ACTION_DELAY_TICKS = 1;

    private BlockPos anchorPos;
    private int anchorSlot = -1;
    private int ticksLeft;
    private int restartCooldownTicks;
    private int lastServerSlot = -1;
    private Stage stage = Stage.IDLE;
    private boolean internalClick;

    private AutoAnchor() {
    }

    @Override
    public void onDisable() {
        this.reset();
    }

    @Override
    public void onEvent() {
        EventListener packetListener = PacketEvent.getInstance().subscribe(new Listener<>(data -> {
            if (data.isSend() && data.packet() instanceof UpdateSelectedSlotC2SPacket packet) {
                int slot = packet.getSelectedSlot();
                if (slot == this.lastServerSlot) {
                    PacketEvent.getInstance().setCancel(true);
                    return;
                }

                this.lastServerSlot = slot;
                return;
            }
            if (this.stage != Stage.IDLE || this.restartCooldownTicks > 0) {
                return;
            }
            if (mc.player == null || mc.world == null || this.internalClick) {
                return;
            }
            if (!data.isSend() || !(data.packet() instanceof PlayerInteractBlockC2SPacket packet)) {
                return;
            }
            if (packet.getHand() != Hand.MAIN_HAND || !mc.player.getMainHandStack().isOf(Items.RESPAWN_ANCHOR)) {
                return;
            }
            if (!(mc.crosshairTarget instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
                return;
            }

            this.anchorPos = this.resolvePlacedAnchorPos(hit);
            this.anchorSlot = mc.player.getInventory().selectedSlot;
            this.lastServerSlot = this.anchorSlot;
            this.stage = Stage.SWITCH_GLOWSTONE;
            this.ticksLeft = ACTION_DELAY_TICKS;
        }));

        EventListener updateListener = UpdateEvent.getInstance().subscribe(new Listener<>(event -> this.onUpdate()));
        this.addEvents(packetListener, updateListener);
    }

    private void onUpdate() {
        if (this.restartCooldownTicks > 0) {
            this.restartCooldownTicks--;
        }
        if (mc.player == null || mc.world == null || mc.interactionManager == null || this.stage == Stage.IDLE) {
            return;
        }
        if (this.anchorPos == null) {
            this.reset();
            return;
        }
        if (this.ticksLeft-- > 0) {
            return;
        }
        if (!(mc.world.getBlockState(this.anchorPos).getBlock() instanceof RespawnAnchorBlock)) {
            BlockPos foundAnchor = this.findNearbyAnchor();
            if (foundAnchor == null) {
                this.reset();
                return;
            }

            this.anchorPos = foundAnchor;
        }

        if (this.stage == Stage.SWITCH_GLOWSTONE) {
            int glowstoneSlot = this.findHotbar(Items.GLOWSTONE);
            if (glowstoneSlot == -1) {
                this.reset();
                return;
            }

            this.swapToSlotNoDuplicate(glowstoneSlot);
            if (!this.clickAnchor()) {
                this.reset();
                return;
            }
            this.stage = Stage.SWITCH_ANCHOR;
            this.ticksLeft = ACTION_DELAY_TICKS;
            return;
        }

        if (this.stage == Stage.SWITCH_ANCHOR) {
            int slot = this.anchorSlot != -1 && mc.player.getInventory().getStack(this.anchorSlot).isOf(Items.RESPAWN_ANCHOR)
                    ? this.anchorSlot
                    : this.findHotbar(Items.RESPAWN_ANCHOR);
            if (slot == -1) {
                this.reset();
                return;
            }

            this.swapToSlotNoDuplicate(slot);
            this.clickAnchor();
            this.reset();
            this.restartCooldownTicks = 3;
        }
    }

    private boolean clickAnchor() {
        BlockHitResult hit = this.getCurrentAnchorHit();
        if (hit == null) {
            return false;
        }

        this.internalClick = true;
        try {
            ActionResult result = mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
            mc.player.swingHand(Hand.MAIN_HAND);
            return result.isAccepted();
        } finally {
            this.internalClick = false;
        }
    }

    private BlockPos resolvePlacedAnchorPos(BlockHitResult hit) {
        return hit.getBlockPos();
    }

    private BlockPos findNearbyAnchor() {
        if (this.anchorPos == null || mc.world == null) {
            return null;
        }
        if (mc.world.getBlockState(this.anchorPos).getBlock() instanceof RespawnAnchorBlock) {
            return this.anchorPos;
        }

        for (Direction direction : Direction.values()) {
            BlockPos pos = this.anchorPos.offset(direction);
            if (mc.world.getBlockState(pos).getBlock() instanceof RespawnAnchorBlock) {
                return pos;
            }
        }

        return null;
    }

    private int findHotbar(Item item) {
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).isOf(item)) {
                return i;
            }
        }

        return -1;
    }

    private void swapToSlotNoDuplicate(int slot) {
        if (slot < 0 || slot > 8 || mc.player == null) {
            return;
        }
        if (this.lastServerSlot == slot) {
            mc.player.getInventory().selectedSlot = slot;
            return;
        }
        InventoryUtil.swapToSlot(slot);
        this.lastServerSlot = slot;
    }

    private void localSwapToSlot(int slot) {
        if (slot < 0 || slot > 8 || mc.player == null) {
            return;
        }
        mc.player.getInventory().selectedSlot = slot;
    }

    private BlockHitResult getCurrentAnchorHit() {
        if (!(mc.crosshairTarget instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
            return null;
        }
        if (!hit.getBlockPos().equals(this.anchorPos)) {
            return null;
        }

        return hit;
    }

    private void reset() {
        this.anchorPos = null;
        this.anchorSlot = -1;
        this.ticksLeft = 0;
        this.stage = Stage.IDLE;
        this.internalClick = false;
    }

    public static AutoAnchor getInstance() {
        return INSTANCE;
    }

    private enum Stage {
        IDLE,
        SWITCH_GLOWSTONE,
        SWITCH_ANCHOR
    }
}
