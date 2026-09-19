package evil.hatred.client.modules.impl.player;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.TickEvent;
import evil.hatred.api.event.events.player.move.SprintEvent;
import evil.hatred.api.event.events.player.other.MovementInputEvent;
import evil.hatred.api.event.events.player.other.UpdateEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BindSetting;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.system.backend.KeyStorage;
import evil.hatred.api.utils.other.TextUtil;
import evil.hatred.api.utils.player.ElytraUtil;
import evil.hatred.api.utils.player.PlayerUtil;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;

@ModuleRegister(name = "Elytra Helper", category = Category.PLAYER, description = "Выполняет действия с элитрой по нажатию назначенной клавиши")
public class ElytraHelper extends Module {
    private static final ElytraHelper INSTANCE = new ElytraHelper();
    private static final int AUTO_JUMP_MIN_AIR_TICKS = 3;
    private static final int AUTO_JUMP_MAX_AIR_TICKS = 10;
    private static final int AUTO_JUMP_RETRY_COOLDOWN = 3;

    private final ModeSetting mode = new ModeSetting("Mode").value("Vanilla").values("Vanilla", "Grim", "Polar");
    private final BindSetting swapKey = new BindSetting("Swap key").value(-999);
    private final BindSetting fireworkKey = new BindSetting("Firework key").value(-999);
    private final ModeSetting throwFireworkMode = new ModeSetting("Firework mode").value("Normal").values("Normal", "Legit", "Pick", "RS");
    private final ModeSetting pickSearchLimit = new ModeSetting("Search Limit").value("Only Hotbar").values("Only Hotbar", "All Inventory");
    private final BooleanSetting autoJump = new BooleanSetting("Auto Jump").value(true);

    private boolean fireworkUsed;
    private boolean swapped;
    private boolean swapPressed;
    private boolean fireworkPressed;
    private int legitFireworkStage;
    private int legitSavedSlot = -1;
    private int legitInventorySlot = -1;
    private int legitHotbarSlot = -1;
    private boolean legitRevertSwap;
    private int autoJumpStage;
    private int autoJumpTimer;
    private int autoJumpCooldown;
    private int webCooldown;
    private boolean rsPending;
    private boolean rsWait;

    private ElytraHelper() {
        addSettings(mode, swapKey, fireworkKey, throwFireworkMode, pickSearchLimit, autoJump);
    }

    @Override
    public void onDisable() {
        fireworkUsed = false;
        swapped = false;
        swapPressed = false;
        fireworkPressed = false;
        resetLegitFirework(true);
        rsPending = false;
        rsWait = false;
        resetAutoJump();
        webCooldown = 0;
    }

    @Override
    public void onEvent() {
        EventListener updateEvent = UpdateEvent.getInstance().subscribe(new Listener<>(event -> onUpdate()));
        EventListener tickEvent = TickEvent.getInstance().subscribe(new Listener<>(event -> onTick()));
        EventListener movementInputEvent = MovementInputEvent.getInstance().subscribe(new Listener<>(-100, event -> {
            if (autoJump.getValue() && shouldPressAutoJump()) {
                event.setJump(true);
            }
        }));
        EventListener sprintEvent = SprintEvent.getInstance().subscribe(new Listener<>(-100, event -> {
            if (autoJump.getValue() && shouldSuppressAutoJumpSprint()) {
                event.setSprint(false);
            }
        }));
        addEvents(updateEvent, tickEvent, movementInputEvent, sprintEvent);
    }

