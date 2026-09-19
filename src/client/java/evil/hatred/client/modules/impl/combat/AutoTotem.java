package evil.hatred.client.modules.impl.combat;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.PacketEvent;
import evil.hatred.api.event.events.client.TickEvent;
import evil.hatred.api.event.events.player.other.UpdateEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.MultiBooleanSetting;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.api.utils.math.TimerUtil;
import evil.hatred.api.utils.other.SlownessManager;
import evil.hatred.api.utils.player.InventoryUtil;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;

@ModuleRegister(name = "Auto Totem", category = Category.COMBAT, description = "")
public class AutoTotem extends Module {
	private static final AutoTotem INSTANCE = new AutoTotem();

	private final ModeSetting mode = new ModeSetting("Mode").value("Fast").values("Fast", "Legit");
	private final BooleanSetting syncInventoryMove = new BooleanSetting("InvMove Sync").value(true);
	private final SliderSetting health = new SliderSetting("Health").value(5.0F).range(0.0F, 20.0F).step(0.5F);
	private final MultiBooleanSetting options = new MultiBooleanSetting("Options").value(
		new BooleanSetting("Swap back").value(true),
		new BooleanSetting("No ball switch").value(false),
		new BooleanSetting("Save enchanted").value(false)
	);
	private final MultiBooleanSetting checks = new MultiBooleanSetting("Checks").value(
		new BooleanSetting("Absorption").value(true),
		new BooleanSetting("Crystals").value(true),
		new BooleanSetting("Falling").value(false),
		new BooleanSetting("Elytra").value(false)
	);
	private final SliderSetting healthWithElytra = new SliderSetting("Health with elytra")
		.value(10.0F)
		.range(0.0F, 20.0F)
		.step(0.5F)
		.setVisible(() -> this.checks.isEnabled("Elytra"));
	private final TimerUtil timerUtil = new TimerUtil();

	private int oldItem = -1;
	private boolean totemIsUsed = false;
	private int nonEnchantedTotems = 0;
	private boolean isTotemPlaced = false;
	private int legitState = 0;
	private int legitTicks = 0;
	private int legitTargetSlot = -1;
	private boolean legitHadInventoryScreen = false;
	private LegitAction legitAction = LegitAction.PLACE;
	private boolean canRestoreOffhand = false;
	private int restoreSlot = -1;
	private ItemStack restoreStack = ItemStack.EMPTY;

	private AutoTotem() {
		this.addSettings(this.mode, this.syncInventoryMove, this.health, this.options, this.checks, this.healthWithElytra);
	}

	@Override
	public void onDisable() {
		if (this.legitState > 0 && !this.legitHadInventoryScreen && mc.currentScreen instanceof InventoryScreen) {
			mc.currentScreen.close();
		}
		this.resetState();
	}

	@Override
	public void onEvent() {
		EventListener updateEvent = UpdateEvent.INSTANCE.subscribe(new Listener<>(event -> {
			if (this.syncWithInventoryMove()) {
				return;
			}
			this.updateTotemCount();
			this.handleTotemSwapping();
		}));
		EventListener tickEvent = TickEvent.getInstance().subscribe(new Listener<>(event -> {
			if (!this.syncWithInventoryMove()) {
				return;
			}
			this.updateTotemCount();
			this.handleTotemSwapping();
		}));
		EventListener packetEvent = PacketEvent.getInstance().subscribe(new Listener<>(this::handleTotemUsePacket));
		this.addEvents(updateEvent, tickEvent, packetEvent);
	}

	private void updateTotemCount() {
		this.nonEnchantedTotems = InventoryUtil.countNonEnchantedTotems();
	}

	private void handleTotemSwapping() {
		if (mc.player == null) {
			return;
		}

		if (this.mode.is("Legit")) {
			this.handleLegitTotemSwapping();
			return;
		}

		if (!this.timerUtil.finished(400L)) {
			return;
		}

		if (this.shouldPlaceTotem()) {
			this.placeTotem();
			return;
		}

		if (this.shouldReturnItem() && !this.canSwap()) {
			this.returnOriginalItem();
		}
	}

