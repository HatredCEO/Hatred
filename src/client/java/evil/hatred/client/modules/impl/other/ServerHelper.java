package evil.hatred.client.modules.impl.other;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.KeyEvent;
import evil.hatred.api.event.events.client.PostTickEvent;
import evil.hatred.api.event.events.client.TickEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BindSetting;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.utils.other.TextUtil;
import evil.hatred.api.utils.player.MoveUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.ItemCooldownManager;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@ModuleRegister(name = "Server Helper", category = Category.OTHER, description = "Server helper with item hotkeys and automatic utility actions")
public class ServerHelper extends Module {
    private static final ServerHelper INSTANCE = new ServerHelper();
    private static final long ITEM_USE_SLOWNESS_TOTAL_MS = 95L;
    private static final long ITEM_USE_DELAY_MS = 35L;
    private static final int REQUIRED_STOPPED_END_TICKS = 3;

    private final ModeSetting targetServer = new ModeSetting("Target Server")
            .value("FunTime")
            .values("FunTime", "SpookyTime", "HolyWorld", "ReallyWorld", "AresMine", "Custom");

    private final BooleanSetting physicalItemSwap = new BooleanSetting("Physical Item Swap")
            .value(false)
            .setVisible(() -> targetServer.is("FunTime"));

    private final BooleanSetting autoGodsAura = new BooleanSetting("Auto God's Aura")
            .value(false)
            .setVisible(() -> targetServer.is("FunTime") || targetServer.is("SpookyTime"));

    // FunTime / SpookyTime binds
    private final BindSetting trapBind = new BindSetting("Trap");
    private final BindSetting freezingSnowballBind = new BindSetting("Freezing Snowball");
    private final BindSetting plastBind = new BindSetting("Plast");
    private final BindSetting disorientationBind = new BindSetting("Disorientation");
    private final BindSetting revealingDustBind = new BindSetting("Revealing Dust");
    private final BindSetting windChargeBind = new BindSetting("Wind Charge");
    private final BindSetting fireChargeBind = new BindSetting("Fire Charge");
    private final BindSetting godsAuraBind = new BindSetting("God's Aura");

    // HolyWorld binds
    private final BindSetting explosiveThingBind = new BindSetting("Explosive Thing");
    private final BindSetting explosiveStickBind = new BindSetting("Explosive Stick");
    private final BindSetting explosiveTrapBind = new BindSetting("Explosive Trap");
    private final BindSetting stunBind = new BindSetting("Stun");
    private final BindSetting snowballBind = new BindSetting("Snowball");

    // Common binds
    private final BindSetting chorusBind = new BindSetting("Chorus");
    private final BindSetting totemBind = new BindSetting("Totem");

    private final List<ServerBind> serverBinds = List.of(
            bind("Trap", Items.NETHERITE_SCRAP, trapBind, "FunTime", "SpookyTime"),
            bind("Freezing Snowball", Items.SNOWBALL, freezingSnowballBind, "FunTime", "SpookyTime"),
            bind("Plast", Items.DRIED_KELP, plastBind, "FunTime", "SpookyTime"),
            bind("Disorientation", Items.ENDER_EYE, disorientationBind, "FunTime", "SpookyTime"),
            bind("Revealing Dust", Items.SUGAR, revealingDustBind, "FunTime", "SpookyTime"),
            bind("Wind Charge", Items.WIND_CHARGE, windChargeBind, "FunTime", "SpookyTime"),
            bind("Fire Charge", Items.FIRE_CHARGE, fireChargeBind, "FunTime", "SpookyTime"),
            bind("God's Aura", Items.PHANTOM_MEMBRANE, godsAuraBind, "FunTime", "SpookyTime"),
            bind("Explosive Thing", Items.FIRE_CHARGE, explosiveThingBind, "HolyWorld"),
            bind("Explosive Stick", Items.BLAZE_ROD, explosiveStickBind, "HolyWorld"),
            bind("Explosive Trap", Items.PRISMARINE_SHARD, explosiveTrapBind, "HolyWorld"),
            bind("Stun", Items.NETHER_STAR, stunBind, "HolyWorld"),
            bind("Snowball", Items.SNOWBALL, snowballBind, "HolyWorld"),
            bind("Chorus", Items.CHORUS_FRUIT, chorusBind, "FunTime", "SpookyTime", "ReallyWorld", "HolyWorld", "AresMine", "Custom"),
            bind("Totem", Items.TOTEM_OF_UNDYING, totemBind, "FunTime", "SpookyTime", "ReallyWorld", "HolyWorld", "AresMine", "Custom")
    );

