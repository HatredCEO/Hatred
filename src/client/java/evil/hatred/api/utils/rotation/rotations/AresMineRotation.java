package evil.hatred.api.utils.rotation.rotations;

import ru.metaculture.sdk.Compile;
import evil.hatred.api.utils.rotation.GCDFixer;
import evil.hatred.api.utils.rotation.RotationUtil;
import evil.hatred.api.utils.rotation.manager.Rotation;
import evil.hatred.api.utils.rotation.manager.RotationMode;
import evil.hatred.client.modules.impl.combat.KillAura;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Хуманизированная ротация AresMine:
 * 1. Не моментальное наведение: человеческое время реакции, постепенный разгон скорости (накопление инерции)
 *    и плавное гашение скорости при подлете к цели.
 * 2. Не по прямой линии: каждое движение (первичное сведение и возврат после отводки) искривляется
 *    поперечной силой (дугообразная / параболическая траектория руки на коврике мыши).
 * 3. Натуральные отводки за хитбокс ТОЛЬКО между ударами: во время перезарядки оружия прицел
 *    свободно дрейфует за пределы силуэта противника.
 * 4. Плавный криволинейный возврат на хитбокс: перед ударом прицел возвращается не моментально,
 *    с рандомизированной скоростью и по плавной дуге.
 * 5. Полное отсутствие привязки к одному поинту: внутри площади хитбокса прицел полностью свободен.
 */
public class AresMineRotation extends RotationMode {

    private enum StrokeState {
        INITIAL_ACQUISITION, // Первичное сведение на цель (по дуге, не моментально)
        ON_HITBOX,           // Свободный трекинг внутри хитбокса без фиксации точки
        DRIFT_OUTSIDE,       // Отводка за пределы хитбокса во время перезарядки удара
        RETURNING            // Плавный возврат на хитбокс к моменту готовности удара
    }

    // Состояние физической модели камеры
    private float yawVelocity = 0.0f;
    private float pitchVelocity = 0.0f;
    private float currentYaw = Float.NaN;
    private float currentPitch = Float.NaN;
    private long lastUpdateTime = 0L;

    // Текущая фаза поведения
    private StrokeState strokeState = StrokeState.INITIAL_ACQUISITION;
    private LivingEntity lastTarget = null;
    private float lastKnownCooldown = 1.0f;

    // Параметры криволинейной траектории (дуги)
    private float strokeDistance = 20.0f;
    private float curveSign = 1.0f;
    private float curveIntensity = 6.0f;
    private float strokeSpeedMultiplier = 1.0f;
    private float maxStrokeVelocityYaw = 13.0f;
    private float maxStrokeVelocityPitch = 8.0f;
    private float reactionAccumulator = 0.30f;

    // Параметры отводки между ударами
    private long driftStartTime = 0L;
    private long driftDuration = 0L;
    private float driftYawOffset = 0.0f;
    private float driftPitchOffset = 0.0f;
    private float returnCooldownThreshold = 0.65f;

    // Органический микро-дрейф кисти руки
    private double handSwayPhase = 0.0;

    public AresMineRotation() {
        super("AresMine");
    }

    @Compile
    public void reset() {
        this.yawVelocity = 0.0f;
        this.pitchVelocity = 0.0f;
        this.currentYaw = Float.NaN;
        this.currentPitch = Float.NaN;
        this.lastUpdateTime = 0L;
        this.strokeState = StrokeState.INITIAL_ACQUISITION;
        this.lastTarget = null;
        this.lastKnownCooldown = 1.0f;
        this.reactionAccumulator = 0.30f;
        this.handSwayPhase = ThreadLocalRandom.current().nextDouble(0.0, Math.PI * 2.0);
    }

    /**
     * Вызывается из KillAura в момент удара: запускает естественную отводку за хитбокс.
     */
    public void onAttack() {
        long now = System.currentTimeMillis();
        this.strokeState = StrokeState.DRIFT_OUTSIDE;
        this.driftStartTime = now;
        // Длительность фазы отводки наружу (220 - 360 мс)
        this.driftDuration = ThreadLocalRandom.current().nextLong(220L, 360L);
        // Порог кулдауна, при котором начинается обратный возврат на цель (60% - 72%)
        this.returnCooldownThreshold = (float) ThreadLocalRandom.current().nextDouble(0.60, 0.72);

        // Направление отводки: продолжаем вектор инерции мыши или рандомизируем сторону
        float dir = Math.signum(this.yawVelocity);
        if (Math.abs(dir) < 0.1f) {
            dir = ThreadLocalRandom.current().nextBoolean() ? 1.0f : -1.0f;
        }

        // Вынос за пределы хитбокса (3.5° - 6.5° по горизонтали)
        this.driftYawOffset = dir * (float) ThreadLocalRandom.current().nextDouble(3.5, 6.5);
        // Небольшой естественный вертикальный отскок кисти (-2.0° до +2.2°)
        this.driftPitchOffset = (float) ThreadLocalRandom.current().nextDouble(-2.0, 2.2);

        // Расслабленная скорость отводки
        this.strokeSpeedMultiplier = (float) ThreadLocalRandom.current().nextDouble(0.70, 0.95);
        this.maxStrokeVelocityYaw = (float) ThreadLocalRandom.current().nextDouble(10.0, 14.0);
        this.maxStrokeVelocityPitch = (float) ThreadLocalRandom.current().nextDouble(6.0, 9.0);
        this.reactionAccumulator = 0.40f;
    }

