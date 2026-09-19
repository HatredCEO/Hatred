package evil.hatred.client.modules.impl.movement;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.TickEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.api.utils.other.TextUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.vehicle.AbstractBoatEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.List;

@ModuleRegister(
        name = "BoatFly",
        category = Category.MOVEMENT,
        description = "Лодка для обхода античита Grim. Клип через стены или полёт."
)
public class BoatFly extends Module {
    private static final BoatFly INSTANCE = new BoatFly();

    private final ModeSetting mode = new ModeSetting("Mode")
            .value("Clip")
            .values("Clip", "Fly");
    private final SliderSetting speed = new SliderSetting("Speed")
            .value(1.5f)
            .range(0.1f, 5.0f)
            .step(0.1f);
    private final SliderSetting boost = new SliderSetting("Boost")
            .value(0.6f)
            .range(0.1f, 2.0f)
            .step(0.1f);
    private final BooleanSetting autoBreak = new BooleanSetting("Auto Break")
            .value(true);

    private static final List<Item> BOAT_ITEMS = List.of(
            Items.OAK_BOAT, Items.SPRUCE_BOAT, Items.BIRCH_BOAT, Items.JUNGLE_BOAT,
            Items.ACACIA_BOAT, Items.DARK_OAK_BOAT, Items.MANGROVE_BOAT, Items.CHERRY_BOAT,
            Items.PALE_OAK_BOAT, Items.BAMBOO_RAFT
    );

    private AbstractBoatEntity currentBoat;
    private boolean placed;

    private BoatFly() {
        this.addSettings(this.mode, this.speed, this.boost, this.autoBreak);
    }

    @Override
    public void onEnable() {
        this.currentBoat = null;
        this.placed = false;
    }

    @Override
    public void onDisable() {
        if (this.currentBoat != null) {
            this.currentBoat.noClip = false;
            this.currentBoat.setNoGravity(false);
        }
        if (this.autoBreak.getValue()) {
            this.breakBoat();
        }
        if (mc.player != null && this.currentBoat != null && mc.player.getVehicle() == this.currentBoat) {
            mc.player.stopRiding();
        }
        this.currentBoat = null;
        this.placed = false;
    }

    @Override
    public void onEvent() {
        EventListener tickEvent = TickEvent.getInstance().subscribe(new Listener<>(event -> this.onTick()));
        this.addEvents(tickEvent);
    }

    private void onTick() {
        if (mc.player == null || mc.world == null) {
            return;
        }

        // Если игрок уже сидит в лодке — сразу используем её
        if (mc.player.getVehicle() instanceof AbstractBoatEntity boat && boat.isAlive()) {
            this.currentBoat = boat;
            this.placed = true;
        }

        // Если лодки нет — ищем рядом стоящую лодку
        if (this.currentBoat == null || !this.currentBoat.isAlive()) {
            this.currentBoat = this.findBoat();
        }

        // Если лодки рядом нет и мы ещё не пытались её поставить — ставим из хотбара
        if (this.currentBoat == null && !this.placed) {
            if (!this.tryPlaceBoat()) {
                TextUtil.sendMessage(Formatting.RED + "[BoatFly] Сядьте в лодку или поместите лодку в хотбар!");
                this.setEnabled(false);
                return;
            }
            this.placed = true;
            return;
        }

        if (this.currentBoat == null || !this.currentBoat.isAlive()) {
            this.currentBoat = this.findBoat();
            if (this.currentBoat == null) {
                return;
            }
        }

        // Сажаем игрока в лодку (и на клиенте, и на сервере)
        if (mc.player.getVehicle() != this.currentBoat) {
            if (mc.interactionManager != null) {
                mc.interactionManager.interactEntity(mc.player, this.currentBoat, Hand.MAIN_HAND);
            }
            mc.player.startRiding(this.currentBoat, true);
            if (!mc.player.hasVehicle()) {
                return;
            }
        }

        // Включаем noClip и отключаем гравитацию для плавного полёта/клипа
        this.currentBoat.noClip = true;
        this.currentBoat.setNoGravity(true);
        this.currentBoat.setYaw(mc.player.getYaw());

        if (this.mode.is("Fly")) {
            this.flyBoat();
        } else {
            this.clipBoat();
        }
    }