    private long lastAuraUse;
    private boolean pendingItemUse;
    private boolean pendingItemUsed;
    private boolean movementLocked;
    private boolean pendingReleasedAtPreTick;
    private int pendingItemSlot = -1;
    private int pendingSelectedSlot = -1;
    private int pendingStoppedEndTicks;
    private long pendingUseAtMs;
    private long pendingReleaseAtMs;
    private Item pendingItem;
    private String pendingItemName;
    private boolean pendingNotify;
    private final List<DeltaUseTask> deltaUseTasks = new ArrayList<>();

    private ServerHelper() {
        addSettings(
                targetServer,
                physicalItemSwap,
                autoGodsAura,
                trapBind, freezingSnowballBind, plastBind, disorientationBind,
                revealingDustBind, windChargeBind, fireChargeBind, godsAuraBind,
                explosiveThingBind, explosiveStickBind, explosiveTrapBind, stunBind, snowballBind,
                chorusBind, totemBind
        );
    }

    private ServerBind bind(String name, Item item, BindSetting setting, String... servers) {
        List<String> list = Arrays.asList(servers);
        setting.setVisible(() -> list.contains(targetServer.getValue()));
        return new ServerBind(name, item, setting, list);
    }

    public static ServerHelper getInstance() {
        return INSTANCE;
    }

    @Override
    public void onEvent() {
        EventListener keyEvent = KeyEvent.getInstance().subscribe(new Listener<>(event -> onKey(event.key(), event.action(), event.mouse())));
        EventListener tickEvent = TickEvent.getInstance().subscribe(new Listener<>(event -> onPreTick()));
        EventListener postTickEvent = PostTickEvent.getInstance().subscribe(new Listener<>(event -> onPostTick()));
        addEvents(keyEvent, tickEvent, postTickEvent);
    }

    private void onKey(int key, int action, boolean mouse) {
        if (mouse || action != GLFW.GLFW_PRESS || key <= 0) return;
        if (!isEnabled()) return;
        if (mc.player == null || mc.currentScreen != null) return;

        String currentServer = targetServer.getValue();
        for (ServerBind bind : serverBinds) {
            if (bind.setting().getValue() == key && bind.supportedServers().contains(currentServer)) {
                if (usesDeltaItemUse()) {
                    queueDeltaItemUse(bind.item(), bind.name(), true);
                } else if (usesPhysicalItemSwap()) {
                    togglePhysicalItemSwap(bind, true);
                } else {
                    useInventoryItem(bind.item(), bind.name(), true);
                }
                return;
            }
        }
    }

    private void onPreTick() {
        if (!isEnabled()) return;
        tickDeltaItemUse(true);
        tickPendingItemUse(true);
    }

    private void onPostTick() {
        if (!isEnabled()) return;
        tickDeltaItemUse(false);
        tickPendingItemUse(false);
        if (!usesPhysicalItemSwap()) {
            restorePhysicalItemSwaps();
        }
        onAutoGodsAura();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        deltaUseTasks.clear();
        MoveUtil.updateMovementKeys();
        restorePhysicalItemSwaps();
        resetPendingItemUse();
    }

    private void onAutoGodsAura() {
        if (!autoGodsAura.getValue() || mc.player == null) return;
        String currentServer = targetServer.getValue();
        if (!currentServer.equalsIgnoreCase("FunTime") && !currentServer.equalsIgnoreCase("SpookyTime")) return;

        var weakness = mc.player.getStatusEffect(StatusEffects.WEAKNESS);
        if (weakness == null || weakness.getAmplifier() < 1 || weakness.getDuration() < 300) return;
        if (mc.player.getAbsorptionAmount() > 3.0F) return;
        if (System.currentTimeMillis() - lastAuraUse < 5000L) return;

        ItemStack membrane = new ItemStack(Items.PHANTOM_MEMBRANE);
        if (mc.player.getItemCooldownManager().isCoolingDown(membrane)) return;

        boolean used;
        if (usesDeltaItemUse()) {
            used = queueDeltaItemUse(Items.PHANTOM_MEMBRANE, "God's Aura", false);
        } else {
            used = useInventoryItem(Items.PHANTOM_MEMBRANE, "God's Aura", false);
        }
        if (used) {
            lastAuraUse = System.currentTimeMillis();
        }
    }