    /**
     * Инициализирует параметры криволинейного броска (дуги) с рандомной скоростью и направлением искривления.
     */
    private void startCurvedStroke(float currentDistance, float minSpeed, float maxSpeed, float minVel, float maxVel) {
        this.strokeDistance = Math.max(currentDistance, 8.0f);
        // Рандомная сторона искривления дуги (влево/вправо, вверх/вниз)
        this.curveSign = ThreadLocalRandom.current().nextBoolean() ? 1.0f : -1.0f;
        // Сила кривизны дуги (отклонение от прямой линии)
        this.curveIntensity = (float) ThreadLocalRandom.current().nextDouble(4.5, 8.5);
        // Адаптивный множитель скорости наводки
        this.strokeSpeedMultiplier = (float) ThreadLocalRandom.current().nextDouble(minSpeed, maxSpeed);
        // Максимальные человеческие скорости мыши
        this.maxStrokeVelocityYaw = (float) ThreadLocalRandom.current().nextDouble(minVel, maxVel);
        this.maxStrokeVelocityPitch = (float) ThreadLocalRandom.current().nextDouble(minVel * 0.6f, maxVel * 0.65f);
        this.reactionAccumulator = 0.28f;
    }

    @Override
    @Compile
    public Rotation process(Rotation currentRotation, Rotation targetRotation, Vec3d vec3d, Entity entity) {
        if (mc.player == null) {
            return targetRotation != null ? targetRotation : currentRotation;
        }

        KillAura aura = KillAura.getInstance();
        LivingEntity target = entity instanceof LivingEntity living ? living : (aura != null ? aura.getTarget() : null);

        // Инициализация текущих углов
        if (!Float.isFinite(this.currentYaw) || !Float.isFinite(this.currentPitch)) {
            this.currentYaw = currentRotation != null ? currentRotation.getYaw() : mc.player.getYaw();
            this.currentPitch = currentRotation != null ? currentRotation.getPitch() : mc.player.getPitch();
        }

        long now = System.currentTimeMillis();
        if (this.lastUpdateTime == 0L) {
            this.lastUpdateTime = now;
        }
        float dt = MathHelper.clamp((now - this.lastUpdateTime) / 50.0f, 0.2f, 2.0f);
        this.lastUpdateTime = now;

        // Если цели нет — плавно гасим инерцию
        if (target == null && vec3d == null && targetRotation == null) {
            this.yawVelocity *= 0.6f;
            this.pitchVelocity *= 0.6f;
            this.strokeState = StrokeState.INITIAL_ACQUISITION;
            this.lastTarget = null;
            return new Rotation(this.currentYaw, this.currentPitch);
        }

        // Обнаружение смены цели
        if (target != this.lastTarget) {
            this.lastTarget = target;
            this.strokeState = StrokeState.INITIAL_ACQUISITION;
            Vec2f angleToTarget = RotationUtil.calculate(mc.player.getEyePos(), target.getBoundingBox().getCenter());
            float initialDist = (float) Math.hypot(MathHelper.wrapDegrees(angleToTarget.x - this.currentYaw), angleToTarget.y - this.currentPitch);
            startCurvedStroke(initialDist, 0.80f, 1.20f, 11.0f, 15.5f);
        }

        // Отслеживание удара по сбросу кулдауна
        float currentCooldown = mc.player.getAttackCooldownProgress(0.0f);
        if (currentCooldown < this.lastKnownCooldown - 0.45f) {
            onAttack();
        }
        this.lastKnownCooldown = currentCooldown;

        Vec3d eyePos = mc.player.getEyePos();
        double reach = aura != null ? aura.getAttackDistance() + aura.getPreDistance() + 0.5 : 5.5;
        boolean isLookingAtBox = target != null && isCrosshairLookingAtHitbox(target, this.currentYaw, this.currentPitch, reach);

        // --- 1. Управление состояниями (Отводка между ударами и Возврат к удару) ---
        if (this.strokeState == StrokeState.DRIFT_OUTSIDE) {
            long elapsed = now - this.driftStartTime;
            // Пора возвращаться на цель: либо кулдаун достиг порога готовности, либо вышло время отводки
            if (currentCooldown >= this.returnCooldownThreshold || elapsed >= this.driftDuration) {
                this.strokeState = StrokeState.RETURNING;
                Vec2f angleToHitbox = RotationUtil.calculate(eyePos, getNearestHitboxPoint(target, eyePos, new Rotation(this.currentYaw, this.currentPitch).toVector()));
                float returnDist = (float) Math.hypot(MathHelper.wrapDegrees(angleToHitbox.x - this.currentYaw), angleToHitbox.y - this.currentPitch);
                // Возврат: не моментальный, с рандомизированной скоростью и по новой дуге
                startCurvedStroke(returnDist, 0.75f, 1.22f, 10.0f, 14.5f);
            }
        } else if (this.strokeState == StrokeState.RETURNING) {
            // Прицел вернулся внутрь хитбокса и оружие заряжено -> переходим в свободный трекинг
            if (isLookingAtBox && currentCooldown >= 0.82f) {
                this.strokeState = StrokeState.ON_HITBOX;
            }
        } else if (this.strokeState == StrokeState.INITIAL_ACQUISITION) {
            if (isLookingAtBox) {
                this.strokeState = StrokeState.ON_HITBOX;
            }
        }

        // --- 2. Определение целевого угла (без привязки к одной точке) ---
        float targetYaw;
        float targetPitch;

        if (target != null) {
            Vec3d currentLookVec = new Rotation(this.currentYaw, this.currentPitch).toVector();
            Vec3d nearestPoint = getNearestHitboxPoint(target, eyePos, currentLookVec);
            Vec2f baseAngles = RotationUtil.calculate(eyePos, nearestPoint);

            if (this.strokeState == StrokeState.DRIFT_OUTSIDE) {
                // ОТВОДКА ЗА ХИТБОКС (только между ударами):
                // Прицел плавно смещается за пределы контура цели
                float driftPhase = MathHelper.clamp((now - this.driftStartTime) / (float) Math.max(1L, this.driftDuration), 0.0f, 1.0f);
                float curve = (float) Math.sin(driftPhase * Math.PI * 0.5); // плавно выходит наружу

                targetYaw = baseAngles.x + this.driftYawOffset * curve;
                targetPitch = baseAngles.y + this.driftPitchOffset * curve;
            } else if (this.strokeState == StrokeState.ON_HITBOX) {
                // НА ХИТБОКСЕ:
                // Прицел полностью свободен внутри площади хитбокса (ноль привязки к точке).
                // Лишь мягко сопровождаем вектор перемещения цели.
                Vec3d targetVel = target.getVelocity();
                double distToTarget = Math.max(1.0, eyePos.distanceTo(target.getBoundingBox().getCenter()));
                float leadYaw = (float) Math.toDegrees(targetVel.x / distToTarget) * 0.40f;
                float leadPitch = (float) Math.toDegrees(targetVel.y / distToTarget) * 0.40f;

                targetYaw = this.currentYaw + leadYaw;
                targetPitch = this.currentPitch + leadPitch;
            } else {
                // ПЕРВИЧНОЕ СВЕДЕНИЕ ИЛИ ВОЗВРАТ НА ХИТБОКС:
                // Целимся в ближайшую границу хитбокса, чтобы войти в него с той стороны, где находится прицел
                targetYaw = baseAngles.x;
                targetPitch = baseAngles.y;
            }
        } else if (vec3d != null) {
            Vec2f calc = RotationUtil.calculate(eyePos, vec3d);
            targetYaw = calc.x;
            targetPitch = calc.y;
        } else if (targetRotation != null) {
            targetYaw = targetRotation.getYaw();
            targetPitch = targetRotation.getPitch();
        } else {
            return new Rotation(this.currentYaw, this.currentPitch);
        }

        // --- 3. Расчет дельт углов и криволинейная траектория (дуга) ---
        float deltaYaw = MathHelper.wrapDegrees(targetYaw - this.currentYaw);
        float deltaPitch = targetPitch - this.currentPitch;
        float currentDist = (float) Math.hypot(deltaYaw, deltaPitch);

        // Постепенное накопление ускорения (человеческий разгон мышц, не моментально)
        this.reactionAccumulator = Math.min(1.0f, this.reactionAccumulator + 0.12f * dt);

        // Прямое ускорение к цели
        float stiffness = (0.16f + 0.08f * Math.min(1.0f, currentDist / 30.0f)) * this.strokeSpeedMultiplier * this.reactionAccumulator;
        float accelYaw = deltaYaw * stiffness;
        float accelPitch = deltaPitch * (stiffness * 0.74f);

        // ИСКРИВЛЕНИЕ ТРАЕКТОРИИ (движение НЕ по прямой линии):
        // Добавляем поперечную составляющую ускорения, перпендикулярную прямому вектору
        if (currentDist > 0.4f && this.strokeState != StrokeState.ON_HITBOX) {
            float dirYaw = deltaYaw / currentDist;
            float dirPitch = deltaPitch / currentDist;

            // Перпендикулярный вектор
            float perpYaw = -dirPitch;
            float perpPitch = dirYaw;

            // Параболическая огибающая дуги: максимальная кривизна посередине движения, затухание в начале и в конце
            float progress = MathHelper.clamp(1.0f - (currentDist / this.strokeDistance), 0.0f, 1.0f);
            float arcEnvelope = (float) Math.sin(progress * Math.PI);

            float lateralPower = this.curveSign * this.curveIntensity * arcEnvelope * Math.min(1.0f, currentDist / 10.0f);
            accelYaw += perpYaw * lateralPower;
            accelPitch += perpPitch * (lateralPower * 0.65f);
        }

        // --- 4. Физическая масса, инерция и затухание скорости ---
        float friction = (this.strokeState == StrokeState.ON_HITBOX) ? 0.72f : 0.65f;
        this.yawVelocity = (this.yawVelocity * friction) + (accelYaw * (1.0f - friction) * 2.1f);
        this.pitchVelocity = (this.pitchVelocity * friction) + (accelPitch * (1.0f - friction) * 1.8f);

        // Ограничение максимальной скорости человеческим пределом (предотвращает мгновенный снеп)
        this.yawVelocity = MathHelper.clamp(this.yawVelocity, -this.maxStrokeVelocityYaw, this.maxStrokeVelocityYaw);
        this.pitchVelocity = MathHelper.clamp(this.pitchVelocity, -this.maxStrokeVelocityPitch, this.maxStrokeVelocityPitch);

        // --- 5. Органический микро-дрейф кисти руки ---
        this.handSwayPhase += 0.045 * dt;
        float swayYaw = (float) (Math.sin(this.handSwayPhase * 1.1) * 0.07 + Math.cos(this.handSwayPhase * 2.3) * 0.03);
        float swayPitch = (float) (Math.cos(this.handSwayPhase * 0.9) * 0.05 + Math.sin(this.handSwayPhase * 1.6) * 0.02);

        // --- 6. Шаг и квантование сетки чувствительности мыши (GCD) ---
        float stepYaw = (this.yawVelocity + swayYaw) * dt;
        float stepPitch = (this.pitchVelocity + swayPitch) * dt;

        float fixedDeltaYaw = GCDFixer.getFixRotate(stepYaw);
        float fixedDeltaPitch = GCDFixer.getFixRotate(stepPitch);

        this.currentYaw += fixedDeltaYaw;
        this.currentPitch = MathHelper.clamp(this.currentPitch + fixedDeltaPitch, -89.5f, 89.5f);

        return new Rotation(this.currentYaw, this.currentPitch);
    }

