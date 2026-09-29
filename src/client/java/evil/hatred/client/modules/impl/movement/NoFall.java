package evil.hatred.client.modules.impl.movement;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.PacketEvent;
import evil.hatred.api.event.events.client.TickEvent;
import evil.hatred.api.event.events.player.other.MovementInputEvent;
import evil.hatred.api.event.events.player.other.UpdateEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.Setting;
import evil.hatred.api.utils.math.TimerUtil;
import evil.hatred.api.utils.other.NetworkUtil;
import evil.hatred.api.utils.other.TimerManager;
import evil.hatred.api.utils.player.ElytraUtil;
import evil.hatred.api.utils.player.simulate.SimulatedPlayer;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.s2c.common.DisconnectS2CPacket;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.screen.slot.SlotActionType;

@ModuleRegister(name = "NoFall", category = Category.MOVEMENT, description = "Prevents taking fall damage")
public class NoFall extends Module {
    private static final NoFall INSTANCE = new NoFall();

    public final ModeSetting mode = new ModeSetting("Mode").values("Grim v72", "Grim v73").value("Grim v72");

    public int ticksToJump;
    public boolean falling;
    private boolean jumping;
    private int timerResetTicks;
    private final TimerUtil fallBackCooldown = new TimerUtil();
    private final TimerUtil packetCooldown = new TimerUtil();

    private NoFall() {
        this.addSettings((Setting<?>[]) new Setting[]{this.mode});
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.jumping = false;
        this.falling = false;
        this.timerResetTicks = 0;
        this.ticksToJump = 0;
        TimerManager.setTimer(1.0f);
    }

    @Override
    public void onEvent() {
        EventListener packetListener = PacketEvent.getInstance().subscribe(new Listener<>(this::onPacket));
        EventListener updateListener = UpdateEvent.getInstance().subscribe(new Listener<>(event -> this.onUpdate()));
        EventListener tickListener = TickEvent.getInstance().subscribe(new Listener<>(event -> this.onTick()));
        EventListener movementInputListener = MovementInputEvent.getInstance().subscribe(new Listener<>(this::onMovementInput));

        this.addEvents(packetListener, updateListener, tickListener, movementInputListener);
    }

    private void onPacket(PacketEvent.PacketEventData data) {
        if (data.isReceive()) {
            var packet = data.packet();
            if (packet instanceof GameJoinS2CPacket || packet instanceof DisconnectS2CPacket || packet instanceof PlayerRespawnS2CPacket) {
                this.reset();
            }
        }

        if (mc.player == null) {
            return;
        }

        if (mc.getNetworkHandler() != null && mc.getNetworkHandler().getBrand() != null && mc.getNetworkHandler().getBrand().equals("LonyGrief")) {
            return;
        }

        if (this.mode.is("Grim v72")) {
            if (data.isReceive() && data.packet() instanceof PlayerPositionLookS2CPacket) {
                if (this.jumping) {
                    this.timerResetTicks = 2;
                    this.jumping = false;
                }
            }
        } else if (this.mode.is("Grim v73")) {
            if (data.isSend() && data.packet() instanceof PlayerMoveC2SPacket p) {
                if (this.falling) {
                    if (p.isOnGround() && this.ticksToJump == 0) {
                        NetworkUtil.sendSilentPacket(new PlayerMoveC2SPacket.OnGroundOnly(true, false));
                        this.fallBackCooldown.reset();
                        this.jumping = true;
                    }
                }
            }
            if (data.isReceive() && data.packet() instanceof PlayerPositionLookS2CPacket) {
                if (this.jumping) {
                    this.ticksToJump = 2;
                    this.jumping = false;
                }
            }
        }
    }

    private void onUpdate() {
        if (mc.player == null) {
            return;
        }

        if (mc.getNetworkHandler() != null && mc.getNetworkHandler().getBrand() != null && mc.getNetworkHandler().getBrand().equals("LonyGrief")) {
            return;
        }

        if (this.mode.is("Grim v72")) {
            this.falling = mc.player.fallDistance > 3.0f;

            if (this.timerResetTicks > 0) {
                this.timerResetTicks--;
            }

            if (this.falling && !mc.player.isOnGround() && SimulatedPlayer.simulateLocalPlayer(1).onGround && this.packetCooldown.finished(200.0f)) {
                boolean gliding = false;
                if (mc.player.getEquippedStack(EquipmentSlot.CHEST).getItem() == Items.ELYTRA) {
                    this.swapArmor(true);
                    gliding = true;
                }
                NetworkUtil.sendSilentPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.START_FALL_FLYING));
                NetworkUtil.sendSilentPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.START_FALL_FLYING));
                if (gliding) {
                    this.swapArmor(false);
                }
                this.packetCooldown.reset();
                this.jumping = true;
                this.fallBackCooldown.reset();
            }

            if (this.fallBackCooldown.finished(300.0f)) {
                this.jumping = false;
                this.timerResetTicks = 0;
            }
        }
    }

    private void onTick() {
        if (mc.player == null) {
            return;
        }

        if (mc.getNetworkHandler() != null && mc.getNetworkHandler().getBrand() != null && mc.getNetworkHandler().getBrand().equals("LonyGrief")) {
            return;
        }

        if (this.mode.is("Grim v73")) {
            this.falling = mc.player.fallDistance > 3.0f;

            if (this.ticksToJump == 2) {
                TimerManager.setTimer(0.5f);
            }
            if (this.ticksToJump <= 1) {
                TimerManager.setTimer(1.0f);
            }

            if (this.ticksToJump > 0) {
                this.ticksToJump--;
            }

            if (this.fallBackCooldown.finished(300.0f)) {
                this.jumping = false;
                this.ticksToJump = 0;
            }
        }
    }

    private void onMovementInput(MovementInputEvent.MovementInputEventData data) {
        if (mc.player == null) {
            return;
        }

        if (mc.getNetworkHandler() != null && mc.getNetworkHandler().getBrand() != null && mc.getNetworkHandler().getBrand().equals("LonyGrief")) {
            return;
        }

        if (this.mode.is("Grim v72")) {
            if (this.jumping) {
                data.setJump(false);
            }
            if (this.timerResetTicks == 2) {
                data.setJump(false);
            }
            if (this.timerResetTicks == 1) {
                data.setJump(true);
            }
        } else if (this.mode.is("Grim v73")) {
            if (this.jumping) {
                data.setJump(false);
            }
            if (this.ticksToJump == 2) {
                data.setJump(false);
            }
            if (this.ticksToJump == 1) {
                data.setJump(true);
            }
        }
    }

    private void swapArmor(boolean chestplate) {
        if (mc.player == null || mc.interactionManager == null) {
            return;
        }

        int slot = chestplate ? ElytraUtil.findBestChestplateSlot() : ElytraUtil.findBestElytraSlot();
        var stack = mc.player.getEquippedStack(EquipmentSlot.CHEST);

        if (slot == -1) {
            return;
        }

        if (chestplate && (stack.getItem() instanceof ArmorItem)) {
            return;
        }

        if (!chestplate && stack.isOf(Items.ELYTRA)) {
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

    public void reset() {
        this.ticksToJump = 0;
        this.falling = false;
        this.jumping = false;
        TimerManager.setTimer(1.0f);
    }

    public static NoFall getInstance() {
        return INSTANCE;
    }
}