    public boolean queueDeltaItemUse(Item item, String name, boolean notify) {
        if (mc.player == null || mc.interactionManager == null) {
            return false;
        }
        restorePhysicalItemSwaps();
        resetPendingItemUse();
        if (mc.player.getItemCooldownManager().isCoolingDown(new ItemStack(item))) {
            if (notify) {
                message(name + " is on cooldown.");
            }
            return false;
        }
        if (findHotbarItem(item) < 0 && findInventoryItem(item) < 0) {
            if (notify) {
                message(name + " is not in your inventory.");
            }
            return false;
        }
        deltaUseTasks.add(new DeltaUseTask(item));
        MoveUtil.releaseMovementKeys();
        return true;
    }

    private void tickDeltaItemUse(boolean allowUse) {
        if (!usesDeltaItemUse()) {
            if (!deltaUseTasks.isEmpty()) {
                deltaUseTasks.clear();
                MoveUtil.updateMovementKeys();
            }
            return;
        }
        if (deltaUseTasks.isEmpty()) {
            return;
        }
        if (mc.player == null || mc.interactionManager == null) {
            deltaUseTasks.clear();
            MoveUtil.updateMovementKeys();
            return;
        }

        DeltaUseTask task = deltaUseTasks.getFirst();
        MoveUtil.releaseMovementKeys();
        if (!allowUse && task.releasedAtPreTick) {
            task.stoppedEndTicks++;
            task.releasedAtPreTick = false;
            return;
        }
        if (!allowUse) {
            return;
        }

        task.releasedAtPreTick = true;
        if (task.tick < 0 && (task.stoppedEndTicks < REQUIRED_STOPPED_END_TICKS || System.currentTimeMillis() < task.useAtMs)) {
            return;
        }

        int hotbarSlot = findHotbarItem(task.item);
        int inventorySlot = findInventoryItem(task.item);
        if (task.tick == -1 && hotbarSlot == -1 && inventorySlot == -1) {
            deltaUseTasks.removeFirst();
            MoveUtil.updateMovementKeys();
            return;
        }

        task.tick++;
        if (task.tick == 0) {
            task.originalSelectedSlot = mc.player.getInventory().selectedSlot;
            if (hotbarSlot != -1) {
                task.itemSlot = hotbarSlot;
                if (hotbarSlot != mc.player.getInventory().selectedSlot) {
                    mc.player.getInventory().selectedSlot = hotbarSlot;
                }
                return;
            }
            if (inventorySlot != -1) {
                task.itemSlot = inventorySlot;
                mc.interactionManager.clickSlot(
                        mc.player.playerScreenHandler.syncId,
                        toMenuSlot(inventorySlot),
                        mc.player.getInventory().selectedSlot,
                        SlotActionType.SWAP,
                        mc.player
                );
            }
            return;
        }

        if (task.tick == 1) {
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            return;
        }

        if (task.tick == 2) {
            if (task.itemSlot > 8) {
                mc.interactionManager.clickSlot(
                        mc.player.playerScreenHandler.syncId,
                        toMenuSlot(task.itemSlot),
                        task.originalSelectedSlot,
                        SlotActionType.SWAP,
                        mc.player
                );
            } else if (task.originalSelectedSlot != mc.player.getInventory().selectedSlot) {
                mc.player.getInventory().selectedSlot = task.originalSelectedSlot;
            }
            deltaUseTasks.removeFirst();
            if (deltaUseTasks.isEmpty()) {
                MoveUtil.updateMovementKeys();
            }
        }
    }

    private boolean togglePhysicalItemSwap(ServerBind bind, boolean notify) {
        if (bind.swapped()) {
            restorePhysicalItemSwap(bind);
            return true;
        }
        if (mc.player == null || mc.interactionManager == null) {
            return false;
        }
        int sourceSlot = findInventoryItem(bind.item());
        int hotbarSlot = mc.player.getInventory().selectedSlot;
        if (sourceSlot < 0) {
            if (notify) {
                message(bind.name() + " is not in your inventory.");
            }
            return false;
        }
        if (sourceSlot == hotbarSlot) {
            return true;
        }

        bind.sourceSlot(sourceSlot);
        bind.hotbarSlot(hotbarSlot);
        mc.interactionManager.clickSlot(
                mc.player.playerScreenHandler.syncId,
                toMenuSlot(sourceSlot),
                hotbarSlot,
                SlotActionType.SWAP,
                mc.player
        );
        return true;
    }

    private void restorePhysicalItemSwaps() {
        for (ServerBind bind : serverBinds) {
            restorePhysicalItemSwap(bind);
        }
    }

