package moonward.free.utils.rotations;

import lombok.Generated;
import meteordevelopment.orbit.EventHandler;
import moonward.free.Moonward;
import moonward.free.api.events.impl.MovementInputEvent;
import moonward.free.api.events.impl.PlayerMotionEvent;
import moonward.free.modules.settings.api.SettingVisibility;
import moonward.free.utils.MinecraftAccess;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;

public class RotationController implements MinecraftAccess {
   public static RotationController rotationController = new RotationController();
   public RotationTaskState taskState;
   public float floatValue;
   public float floatValue2;
   public float floatValue3;
   public float floatValue4;
   public int index;
   public int index2;
   public int index3;
   public Rotation rotation;
   public static MovementCorrectionMode movementCorrectionMode;

   public RotationController() {
      this.taskState = RotationController.RotationTaskState.IDLE;
      Moonward.instance.eventHandler.subscribe(this);
      new RotationState();
   }

   public void setIndex2() {
      this.index2 = 0;
      this.taskState = RotationController.RotationTaskState.IDLE;
      this.index = 0;
      RotationState.setFlag(false);
   }

   public static double calculateValue01(float rotationYaw, float moveForward, float moveStrafing) {
      if (moveForward < 0.0F) {
         rotationYaw += 180.0F;
      }

      float var3 = 1.0F;
      if (moveForward < 0.0F) {
         var3 = -0.5F;
      }

      if (moveForward > 0.0F) {
         var3 = 0.5F;
      }

      if (moveStrafing > 0.0F) {
         rotationYaw -= 90.0F * var3;
      }

      if (moveStrafing < 0.0F) {
         rotationYaw += 90.0F * var3;
      }

      return Math.toRadians((double)rotationYaw);
   }

   public static MovementCorrectionMode getMovementCorrectionMode() {
      return movementCorrectionMode;
   }

   public static void setMovementCorrectionMode(MovementCorrectionMode mode) {
      movementCorrectionMode = mode;
   }

   public static void perform01(MovementInputEvent event, float fromYaw, float toYaw) {
      float var3 = event.getFloatValue();
      float var4 = event.getFloatValue2();
      if (var3 != 0.0F || var4 != 0.0F) {
         double var5 = MathHelper.wrapDegrees(Math.toDegrees(calculateValue01(fromYaw, var3, var4)));
         float var7 = 0.0F;
         float var8 = 0.0F;
         float var9 = 3.4028235E38F;

         for(float var10 = -1.0F; var10 <= 1.0F; ++var10) {
            for(float var11 = -1.0F; var11 <= 1.0F; ++var11) {
               if (var10 != 0.0F || var11 != 0.0F) {
                  double var12 = MathHelper.wrapDegrees(Math.toDegrees(calculateValue01(toYaw, var10, var11)));
                  float var14 = Math.abs(MathHelper.wrapDegrees((float)(var5 - var12)));
                  if (var14 < var9) {
                     var9 = var14;
                     var7 = var10;
                     var8 = var11;
                  }
               }
            }
         }

         event.setFloatValue(var7);
         event.setFloatValue2(var8);
      }
   }

   @EventHandler
   public void applyFreeMovementCorrection(MovementInputEvent event) {
      if (this.hasActiveRotationTask() && movementCorrectionMode == RotationController.MovementCorrectionMode.FREE) {
         perform01(event, MathHelper.wrapDegrees(client.gameRenderer.getCamera().getYaw()), MathHelper.wrapDegrees(client.player.getYaw()));
      }

   }

   public void perform02() {
      Rotation var1 = new Rotation(RotationState.getFloatValue(), RotationState.getFloatValue2());
      if (this.applyRotationStep(var1, this.getFloatValue3(), this.getFloatValue4())) {
         this.perform05();
      }

   }

   @EventHandler
   public void getIndex3(PlayerMotionEvent event) {
      if (this.getTaskState().equals(RotationController.RotationTaskState.ROTATING) && this.getIndex3() > this.getIndex2()) {
         this.setTaskState(RotationController.RotationTaskState.RETURNING);
      }

      if (this.getTaskState().equals(RotationController.RotationTaskState.RETURNING)) {
         this.perform02();
      }

      ++this.index3;
   }

   public static Vec2f createVec2f01(Vec2f rotation, Vec2f previousRotation) {
      double var2 = (Double)client.options.getMouseSensitivity().getValue();
      double var4 = var2 * 0.6 + 0.2;
      double var6 = var4 * var4 * var4 * 8.0 * 0.15;
      double var8 = (double)(rotation.x - previousRotation.x);
      double var10 = (double)(rotation.y - previousRotation.y);
      float var12 = (float)((double)Math.round(var8 / var6) * var6);
      float var13 = (float)((double)Math.round(var10 / var6) * var6);
      return new Vec2f(previousRotation.x + var12, MathHelper.clamp(previousRotation.y + var13, -90.0F, 90.0F));
   }

