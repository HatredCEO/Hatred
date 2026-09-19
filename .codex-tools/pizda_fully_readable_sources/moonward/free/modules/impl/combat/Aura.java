package moonward.free.modules.impl.combat;

import java.awt.Color;
import java.lang.reflect.Field;
import lombok.Generated;
import meteordevelopment.orbit.EventHandler;
import moonward.free.Moonward;
import moonward.free.api.events.impl.ClientStopEvent;
import moonward.free.api.events.impl.ClientTickEvent;
import moonward.free.api.events.impl.MovementInputEvent;
import moonward.free.api.events.impl.PlayerMotionEvent;
import moonward.free.api.events.impl.SprintEvent;
import moonward.free.api.events.impl.WorldRenderEvent;
import moonward.free.api.mixins.accessors.IClientPlayerEntity;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.impl.combat.aura.AuraRotationStrategy;
import moonward.free.modules.impl.combat.aura.AuraSettings;
import moonward.free.modules.impl.combat.aura.AuraTargetSelector;
import moonward.free.modules.impl.combat.aura.modes.AssistRotation;
import moonward.free.modules.impl.combat.aura.modes.BuilderRotation;
import moonward.free.modules.impl.combat.aura.modes.LonyGriefRotation;
import moonward.free.modules.impl.combat.aura.modes.NoRotation;
import moonward.free.modules.impl.combat.aura.modes.SlothRotation;
import moonward.free.modules.impl.combat.aura.modes.VanillaRotation;
import moonward.free.modules.impl.movement.ElytraForward;
import moonward.free.modules.settings.Setting;
import moonward.free.modules.settings.api.SettingVisibility;
import moonward.free.utils.combat.CombatWorldUtil;
import moonward.free.utils.combat.PredictionUtil;
import moonward.free.utils.combat.RaycastUtil;
import moonward.free.utils.math.MathUtil03;
import moonward.free.utils.movement.MovementUtil02;
import moonward.free.utils.network.PacketUtil;
import moonward.free.utils.render.RenderUtil03;
import moonward.free.utils.rotations.RotationController;
import moonward.free.utils.world.WorldUtil02;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public class Aura extends Module {
   public final AuraSettings settings = new AuraSettings();
   public final AuraTargetSelector targetSelector;
   public LivingEntity target;
   public float floatValue;
   public float floatValue2;
   public final MathUtil03 targetLostTimer;
   public final MathUtil03 attackTimer;
   public final MathUtil03 cooldownTimer;
   public float lastTargetHealth;
   public float lastDamage;
   public long lastDamageTime;
   public static final float floatValue3 = 0.5F;
   public int sprintResetTicks;
   public long lastAttackTime;

   public Aura() {
      super("Aura", ModuleCategory.COMBAT);
      this.targetSelector = new AuraTargetSelector(this.settings);
      this.targetLostTimer = new MathUtil03();
      this.attackTimer = new MathUtil03();
      this.cooldownTimer = new MathUtil03();
      this.lastTargetHealth = 0.0F;
      this.lastDamage = 0.0F;
      this.lastDamageTime = 0L;
      this.lastAttackTime = 0L;

      for(Field var4 : this.settings.getClass().getDeclaredFields()) {
         try {
            var4.setAccessible(true);
            Object var5 = var4.get(this.settings);
            if (var5 instanceof Setting var6) {
               this.getSettings().add(var6);
            }
         } catch (Exception var7) {
         }
      }

   }

   public void resetRotationModes() {
      for(RotationMode var4 : Aura.RotationMode.values()) {
         var4.strategy.resetRotation();
      }

   }

   @EventHandler
   public void onPlayerMotion(PlayerMotionEvent e) {
      if (!isInputBlocked()) {
         if (this.target == null || !this.targetSelector.isValidTarget(this.target)) {
            LivingEntity var2 = this.targetSelector.findTarget();
            if (var2 != this.target) {
               this.resetRotationModes();
            }

            this.target = var2;
         }
      }
   }

   @EventHandler
   public void onTick(ClientTickEvent e) {
      if (!isInputBlocked() && client.interactionManager != null && this.target != null && this.targetSelector.isValidTarget(this.target)) {
         this.trackTargetDamage();
         RotationController.setMovementCorrectionMode((RotationController.MovementCorrectionMode)this.settings.movementCorrection.getObject());
         ((RotationMode)this.settings.rotationMode.getObject()).strategy.updateRotation(this.target, this.settings);
      }
   }

   @EventHandler
   public void onWorldRender(WorldRenderEvent.Inner02 e) {
      if (!isInputBlocked()) {
         if (this.target != null) {
            if ((Boolean)this.settings.renderPrediction.getObject()) {
               if (this.target.isGliding()) {
                  ElytraForward var2 = (ElytraForward)Moonward.instance.moduleManager.getList(ElytraForward.class);
                  if (var2 != null) {
                     MatrixStack var3 = e.getMatrixStack();
                     float var4 = (Float)var2.sliderSetting.getObject();
                     Vec3d var5 = this.target.getBoundingBox().getCenter();
                     Vec3d var6 = this.predictTargetPosition(this.target, var5, var4);
                     Color var7 = new Color(255, 0, 0, 255);
                     RenderUtil03.getFlag(var3, var5, var6, var7, var7);
                     float var8 = 0.15F;
                     float var9 = 0.2F;
                     byte var10 = 3;

                     for(int var11 = 0; var11 < var10; ++var11) {
                        double var12 = (double)((float)(-var11) * var9);
                        Vec3d var14 = var6.add(0.0, var12, 0.0);
                        Vec3d var15 = var14.add((double)(-var8), 0.0, (double)(-var8));
                        Vec3d var16 = var14.add((double)var8, 0.0, (double)(-var8));
                        Vec3d var17 = var14.add((double)var8, 0.0, (double)var8);
                        Vec3d var18 = var14.add((double)(-var8), 0.0, (double)var8);
                        RenderUtil03.getFlag(var3, var15, var16, var7, var7);
                        RenderUtil03.getFlag(var3, var16, var17, var7, var7);
                        RenderUtil03.getFlag(var3, var17, var18, var7, var7);
                        RenderUtil03.getFlag(var3, var18, var15, var7, var7);
                     }

                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onMovementInput(MovementInputEvent e) {
      if (!isInputBlocked()) {
         if (this.target != null) {
            if (this.targetSelector.isValidTarget(this.target)) {
               if (this.settings.movementCorrection.getObject() == RotationController.MovementCorrectionMode.TARGETING) {
                  MovementUtil02.perform03(e, this.target);
               }
            }
         }
      }
   }

   @EventHandler
   public void onSprint(SprintEvent e) {
      if (this.canCriticalHitTarget()) {
         e.setFlag(false);
      }

   }

   @EventHandler
   public void onUpdate(ClientStopEvent e) {
      if (!isInputBlocked() && client.interactionManager != null) {
         if (this.sprintResetTicks > 0) {
            --this.sprintResetTicks;
         }

         if (this.target != null) {
            if (this.canCriticalHitTarget()) {
               client.player.setSprinting(false);
            }

            if (this.canAttackTarget() && this.cooldownTimer.isTimestamp(500L)) {
               this.attackTarget();
               this.cooldownTimer.setTimestamp();
            }
         } else {
            this.sprintResetTicks = 2;
            this.targetLostTimer.setTimestamp();
         }

      }
   }

   public void attackTarget() {
      if ((Boolean)this.settings.releaseShield.getObject() && client.player.isBlocking()) {
         client.interactionManager.stopUsingItem(client.player);
      }

      boolean var1 = false;
      if (client.player.isSprinting() && this.settings.sprintResetMode.getObject() == Aura.SprintResetMode.HVH) {
         client.player.setSprinting(false);
         PacketUtil.sendPacketSilently(new ClientCommandC2SPacket(client.player, Mode.STOP_SPRINTING));
         var1 = true;
      }

      label35: {
         LivingEntity var3 = this.target;
         if (var3 instanceof PlayerEntity var2) {
            if (var2.isBlocking() && (Boolean)this.settings.breakShield.getObject()) {
               this.breakShieldAndAttack(var2);
               break label35;
            }
         }

         client.interactionManager.attackEntity(client.player, this.target);
      }

      WorldUtil02.perform07(WorldUtil02.Inner04.VALUE_1);
      if (var1 && ((IClientPlayerEntity)client.player).canStartSprint() && (!client.player.isTouchingWater() || client.player.isSubmergedInWater())) {
         client.player.setSprinting(true);
         PacketUtil.sendPacketSilently(new ClientCommandC2SPacket(client.player, Mode.START_SPRINTING));
      }

      this.attackTimer.setTimestamp();
      this.lastAttackTime = System.currentTimeMillis();
   }

   public boolean shouldWaitAfterAttack(long actionDelay) {
      if (!isInputBlocked() && client.interactionManager != null) {
         if (!this.isEnabled()) {
            return false;
         } else if (this.target != null && this.targetSelector.isValidTarget(this.target)) {
            long var3 = System.currentTimeMillis() - this.lastAttackTime;
            if (var3 < actionDelay) {
               return true;
            } else {
               return this.cooldownTimer.isTimestamp(500L) && this.canAttackTarget();
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public void breakShieldAndAttack(PlayerEntity entity) {
      int var2 = WorldUtil02.calculateValue03(0, 8);
      int var3 = client.player.getInventory().selectedSlot;
      if (var2 != -1) {
         WorldUtil02.perform01(var2);
         client.interactionManager.attackEntity(client.player, entity);
         WorldUtil02.perform07(WorldUtil02.Inner04.VALUE_1);
         WorldUtil02.perform01(var3);
      }
   }

   public boolean isTargetInAttackRay(LivingEntity target) {
      if (client.player != null && target != null && client.world != null && client.interactionManager != null) {
         boolean var2 = (Boolean)this.settings.elytraRotation.getObject() && client.player.isGliding() && target.isGliding();
         double var3 = var2 ? ((Float)this.settings.elytraAttackDistance.getObject()).doubleValue() : ((Float)this.settings.attackDistance.getObject()).doubleValue();
         if (var3 <= 0.0) {
            return false;
         } else if (var2) {
            double var9 = client.player.getEyePos().squaredDistanceTo(target.getBoundingBox().getCenter());
            return var9 <= (var3 + 0.3) * (var3 + 0.3);
         } else {
            Vec3d var5 = client.player.getCameraPosVec(1.0F);
            Vec3d var6 = client.player.getRotationVec(1.0F);
            Vec3d var7 = var5.add(var6.multiply(var3));
            if ((Boolean)this.settings.hitThroughPlayers.getObject()) {
               Box var10 = target.getBoundingBox();
               return var10.contains(var5) || var10.raycast(var5, var7).isPresent();
            } else {
               EntityHitResult var8 = ProjectileUtil.raycast(client.player, var5, var7, client.player.getBoundingBox().expand(var3), (entity) -> entity != client.player && entity.isAlive() && (entity == target || !entity.getBoundingBox().contains(var5)), var3 * var3);
               return var8 != null && var8.getEntity() == target;
            }
         }
      } else {
         return false;
      }
   }

   public boolean hasLineOfSight(LivingEntity target, boolean elytraDuel) {
      if (client.player != null && target != null && client.world != null) {
         double var3 = elytraDuel ? ((Float)this.settings.elytraAimDistance.getObject()).doubleValue() : ((Float)this.settings.attackDistance.getObject()).doubleValue();
         Vec3d var5 = client.player.getEyePos();
         Vec3d var6 = client.player.getRotationVec(1.0F);
         Vec3d var7 = var5.add(var6.multiply(var3));
         Box var8 = elytraDuel ? this.getPredictedBoundingBox(target, 0.0, 0.0, 0.0) : target.getBoundingBox();
         if (var8.contains(var5)) {
            return true;
         } else {
            EntityHitResult var9 = ProjectileUtil.raycast(client.player, var5, var7, var8, (entity) -> entity == target && entity.isAlive(), var3 * var3);
            if (var9 != null && var9.getEntity() == target) {
               BlockHitResult var10 = client.world.raycast(new RaycastContext(var5, var9.getPos(), ShapeType.COLLIDER, FluidHandling.NONE, client.player));
               return ((HitResult)var10).getType() == Type.MISS || ((HitResult)var10).getPos().squaredDistanceTo(var5) + 1.0E-4 >= var9.getPos().squaredDistanceTo(var5);
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   public boolean canAttackTarget() {
      if (client.player.getAttackCooldownProgress(1.5F) < CombatWorldUtil.getAttackCooldownThreshold()) {
         return false;
      } else if ((Boolean)this.settings.pauseWhileEating.getObject() && client.player.isUsingItem()) {
         return false;
      } else if (this.sprintResetTicks > 0 && this.settings.sprintResetMode.getObject() == Aura.SprintResetMode.LEGIT) {
         return false;
      } else {
         boolean var1 = client.player.isGliding() && this.target.isGliding();
         if (!var1 && !this.isTargetInAttackRay(this.target)) {
            return false;
         } else if (!(Boolean)this.settings.throughWalls.getObject() && !this.hasLineOfSight(this.target, var1)) {
            return false;
         } else {
            double var2 = this.target.isGliding() ? (double)this.target.getHeight() * 0.85 : (double)this.target.getHeight() / 2.0;
            Vec3d var4 = this.target.getPos().add(0.0, var2, 0.0);
            float var5 = this.getElytraPredictionTicks();
            float var6 = (Float)this.settings.elytraAttackDistance.getObject();
            if (client.player.getEyePos().distanceTo(this.predictTargetPosition(this.target, var4, var5)) > (double)var6 && var1) {
               return false;
            } else {
               if ((Boolean)this.settings.elytraRaytrace.getObject()) {
                  Box var7 = this.getPredictedBoundingBox(this.target, 0.0, 0.0, 0.0);
                  double var8 = ((Float)this.settings.elytraAttackDistance.getObject()).doubleValue();
                  if (!RaycastUtil.rayIntersectsBox(client.player.getRotationVector(), var8, var7) && !RaycastUtil.rayIntersectsBox(client.player.getRotationVector(), var8, this.target.getBoundingBox()) && this.target.isGliding()) {
                     return false;
                  }
               }

               return CombatWorldUtil.checkCombatStateB();
            }
         }
      }
   }

   public Box getPredictedBoundingBox(LivingEntity entity, double expansionX, double expansionY, double expansionZ) {
      Box var8 = entity.getBoundingBox().expand(expansionX, expansionY, expansionZ);
      if ((Boolean)this.settings.elytraRotation.getObject() && client.player != null && client.player.isGliding() && entity.isGliding()) {
         Vec3d var9 = var8.getCenter();
         Vec3d var10 = this.predictTargetPosition(entity, var9, this.getElytraPredictionTicks());
         return var8.offset(var10.subtract(var9));
      } else {
         return var8;
      }
   }

   public float getElytraPredictionTicks() {
      ElytraForward var1 = (ElytraForward)Moonward.instance.moduleManager.getList(ElytraForward.class);
      return var1 != null && var1.isEnabled() ? (Float)var1.sliderSetting.getObject() : 0.0F;
   }

   public Vec3d predictTargetPosition(LivingEntity entity, Vec3d fallbackPos, float ticks) {
      return this.settings.predictionMode.getObject() == Aura.PredictionMode.PING ? fallbackPos.add(PredictionUtil.getVelocity(entity).subtract(entity.getPos())) : PredictionUtil.extrapolatePosition(entity, fallbackPos, ticks);
   }

   public boolean canCriticalHitTarget() {
      if (this.target == null) {
         return false;
      } else if (client.player.isOnGround()) {
         return false;
      } else if (client.player.getAttackCooldownProgress(0.5F) < 0.7F) {
         return false;
      } else if (!CombatWorldUtil.canCriticalHit(0.0F)) {
         return false;
      } else if (this.target.hurtTime > 6) {
         return false;
      } else {
         double var1 = client.player.isGliding() ? 20.0 : (double)(Float)this.settings.attackDistance.getObject();
         return client.player.getEyePos().distanceTo(this.target.getBoundingBox().getCenter()) <= var1 * 2.0;
      }
   }

   public void onDisable() {
      super.onDisable();
      if (this.target != null) {
         this.targetLostTimer.setTimestamp();
      }

      this.target = null;
      this.resetRotationModes();
      RotationController.setMovementCorrectionMode(RotationController.MovementCorrectionMode.FOCUSED);
   }

   public void onEnable() {
      super.onEnable();
      this.resetRotationModes();
      RotationController.setMovementCorrectionMode((RotationController.MovementCorrectionMode)this.settings.movementCorrection.getObject());
   }

   public void trackTargetDamage() {
      if (this.target != null) {
         float var1 = this.target.getHealth();
         if (this.lastTargetHealth == 0.0F) {
            this.lastTargetHealth = var1;
         } else {
            if (var1 < this.lastTargetHealth) {
               float var2 = this.lastTargetHealth - var1;
               long var3 = System.currentTimeMillis();
               if (this.lastDamage != 0.0F && var3 - this.lastDamageTime <= 1500L) {
                  float var5 = var2 / this.lastDamage;
                  if (var5 <= 0.5F && var5 > 0.1F) {
                     String var6 = String.format("ДАМАГ СРЕЗАН! Было: %.1f, Стало: %.1f", this.lastDamage, var2);
                  }

                  this.lastDamage = var2;
                  this.lastDamageTime = var3;
               } else {
                  this.lastDamage = var2;
                  this.lastDamageTime = var3;
               }
            }

            this.lastTargetHealth = var1;
         }
      }
   }

   @Generated
   public LivingEntity getTarget() {
      return this.target;
   }

   public static enum AssistMode implements SettingVisibility {
      PRIMARY("Основной"),
      EXPERIMENTAL("Тестовый");

      public final String displayName;

      public String getName() {
         return this.displayName;
      }

      @Generated
      public AssistMode(final String name) {
         this.displayName = name;
      }
   }

   public static enum PredictionMode implements SettingVisibility {
      MOTION("Motion"),
      PING("Ping");

      public final String displayName;

      public String getName() {
         return this.displayName;
      }

      @Generated
      public PredictionMode(final String name) {
         this.displayName = name;
      }
   }

   public static enum RotationMode implements SettingVisibility {
      VANILLA("Vanilla", new VanillaRotation()),
      LONY_GRIEF("LonyGrief", new LonyGriefRotation()),
      BUILDER("Builder", new BuilderRotation()),
      SLOTH("Sloth", new SlothRotation()),
      NO_ROTATION("NoRot", new NoRotation()),
      ASSIST("Assist", new AssistRotation());

      public final String displayName;
      public final AuraRotationStrategy strategy;

      public String getName() {
         return this.displayName;
      }

      @Generated
      public RotationMode(final String name, final AuraRotationStrategy strategy) {
         this.displayName = name;
         this.strategy = strategy;
      }
   }

   public static enum SprintResetMode implements SettingVisibility {
      HVH("Хвх"),
      LEGIT("Легит");

      public final String displayName;

      public String getName() {
         return this.displayName;
      }

      @Generated
      public SprintResetMode(final String name) {
         this.displayName = name;
      }
   }

   public static enum TargetPriority implements SettingVisibility {
      DISTANCE("Дистанция"),
      HEALTH("Здоровье"),
      ANGLE("Взгляд"),
      NONE("Никакой");

      public final String displayName;

      public String getName() {
         return this.displayName;
      }

      @Generated
      public TargetPriority(final String name) {
         this.displayName = name;
      }
   }
}
