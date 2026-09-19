package org.figuramc.figura.mixin.render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_279;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_7172;
import net.minecraft.class_757;
import net.minecraft.class_7833;
import net.minecraft.class_9779;
import net.minecraft.class_9920;
import net.minecraft.class_9960;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.ducks.GameRendererAccessor;
import org.figuramc.figura.lua.api.ClientAPI;
import org.figuramc.figura.math.matrix.FiguraMat4;
import org.figuramc.figura.math.vector.FiguraVec3;
import org.figuramc.figura.utils.EntityUtils;
import org.figuramc.figura.utils.RenderUtils;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Intrinsic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_757.class})
public abstract class GameRendererMixin implements GameRendererAccessor {
   @Shadow
   @Final
   private class_310 field_4015;
   @Shadow
   private boolean field_4013;
   @Shadow
   private int field_47130;
   @Shadow
   @Final
   private class_4184 field_18765;
   @Shadow
   @Nullable
   private class_2960 field_53898;
   @Shadow
   @Final
   private class_9920 field_53066;
   @Shadow
   private float field_4019;
   @Unique
   private boolean avatarPostShader = false;
   @Unique
   private boolean hasShaders;

   @Shadow
   protected abstract float method_3196(class_4184 var1, float var2, boolean var3);

   @Shadow
   public abstract void method_3167(class_1297 var1);

   @Shadow
   protected abstract void method_3198(class_4587 var1, float var2);

   @Shadow
   protected abstract void method_3186(class_4587 var1, float var2);

   @Shadow
   public abstract class_310 method_35772();