    private void restorePhysicalItemSwap(ServerBind bind) {
        if (!bind.swapped()) {
            return;
        }
        int sourceSlot = bind.sourceSlot();
        int hotbarSlot = bind.hotbarSlot();
        bind.clearSwap();
        if (mc.player == null || mc.interactionManager == null || sourceSlot < 0 || hotbarSlot < 0) {
            return;
        }
        mc.interactionManager.clickSlot(
                mc.player.playerScreenHandler.syncId,
                toMenuSlot(sourceSlot),
                hotbarSlot,
                SlotActionType.SWAP,
                mc.player
        );
    }

    public boolean useInventoryItem(Item item, String name, boolean notify) {
        if (mc.player == null || mc.interactionManager == null) {
            return false;
        }
        restorePhysicalItemSwaps();
        if (mc.player.getItemCooldownManager().isCoolingDown(new ItemStack(item))) {
            if (notify) {
                message(name + " is on cooldown.");
            }
            return false;
        }
        int slot = findInventoryItem(item);
        if (slot < 0) {
            if (notify) {
                message(name + " is not in your inventory.");
            }
            return false;
        }
        startPendingItemUse(item, name, slot, mc.player.getInventory().selectedSlot, notify);
        return true;
    }

    private void startPendingItemUse(Item item, String name, int slot, int selected, boolean notify) {
        resetPendingItemUse();
        pendingItemUse = true;
        pendingItemUsed = false;
        movementLocked = true;
        pendingReleasedAtPreTick = false;
        pendingItemSlot = slot;
        pendingSelectedSlot = selected;
        pendingStoppedEndTicks = 0;
        pendingItem = item;
        pendingItemName = name;
        pendingNotify = notify;
        long now = System.currentTimeMillis();
        pendingUseAtMs = now + ITEM_USE_DELAY_MS;
        pendingReleaseAtMs = now + ITEM_USE_SLOWNESS_TOTAL_MS;
        MoveUtil.releaseMovementKeys();
    }

    private void tickPendingItemUse(boolean allowUse) {
        if (!pendingItemUse) {
            return;
        }

        stopMovementForPendingUse(allowUse);
        long now = System.currentTimeMillis();
        if (!allowUse && pendingReleasedAtPreTick && !pendingItemUsed) {
            pendingStoppedEndTicks++;
            pendingReleasedAtPreTick = false;
        }
        if (allowUse && !pendingItemUsed && pendingStoppedEndTicks >= REQUIRED_STOPPED_END_TICKS && now >= pendingUseAtMs) {
            performPendingItemUse();
        }
        if (pendingItemUsed && now >= pendingReleaseAtMs) {
            finishPendingItemUse();
        }
    }

    private void stopMovementForPendingUse(boolean preTick) {
        MoveUtil.releaseMovementKeys();
        if (preTick) {
            pendingReleasedAtPreTick = true;
        }
    }

