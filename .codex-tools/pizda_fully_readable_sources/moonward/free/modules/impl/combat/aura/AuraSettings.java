package moonward.free.modules.impl.combat.aura;

import lombok.Generated;
import moonward.free.modules.impl.combat.Aura;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.modules.settings.impl.SettingGroup;
import moonward.free.modules.settings.impl.SliderSetting;
import moonward.free.utils.rotations.RotationController;

public class AuraSettings {
   public final SettingGroup<Aura.AssistMode> assistMode;
   public final SettingGroup<Aura.RotationMode> rotationMode;
   public final SliderSetting groundRotationSpeed;
   public final SliderSetting airRotationSpeed;
   public final SliderSetting elytraRotationSpeed;
   public final SliderSetting aimRadius;
   public final BooleanSetting elytraTurnaround;
   public final SliderSetting lockedRotationSpeed;
   public final SliderSetting attackDistance;
   public final SliderSetting aimDistance;
   public final SliderSetting elytraAimDistance;
   public final SliderSetting elytraAttackDistance;
   public final SliderSetting builderAcceleration;
   public final SliderSetting builderAccelerationDuration;
   public final SliderSetting builderRollbackSpeed;
   public final SliderSetting builderElytraBoost;
   public final BooleanSetting slothElytraAcceleration;
   public final SliderSetting slothAccelerationMultiplier;
   public final BooleanSetting onlyWhileJumping;
   public final BooleanSetting throughWalls;
   public final BooleanSetting hitThroughPlayers;
   public final BooleanSetting fromOwnView;
   public final BooleanSetting releaseShield;
   public final BooleanSetting breakShield;
   public final BooleanSetting elytraRotation;
   public final BooleanSetting pauseWhileEating;
   public final SettingGroup<Aura.PredictionMode> predictionMode;
   public final BooleanSetting onlyAfterFlyover;
   public final BooleanSetting elytraRaytrace;
   public final BooleanSetting renderPrediction;
   public final SettingGroup<RotationController.MovementCorrectionMode> movementCorrection;
   public final SettingGroup<Aura.SprintResetMode> sprintResetMode;
   public final SettingGroup<Aura.TargetPriority> targetPriority;

   public AuraSettings() {
      this.assistMode = new SettingGroup<Aura.AssistMode>("Assist Mode", Aura.AssistMode.PRIMARY, this::isRotationMode);
      this.rotationMode = new SettingGroup<Aura.RotationMode>("Ротация", Aura.RotationMode.LONY_GRIEF);
      this.groundRotationSpeed = new SliderSetting("Скорость на земле", 2.0F, 0.0F, 4.0F, 0.01F, () -> this.rotationMode.getObject() == Aura.RotationMode.ASSIST);
      this.airRotationSpeed = new SliderSetting("Скорость в воздухе", 2.0F, 0.0F, 4.0F, 0.01F, () -> this.rotationMode.getObject() == Aura.RotationMode.ASSIST);
      this.elytraRotationSpeed = new SliderSetting("Скорость elytra", 2.0F, 0.0F, 6.0F, 0.01F, () -> this.rotationMode.getObject() == Aura.RotationMode.ASSIST);
      this.aimRadius = new SliderSetting("Радиус наведения", 0.0F, -0.3F, 0.3F, 0.01F, () -> this.rotationMode.getObject() == Aura.RotationMode.ASSIST);
      this.elytraTurnaround = new BooleanSetting("Разворот на элитрах", false, () -> this.rotationMode.getObject() == Aura.RotationMode.ASSIST);
      this.lockedRotationSpeed = new SliderSetting("Скорость когда наведён", 0.25F, 0.0F, 0.5F, 0.01F, () -> this.rotationMode.getObject() == Aura.RotationMode.ASSIST);
      this.attackDistance = new SliderSetting("Дистанция атаки", 2.0F, 0.0F, 5.0F, 0.05F);
      this.aimDistance = new SliderSetting("Дистанция наводки", 3.0F, 0.0F, 6.0F, 0.05F);
      this.elytraAimDistance = new SliderSetting("Дист наводки на элитре", 50.0F, 10.0F, 100.0F, 0.1F);
      this.elytraAttackDistance = new SliderSetting("Дистанция атаки на элитре", 3.0F, 1.0F, 8.0F, 0.05F);
      this.builderAcceleration = new SliderSetting("Скорость рывка", 7.0F, 0.0F, 13.0F, 1.0F, () -> this.rotationMode.getObject() == Aura.RotationMode.BUILDER);
      this.builderAccelerationDuration = new SliderSetting("Длительность рывка", 0.0F, 0.0F, 15.0F, 1.0F, () -> this.rotationMode.getObject() == Aura.RotationMode.BUILDER);
      this.builderRollbackSpeed = new SliderSetting("Скорость отката", 0.0F, 0.0F, 3.0F, 1.0F, () -> this.rotationMode.getObject() == Aura.RotationMode.BUILDER);
      this.builderElytraBoost = new SliderSetting("Буст рывка на элитрах", 1.0F, 1.0F, 3.0F, 0.1F, () -> this.rotationMode.getObject() == Aura.RotationMode.BUILDER);
      this.slothElytraAcceleration = new BooleanSetting("Ускорить элитры", false, () -> this.rotationMode.getObject() == Aura.RotationMode.SLOTH);
      this.slothAccelerationMultiplier = new SliderSetting("Множитель ускорения", 1.5F, 1.0F, 5.0F, 0.1F, () -> this.rotationMode.getObject() == Aura.RotationMode.SLOTH && (Boolean)this.slothElytraAcceleration.getObject());
      this.onlyWhileJumping = new BooleanSetting("Только с пробелом", false);
      this.throughWalls = new BooleanSetting("Сквозь стены", true);
      this.hitThroughPlayers = new BooleanSetting("Бить сквозь игроков", false);
      this.fromOwnView = new BooleanSetting("От своего лица", false, () -> this.rotationMode.getObject() == Aura.RotationMode.BUILDER || this.rotationMode.getObject() == Aura.RotationMode.ASSIST);
      this.releaseShield = new BooleanSetting("Отжимать щит", false);
      this.breakShield = new BooleanSetting("Ломать щит", true);
      this.elytraRotation = new BooleanSetting("Элитра ротация", true);
      this.pauseWhileEating = new BooleanSetting("Не бить если ешь", true);
      this.predictionMode = new SettingGroup<Aura.PredictionMode>("Режим предикта", Aura.PredictionMode.MOTION);
      this.onlyAfterFlyover = new BooleanSetting("Бить только после перелёта", true);
      this.elytraRaytrace = new BooleanSetting("Рейтрейс на элитре", true);
      this.renderPrediction = new BooleanSetting("Рисовать предикт", true);
      this.movementCorrection = new SettingGroup<RotationController.MovementCorrectionMode>("Фикс движения", RotationController.MovementCorrectionMode.FOCUSED);
      this.sprintResetMode = new SettingGroup<Aura.SprintResetMode>("Сброс спринта", Aura.SprintResetMode.HVH);
      this.targetPriority = new SettingGroup<Aura.TargetPriority>("Приоритет", Aura.TargetPriority.DISTANCE);
   }

