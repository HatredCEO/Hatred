package moonward.free.api.mixins;

import moonward.free.Moonward;
import moonward.free.modules.impl.combat.Aura;
import moonward.free.utils.MinecraftAccess;
import moonward.free.utils.render.RenderUtil09;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin({LivingEntityRenderer.class})
public abstract class LivingEntityRendererMixin<T extends LivingEntity, S extends LivingEntityRenderState, M extends EntityModel<?>> implements MinecraftAccess {
   private final MinecraftClient mc = MinecraftClient.getInstance();
   @Unique
   private float prevHeadYaw = 0.0F;
   @Unique
   private float prevHeadPitch = 0.0F;
   @Unique
   private float prevBodyYaw = 0.0F;

   @Shadow
   protected static float clampBodyYaw(LivingEntity livingEntity, float yaw, float tickDelta) {
      return 0.0F;
   }

   @Shadow
   public static boolean shouldFlipUpsideDown(LivingEntity entity) {
      return false;
   }

   @Overwrite
   public void updateRenderState(T livingEntity, S livingEntityRenderState, float tickDelta) {
      float var4 = MathHelper.lerpAngleDegrees(tickDelta, livingEntity.prevHeadYaw, livingEntity.headYaw);
      float var5 = livingEntity.getLerpedPitch(tickDelta);
      if (livingEntity == this.mc.player) {
         Aura var6 = (Aura)Moonward.instance.moduleManager.getList(Aura.class);
         if (var6 != null && var6.isEnabled() && var6.getTarget() != null && (Boolean)var6.settings.elytraRotation.getObject()) {
            LivingEntity var7 = var6.getTarget();
            if (this.mc.player.isGliding() && var7.isGliding()) {
               Vec3d var8 = var7.getEyePos().subtract(this.mc.player.getEyePos());
               float var9 = (float)Math.toDegrees(Math.atan2(-var8.x, var8.z));
               float var10 = (float)Math.toDegrees(Math.atan2(-var8.y, Math.sqrt(var8.x * var8.x + var8.z * var8.z)));
               float var11 = this.interpolateFloat(this.prevHeadYaw, var9, 0.08F);
               float var12 = this.interpolateFloat(this.prevHeadPitch, var10, 0.08F);
               this.prevHeadYaw = var11;
               this.prevHeadPitch = var12;
               var4 = var11;
               var5 = var12;
               RenderUtil09.getMap(this.mc.player.getId(), var12);
               RenderUtil09.getMap2(this.mc.player.getId(), var11);
               float var13 = this.interpolateFloat(this.prevBodyYaw, var9, 0.06F);
               this.prevBodyYaw = var13;
               livingEntityRenderState.bodyYaw = var13;
            } else {
               this.prevHeadYaw = var4;
               this.prevHeadPitch = var5;
               this.prevBodyYaw = clampBodyYaw(livingEntity, var4, tickDelta);
               livingEntityRenderState.bodyYaw = this.prevBodyYaw;
               RenderUtil09.getMap(this.mc.player.getId(), var5);
               RenderUtil09.getMap2(this.mc.player.getId(), var4);
            }
         } else {
            livingEntityRenderState.bodyYaw = clampBodyYaw(livingEntity, var4, tickDelta);
            RenderUtil09.getMap(this.mc.player.getId(), var5);
            RenderUtil09.getMap2(this.mc.player.getId(), var4);
         }
      } else {
         livingEntityRenderState.bodyYaw = clampBodyYaw(livingEntity, var4, tickDelta);
      }

      livingEntityRenderState.yawDegrees = MathHelper.wrapDegrees(var4 - livingEntityRenderState.bodyYaw);
      livingEntityRenderState.pitch = var5;
      livingEntityRenderState.customName = livingEntity.getCustomName();
      livingEntityRenderState.flipUpsideDown = shouldFlipUpsideDown(livingEntity);
      if (livingEntityRenderState.flipUpsideDown) {
         livingEntityRenderState.pitch *= -1.0F;
         livingEntityRenderState.yawDegrees *= -1.0F;
      }

      if (!livingEntity.hasVehicle() && livingEntity.isAlive()) {
         livingEntityRenderState.limbFrequency = livingEntity.limbAnimator.getPos(tickDelta);
         livingEntityRenderState.limbAmplitudeMultiplier = livingEntity.limbAnimator.getSpeed(tickDelta);
      } else {
         livingEntityRenderState.limbFrequency = 0.0F;
         livingEntityRenderState.limbAmplitudeMultiplier = 0.0F;
      }

      Entity var15 = livingEntity.getVehicle();
      if (var15 instanceof LivingEntity var14) {
         livingEntityRenderState.headItemAnimationProgress = var14.limbAnimator.getPos(tickDelta);
      } else {
         livingEntityRenderState.headItemAnimationProgress = livingEntityRenderState.limbFrequency;
      }

      livingEntityRenderState.baseScale = livingEntity.getScale();
      livingEntityRenderState.ageScale = livingEntity.getScaleFactor();
      livingEntityRenderState.pose = livingEntity.getPose();
      livingEntityRenderState.sleepingDirection = livingEntity.getSleepingDirection();
      if (livingEntityRenderState.sleepingDirection != null) {
         livingEntityRenderState.standingEyeHeight = livingEntity.getEyeHeight(EntityPose.STANDING);
      }

      livingEntityRenderState.shaking = livingEntity.isFrozen();
      livingEntityRenderState.baby = livingEntity.isBaby();
      livingEntityRenderState.touchingWater = livingEntity.isTouchingWater();
      livingEntityRenderState.usingRiptide = livingEntity.isUsingRiptide();
      livingEntityRenderState.hurt = livingEntity.hurtTime > 0 || livingEntity.deathTime > 0;
      livingEntityRenderState.deathTime = livingEntity.deathTime > 0 ? (float)livingEntity.deathTime + tickDelta : 0.0F;
      livingEntityRenderState.invisibleToPlayer = livingEntityRenderState.invisible && livingEntity.isInvisibleTo(MinecraftClient.getInstance().player);
      livingEntityRenderState.hasOutline = MinecraftClient.getInstance().hasOutline(livingEntity);
   }

   @Unique
   private float interpolateFloat(float prev, float target, float factor) {
      float var4;
      for(var4 = target - prev; var4 > 180.0F; var4 -= 360.0F) {
      }

      while(var4 < -180.0F) {
         var4 += 360.0F;
      }

      return prev + var4 * factor;
   }

   @Unique
   private boolean isOvertakingTarget(LivingEntity player, LivingEntity target) {
      Vec3d var3 = Vec3d.fromPolar(target.getPitch(), target.getYaw());
      Vec3d var4 = player.getPos().subtract(target.getPos());
      double var5 = var4.dotProduct(var3);
      return var5 > 0.5;
   }
}