	private void handleLegitTotemSwapping() {
		if (this.legitState > 0) {
			this.updateLegitState();
			return;
		}

		if (this.shouldStartLegitRestore()) {
			this.beginLegitSwap(this.containerSlot(this.restoreSlot), LegitAction.RESTORE);
			return;
		}

		if (!this.canSwap() || this.hasTotemInHand()) {
			return;
		}

		int slot = InventoryUtil.findBestTotemSlot(this.options.isEnabled("Save enchanted"));
		if (slot == -1) {
			return;
		}

		this.beginLegitSwap(slot, LegitAction.PLACE);
	}

	private void updateLegitState() {
		++this.legitTicks;
		switch (this.legitState) {
			case 1 -> {
				if (this.legitTicks < 2) {
					return;
				}
				this.legitState = 2;
				this.legitTicks = 0;
			}
			case 2 -> {
				this.performLegitSwap(this.legitTargetSlot);
				this.legitState = 3;
				this.legitTicks = 0;
			}
			case 3 -> {
				if (this.legitTicks < 1) {
					return;
				}
				this.closeLegitInventoryIfNeeded();
				this.clearLegitState();
			}
			default -> {
			}
		}

		if (this.legitTicks > 20) {
			this.closeLegitInventoryIfNeeded();
			this.clearLegitState();
		}
	}

	private void beginLegitSwap(int slot, LegitAction action) {
		if (mc.player == null) {
			return;
		}

		this.legitHadInventoryScreen = mc.currentScreen instanceof InventoryScreen;
		this.legitTargetSlot = slot;
		this.legitAction = action;
		this.legitState = 1;
		this.legitTicks = 0;

		if (action == LegitAction.PLACE) {
			this.restoreStack = mc.player.getOffHandStack().copy();
		}

		if (!this.legitHadInventoryScreen) {
			mc.setScreen(new InventoryScreen(mc.player));
		} else {
			this.legitState = 2;
		}
	}

	private void performLegitSwap(int slot) {
		if (mc.player == null || mc.interactionManager == null) {
			this.clearLegitState();
			return;
		}

		int syncId = mc.player.playerScreenHandler.syncId;
		mc.interactionManager.clickSlot(syncId, slot, 40, SlotActionType.SWAP, mc.player);
		if (this.legitAction == LegitAction.PLACE) {
			this.canRestoreOffhand = true;
			this.restoreSlot = this.inventorySlot(slot);
		} else {
			this.canRestoreOffhand = false;
			this.restoreSlot = -1;
			this.restoreStack = ItemStack.EMPTY;
		}
	}

	private boolean shouldStartLegitRestore() {
		if (!this.options.isEnabled("Swap back")) {
			return false;
		}
		if (!this.canRestoreOffhand || this.legitState > 0) {
			return false;
		}
		if (this.canSwap()) {
			return false;
		}
		if (!mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
			return false;
		}
		if (this.restoreSlot < 0 || this.restoreSlot > 35) {
			return false;
		}
		if (this.restoreStack.isEmpty()) {
			return false;
		}

		ItemStack currentStack = mc.player.getInventory().getStack(this.restoreSlot);
		return ItemStack.areItemsAndComponentsEqual(currentStack, this.restoreStack);
	}

	private void closeLegitInventoryIfNeeded() {
		if (!this.legitHadInventoryScreen && mc.currentScreen instanceof InventoryScreen) {
			mc.currentScreen.close();
		}
	}

	private int containerSlot(int inventorySlot) {
		return inventorySlot < 9 ? inventorySlot + 36 : inventorySlot;
	}

	private int inventorySlot(int containerSlot) {
		return containerSlot >= 36 ? containerSlot - 36 : containerSlot;
	}

	private void clearLegitState() {
		this.legitState = 0;
		this.legitTicks = 0;
		this.legitTargetSlot = -1;
		this.legitHadInventoryScreen = false;
		this.legitAction = LegitAction.PLACE;
	}

	private boolean shouldPlaceTotem() {
		int slot = InventoryUtil.findBestTotemSlot(this.options.isEnabled("Save enchanted"));
		return this.canSwap() && slot != -1 && !this.hasTotemInHand();
	}

	private boolean shouldReturnItem() {
		return this.oldItem != -1 && this.options.isEnabled("Swap back");
	}

	private void placeTotem() {
		int slot = InventoryUtil.findBestTotemSlot(this.options.isEnabled("Save enchanted"));
		this.saveCurrentItem(slot);
		this.swapToOffhand(slot);
		this.isTotemPlaced = true;
		this.timerUtil.reset();
	}

