package evil.hatred.client.modules.impl.movement;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.PacketEvent;
import evil.hatred.api.event.events.player.other.MovementInputEvent;
import evil.hatred.api.event.events.player.other.UpdateEvent;
import evil.hatred.api.event.events.render.CameraPositionEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.api.utils.math.TimerUtil;
import evil.hatred.api.utils.other.NetworkUtil;
import evil.hatred.api.utils.other.TextUtil;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

@ModuleRegister(
        name = "Noclip RW",
        category = Category.MOVEMENT,
        description = "Фриз пакетов при копании нижнего и верхнего блока с клипом вперед"
)
public class NoclipRWNew extends Module {
    private static final NoclipRWNew INSTANCE = new NoclipRWNew();

    private final SliderSetting forwardDistance = new SliderSetting("Дистанция клипа")
            .value(1.5F)
            .range(0.0F, 5.0F)
            .step(0.1F);

    private final SliderSetting maxFreezeTime = new SliderSetting("Макс фриз (мс)")
            .value(4000.0F)
            .range(1000.0F, 10000.0F)
            .step(500.0F);

    private final BooleanSetting autoClip = new BooleanSetting("Клипать вперед")
            .value(true);

    private final BooleanSetting onlyMovement = new BooleanSetting("Фризить только перемещение")
            .value(true);

    private final BooleanSetting notify = new BooleanSetting("Оповещения в чат")
            .value(true);

    private enum FreezeState {
        IDLE,
        DIGGING_BOTTOM,
        BOTTOM_BROKEN,
        DIGGING_TOP
    }

    private FreezeState state = FreezeState.IDLE;
    private BlockPos bottomPos;
    private BlockPos topPos;
    private boolean freezing;
    private boolean releasingPackets;
    private final Queue<Packet<?>> packets = new ConcurrentLinkedQueue<>();
    private final TimerUtil freezeTimer = new TimerUtil();

    private NoclipRWNew() {
        addSettings(forwardDistance, maxFreezeTime, autoClip, onlyMovement, notify);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        resetFreeze();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        resetFreeze();
        if (mc.player != null) {
            mc.player.noClip = false;
        }
        NoClipCameraSmoothing.reset();
    }

    @Override
    public void onEvent() {
        EventListener packetEvent = PacketEvent.getInstance().subscribe(new Listener<>(this::onPacket));
        EventListener updateEvent = UpdateEvent.getInstance().subscribe(new Listener<>(event -> onUpdate()));
        EventListener inputEvent = MovementInputEvent.getInstance().subscribe(new Listener<>(this::onInput));
        EventListener cameraEvent = CameraPositionEvent.INSTANCE.subscribe(new Listener<>(this::onCameraPosition));
        addEvents(packetEvent, updateEvent, inputEvent, cameraEvent);
    }

    private void onPacket(PacketEvent.PacketEventData event) {
        if (mc.player == null || mc.world == null || releasingPackets || !event.isSend()) {
            return;
        }

        Packet<?> packet = event.packet();

        // 1. Отслеживаем пакеты копания блоков
        if (packet instanceof PlayerActionC2SPacket action) {
            handlePlayerAction(action);
        }

        // 2. Если включен режим фриза — буферизуем и отменяем пакеты
        if (freezing && shouldFreeze(packet)) {
            packets.add(packet);
            PacketEvent.getInstance().setCancel(true);
        }
    }