   @WrapOperation(
      method = {"renderLevel"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/joml/Matrix4f;rotation(Lorg/joml/Quaternionfc;)Lorg/joml/Matrix4f;"
      )}
   )
   private Matrix4f onCameraRotation(Matrix4f instance, Quaternionfc quat, Operation<Matrix4f> original) {
      Avatar avatar = AvatarManager.getAvatar((class_1297)(this.field_4015.method_1560() == null ? this.field_4015.field_1724 : this.field_4015.method_1560()));
      if (!RenderUtils.vanillaModelAndScript(avatar)) {
         original.call(new Object[]{instance, quat});
         return instance;
      } else {
         float z = 0.0F;
         FiguraVec3 rot = avatar.luaRuntime.renderer.cameraRot;
         if (rot != null) {
            z = (float)rot.z;
         }

         FiguraVec3 offset = avatar.luaRuntime.renderer.cameraOffsetRot;
         if (offset != null) {
            z += (float)offset.z;
         }

         instance.rotate(class_7833.field_40718.rotationDegrees(z));
         FiguraMat4 mat = avatar.luaRuntime.renderer.cameraMat;
         if (mat != null) {
            instance.set(mat.toMatrix4f());
         }

         class_4587 stack = new class_4587();
         stack.method_23760().method_23761().set(instance);
         float tickDelta = this.field_18765.method_55437();
         this.method_3198(stack, tickDelta);
         if ((Boolean)this.field_4015.field_1690.method_42448().method_41753()) {
            this.method_3186(stack, tickDelta);
         }

         instance.set(stack.method_23760().method_23761());
         float h = ((Double)this.field_4015.field_1690.method_42453().method_41753()).floatValue();
         float i = class_3532.method_16439(tickDelta, this.field_4015.field_1724.field_44912, this.field_4015.field_1724.field_44911) * h * h;
         if (i > 0.0F) {
            int j = this.field_4015.field_1724.method_6059(class_1294.field_5916) ? 7 : 20;
            float k = 5.0F / (i * i + 5.0F) - i * 0.04F;
            k *= k;
            Vector3f vector3f = new Vector3f(0.0F, class_3532.field_15724 / 2.0F, class_3532.field_15724 / 2.0F);
            float l = (this.field_47130 + tickDelta) * j * (float) (Math.PI / 180.0);
            instance.rotate(l, vector3f);
            instance.scale(1.0F / k, 1.0F, 1.0F);
            instance.rotate(-l, vector3f);
         }

         instance.rotate(quat);
         return instance;
      }
   }

   @Inject(
      method = {"render"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/LevelRenderer;doEntityOutline()V",
         shift = Shift.AFTER
      )}
   )
   private void render(class_9779 deltaTracker, boolean tick, CallbackInfo ci) {
      class_1297 entity = this.field_4015.method_1560();
      Avatar avatar = AvatarManager.getAvatar(entity);
      if (!RenderUtils.vanillaModelAndScript(avatar)) {
         if (this.avatarPostShader) {
            this.avatarPostShader = false;
            this.method_3167(entity);
         }
      } else {
         class_2960 resource = avatar.luaRuntime.renderer.postShader;
         if (resource == null) {
            if (this.avatarPostShader) {
               this.avatarPostShader = false;
               this.method_3167(entity);
            }
         } else {
            try {
               this.avatarPostShader = true;
               this.field_4013 = true;
               if (this.field_53898 == null || !this.field_53898.equals(resource)) {
                  class_279 postchain = this.field_4015.method_62887().method_62941(resource, class_9960.field_53902);
                  if (postchain != null) {
                     postchain.method_1258(this.field_4015.method_1522(), this.field_53066);
                  }
               }
            } catch (Exception var8) {
               this.field_4013 = false;
               avatar.luaRuntime.renderer.postShader = null;
            }
         }
      }
   }

   @Inject(
      method = {"checkEntityPostEffect"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void checkEntityPostEffect(class_1297 entity, CallbackInfo ci) {
      if (this.avatarPostShader) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"tickFov"},
      at = {@At("RETURN")}
   )
   private void tickFov(CallbackInfo ci) {
      Avatar avatar = AvatarManager.getAvatar(this.field_4015.method_1560());
      if (RenderUtils.vanillaModelAndScript(avatar)) {
         Float fov = avatar.luaRuntime.renderer.fov;
         if (fov != null) {
            this.field_4019 = fov;
         }
      }
   }

   @Inject(
      method = {"pick(F)V"},
      at = {@At("RETURN")}
   )
   private void pick(float tickDelta, CallbackInfo ci) {
      FiguraMod.pushProfiler("figura");
      FiguraMod.pushProfiler("extendedPick");
      FiguraMod.extendedPickEntity = EntityUtils.getViewedEntity(32.0F);
      FiguraMod.popProfiler(2);
   }

   @Intrinsic
   @Override
   public double figura$getFov(class_4184 camera, float tickDelta, boolean changingFov) {
      return this.method_3196(camera, tickDelta, changingFov);
   }

   @Inject(
      method = {"renderLevel"},
      at = {@At("HEAD")}
   )
   private void onRenderLevel(class_9779 deltaTracker, CallbackInfo ci) {
      this.hasShaders = ClientAPI.hasShaderPack();
   }

   @ModifyArg(
      method = {"renderLevel"},
      index = 0,
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GameRenderer;bobHurt(Lcom/mojang/blaze3d/vertex/PoseStack;F)V"
      )
   )
   private class_4587 renderLevelBobHurt(class_4587 stack) {
      Avatar avatar = AvatarManager.getAvatar((class_1297)(this.field_4015.method_1560() == null ? this.field_4015.field_1724 : this.field_4015.method_1560()));
      if (RenderUtils.vanillaModelAndScript(avatar) && !this.hasShaders) {
         stack.method_22903();
         stack.method_23760().method_23761().identity();
         return stack;
      } else {
         return stack;
      }
   }

   @WrapOperation(
      method = {"renderLevel"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GameRenderer;bobView(Lcom/mojang/blaze3d/vertex/PoseStack;F)V"
      )}
   )
   private void figura$stopBobView(class_757 instance, class_4587 stack, float f, Operation<class_757> original) {
      Avatar avatar = AvatarManager.getAvatar((class_1297)(this.field_4015.method_1560() == null ? this.field_4015.field_1724 : this.field_4015.method_1560()));
      if (!RenderUtils.vanillaModelAndScript(avatar) || this.hasShaders) {
         original.call(new Object[]{instance, stack, f});
      }
   }

   @WrapOperation(
      method = {"renderLevel"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GameRenderer;bobHurt(Lcom/mojang/blaze3d/vertex/PoseStack;F)V"
      )}
   )
   private void figura$stopBobHurt(class_757 instance, class_4587 stack, float f, Operation<class_757> original) {
      Avatar avatar = AvatarManager.getAvatar((class_1297)(this.field_4015.method_1560() == null ? this.field_4015.field_1724 : this.field_4015.method_1560()));
      if (!RenderUtils.vanillaModelAndScript(avatar) || this.hasShaders) {
         original.call(new Object[]{instance, stack, f});
      }
   }

   @WrapOperation(
      method = {"renderLevel"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;",
         ordinal = 1
      )}
   )
   private <T> T figura$disableConfusionOnMatrix(class_7172<T> instance, Operation<T> original) {
      Avatar avatar = AvatarManager.getAvatar((class_1297)(this.field_4015.method_1560() == null ? this.field_4015.field_1724 : this.field_4015.method_1560()));
      return (T)(RenderUtils.vanillaModelAndScript(avatar) && !this.hasShaders ? 0.0 : original.call(new Object[]{instance}));
   }
}