    private boolean tryPlaceBoat() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) {
            return false;
        }

        int boatSlot = this.findBoatSlot();
        if (boatSlot == -1) {
            return false;
        }

        int prev = mc.player.getInventory().selectedSlot;
        mc.player.getInventory().selectedSlot = boatSlot;
        this.sendPacket(new UpdateSelectedSlotC2SPacket(boatSlot));

        BlockPos placePos = mc.player.getBlockPos();
        BlockPos supportPos = placePos.down();
        BlockHitResult hit = new BlockHitResult(
                Vec3d.ofCenter(supportPos).add(0.0, 0.5, 0.0), Direction.UP, supportPos, false
        );
        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
        mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
        this.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));

        mc.player.getInventory().selectedSlot = prev;
        this.sendPacket(new UpdateSelectedSlotC2SPacket(prev));

        return true;
    }

    private AbstractBoatEntity findBoat() {
        if (mc.world == null || mc.player == null) {
            return null;
        }

        if (mc.player.getVehicle() instanceof AbstractBoatEntity boat && boat.isAlive()) {
            return boat;
        }

        for (Entity entity : mc.world.getOtherEntities(mc.player, mc.player.getBoundingBox().expand(5.0))) {
            if (entity instanceof AbstractBoatEntity boat && boat.isAlive()) {
                return boat;
            }
        }
        return null;
    }

    private void flyBoat() {
        if (mc.player == null || this.currentBoat == null) {
            return;
        }

        Vec3d velocity = mc.player.getVelocity();
        double y = velocity.y;

        if (mc.options.jumpKey.isPressed()) {
            y = this.boost.getValue();
        } else if (mc.options.sneakKey.isPressed()) {
            y = -this.boost.getValue();
        } else if (this.mode.is("Fly")) {
            y = 0.0;
        }

        double forward = mc.player.input != null ? mc.player.input.movementForward : mc.player.forwardSpeed;
        double strafe = mc.player.input != null ? mc.player.input.movementSideways : mc.player.sidewaysSpeed;
        float yaw = mc.player.getYaw();

        double sin = Math.sin(Math.toRadians(yaw));
        double cos = Math.cos(Math.toRadians(yaw));

        double mx = strafe * cos - forward * sin;
        double mz = forward * cos + strafe * sin;

        double len = Math.sqrt(mx * mx + mz * mz);
        if (len > 0.0) {
            mx /= len;
            mz /= len;
        }

        double spd = this.speed.getValue();
        mx *= spd;
        mz *= spd;

        this.currentBoat.setVelocity(mx, y, mz);
        mc.player.setVelocity(mx, y, mz);
    }

    private void clipBoat() {
        if (mc.player == null || this.currentBoat == null) {
            return;
        }

        Vec3d velocity = mc.player.getVelocity();
        double y = velocity.y;

        if (mc.options.jumpKey.isPressed()) {
            y = this.boost.getValue();
        } else if (mc.options.sneakKey.isPressed()) {
            y = -this.boost.getValue();
        }

        double forward = mc.player.input != null ? mc.player.input.movementForward : mc.player.forwardSpeed;
        double strafe = mc.player.input != null ? mc.player.input.movementSideways : mc.player.sidewaysSpeed;
        float yaw = mc.player.getYaw();

        double sin = Math.sin(Math.toRadians(yaw));
        double cos = Math.cos(Math.toRadians(yaw));

        double mx = strafe * cos - forward * sin;
        double mz = forward * cos + strafe * sin;

        double len = Math.sqrt(mx * mx + mz * mz);
        if (len > 0.0) {
            mx /= len;
            mz /= len;
        }

        double spd = this.speed.getValue();
        mx *= spd;
        mz *= spd;

        this.currentBoat.setVelocity(mx, y, mz);
        mc.player.setVelocity(mx, y, mz);
    }

    private void breakBoat() {
        if (this.currentBoat == null || !this.currentBoat.isAlive()) {
            return;
        }
        if (mc.player == null || mc.world == null) {
            return;
        }

        if (mc.player.getVehicle() == this.currentBoat) {
            mc.player.stopRiding();
        }

        this.currentBoat.discard();
        this.currentBoat = null;
        this.placed = false;
    }

    private int findBoatSlot() {
        if (mc.player == null) {
            return -1;
        }
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty() && (stack.isIn(ItemTags.BOATS) || BOAT_ITEMS.contains(stack.getItem()))) {
                return i;
            }
        }
        return -1;
    }

    public static BoatFly getInstance() {
        return INSTANCE;
    }
}