    private void handlePlayerAction(PlayerActionC2SPacket action) {
        PlayerActionC2SPacket.Action type = action.getAction();
        BlockPos pos = action.getPos();

        if (type == PlayerActionC2SPacket.Action.START_DESTROY_BLOCK) {
            if (state == FreezeState.IDLE) {
                // Начинаем копать нижний блок — активируем фриз пакетов
                bottomPos = pos;
                topPos = null;
                freezing = true;
                freezeTimer.reset();
                state = FreezeState.DIGGING_BOTTOM;
                if (mc.player != null) {
                    mc.player.noClip = true;
                }
                if (notify.getValue()) {
                    TextUtil.sendMessage("§e[Noclip] Фриз начат (копаем нижний блок)...");
                }
            } else if (state == FreezeState.BOTTOM_BROKEN || state == FreezeState.DIGGING_BOTTOM) {
                // Если копается блок выше или соседний верхний
                if (bottomPos != null && !pos.equals(bottomPos)) {
                    if (pos.getY() > bottomPos.getY() || isPairBlock(bottomPos, pos)) {
                        topPos = pos;
                        state = FreezeState.DIGGING_TOP;
                        if (notify.getValue()) {
                            TextUtil.sendMessage("§b[Noclip] Копаем верхний блок...");
                        }
                    }
                }
            }
        } else if (type == PlayerActionC2SPacket.Action.STOP_DESTROY_BLOCK) {
            if (state == FreezeState.DIGGING_BOTTOM && pos.equals(bottomPos)) {
                // Нижний блок сломан
                state = FreezeState.BOTTOM_BROKEN;
                if (notify.getValue()) {
                    TextUtil.sendMessage("§a[Noclip] Нижний блок сломан! Теперь копай верхний.");
                }
            } else if (state == FreezeState.DIGGING_TOP && (topPos == null || pos.equals(topPos) || isPairBlock(bottomPos, pos))) {
                // Верхний блок сломан — оба готовы!
                completeAndMoveForward();
            }
        }
    }

    private boolean shouldFreeze(Packet<?> packet) {
        // Пакеты взаимодействия с блоками и взмах рукой не фризим, чтобы сервер видел копание
        if (packet instanceof PlayerActionC2SPacket || packet instanceof HandSwingC2SPacket) {
            return false;
        }

        if (onlyMovement.getValue()) {
            return packet instanceof PlayerMoveC2SPacket;
        }

        // Не фризим пинг/кипалайвы, чтобы не кикнуло по таймауту соединения
        String name = packet.getClass().getSimpleName();
        return !name.contains("KeepAlive") && !name.contains("Pong") && !name.contains("Query");
    }

    private void onUpdate() {
        if (mc.player == null || mc.world == null) {
            return;
        }

        if (freezing) {
            mc.player.noClip = true;

            // Защита от бесконечного фриза
            if (freezeTimer.finished(maxFreezeTime.getValue())) {
                if (notify.getValue()) {
                    TextUtil.sendMessage("§c[Noclip] Время фриза истекло, сброс пакетов.");
                }
                resetFreeze();
                return;
            }

            // Проверяем разрушение блоков в мире (на случай отсутствия явного STOP_DESTROY_BLOCK)
            if (state == FreezeState.DIGGING_BOTTOM && bottomPos != null) {
                if (mc.world.getBlockState(bottomPos).isAir()) {
                    state = FreezeState.BOTTOM_BROKEN;
                    if (notify.getValue()) {
                        TextUtil.sendMessage("§a[Noclip] Нижний блок сломан! Теперь копай верхний.");
                    }
                }
            }

            if (state == FreezeState.BOTTOM_BROKEN && bottomPos != null) {
                BlockPos above = bottomPos.up();
                if (topPos != null && topPos.equals(above) && mc.world.getBlockState(topPos).isAir()) {
                    completeAndMoveForward();
                    return;
                }
                // Если верхний блок уже был сломан
                if (topPos == null && mc.world.getBlockState(above).isAir()) {
                    completeAndMoveForward();
                    return;
                }
            }

            if (state == FreezeState.DIGGING_TOP && topPos != null) {
                if (mc.world.getBlockState(topPos).isAir()) {
                    completeAndMoveForward();
                }
            }
        }
    }

