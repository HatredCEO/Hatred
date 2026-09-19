package evil.hatred.client.modules.impl.combat;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.PacketEvent;
import evil.hatred.api.event.events.client.TickEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.api.utils.other.NetworkUtil;
import evil.hatred.api.utils.other.TextUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.vehicle.AbstractBoatEntity;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.VehicleMoveC2SPacket;
import net.minecraft.network.packet.s2c.play.EntityPassengersSetS2CPacket;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec3d;

@ModuleRegister(
        name = "Boat Crits",
        category = Category.COMBAT,
        description = "Наносит критические удары прямо из лодки без визуального выхода"
)
public class BoatCrits extends Module {
    private static final BoatCrits INSTANCE = new BoatCrits();

    private final ModeSetting mode = new ModeSetting("Mode")
            .value("Silent Boat")
            .values("Silent Boat", "Instant Dismount", "Offset -0.0001");

    private final SliderSetting delayTicks = new SliderSetting("Delay Ticks")
            .value(1.0F)
            .range(1.0F, 3.0F)
            .step(1.0F)
            .setVisible(() -> this.mode.is("Silent Boat"));

    private final SliderSetting offset = new SliderSetting("Offset")
            .value(0.0001F)
            .range(0.0001F, 0.01F)
            .step(0.0001F)
            .setVisible(() -> this.mode.is("Offset -0.0001"));

    private final BooleanSetting onlyInBoat = new BooleanSetting("Only In Boat")
            .value(true);

    private final BooleanSetting chatDebug = new BooleanSetting("Chat Debug")
            .value(true);

    private enum HopState {
        IDLE,
        DISMOUNTING,
        ATTACKING
    }

    private HopState hopState = HopState.IDLE;
    private int tickCounter = 0;
    private AbstractBoatEntity savedBoat = null;
    private PlayerInteractEntityC2SPacket savedAttackPacket = null;

    private BoatCrits() {
        this.addSettings(this.mode, this.delayTicks, this.offset, this.onlyInBoat, this.chatDebug);
    }

    @Override
    public void onEvent() {
        EventListener packetListener = PacketEvent.getInstance().subscribe(new Listener<>(this::onPacket));
        EventListener tickListener = TickEvent.getInstance().subscribe(new Listener<>(event -> this.onTick()));
        this.addEvents(packetListener, tickListener);
    }

    @Override
    public void onDisable() {
        this.resetHop();
    }

    private void onTick() {
        if (mc.player == null || mc.world == null) {
            this.resetHop();
            return;
        }

        if (this.hopState == HopState.DISMOUNTING) {
            this.tickCounter++;
            if (this.tickCounter >= this.delayTicks.getValue().intValue()) {
                this.executeHopCrit();
            }
        }
    }