    private void performPendingItemUse() {
        if (!pendingItemUse || pendingItemUsed || pendingItemSlot < 0 || pendingSelectedSlot < 0 || mc.player == null || mc.interactionManager == null) {
            return;
        }
        if (pendingItem != null && !mc.player.getInventory().getStack(pendingItemSlot).isOf(pendingItem)) {
            int updatedSlot = findInventoryItem(pendingItem);
            if (updatedSlot < 0) {
                if (pendingNotify && pendingItemName != null) {
                    message(pendingItemName + " is not in your inventory.");
                }
                pendingItemUsed = true;
                return;
            }
            pendingItemSlot = updatedSlot;
        }

        int selected = Math.max(0, Math.min(8, pendingSelectedSlot));
        mc.player.getInventory().selectedSlot = selected;
        if (pendingItemSlot == selected) {
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            pendingItemUsed = true;
            return;
        }

        int menuSlot = toMenuSlot(pendingItemSlot);
        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, menuSlot, selected, SlotActionType.SWAP, mc.player);
        mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, menuSlot, selected, SlotActionType.SWAP, mc.player);
        pendingItemUsed = true;
    }

    private void finishPendingItemUse() {
        pendingItemUse = false;
        pendingItemUsed = false;
        pendingReleasedAtPreTick = false;
        pendingItemSlot = -1;
        pendingSelectedSlot = -1;
        pendingStoppedEndTicks = 0;
        pendingUseAtMs = 0L;
        pendingReleaseAtMs = 0L;
        pendingItem = null;
        pendingItemName = null;
        pendingNotify = false;
        if (movementLocked) {
            MoveUtil.updateMovementKeys();
            movementLocked = false;
        }
    }

    private void resetPendingItemUse() {
        pendingItemUse = false;
        pendingItemUsed = false;
        pendingReleasedAtPreTick = false;
        pendingItemSlot = -1;
        pendingSelectedSlot = -1;
        pendingStoppedEndTicks = 0;
        pendingUseAtMs = 0L;
        pendingReleaseAtMs = 0L;
        pendingItem = null;
        pendingItemName = null;
        pendingNotify = false;
        if (movementLocked) {
            MoveUtil.updateMovementKeys();
            movementLocked = false;
        }
    }

    private boolean usesPhysicalItemSwap() {
        return targetServer.is("FunTime") && physicalItemSwap.getValue();
    }

    private boolean usesDeltaItemUse() {
        return targetServer.is("FunTime") && !physicalItemSwap.getValue();
    }

    public static int toMenuSlot(int inventorySlot) {
        return inventorySlot < 9 ? inventorySlot + 36 : inventorySlot;
    }

    public int findInventoryItem(Item item) {
        if (mc.player == null) return -1;
        for (int slot = 0; slot < 36; slot++) {
            if (mc.player.getInventory().getStack(slot).isOf(item)) {
                return slot;
            }
        }
        return -1;
    }

    public int findHotbarItem(Item item) {
        if (mc.player == null) return -1;
        for (int slot = 0; slot < 9; slot++) {
            if (mc.player.getInventory().getStack(slot).isOf(item)) {
                return slot;
            }
        }
        return -1;
    }

    public boolean hasInventoryItem(Item item) {
        return findInventoryItem(item) >= 0;
    }

    public static ItemStack findInventoryStack(MinecraftClient mc, Item item) {
        if (mc.player != null) {
            for (int slot = 0; slot < 36; slot++) {
                ItemStack stack = mc.player.getInventory().getStack(slot);
                if (!stack.isEmpty() && stack.isOf(item)) {
                    return stack;
                }
            }
        }
        return new ItemStack(item);
    }

    public static int remainingCooldownTicks(MinecraftClient mc, Item item, String name) {
        if (mc.player != null) {
            ItemCooldownManager cooldowns = mc.player.getItemCooldownManager();
            ItemStack stack = findInventoryStack(mc, item);
            if (!cooldowns.isCoolingDown(stack)) {
                return 0;
            }
            Identifier group = cooldowns.getGroup(stack);
            int tickCount = cooldowns.tick;
            var entry = cooldowns.entries.get(group);
            if (entry != null) {
                int remaining = entry.endTick() - tickCount;
                if (remaining > 0) {
                    return remaining;
                }
            }
            for (Map.Entry<Identifier, ItemCooldownManager.Entry> e : cooldowns.entries.entrySet()) {
                if (e.getKey().equals(group) || e.getKey().getPath().equalsIgnoreCase(name)) {
                    int remaining = e.getValue().endTick() - tickCount;
                    if (remaining > 0) {
                        return remaining;
                    }
                }
            }
        }
        return 0;
    }

    private void message(String text) {
        TextUtil.sendMessage(Formatting.RED + text);
    }

    public record HudItem(String name, Item item, int key) {}

    public List<HudItem> hudItems() {
        List<HudItem> list = new ArrayList<>();
        String currentServer = targetServer.getValue();
        for (ServerBind bind : serverBinds) {
            if (bind.supportedServers().contains(currentServer)) {
                list.add(new HudItem(bind.name(), bind.item(), bind.setting().getValue()));
            }
        }
        return list;
    }

    private static final class DeltaUseTask {
        private final Item item;
        private int originalSelectedSlot;
        private int itemSlot;
        private int tick = -1;
        private int stoppedEndTicks;
        private long useAtMs = System.currentTimeMillis() + ITEM_USE_DELAY_MS;
        private boolean releasedAtPreTick;

        private DeltaUseTask(Item item) {
            this.item = item;
        }
    }

    public static final class ServerBind {
        private final String name;
        private final Item item;
        private final BindSetting setting;
        private final List<String> supportedServers;
        private int sourceSlot = -1;
        private int hotbarSlot = -1;

        public ServerBind(String name, Item item, BindSetting setting, List<String> supportedServers) {
            this.name = name;
            this.item = item;
            this.setting = setting;
            this.supportedServers = supportedServers;
        }

        public String name() { return name; }
        public Item item() { return item; }
        public BindSetting setting() { return setting; }
        public List<String> supportedServers() { return supportedServers; }
        public int sourceSlot() { return sourceSlot; }
        public void sourceSlot(int sourceSlot) { this.sourceSlot = sourceSlot; }
        public int hotbarSlot() { return hotbarSlot; }
        public void hotbarSlot(int hotbarSlot) { this.hotbarSlot = hotbarSlot; }
        public boolean swapped() { return sourceSlot != -1; }
        public void clearSwap() { sourceSlot = -1; hotbarSlot = -1; }
    }
}