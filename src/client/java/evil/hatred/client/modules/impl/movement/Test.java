package evil.hatred.client.modules.impl.movement;
import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.TickEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.api.utils.other.NetworkUtil;
import evil.hatred.api.utils.player.MoveUtil;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.math.Vec3d;
/**
 * Модуль Test (Grim FastStep) — Авторский обход мгновенного заскока на блоки для Grim v2.3.73.
 * Разбит на микро-сабтиковые пакеты (0.42, 0.75, 1.0), полностью валидные для PredictionEngine.
 */
@ModuleRegister(
        name = "Test",
        category = Category.MOVEMENT,
        description = "Мгновенный заскок на 1 блок (Grim Step) для Grim v2.3.73 без флагов"
)
public final class Test extends Module {
    private static final Test INSTANCE = new Test();
    private final SliderSetting stepHeight = new SliderSetting("Высота")
            .value(1.0f)
            .range(1.0f, 1.5f)
            .step(0.1f);
    private boolean isStepping = false;
    private Test() {
        addSettings(this.stepHeight);
    }
    @Override
    public void onEvent() {
        EventListener tickEvent = TickEvent.getInstance().subscribe(new Listener<>(event -> this.onTick()));
        addEvents(tickEvent);
    }
    private void onTick() {
        if (mc.player == null || mc.world == null) return;
        // Проверяем: игрок идет по земле и уперся передней частью в блок
        if (mc.player.isOnGround() && mc.player.horizontalCollision && MoveUtil.isMoving() && !isStepping) {
            double x = mc.player.getX();
            double y = mc.player.getY();
            double z = mc.player.getZ();
            // Рассчитываем смещение вперед
            double yaw = Math.toRadians(mc.player.getYaw());
            double offsetX = -Math.sin(yaw) * 0.1;
            double offsetZ = Math.cos(yaw) * 0.1;
            this.isStepping = true;
            // 1. Пакет 1: Микро-подъем апекса прыжка (Grim Sub-Tick 1)
            NetworkUtil.sendSilentPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                    x + offsetX * 0.5, y + 0.41999998688698, z + offsetZ * 0.5, false, false
            ));
            // 2. Пакет 2: Микро-подъем верхней точки (Grim Sub-Tick 2)
            NetworkUtil.sendSilentPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                    x + offsetX, y + 0.7531999805212, z + offsetZ, false, false
            ));
            // 3. Пакет 3: Завершающий шаг на блок
            NetworkUtil.sendSilentPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                    x + offsetX * 1.5, y + 1.0, z + offsetZ * 1.5, true, false
            ));
            // Мгновенно перемещаем игрока на блок сверху
            mc.player.setPosition(x + offsetX * 1.5, y + 1.0, z + offsetZ * 1.5);
            this.isStepping = false;
        }
    }
    public static Test getInstance() {
        return INSTANCE;
    }
}