    private void onPacket(PacketEvent.PacketEventData event) {
        if (mc.player == null || mc.world == null) {
            return;
        }

        // Block server passenger packet during the hop so the client camera NEVER leaves the boat!
        if (event.isReceive()) {
            if (this.hopState != HopState.IDLE && event.packet() instanceof EntityPassengersSetS2CPacket) {
                PacketEvent.getInstance().setCancel(true);
            }
            return;
        }

        if (!event.isSend()) {
            return;
        }

        if (!(event.packet() instanceof PlayerInteractEntityC2SPacket packet)) {
            return;
        }

        if (this.onlyInBoat.getValue() && !this.isInBoat()) {
            return;
        }

        if (this.hopState == HopState.ATTACKING) {
            return;
        }

        Entity vehicle = mc.player.getVehicle();
        if (!(vehicle instanceof AbstractBoatEntity boat)) {
            return;
        }

        boolean[] isAttack = new boolean[1];
        packet.handle(new PlayerInteractEntityC2SPacket.Handler() {
            @Override
            public void interact(Hand hand) {
            }

            @Override
            public void interactAt(Hand hand, Vec3d pos) {
            }

            @Override
            public void attack() {
                isAttack[0] = true;
            }
        });

        if (!isAttack[0]) {
            return;
        }

        // Cancel raw attack packet to execute the chosen bypass sequence
        PacketEvent.getInstance().setCancel(true);

        switch (this.mode.getValue()) {
            case "Silent Boat" -> {
                this.savedBoat = boat;
                this.savedAttackPacket = packet;
                this.hopState = HopState.DISMOUNTING;
                this.tickCounter = 0;

                // Send sneak dismount packets to server ONLY (do NOT call mc.player.dismountVehicle)
                // This keeps the player visually sitting inside the boat without any camera jump!
                NetworkUtil.sendSilentPacket(new PlayerInputC2SPacket(new PlayerInput(false, false, false, false, false, true, false)));
                NetworkUtil.sendSilentPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.PRESS_SHIFT_KEY));

                if (this.chatDebug.getValue()) {
                    TextUtil.sendMessage(Formatting.GRAY + "[BoatCrits] " + Formatting.YELLOW + "Silent crit charging...");
                }
            }
            case "Instant Dismount" -> {
                this.sendInstantDismountCrit(packet, boat);
            }
            case "Offset -0.0001" -> {
                this.sendOffsetCrit(packet, boat);
            }
        }
    }

    private void executeHopCrit() {
        if (mc.player == null || this.savedBoat == null || this.savedAttackPacket == null) {
            this.resetHop();
            return;
        }

        double x = mc.player.getX();
        double y = mc.player.getY();
        double z = mc.player.getZ();

        // 1. Send Matrix crit packets while server has dismounted player
        NetworkUtil.sendSilentPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y + 0.114514, z, false, false));
        NetworkUtil.sendSilentPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y + 0.0014159, z, false, false));

        // 2. Send the attack packet while player has no vehicle and positive fallDistance on server
        this.hopState = HopState.ATTACKING;
        try {
            NetworkUtil.sendSilentPacket(this.savedAttackPacket);
        } finally {
            this.hopState = HopState.IDLE;
        }

        mc.player.swingHand(Hand.MAIN_HAND);

        // 3. Ground reset packet
        NetworkUtil.sendSilentPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y, z, true, false));

        // 4. Remount boat on server immediately
        NetworkUtil.sendSilentPacket(PlayerInteractEntityC2SPacket.interact(this.savedBoat, false, Hand.MAIN_HAND));
        NetworkUtil.sendSilentPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.RELEASE_SHIFT_KEY));
        if (mc.player.input != null) {
            NetworkUtil.sendSilentPacket(new PlayerInputC2SPacket(mc.player.input.playerInput));
        }

        if (this.chatDebug.getValue()) {
            TextUtil.sendMessage(Formatting.GRAY + "[BoatCrits] " + Formatting.GREEN + "Silent boat crit landed!");
        }

        this.resetHop();
    }

    private void sendInstantDismountCrit(PlayerInteractEntityC2SPacket attackPacket, AbstractBoatEntity boat) {
        if (mc.player == null) return;

        double x = mc.player.getX();
        double y = mc.player.getY();
        double z = mc.player.getZ();

        // Dismount
        NetworkUtil.sendSilentPacket(new PlayerInputC2SPacket(new PlayerInput(false, false, false, false, false, true, false)));
        NetworkUtil.sendSilentPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.PRESS_SHIFT_KEY));

        // Matrix packets
        NetworkUtil.sendSilentPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y + 0.114514, z, false, false));
        NetworkUtil.sendSilentPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y + 0.0014159, z, false, false));

        // Attack
        this.hopState = HopState.ATTACKING;
        try {
            NetworkUtil.sendSilentPacket(attackPacket);
        } finally {
            this.hopState = HopState.IDLE;
        }

        // Ground & Remount
        NetworkUtil.sendSilentPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y, z, true, false));
        NetworkUtil.sendSilentPacket(PlayerInteractEntityC2SPacket.interact(boat, false, Hand.MAIN_HAND));
        NetworkUtil.sendSilentPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.RELEASE_SHIFT_KEY));
        if (mc.player.input != null) {
            NetworkUtil.sendSilentPacket(new PlayerInputC2SPacket(mc.player.input.playerInput));
        }

        if (this.chatDebug.getValue()) {
            TextUtil.sendMessage(Formatting.GRAY + "[BoatCrits] " + Formatting.GREEN + "Instant dismount crit sent!");
        }
    }

    private void sendOffsetCrit(PlayerInteractEntityC2SPacket attackPacket, AbstractBoatEntity boat) {
        if (mc.player == null) return;

        double x = mc.player.getX();
        double y = mc.player.getY();
        double z = mc.player.getZ();
        double off = this.offset.getValue();

        mc.player.setPosition(x, y - off, z);
        mc.player.setVelocity(mc.player.getVelocity().x, -off, mc.player.getVelocity().z);
        mc.player.fallDistance = (float) Math.max(mc.player.fallDistance, off);
        mc.player.setOnGround(false);

        boat.setPosition(boat.getX(), boat.getY() - off, boat.getZ());
        boat.setVelocity(boat.getVelocity().x, -off, boat.getVelocity().z);
        boat.fallDistance = (float) Math.max(boat.fallDistance, off);
        boat.setOnGround(false);

        NetworkUtil.sendSilentPacket(new PlayerMoveC2SPacket.Full(
                x, y - off, z,
                mc.player.getYaw(), mc.player.getPitch(),
                false, false
        ));
        NetworkUtil.sendSilentPacket(new VehicleMoveC2SPacket(
                new Vec3d(boat.getX(), boat.getY() - off, boat.getZ()),
                boat.getYaw(),
                boat.getPitch(),
                false
        ));

        this.hopState = HopState.ATTACKING;
        try {
            NetworkUtil.sendSilentPacket(attackPacket);
        } finally {
            this.hopState = HopState.IDLE;
        }

        if (this.chatDebug.getValue()) {
            TextUtil.sendMessage(Formatting.GRAY + "[BoatCrits] " + Formatting.GREEN + "Offset -" + off + " sent!");
        }
    }

    private void resetHop() {
        this.hopState = HopState.IDLE;
        this.tickCounter = 0;
        this.savedBoat = null;
        this.savedAttackPacket = null;
    }

    public boolean isInBoat() {
        if (mc.player == null) {
            return false;
        }
        Entity vehicle = mc.player.getVehicle();
        return vehicle instanceof AbstractBoatEntity;
    }

    public boolean isOnlyInBoat() {
        return this.onlyInBoat.getValue();
    }

    public static BoatCrits getInstance() {
        return INSTANCE;
    }
}
