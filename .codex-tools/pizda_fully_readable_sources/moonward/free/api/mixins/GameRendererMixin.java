package moonward.free.api.mixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.systems.RenderSystem;
import moonward.free.Moonward;
import moonward.free.api.events.impl.CameraTransformEvent;
import moonward.free.api.events.impl.WorldRenderEvent;
import moonward.free.api.events.impl.rotations.LookEvent;
import moonward.free.managers.FriendManager;
import moonward.free.modules.impl.combat.NoFriendDamage;
import moonward.free.modules.impl.render.NoRender;
import moonward.free.utils.render.RenderUtil03;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({GameRenderer.class})
public abstract class GameRendererMixin {
   @Inject(
      method = {"renderWorld"},
      at = {@At("HEAD")}
   )
   public void renderWorld(RenderTickCounter renderTickCounter, CallbackInfo ci) {
      RenderUtil03.setList();
   }

   @Inject(
      at = {@At(
   value = "FIELD",
   target = "Lnet/minecraft/client/render/GameRenderer;renderHand:Z",
   opcode = 180,
   ordinal = 0
)},
      method = {"renderWorld"}
   )
   public void renderWorld(RenderTickCounter renderTickCounter, CallbackInfo info, @Local(ordinal = 2) Matrix4f matrix4f3, @Local(ordinal = 1) float tickDelta, @Local MatrixStack matrixStack) {
      RenderSystem.getModelViewStack().pushMatrix();
      RenderSystem.getModelViewStack().mul(matrix4f3);
      MatrixStack var6 = new MatrixStack();
      RenderSystem.getModelViewStack().mul(var6.peek().getPositionMatrix());
      WorldRenderEvent.Inner02 var7 = new WorldRenderEvent.Inner02(renderTickCounter, matrixStack);
      Moonward.instance.eventHandler.post(var7);
      RenderUtil03.render05(RenderUtil03.list, RenderUtil03.list2, false);
      RenderUtil03.render05(RenderUtil03.list3, RenderUtil03.list4, true);
      RenderSystem.getModelViewStack().popMatrix();
   }

   @Inject(
      method = {"renderWorld"},
      at = {@At(
   value = "INVOKE_STRING",
   target = "Lnet/minecraft/util/profiler/Profiler;swap(Ljava/lang/String;)V",
   args = {"ldc=hand"},
   shift = Shift.BEFORE
)}
   )
   public void renderWorld2(RenderTickCounter renderTickCounter, CallbackInfo ci) {
      MatrixStack var3 = new MatrixStack();
      var3.push();
      float var4 = renderTickCounter.getTickDelta(true);
      Moonward.instance.eventHandler.post(new CameraTransformEvent(var3, var4));
      var3.pop();
   }

   @Inject(
      method = {"showFloatingItem"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void showFloatingItem(ItemStack floatingItem, CallbackInfo ci) {
      if (((NoRender)Moonward.instance.moduleManager.getList(NoRender.class)).isEnabled() && (Boolean)((NoRender)Moonward.instance.moduleManager.getList(NoRender.class)).booleanSetting3.getObject()) {
         ci.cancel();
      }

   }

   @Inject(
      method = {"tiltViewWhenHurt"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void tiltViewWhenHurt(CallbackInfo ci) {
      if (((NoRender)Moonward.instance.moduleManager.getList(NoRender.class)).isEnabled() && (Boolean)((NoRender)Moonward.instance.moduleManager.getList(NoRender.class)).booleanSetting.getObject()) {
         ci.cancel();
      }

   }

   @ModifyExpressionValue(
      method = {"findCrosshairTarget"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/entity/projectile/ProjectileUtil;raycast(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Box;Ljava/util/function/Predicate;D)Lnet/minecraft/util/hit/EntityHitResult;"
)}
   )
   public EntityHitResult findCrosshairTarget(EntityHitResult original) {
      if (original != null) {
         FriendManager var10000 = Moonward.instance.friendManager;
         if (FriendManager.isList(original.getEntity().getName().getString()) && ((NoFriendDamage)Moonward.instance.moduleManager.getList(NoFriendDamage.class)).isEnabled()) {
            return null;
         }
      }

      return original;
   }

   @Redirect(
      method = {"findCrosshairTarget"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/entity/Entity;getRotationVec(F)Lnet/minecraft/util/math/Vec3d;"
)
   )
   public Vec3d findCrosshairTarget(Entity instance, float tickDelta) {
      if (instance == MinecraftClient.getInstance().player) {
         LookEvent var3 = new LookEvent(instance.getYaw(), instance.getPitch());
         Moonward.instance.eventHandler.post(var3);
         if (var3.isCancelled()) {
            return instance.getRotationVector(var3.getFloatValue2(), var3.getFloatValue());
         }
      }

      return instance.getRotationVec(tickDelta);
   }
}