    /**
     * Проверяет, пересекает ли текущий луч прицела хитбокс цели.
     */
    private boolean isCrosshairLookingAtHitbox(LivingEntity target, float yaw, float pitch, double range) {
        if (mc.player == null || target == null) return false;
        Box box = target.getBoundingBox().expand(target.getTargetingMargin());
        Vec3d eyePos = mc.player.getEyePos();
        Vec3d lookVec = new Rotation(yaw, pitch).toVector();
        return box.contains(eyePos) || box.raycast(eyePos, eyePos.add(lookVec.multiply(range))).isPresent();
    }

    /**
     * Находит ближайшую точку на поверхности хитбокса к текущей линии взгляда
     * (исключает фиксацию в центре или в одной точке).
     */
    private Vec3d getNearestHitboxPoint(LivingEntity target, Vec3d eyePos, Vec3d lookVec) {
        Box box = target.getBoundingBox();
        double dist = Math.max(0.5, eyePos.distanceTo(box.getCenter()));
        Vec3d rayAtDist = eyePos.add(lookVec.multiply(dist));

        double marginX = box.getLengthX() * 0.15;
        double marginZ = box.getLengthZ() * 0.15;
        double clampedX = MathHelper.clamp(rayAtDist.x, box.minX + marginX, box.maxX - marginX);
        double clampedZ = MathHelper.clamp(rayAtDist.z, box.minZ + marginZ, box.maxZ - marginZ);

        // Комфортная высота: зона туловища, плеч и груди (от 30% до 80% высоты модели)
        double minY = box.minY + box.getLengthY() * 0.30;
        double maxY = box.maxY - box.getLengthY() * 0.15;
        double clampedY = MathHelper.clamp(rayAtDist.y, minY, maxY);

        return new Vec3d(clampedX, clampedY, clampedZ);
    }
}