   public static void getRotationController(Rotation target, float yawSpeed, float pitchSpeed, float yawReturnSpeed, float pitchReturnSpeed, int timeout, int priority, boolean clientRotation) {
      RotationController var8 = rotationController;
      if (var8.getIndex() <= priority) {
         if (var8.getTaskState().equals(RotationController.RotationTaskState.IDLE) && !clientRotation) {
            RotationState.setFlag(true);
         }

         var8.setFloatValue(yawSpeed);
         var8.setFloatValue2(pitchSpeed);
         var8.setFloatValue3(yawReturnSpeed);
         var8.setFloatValue4(pitchReturnSpeed);
         var8.setIndex2(timeout);
         var8.setIndex(priority);
         var8.setTaskState(RotationController.RotationTaskState.ROTATING);
         var8.setRotation(target);
         var8.applyRotationStep(target, yawSpeed, pitchSpeed);
      }
   }

   public static void perform03(Rotation targetRotation, float turnSpeed, float returnSpeed, int timeout, int priority) {
      getRotationController(targetRotation, turnSpeed, turnSpeed, returnSpeed, returnSpeed, timeout, priority, false);
   }

   public static void perform04(Rotation targetRotation, float yawSpeed, float pitchSpeed, float returnSpeed, int timeout, int priority) {
      getRotationController(targetRotation, yawSpeed, pitchSpeed, returnSpeed, returnSpeed, timeout, priority, false);
   }

   public boolean applyRotationStep(Rotation rotation, float turnYawSpeed, float turnPitchSpeed) {
      if (client.player == null) {
         return false;
      } else {
         Rotation var4 = new Rotation(client.player);
         float var5 = MathHelper.wrapDegrees(rotation.getFloatValue() - var4.getFloatValue());
         float var6 = rotation.getFloatValue2() - var4.getFloatValue2();
         float var7 = Math.abs(var5) + Math.abs(var6);
         float var8 = var7 == 0.0F ? 0.0F : Math.abs(var5 / var7) * turnYawSpeed;
         float var9 = var7 == 0.0F ? 0.0F : Math.abs(var6 / var7) * turnPitchSpeed;
         Vec2f var10 = createVec2f01(new Vec2f(client.player.getYaw() + MathHelper.clamp(var5, -var8, var8), MathHelper.clamp(client.player.getPitch() + MathHelper.clamp(var6, -var9, var9), -90.0F, 90.0F)), new Vec2f(client.player.getYaw(), client.player.getPitch()));
         client.player.setYaw(var10.x);
         client.player.setPitch(var10.y);
         Rotation var11 = new Rotation(client.player);
         this.setIndex3(0);
         return (double)var11.getFloatValue(rotation) < (this.taskState.equals(RotationController.RotationTaskState.RETURNING) ? Math.hypot((double)this.floatValue3, (double)this.floatValue4) : Math.hypot((double)this.floatValue, (double)this.floatValue2));
      }
   }

   public void perform05() {
      this.setTaskState(RotationController.RotationTaskState.IDLE);
      this.setIndex(0);
      RotationState.setFlag(false);
   }

   public boolean hasActiveRotationTask() {
      return !this.taskState.equals(RotationController.RotationTaskState.IDLE);
   }

   @Generated
   public RotationTaskState getTaskState() {
      return this.taskState;
   }

   @Generated
   public float getFloatValue() {
      return this.floatValue;
   }

   @Generated
   public float getFloatValue2() {
      return this.floatValue2;
   }

   @Generated
   public float getFloatValue3() {
      return this.floatValue3;
   }

   @Generated
   public float getFloatValue4() {
      return this.floatValue4;
   }

   @Generated
   public int getIndex() {
      return this.index;
   }

   @Generated
   public int getIndex2() {
      return this.index2;
   }

   @Generated
   public int getIndex3() {
      return this.index3;
   }

   @Generated
   public Rotation getRotation() {
      return this.rotation;
   }

   @Generated
   public RotationController setTaskState(RotationTaskState currentTask) {
      this.taskState = currentTask;
      return this;
   }

   @Generated
   public RotationController setFloatValue(float currentYawSpeed) {
      this.floatValue = currentYawSpeed;
      return this;
   }

   @Generated
   public RotationController setFloatValue2(float currentPitchSpeed) {
      this.floatValue2 = currentPitchSpeed;
      return this;
   }

   @Generated
   public RotationController setFloatValue3(float currentYawReturnSpeed) {
      this.floatValue3 = currentYawReturnSpeed;
      return this;
   }

   @Generated
   public RotationController setFloatValue4(float currentPitchReturnSpeed) {
      this.floatValue4 = currentPitchReturnSpeed;
      return this;
   }

   @Generated
   public RotationController setIndex(int currentPriority) {
      this.index = currentPriority;
      return this;
   }

   @Generated
   public RotationController setIndex2(int currentTimeout) {
      this.index2 = currentTimeout;
      return this;
   }

   @Generated
   public RotationController setIndex3(int idleTicks) {
      this.index3 = idleTicks;
      return this;
   }

   @Generated
   public RotationController setRotation(Rotation targetRotation) {
      this.rotation = targetRotation;
      return this;
   }

   static {
      movementCorrectionMode = RotationController.MovementCorrectionMode.FOCUSED;
   }

   public static enum RotationTaskState {
      ROTATING,
      RETURNING,
      IDLE;
   }

   public static enum MovementCorrectionMode implements SettingVisibility {
      FOCUSED("Сфокусированная"),
      FREE("Свободная"),
      TARGETING("Таргетирование");

      public final String text;

      public MovementCorrectionMode(String name) {
         this.text = name;
      }

      public String getName() {
         return this.text;
      }
   }
}
