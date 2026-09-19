/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  net.minecraft.entity.EquipmentSlot
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.item.AxeItem
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.Items
 *  net.minecraft.item.SwordItem
 *  net.minecraft.network.packet.Packet
 *  net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket
 *  net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket
 *  net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket
 *  net.minecraft.screen.slot.SlotActionType
 *  net.minecraft.util.Hand
 *  net.minecraft.util.collection.DefaultedList
 */
package evil.hatred.api.utils.player;

import ru.metaculture.sdk.Compile;
import evil.hatred.api.module.Module;
import evil.hatred.api.system.backend.KeyStorage;
import evil.hatred.api.system.interfaces.QuickImports;
import evil.hatred.api.utils.other.NetworkUtil;
import evil.hatred.api.utils.other.SlownessManager;
import evil.hatred.api.utils.rotation.manager.Rotation;
import evil.hatred.api.utils.rotation.manager.RotationManager;
import evil.hatred.api.utils.rotation.manager.RotationStrategy;
import evil.hatred.api.utils.rotation.rotations.SmoothRotation;
import evil.hatred.api.utils.task.TaskPriority;
import evil.hatred.client.modules.impl.movement.InventoryMove;
import evil.hatred.client.modules.impl.movement.MoveFix;
import lombok.Generated;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.consume.UseAction;
import net.minecraft.item.SwordItem;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.collection.DefaultedList;