   public boolean isRotationMode() {
      return this.rotationMode.getObject() == Aura.RotationMode.ASSIST;
   }

   @Generated
   public SettingGroup<Aura.AssistMode> getAssistMode() {
      return this.assistMode;
   }

   @Generated
   public SettingGroup<Aura.RotationMode> getRotationMode() {
      return this.rotationMode;
   }

   @Generated
   public SliderSetting getGroundRotationSpeed() {
      return this.groundRotationSpeed;
   }

   @Generated
   public SliderSetting getAirRotationSpeed() {
      return this.airRotationSpeed;
   }

   @Generated
   public SliderSetting getElytraRotationSpeed() {
      return this.elytraRotationSpeed;
   }

   @Generated
   public SliderSetting getAimRadius() {
      return this.aimRadius;
   }

   @Generated
   public BooleanSetting getElytraTurnaround() {
      return this.elytraTurnaround;
   }

   @Generated
   public SliderSetting getLockedRotationSpeed() {
      return this.lockedRotationSpeed;
   }

   @Generated
   public SliderSetting getAttackDistance() {
      return this.attackDistance;
   }

   @Generated
   public SliderSetting getAimDistance() {
      return this.aimDistance;
   }

   @Generated
   public SliderSetting getElytraAimDistance() {
      return this.elytraAimDistance;
   }

   @Generated
   public SliderSetting getElytraAttackDistance() {
      return this.elytraAttackDistance;
   }

   @Generated
   public SliderSetting getBuilderAcceleration() {
      return this.builderAcceleration;
   }

   @Generated
   public SliderSetting getBuilderAccelerationDuration() {
      return this.builderAccelerationDuration;
   }

   @Generated
   public SliderSetting getBuilderRollbackSpeed() {
      return this.builderRollbackSpeed;
   }

   @Generated
   public SliderSetting getBuilderElytraBoost() {
      return this.builderElytraBoost;
   }

   @Generated
   public BooleanSetting getSlothElytraAcceleration() {
      return this.slothElytraAcceleration;
   }

   @Generated
   public SliderSetting getSlothAccelerationMultiplier() {
      return this.slothAccelerationMultiplier;
   }

   @Generated
   public BooleanSetting getOnlyWhileJumping() {
      return this.onlyWhileJumping;
   }

   @Generated
   public BooleanSetting getThroughWalls() {
      return this.throughWalls;
   }

   @Generated
   public BooleanSetting getHitThroughPlayers() {
      return this.hitThroughPlayers;
   }

   @Generated
   public BooleanSetting getFromOwnView() {
      return this.fromOwnView;
   }

   @Generated
   public BooleanSetting getReleaseShield() {
      return this.releaseShield;
   }

   @Generated
   public BooleanSetting getBreakShield() {
      return this.breakShield;
   }

   @Generated
   public BooleanSetting getElytraRotation() {
      return this.elytraRotation;
   }

   @Generated
   public BooleanSetting getPauseWhileEating() {
      return this.pauseWhileEating;
   }

   @Generated
   public SettingGroup<Aura.PredictionMode> getPredictionMode() {
      return this.predictionMode;
   }

   @Generated
   public BooleanSetting getOnlyAfterFlyover() {
      return this.onlyAfterFlyover;
   }

   @Generated
   public BooleanSetting getElytraRaytrace() {
      return this.elytraRaytrace;
   }

   @Generated
   public BooleanSetting getRenderPrediction() {
      return this.renderPrediction;
   }

   @Generated
   public SettingGroup<RotationController.MovementCorrectionMode> getMovementCorrection() {
      return this.movementCorrection;
   }

   @Generated
   public SettingGroup<Aura.SprintResetMode> getSprintResetMode() {
      return this.sprintResetMode;
   }

   @Generated
   public SettingGroup<Aura.TargetPriority> getTargetPriority() {
      return this.targetPriority;
   }
}