    private void onUpdate() {
        if (mc.player == null || mc.world == null || mc.currentScreen != null) {
            swapPressed = false;
            fireworkPressed = false;
            return;
        }

        boolean swapNow = isBindPressed(swapKey.getValue());
        boolean fireworkNow = isBindPressed(fireworkKey.getValue());

        if (swapNow && !swapPressed) {
            swapped = true;
        }
        if (fireworkNow && !fireworkPressed && mc.player.isGliding()) {
            fireworkUsed = true;
        }

        swapPressed = swapNow;
        fireworkPressed = fireworkNow;

        if (!swapped) {
            return;
        }

        swapped = false;
        swap(mode, mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA));
    }

    private void onTick() {
        if (mc.player == null) {
            return;
        }

        boolean inWeb = PlayerUtil.isInWeb();

        if (inWeb) {
            stopAutoJumpIfActive();
            webCooldown = AUTO_JUMP_RETRY_COOLDOWN;
        }

        if (handleLegitFirework()) {
            return;
        }

        if (handleRsFirework()) {
            return;
        }

        if (webCooldown > 0) {
            webCooldown--;
        }

        if (autoJump.getValue() && !inWeb) {
            var chest = mc.player.getEquippedStack(EquipmentSlot.CHEST);
            boolean canAutoJump = chest.isOf(Items.ELYTRA)
                    && webCooldown == 0
                    && !mc.player.isInLava()
                    && !mc.player.isTouchingWater()
                    && !mc.player.hasVehicle()
                    && !mc.player.isGliding()
                    && !mc.player.isSpectator();

            if (canAutoJump) {
                handleAutoJump();
            } else {
                stopAutoJumpIfActive();
            }
        } else if (!inWeb) {
            stopAutoJumpIfActive();
        }

        if (!fireworkUsed) {
            return;
        }

        if (inWeb && !mc.player.isGliding()) {
            fireworkUsed = false;
            return;
        }

        if (inWeb || throwFireworkMode.is("Legit")) {
            startLegitFirework();
        } else if (throwFireworkMode.is("Pick")) {
            startPickFirework();
        } else if (throwFireworkMode.is("RS")) {
            startRsFirework();
        } else if (throwFireworkMode.is("Normal")) {
            ElytraUtil.swapAndUseHvH(Items.FIREWORK_ROCKET);
        } else {
            startLegitFirework();
        }
        fireworkUsed = false;
    }

    private void startLegitFirework() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) {
            return;
        }
        if (mc.player.getItemCooldownManager().isCoolingDown(Items.FIREWORK_ROCKET.getDefaultStack())) {
            return;
        }

        int hotbarSlot = findFireworkSlot(0, 9);
        int inventorySlot = findFireworkSlot(9, 36);
        if (hotbarSlot == -1 && inventorySlot == -1) {
            TextUtil.sendMessage("Firework" + Formatting.GRAY + " not found in inventory");
            return;
        }

        this.legitSavedSlot = mc.player.getInventory().selectedSlot;
        this.legitInventorySlot = -1;
        this.legitRevertSwap = false;

        if (hotbarSlot != -1) {
            this.legitHotbarSlot = hotbarSlot;
            if (hotbarSlot != this.legitSavedSlot) {
                mc.player.getInventory().selectedSlot = hotbarSlot;
                mc.interactionManager.syncSelectedSlot();
            }
        } else {
            this.legitInventorySlot = inventorySlot;
            this.legitHotbarSlot = this.legitSavedSlot;
            this.legitRevertSwap = true;
            mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, inventorySlot, this.legitSavedSlot, SlotActionType.SWAP, mc.player);
            mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.currentScreenHandler.syncId));
        }

        this.legitFireworkStage = 1;
    }

    private void startPickFirework() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null || mc.player.networkHandler == null) {
            return;
        }

        if (mc.player.getItemCooldownManager().isCoolingDown(Items.FIREWORK_ROCKET.getDefaultStack())) {
            return;
        }

        if (mc.player.getMainHandStack().isOf(Items.FIREWORK_ROCKET)) {
            pickUseFirework(Hand.MAIN_HAND);
            return;
        }

        if (mc.player.getOffHandStack().isOf(Items.FIREWORK_ROCKET)) {
            pickUseFirework(Hand.OFF_HAND);
            return;
        }

        int fireworkSlot = findFireworkSlot(0, 9);
        if (fireworkSlot == -1 && pickSearchLimit.is("All Inventory")) {
            fireworkSlot = findFireworkSlot(9, 36);
        }

        if (fireworkSlot == -1) {
            TextUtil.sendMessage("Firework" + Formatting.GRAY + " not found in inventory");
            return;
        }

        int heldSlot = mc.player.getInventory().selectedSlot;

        if (fireworkSlot == heldSlot) {
            pickUseFirework(Hand.MAIN_HAND);
            return;
        }

        if (fireworkSlot < 9) {
            mc.player.getInventory().selectedSlot = fireworkSlot;
            mc.interactionManager.syncSelectedSlot();

            pickUseFirework(Hand.MAIN_HAND);

            mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, 36 + fireworkSlot, heldSlot, SlotActionType.SWAP, mc.player);
            mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.currentScreenHandler.syncId));
        } else {
            mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, fireworkSlot, heldSlot, SlotActionType.SWAP, mc.player);
            mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.currentScreenHandler.syncId));

            pickUseFirework(Hand.MAIN_HAND);
        }
    }

    private void pickUseFirework(Hand hand) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) {
            return;
        }
        mc.interactionManager.sendSequencedPacket(mc.world, sequence ->
                new PlayerInteractItemC2SPacket(hand, sequence, mc.player.getYaw(), mc.player.getPitch()));
        mc.player.swingHand(hand);
    }

    private void startRsFirework() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) {
            return;
        }
        if (mc.player.getItemCooldownManager().isCoolingDown(Items.FIREWORK_ROCKET.getDefaultStack())) {
            return;
        }
        if (mc.player.getMainHandStack().isOf(Items.FIREWORK_ROCKET)
                || mc.player.getOffHandStack().isOf(Items.FIREWORK_ROCKET)
                || findFireworkSlot(0, 36) != -1) {
            rsPending = true;
            rsWait = true;
        }
    }

    private boolean handleRsFirework() {
        if (!rsPending) {
            return false;
        }
        if (mc.player == null || mc.world == null || mc.interactionManager == null) {
            rsPending = false;
            rsWait = false;
            return false;
        }

        if (rsWait) {
            rsWait = false;
            return true;
        }

        rsPending = false;
        useRsFirework();
        return true;
    }

    private void useRsFirework() {
        if (mc.player.getMainHandStack().isOf(Items.FIREWORK_ROCKET)) {
            pickUseFirework(Hand.MAIN_HAND);
            return;
        }
        if (mc.player.getOffHandStack().isOf(Items.FIREWORK_ROCKET)) {
            pickUseFirework(Hand.OFF_HAND);
            return;
        }

        int invSlot = findFireworkSlot(0, 36);
        if (invSlot == -1) {
            return;
        }

        int containerSlot = invSlot < 9 ? invSlot + 36 : invSlot;

        // Кнопка 40 = свап с оффхендом: ракета едет в оффхенд, используется оттуда и возвращается;
        // стоп движения, silent-close и восстановление движения внутри swapWithBypassGrim
        ElytraUtil.swapWithBypassGrim(() -> {
            mc.interactionManager.clickSlot(0, containerSlot, 40, SlotActionType.SWAP, mc.player);
            pickUseFirework(Hand.OFF_HAND);
            mc.interactionManager.clickSlot(0, containerSlot, 40, SlotActionType.SWAP, mc.player);
        });
    }

    private boolean handleLegitFirework() {
        if (this.legitFireworkStage == 0) {
            return false;
        }
        if (mc.player == null || mc.world == null || mc.interactionManager == null) {
            resetLegitFirework(false);
            return false;
        }

        if (this.legitFireworkStage == 1) {
            if (mc.player.getInventory().selectedSlot != this.legitHotbarSlot) {
                mc.player.getInventory().selectedSlot = this.legitHotbarSlot;
                mc.interactionManager.syncSelectedSlot();
            }

            mc.interactionManager.sendSequencedPacket(mc.world, sequence ->
                    new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, sequence, mc.player.getYaw(), mc.player.getPitch()));
            mc.player.swingHand(Hand.MAIN_HAND);
            this.legitFireworkStage = 2;
            return true;
        }

        if (this.legitFireworkStage == 2) {
            resetLegitFirework(true);
            return true;
        }

        resetLegitFirework(true);
        return true;
    }

    private void resetLegitFirework(boolean restore) {
        if (restore && mc.player != null && mc.interactionManager != null) {
            if (this.legitSavedSlot != -1) {
                mc.player.getInventory().selectedSlot = this.legitSavedSlot;
                mc.interactionManager.syncSelectedSlot();
            }

            if (this.legitRevertSwap && this.legitInventorySlot != -1 && this.legitSavedSlot != -1) {
                mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, this.legitInventorySlot, this.legitSavedSlot, SlotActionType.SWAP, mc.player);
                mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.currentScreenHandler.syncId));
            }
        }

        this.legitFireworkStage = 0;
        this.legitSavedSlot = -1;
        this.legitInventorySlot = -1;
        this.legitHotbarSlot = -1;
        this.legitRevertSwap = false;
    }

    private int findFireworkSlot(int start, int end) {
        if (mc.player == null) {
            return -1;
        }

        for (int slot = start; slot < end; slot++) {
            if (mc.player.getInventory().getStack(slot).isOf(Items.FIREWORK_ROCKET)) {
                return slot;
            }
        }
        return -1;
    }

    private int findFreeHotbarSlot() {
        if (mc.player == null) {
            return -1;
        }

        for (int slot = 0; slot < 8; slot++) {
            var stack = mc.player.getInventory().getStack(slot);
            if (stack.isEmpty() || stack.getUseAction() == net.minecraft.item.consume.UseAction.NONE) {
                return slot;
            }
        }
        return -1;
    }

    public void swap(ModeSetting mode, boolean chestplate) {
        if (mode.is("Vanilla")) {
            vanillaSwap(chestplate);
        } else if (mode.is("Grim")) {
            grimSwap(chestplate);
        } else if (mode.is("Polar")) {
            polarSwap(chestplate);
        }
    }

    private void vanillaSwap(boolean chestplate) {
        int slot = chestplate ? ElytraUtil.findBestChestplateSlot() : ElytraUtil.findBestElytraSlot();
        if (slot == -1) {
            sendMissingItemMessage(chestplate);
            return;
        }

        int syncId = mc.player.currentScreenHandler.syncId;
        if (slot >= 0 && slot <= 8) {
            mc.interactionManager.clickSlot(syncId, 6, slot, SlotActionType.SWAP, mc.player);
        } else if (slot >= 9 && slot <= 35) {
            mc.interactionManager.clickSlot(syncId, slot, 8, SlotActionType.SWAP, mc.player);
            mc.interactionManager.clickSlot(syncId, 6, 8, SlotActionType.SWAP, mc.player);
            mc.interactionManager.clickSlot(syncId, slot, 8, SlotActionType.SWAP, mc.player);
        }
    }

    private void grimSwap(boolean chestplate) {
        int slot = chestplate ? ElytraUtil.findBestChestplateSlot() : ElytraUtil.findBestElytraSlot();
        if (slot == -1) {
            sendMissingItemMessage(chestplate);
            return;
        }

        int syncId = mc.player.currentScreenHandler.syncId;
        if (slot >= 0 && slot <= 8) {
            ElytraUtil.swapWithBypassGrim(() -> mc.interactionManager.clickSlot(syncId, 6, slot, SlotActionType.SWAP, mc.player));
        } else if (slot >= 9 && slot <= 35) {
            ElytraUtil.swapWithBypassGrim(() -> {
                mc.interactionManager.clickSlot(syncId, slot, 8, SlotActionType.SWAP, mc.player);
                mc.interactionManager.clickSlot(syncId, 6, 8, SlotActionType.SWAP, mc.player);
                mc.interactionManager.clickSlot(syncId, slot, 8, SlotActionType.SWAP, mc.player);
            });
        }
    }

    private void polarSwap(boolean chestplate) {
        int slot = chestplate ? ElytraUtil.findBestChestplateSlot() : ElytraUtil.findBestElytraSlot();
        if (slot == -1) {
            sendMissingItemMessage(chestplate);
            return;
        }

        int syncId = mc.player.currentScreenHandler.syncId;
        if (slot >= 0 && slot <= 8) {
            ElytraUtil.swapWithBypassPolar(() -> mc.interactionManager.clickSlot(syncId, 6, slot, SlotActionType.SWAP, mc.player));
        } else if (slot >= 9 && slot <= 35) {
            ElytraUtil.swapWithBypassPolar(() -> {
                mc.interactionManager.clickSlot(syncId, slot, 8, SlotActionType.SWAP, mc.player);
                mc.interactionManager.clickSlot(syncId, 6, 8, SlotActionType.SWAP, mc.player);
                mc.interactionManager.clickSlot(syncId, slot, 8, SlotActionType.SWAP, mc.player);
            });
        }
    }

    private void sendMissingItemMessage(boolean chestplate) {
        String item = chestplate ? "Chestplate" : "Elytra";
        TextUtil.sendMessage(item + Formatting.GRAY + " not found in inventory");
    }

    private boolean isBindPressed(int key) {
        return KeyStorage.isPressed(key);
    }

    private void resetAutoJump() {
        this.autoJumpStage = 0;
        this.autoJumpTimer = 0;
        if (mc.player != null) {
            mc.options.jumpKey.setPressed(false);
        }
    }

    private void stopAutoJumpIfActive() {
        if (this.autoJumpStage != 0) {
            resetAutoJump();
        }
    }

    private void handleAutoJump() {
        if (this.autoJumpStage == 0 && this.autoJumpCooldown > 0) {
            this.autoJumpCooldown--;
            return;
        }

        if (mc.player.isGliding()) {
            resetAutoJump();
            return;
        }

        if (this.autoJumpStage == 0) {
            if (mc.player.isOnGround()) {
                this.autoJumpStage = 1;
                this.autoJumpTimer = 1;
                mc.options.jumpKey.setPressed(true);
                mc.player.jump();
            } else {
                this.autoJumpStage = 2;
                this.autoJumpTimer = 0;
            }
        }

        if (this.autoJumpStage == 1) {
            mc.options.jumpKey.setPressed(true);
            if (--this.autoJumpTimer <= 0) {
                this.autoJumpStage = 2;
                this.autoJumpTimer = 0;
            }
            return;
        }

        if (this.autoJumpStage == 2) {
            mc.options.jumpKey.setPressed(false);
            if (!mc.player.isOnGround()) {
                this.autoJumpTimer++;
            }

            if (!mc.player.isOnGround() && this.shouldStartFallFlying()) {
                this.autoJumpStage = 3;
                this.autoJumpTimer = 1;
                mc.options.jumpKey.setPressed(true);
                stopSprintingForAutoJump();
                mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.START_FALL_FLYING));
                mc.player.startGliding();
            }
            if (mc.player.isOnGround() || (this.autoJumpStage == 2 && this.autoJumpTimer > AUTO_JUMP_MAX_AIR_TICKS)) {
                this.autoJumpStage = 0;
                this.autoJumpCooldown = AUTO_JUMP_RETRY_COOLDOWN;
            }
            return;
        }

        if (this.autoJumpStage == 3) {
            mc.options.jumpKey.setPressed(true);
            if (--this.autoJumpTimer <= 0) {
                this.autoJumpStage = 4;
                this.autoJumpTimer = 1;
            }
            return;
        }

        mc.options.jumpKey.setPressed(false);
        if (mc.player.isGliding() || mc.player.isOnGround() || --this.autoJumpTimer <= 0) {
            this.autoJumpStage = 0;
            this.autoJumpCooldown = AUTO_JUMP_RETRY_COOLDOWN;
        }
    }

    private boolean shouldStartFallFlying() {
        return this.autoJumpTimer >= AUTO_JUMP_MIN_AIR_TICKS
                && (mc.player.getVelocity().y <= 0.0 || this.autoJumpTimer >= AUTO_JUMP_MAX_AIR_TICKS);
    }

    private boolean shouldPressAutoJump() {
        return this.autoJumpStage == 1 || this.autoJumpStage == 3;
    }

    private boolean shouldSuppressAutoJumpSprint() {
        return this.autoJumpStage != 0;
    }

    private void stopSprintingForAutoJump() {
        if (mc.player == null) {
            return;
        }

        mc.options.sprintKey.setPressed(false);
        if (mc.player.isSprinting() && mc.player.networkHandler != null) {
            mc.player.setSprinting(false);
            mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.STOP_SPRINTING));
        }
    }

    public static ElytraHelper getInstance() {
        return INSTANCE;
    }
}