	private void returnOriginalItem() {
		this.swapToOffhand(this.oldItem);
		this.isTotemPlaced = false;
		this.oldItem = -1;
		this.timerUtil.reset();
	}

	private void saveCurrentItem(int slot) {
		if (!mc.player.getOffHandStack().isOf(Items.END_CRYSTAL) && this.oldItem == -1) {
			this.oldItem = slot;
		}
	}

	private void handleTotemUsePacket(PacketEvent.PacketEventData event) {
		if (!event.isReceive() || mc.world == null || mc.player == null) {
			return;
		}
		if (!(event.packet() instanceof EntityStatusS2CPacket packet)) {
			return;
		}
		if (packet.getStatus() == 35 && packet.getEntity(mc.world) == mc.player) {
			this.totemIsUsed = true;
			this.isTotemPlaced = false;
			this.canRestoreOffhand = false;
			this.restoreSlot = -1;
			this.restoreStack = ItemStack.EMPTY;
		}
	}

	private boolean hasTotemInHand() {
		return mc.player.getMainHandStack().isOf(Items.TOTEM_OF_UNDYING) && this.isNotSaveEnchanted(mc.player.getMainHandStack())
			|| mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING) && this.isNotSaveEnchanted(mc.player.getOffHandStack());
	}

	private boolean isNotSaveEnchanted(ItemStack stack) {
		return !this.options.isEnabled("Save enchanted") || !stack.hasEnchantments() || this.nonEnchantedTotems <= 0;
	}

	private boolean canSwap() {
		float healthWithAbsorption = this.calculateEffectiveHealth();
		float finalHealth = mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA) && this.checks.isEnabled("Elytra")
			? this.healthWithElytra.getValue()
			: this.health.getValue();

		if (this.isOffhandProtectedItem()) {
			return false;
		}
		if (this.isInDanger()) {
			return true;
		}
		return healthWithAbsorption <= finalHealth;
	}

	private float calculateEffectiveHealth() {
		float absorption = this.checks.isEnabled("Absorption") ? mc.player.getAbsorptionAmount() : 0.0F;
		return mc.player.getHealth() + absorption;
	}

	private boolean isOffhandProtectedItem() {
		if (this.shouldIgnoreProtection()) {
			return false;
		}
		return this.options.isEnabled("No ball switch") && mc.player.getOffHandStack().isOf(Items.END_CRYSTAL);
	}

	private boolean shouldIgnoreProtection() {
		return this.checks.isEnabled("Falling") && mc.player.fallDistance > 5.0F;
	}

	private boolean isInDanger() {
		return this.checkCrystals() || this.checkFalling();
	}

	private boolean checkCrystals() {
		if (!this.checks.isEnabled("Crystals")) {
			return false;
		}
		for (Entity entity : mc.world.getEntities()) {
			if (this.isDangerousEntity(entity)) {
				return true;
			}
		}
		return false;
	}

	private boolean isDangerousEntity(Entity entity) {
		return (entity instanceof EndCrystalEntity || entity instanceof TntEntity) && mc.player.distanceTo(entity) <= 6.0F;
	}

	private boolean checkFalling() {
		if (!this.checks.isEnabled("Falling")) {
			return false;
		}
		if (mc.player.isGliding()) {
			return false;
		}
		if (mc.player.isOnGround()) {
			return false;
		}
		return mc.player.fallDistance > 10.0F;
	}

	private void swapToOffhand(int slot) {
		if (this.syncWithInventoryMove()) {
			SlownessManager.applySlowness(10L, () -> InventoryUtil.swapToOffhand(slot));
		} else {
			InventoryUtil.swapToOffhand(slot);
		}
	}

	private boolean syncWithInventoryMove() {
		return this.syncInventoryMove.getValue() && SlownessManager.isEnabled();
	}

	private void resetState() {
		this.oldItem = -1;
		this.totemIsUsed = false;
		this.isTotemPlaced = false;
		this.canRestoreOffhand = false;
		this.restoreSlot = -1;
		this.restoreStack = ItemStack.EMPTY;
		this.clearLegitState();
	}

	public static AutoTotem getInstance() {
		return INSTANCE;
	}

	private enum LegitAction {
		PLACE,
		RESTORE
	}
}

