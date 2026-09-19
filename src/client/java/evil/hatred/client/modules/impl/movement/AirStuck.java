package evil.hatred.client.modules.impl.movement;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.PacketEvent;
import evil.hatred.api.event.events.client.TickEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.utils.other.TextUtil;
import evil.hatred.client.modules.impl.player.ElytraHelper;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.math.Vec3d;

@ModuleRegister(name = "Air Stuck", category = Category.MOVEMENT, description = "Позволяет зависнуть в воздухе на месте")
public class AirStuck extends Module {
    private static final AirStuck INSTANCE = new AirStuck();

    private final ModeSetting mode = new ModeSetting("Mode").value("Vanilla").values("Vanilla", "Grim", "Polar");
    private final BooleanSetting autoSwapChest = new BooleanSetting("Swap chestplate").value(true);
    private final BooleanSetting backElytra = new BooleanSetting("Back Elytra").value(true).setVisible(autoSwapChest::getValue);
    private final BooleanSetting fallCheck = new BooleanSetting("Fall check").value(true);

    private Vec3d savedVelocity = Vec3d.ZERO;
    private boolean isElytra;

    private AirStuck() {
        addSettings(mode, autoSwapChest, backElytra, fallCheck);
    }

    @Override
    public void onEvent() {
        PacketEvent packetInstance = PacketEvent.getInstance();
        EventListener packetEvent = packetInstance.subscribe(new Listener<>(event -> onPacket(packetInstance, event)));
        EventListener tickEvent = TickEvent.getInstance().subscribe(new Listener<>(event -> onTick()));
        addEvents(packetEvent, tickEvent);
    }

    private void onPacket(PacketEvent event, PacketEvent.PacketEventData data) {
        if (mc.player == null) {
            return;
        }

        if (data.isSend() && data.packet() instanceof PlayerMoveC2SPacket) {
            event.setCancel(true);
        }
    }

    private void onTick() {
        if (mc.player == null) {
            return;
        }

        mc.player.setVelocity(0.0, 0.0, 0.0);
        mc.player.setNoGravity(true);
    }

    @Override
    public void onEnable() {
        if (mc.player == null || mc.world == null) {
            return;
        }

        if (mc.player.fallDistance == 0.0f && fallCheck.getValue()) {
            TextUtil.sendMessage("You need to fall");
            setEnabled(false);
            return;
        }

        mc.player.setNoGravity(true);
        savedVelocity = mc.player.getVelocity();

        boolean wearingElytra = mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA);
        if (!wearingElytra || !autoSwapChest.getValue()) {
            return;
        }

        isElytra = true;
        ElytraHelper.getInstance().swap(mode, true);
    }

    @Override
    public void onDisable() {
        if (mc.player == null) {
            return;
        }

        if (mc.player.fallDistance == 0.0f && fallCheck.getValue()) {
            return;
        }

        if (savedVelocity != null) {
            mc.player.setVelocity(savedVelocity);
        }

        mc.player.setNoGravity(false);

        boolean wearingChestPlate = mc.player.getEquippedStack(EquipmentSlot.CHEST).getItem() instanceof ArmorItem;
        if (!wearingChestPlate || !(autoSwapChest.getValue() && backElytra.getValue()) || !isElytra) {
            return;
        }

        isElytra = false;
        ElytraHelper.getInstance().swap(mode, false);
    }

    public static AirStuck getInstance() {
        return INSTANCE;
    }
}