public final class InventoryUtil
implements QuickImports {
    public static int searchItem(Item item) {
        if (InventoryUtil.mc.player == null) {
            return -1;
        }
        for (int i = 0; i < InventoryUtil.mc.player.getInventory().getChangeCount(); i++) {
            if (InventoryUtil.mc.player.getInventory().getStack(i).getItem().equals(item)) {
                return i;
            }
        }
        return -1;
    }

    public static int searchItem(Item item, int start, int end) {
        if (InventoryUtil.mc.player == null) {
            return -1;
        }
        for (int i = start; i < end; i++) {
            if (InventoryUtil.mc.player.getInventory().getStack(i).getItem().equals(item)) {
                return i;
            }
        }
        return -1;
    }

    public static void swapWithBypassGrim(Runnable runnable) {
        if (InventoryUtil.mc.player == null || InventoryUtil.mc.getNetworkHandler() == null) return;
        InventoryUtil.mc.getNetworkHandler().sendPacket(new PlayerInputC2SPacket(new PlayerInput(false, false, false, false, false, false, false)));
        if (InventoryUtil.mc.player.isSprinting()) {
            InventoryUtil.mc.player.setSprinting(false);
        }
        runnable.run();
        NetworkUtil.sendSilentPacket(new CloseHandledScreenC2SPacket(0));
        InventoryUtil.mc.getNetworkHandler().sendPacket(new PlayerInputC2SPacket(InventoryUtil.mc.player.input.playerInput));
    }

    public static void swapAndUseHvH(Item item) {
        if (InventoryUtil.mc.player == null || InventoryUtil.mc.interactionManager == null || InventoryUtil.mc.player.getItemCooldownManager().isCoolingDown(new ItemStack(item))) {
            return;
        }

        int slot = searchItem(item, 9, 45);
        int slotHotbar = searchItem(item, 0, 9);
        int previousSlot = InventoryUtil.mc.player.getInventory().selectedSlot;

        if (InventoryUtil.mc.player.getMainHandStack().getItem() == item) {
            InventoryUtil.mc.interactionManager.interactItem(InventoryUtil.mc.player, Hand.MAIN_HAND);
            return;
        }

        if (InventoryUtil.mc.player.getOffHandStack().getItem() == item) {
            InventoryUtil.mc.interactionManager.interactItem(InventoryUtil.mc.player, Hand.OFF_HAND);
            return;
        }

        if (slotHotbar != -1) {
            InventoryUtil.mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(slotHotbar));
            InventoryUtil.mc.interactionManager.interactItem(InventoryUtil.mc.player, Hand.MAIN_HAND);
            InventoryUtil.mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(previousSlot));
            return;
        }

        if (slot == -1) {
            return;
        }

        int swapSlot = -1;
        for (int i = 0; i < 8; i++) {
            ItemStack stack = InventoryUtil.mc.player.getInventory().getStack(i);
            if (stack.isEmpty() || stack.getUseAction() == UseAction.NONE) {
                swapSlot = i;
                break;
            }
        }
        if (swapSlot == -1) {
            swapSlot = 8;
        }

        InventoryUtil.mc.getNetworkHandler().sendPacket(new PlayerInputC2SPacket(new PlayerInput(false, false, false, false, false, false, false)));
        if (InventoryUtil.mc.player.isSprinting()) {
            InventoryUtil.mc.player.setSprinting(false);
        }
        InventoryUtil.mc.interactionManager.clickSlot(0, slot, swapSlot, SlotActionType.SWAP, InventoryUtil.mc.player);
        NetworkUtil.sendSilentPacket(new CloseHandledScreenC2SPacket(0));
        InventoryUtil.mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(swapSlot));
        InventoryUtil.mc.interactionManager.interactItem(InventoryUtil.mc.player, Hand.MAIN_HAND);
        InventoryUtil.mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(previousSlot));
        InventoryUtil.mc.interactionManager.clickSlot(0, slot, swapSlot, SlotActionType.SWAP, InventoryUtil.mc.player);
        NetworkUtil.sendSilentPacket(new CloseHandledScreenC2SPacket(0));
        InventoryUtil.mc.getNetworkHandler().sendPacket(new PlayerInputC2SPacket(InventoryUtil.mc.player.input.playerInput));
    }

    public static void dropSlot(int slot) {
        if (InventoryUtil.mc.player == null || InventoryUtil.mc.interactionManager == null) {
            return;
        }
        int syncId = InventoryUtil.mc.player.currentScreenHandler.syncId;
        InventoryUtil.mc.interactionManager.clickSlot(syncId, slot, 1, SlotActionType.THROW, (PlayerEntity)InventoryUtil.mc.player);
        if (!InventoryMove.getInstance().isBasic()) {
            NetworkUtil.sendPacket(new CloseHandledScreenC2SPacket(syncId));
        }
    }

    public static void swapToOffhand(int slot) {
        if (slot == -1) {
            return;
        }
        if (InventoryUtil.mc.player == null || InventoryUtil.mc.interactionManager == null) {
            return;
        }
        int syncId = InventoryUtil.mc.player.currentScreenHandler.syncId;
        InventoryUtil.mc.interactionManager.clickSlot(syncId, slot, 40, SlotActionType.SWAP, (PlayerEntity)InventoryUtil.mc.player);
        InventoryUtil.mc.player.networkHandler.sendPacket((Packet)new CloseHandledScreenC2SPacket(syncId));
    }

    public static void swapSlots(int from, int to) {
        if (InventoryUtil.mc.player == null || InventoryUtil.mc.interactionManager == null) {
            return;
        }
        int syncId = InventoryUtil.mc.player.currentScreenHandler.syncId;
        int swapSlot = to >= 0 && to <= 8 ? to : (from >= 0 && from <= 8 ? from : -1);
        if (swapSlot == -1) {
            return;
        }
        InventoryUtil.mc.interactionManager.clickSlot(syncId, swapSlot == to ? from : to, swapSlot, SlotActionType.SWAP, (PlayerEntity)InventoryUtil.mc.player);
        if (!InventoryMove.getInstance().isBasic()) {
            InventoryUtil.mc.player.networkHandler.sendPacket((Packet)new CloseHandledScreenC2SPacket(syncId));
        }
    }

    public static void swapSlotsFull(int from, int to) {
        if (InventoryUtil.mc.player == null || InventoryUtil.mc.interactionManager == null) {
            return;
        }
        int syncId = InventoryUtil.mc.player.currentScreenHandler.syncId;
        InventoryUtil.mc.interactionManager.clickSlot(syncId, from, to, SlotActionType.SWAP, (PlayerEntity)InventoryUtil.mc.player);
        if (!InventoryMove.getInstance().isBasic()) {
            InventoryUtil.mc.player.networkHandler.sendPacket((Packet)new CloseHandledScreenC2SPacket(syncId));
        }
    }

    public static void useItem(Hand hand) {
        if (InventoryUtil.mc.player == null) {
            return;
        }
        RotationManager rotationManager = RotationManager.getInstance();
        float currentYaw = rotationManager.getCurrentRotationPlan() != null ? rotationManager.getRotation().getYaw() : InventoryUtil.mc.player.getYaw();
        float currentPitch = rotationManager.getCurrentRotationPlan() != null ? rotationManager.getRotation().getPitch() : InventoryUtil.mc.player.getPitch();
        NetworkUtil.sendPacket(s -> new PlayerInteractItemC2SPacket(hand, s, currentYaw, currentPitch));
        InventoryUtil.mc.player.swingHand(hand);
    }

    public static void swapToSlot(int slot) {
        InventoryUtil.swapToSlot(slot, true);
    }

    public static void swapToSlot(int slot, boolean client) {
        if (InventoryUtil.mc.player == null) {
            return;
        }
        if (InventoryUtil.mc.player.getInventory().selectedSlot == slot) {
            return;
        }
        InventoryUtil.mc.player.networkHandler.sendPacket((Packet)new UpdateSelectedSlotC2SPacket(slot));
        if (client) {
            InventoryUtil.mc.player.getInventory().selectedSlot = slot;
        }
    }

    public static int findItem(Item item, boolean inHotbar) {
        if (InventoryUtil.mc.player == null) {
            return -1;
        }
        DefaultedList main = InventoryUtil.mc.player.getInventory().main;
        int firstSlot = inHotbar ? 0 : 9;
        int lastSlot = inHotbar ? 9 : 36;
        int finalSlot = -1;
        for (int i = firstSlot; i < lastSlot; ++i) {
            if (((ItemStack)main.get(i)).getItem() != item) continue;
            finalSlot = i;
        }
        return finalSlot;
    }

    public static int findItem(Item input) {
        if (InventoryUtil.mc.player == null) {
            return -1;
        }
        DefaultedList main = InventoryUtil.mc.player.getInventory().main;
        int slot = -1;
        for (int i = 0; i < 36; ++i) {
            ItemStack stack = (ItemStack)main.get(i);
            if (stack.getItem() != input) continue;
            slot = i;
            break;
        }
        if (slot < 9 && slot != -1) {
            slot += 36;
        }
        return slot;
    }

    public static boolean hasElytraEquipped() {
        return InventoryUtil.mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA);
    }

    public static int findAxeInInventory(boolean inHotbar) {
        if (InventoryUtil.mc.player == null) {
            return -1;
        }
        DefaultedList main = InventoryUtil.mc.player.getInventory().main;
        int firstSlot = inHotbar ? 0 : 9;
        int lastSlot = inHotbar ? 9 : 36;
        for (int i = firstSlot; i < lastSlot; ++i) {
            if (!(((ItemStack)main.get(i)).getItem() instanceof AxeItem)) continue;
            return i;
        }
        return -1;
    }

    public static int findBestSlotInHotBar() {
        int emptySlot = InventoryUtil.findEmptySlot();
        return emptySlot != -1 ? emptySlot : InventoryUtil.findNonSwordSlot();
    }

    public static int findEmptySlot() {
        if (InventoryUtil.mc.player == null) {
            return -1;
        }
        DefaultedList main = InventoryUtil.mc.player.getInventory().main;
        int currentItem = InventoryUtil.mc.player.getInventory().selectedSlot;
        for (int i = 0; i < 9; ++i) {
            if (!((ItemStack)main.get(i)).isEmpty() || currentItem == i) continue;
            return i;
        }
        return -1;
    }

    private static int findNonSwordSlot() {
        if (InventoryUtil.mc.player == null) {
            return -1;
        }
        DefaultedList main = InventoryUtil.mc.player.getInventory().main;
        int currentItem = InventoryUtil.mc.player.getInventory().selectedSlot;
        for (int i = 0; i < 9; ++i) {
            ItemStack stack = (ItemStack)main.get(i);
            if (stack.getItem() instanceof SwordItem || currentItem == i) continue;
            return i;
        }
        return -1;
    }

    public static int countNonEnchantedTotems() {
        if (InventoryUtil.mc.player == null) {
            return -1;
        }
        int count = 0;
        DefaultedList main = InventoryUtil.mc.player.getInventory().main;
        for (int i = 0; i < 36; ++i) {
            ItemStack stack = (ItemStack)main.get(i);
            if (!stack.isOf(Items.TOTEM_OF_UNDYING) || stack.hasEnchantments()) continue;
            ++count;
        }
        return count;
    }

    public static int findBestTotemSlot(boolean saveEnchanted) {
        DefaultedList main = InventoryUtil.mc.player.getInventory().main;
        for (int i = 0; i < 36; ++i) {
            ItemStack stack = (ItemStack)main.get(i);
            if (!stack.isOf(Items.TOTEM_OF_UNDYING) || saveEnchanted && stack.hasEnchantments()) continue;
            return i < 9 ? i + 36 : i;
        }
        return -1;
    }

    @Generated
    private InventoryUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static class ItemUsage {
        private final Item item;
        private final Module provider;
        private boolean forceUse = false;
        private boolean useRotation = true;
        private Rotation customRotation = new Rotation(Float.MIN_VALUE, Float.MIN_VALUE);
        private int targetSlot = -1;
        private int previousSlot = -1;
        private int stateDelay = 0;
        private Runnable pendingAction = null;
        private UsageState usageState = UsageState.IDLE;

        public void onDisable() {
            this.usageState = UsageState.IDLE;
            this.stateDelay = 0;
        }

        @Compile
        public void updateCustomRotation(Rotation rotation) {
            this.customRotation = rotation;
        }

        public void applyRotation() {
            if (!this.useRotation) {
                return;
            }
            float yaw = this.customRotation.getYaw() != Float.MIN_VALUE ? this.customRotation.getYaw() : QuickImports.mc.player.getYaw();
            float pitch = this.customRotation.getPitch() != Float.MIN_VALUE ? this.customRotation.getPitch() : QuickImports.mc.player.getPitch();
            RotationStrategy configurable = new RotationStrategy(new SmoothRotation(), MoveFix.enabled());
            RotationManager.getInstance().addRotation(new Rotation(yaw, pitch), configurable, TaskPriority.REQUIRED, this.provider);
        }

        public void handleUse(boolean isLegit) {
            if (QuickImports.mc.currentScreen == null && this.pendingAction != null) {
                this.pendingAction.run();
            }
            if (QuickImports.mc.player.getItemCooldownManager().isCoolingDown(this.item.getDefaultStack())) {
                return;
            }
            if (isLegit) {
                this.pendingAction = () -> this.executeLegitMode(-1);
            } else {
                this.executePacketMode();
            }
            this.forceUse = false;
        }

        public void handleUse(int bind, boolean isLegit) {
            if (!isLegit) {
                this.pendingAction = null;
            }
            if (QuickImports.mc.currentScreen == null && this.pendingAction != null) {
                this.pendingAction.run();
            }
            if (!KeyStorage.isPressed(bind) && QuickImports.mc.currentScreen == null) {
                this.forceUse = false;
                return;
            }
            if (this.forceUse || QuickImports.mc.currentScreen != null || QuickImports.mc.player.getItemCooldownManager().isCoolingDown(this.item.getDefaultStack())) {
                return;
            }
            if (isLegit) {
                this.pendingAction = () -> this.executeLegitMode(bind);
            } else {
                this.executePacketMode();
            }
        }

        public void executePacketMode() {
            int invSlot = InventoryUtil.findItem(this.item, false);
            int hbSlot = InventoryUtil.findItem(this.item, true);
            if (QuickImports.mc.player.getOffHandStack().isOf(this.item)) {
                this.applyRotation();
                InventoryUtil.useItem(Hand.OFF_HAND);
                this.forceUse = true;
                return;
            }
            if (QuickImports.mc.player.getMainHandStack().isOf(this.item)) {
                this.applyRotation();
                InventoryUtil.useItem(Hand.MAIN_HAND);
                this.forceUse = true;
                return;
            }
            int oldSlot = QuickImports.mc.player.getInventory().selectedSlot;
            int bestSlot = InventoryUtil.findBestSlotInHotBar();
            if (hbSlot != -1) {
                this.applyRotation();
                InventoryUtil.swapToSlot(hbSlot);
                InventoryUtil.useItem(Hand.MAIN_HAND);
                InventoryUtil.swapToSlot(oldSlot);
                this.forceUse = true;
            } else if (invSlot != -1) {
                Runnable runnable = () -> {
                    this.applyRotation();
                    InventoryUtil.swapSlots(invSlot, bestSlot);
                    InventoryUtil.swapToSlot(bestSlot);
                    InventoryUtil.useItem(Hand.MAIN_HAND);
                    InventoryUtil.swapToSlot(oldSlot);
                    InventoryUtil.swapSlots(invSlot, bestSlot);
                    this.forceUse = true;
                };
                if (SlownessManager.isEnabled()) {
                    SlownessManager.applySlowness(10L, runnable);
                } else {
                    runnable.run();
                }
            }
        }

        public void executeLegitMode(int bind) {
            switch (this.usageState.ordinal()) {
                case 0: {
                    if (bind != -1 && !KeyStorage.isPressed(bind)) {
                        return;
                    }
                    this.targetSlot = InventoryUtil.findItem(this.item, true);
                    this.previousSlot = QuickImports.mc.player.getInventory().selectedSlot;
                    if (this.targetSlot == -1) {
                        this.targetSlot = InventoryUtil.findItem(this.item, false);
                        if (this.targetSlot == -1) {
                            return;
                        }
                        this.usageState = UsageState.SWAP_ITEM;
                        this.stateDelay = 1;
                        break;
                    }
                    QuickImports.mc.player.getInventory().selectedSlot = this.targetSlot;
                    this.usageState = UsageState.USE_ITEM;
                    this.stateDelay = 1;
                    break;
                }
                case 1: {
                    if (this.stateDelay-- > 0) {
                        return;
                    }
                    int hotbarSlot = InventoryUtil.findBestSlotInHotBar();
                    if (hotbarSlot != -1) {
                        Runnable toUseItem = () -> {
                            InventoryUtil.swapSlots(this.targetSlot, hotbarSlot);
                            QuickImports.mc.player.getInventory().selectedSlot = this.targetSlot = hotbarSlot;
                            InventoryUtil.swapToSlot(this.targetSlot);
                            this.usageState = UsageState.USE_ITEM;
                            this.stateDelay = 1;
                        };
                        if (SlownessManager.isEnabled()) {
                            SlownessManager.applySlowness(10L, toUseItem);
                            break;
                        }
                        toUseItem.run();
                        break;
                    }
                    this.usageState = UsageState.IDLE;
                    break;
                }
                case 2: {
                    if (this.stateDelay-- > 0) {
                        return;
                    }
                    this.applyRotation();
                    InventoryUtil.useItem(Hand.MAIN_HAND);
                    this.usageState = UsageState.RESTORE_SLOT;
                    this.stateDelay = 1;
                    break;
                }
                case 3: {
                    if (this.stateDelay-- > 0) {
                        return;
                    }
                    QuickImports.mc.player.getInventory().selectedSlot = this.previousSlot;
                    this.usageState = UsageState.IDLE;
                    this.pendingAction = null;
                    this.forceUse = true;
                }
            }
        }

        @Generated
        public Item getItem() {
            return this.item;
        }

        @Generated
        public Module getProvider() {
            return this.provider;
        }

        @Generated
        public boolean isForceUse() {
            return this.forceUse;
        }

        @Generated
        public boolean isUseRotation() {
            return this.useRotation;
        }

        @Generated
        public Rotation getCustomRotation() {
            return this.customRotation;
        }

        @Generated
        public int getTargetSlot() {
            return this.targetSlot;
        }

        @Generated
        public int getPreviousSlot() {
            return this.previousSlot;
        }

        @Generated
        public int getStateDelay() {
            return this.stateDelay;
        }

        @Generated
        public Runnable getPendingAction() {
            return this.pendingAction;
        }

        @Generated
        public UsageState getUsageState() {
            return this.usageState;
        }

        @Generated
        public ItemUsage(Item item, Module provider) {
            this.item = item;
            this.provider = provider;
        }

        @Generated
        public void setUseRotation(boolean useRotation) {
            this.useRotation = useRotation;
        }

        public static enum UsageState {
            IDLE,
            SWAP_ITEM,
            USE_ITEM,
            RESTORE_SLOT;

        }
    }
}