    private void completeAndMoveForward() {
        if (notify.getValue()) {
            TextUtil.sendMessage("§a[Noclip] Оба блока сломаны! Отфриз и движение вперед.");
        }

        // 1. Клипаем / двигаем вперед
        if (autoClip.getValue() && mc.player != null) {
            double yaw = Math.toRadians(mc.player.getYaw());
            double dist = forwardDistance.getValue();
            double offsetX = -Math.sin(yaw) * dist;
            double offsetZ = Math.cos(yaw) * dist;

            if (mc.options.getPerspective().isFirstPerson()) {
                NoClipCameraSmoothing.beginStep(new Vec3d(offsetX, 0.0, offsetZ), 100);
            }

            mc.player.setPosition(
                    mc.player.getX() + offsetX,
                    mc.player.getY(),
                    mc.player.getZ() + offsetZ
            );

            // Небольшой пуш вперед для естественного продолжения движения
            Vec3d forwardVel = new Vec3d(-Math.sin(yaw) * 0.25, mc.player.getVelocity().y, Math.cos(yaw) * 0.25);
            mc.player.setVelocity(forwardVel);
        }

        // 2. Отфризиваем и отправляем накопившиеся пакеты
        releasePackets();

        // 3. Сбрасываем состояние
        freezing = false;
        state = FreezeState.IDLE;
        bottomPos = null;
        topPos = null;
    }

    private void releasePackets() {
        this.releasingPackets = true;
        try {
            while (!this.packets.isEmpty()) {
                Packet<?> packet = this.packets.poll();
                if (packet != null) {
                    NetworkUtil.sendSilentPacket(packet);
                }
            }
        } finally {
            this.releasingPackets = false;
        }
        this.freezeTimer.reset();
    }

    private void resetFreeze() {
        releasePackets();
        freezing = false;
        state = FreezeState.IDLE;
        bottomPos = null;
        topPos = null;
    }

    private boolean isPairBlock(BlockPos first, BlockPos second) {
        if (first == null || second == null) return false;
        return Math.abs(first.getY() - second.getY()) == 1
                && Math.abs(first.getX() - second.getX()) <= 1
                && Math.abs(first.getZ() - second.getZ()) <= 1;
    }

    private void onInput(MovementInputEvent.MovementInputEventData event) {
        if (freezing) {
            event.setSneak(false);
        }
    }

    private void onCameraPosition(CameraPositionEvent.Data event) {
        if (mc.player == null || event.getPos() == null) {
            return;
        }
        if (!mc.options.getPerspective().isFirstPerson()) {
            NoClipCameraSmoothing.reset();
            return;
        }
        event.setPos(NoClipCameraSmoothing.apply(mc.player, event.getPos()));
    }

    public static class NoClipCameraSmoothing {
        private static Vec3d offset = Vec3d.ZERO;
        private static long startTime;
        private static long duration;

        public static void beginStep(Vec3d stepOffset, long stepDuration) {
            double elapsed = System.currentTimeMillis() - startTime;
            double progress = duration > 0 ? Math.min(1.0, elapsed / (double) duration) : 1.0;
            Vec3d remaining = offset.multiply(1.0 - progress);
            offset = remaining.add(stepOffset);
            startTime = System.currentTimeMillis();
            duration = Math.max(1, stepDuration);
        }

        public static void beginStep(ClientPlayerEntity player) {
        }

        public static Vec3d apply(ClientPlayerEntity player, Vec3d currentPos) {
            return apply(currentPos);
        }

        public static Vec3d apply(Vec3d currentPos) {
            if (currentPos == null || offset.lengthSquared() < 1.0E-6) {
                return currentPos;
            }
            double elapsed = System.currentTimeMillis() - startTime;
            if (duration <= 0 || elapsed >= duration) {
                offset = Vec3d.ZERO;
                return currentPos;
            }
            double progress = Math.min(1.0, Math.max(0.0, elapsed / (double) duration));
            return currentPos.subtract(offset.multiply(1.0 - progress));
        }

        public static void reset() {
            offset = Vec3d.ZERO;
            startTime = 0;
            duration = 0;
        }
    }

    public static NoclipRWNew getInstance() {
        return INSTANCE;
    }
}
