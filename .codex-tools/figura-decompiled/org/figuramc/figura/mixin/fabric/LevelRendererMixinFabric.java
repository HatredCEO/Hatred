package org.figuramc.figura.mixin.fabric;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.class_10042;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_243;
import net.minecraft.class_276;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_3695;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4599;
import net.minecraft.class_4604;
import net.minecraft.class_761;
import net.minecraft.class_897;
import net.minecraft.class_898;
import net.minecraft.class_9779;
import net.minecraft.class_9925;
import net.minecraft.class_9958;
import net.minecraft.class_4597.class_4598;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.config.Configs;
import org.figuramc.figura.math.matrix.FiguraMat3;
import org.figuramc.figura.mixin.render.PoseStackAccessor;
import org.figuramc.figura.utils.RenderUtils;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_761.class})
public class LevelRendererMixinFabric {
   @Shadow
   @Final
   private class_898 field_4109;
   @Shadow
   @Final
   private class_4599 field_20951;
   @Shadow
   @Final
   private class_310 field_4088;

   @Inject(
      method = {"method_62214"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/LevelRenderer;checkPoseStack(Lcom/mojang/blaze3d/vertex/PoseStack;)V",
         ordinal = 0
      )}
   )
   private void renderLevelFirstPerson(
      class_9958 fogParameters,
      class_9779 deltaTracker,
      class_4184 camera,
      class_3695 profiler,
      Matrix4f matrix4f,
      Matrix4f matrix4f2,
      class_9925<class_276> resourceHandle,
      class_9925<class_276> resourceHandle2,
      class_9925<class_276> resourceHandle3,
      class_9925<class_276> resourceHandle4,
      boolean bl,
      class_4604 frustum,
      class_9925<class_276> resourceHandle5,
      CallbackInfo ci,
      @Local class_4587 stack
   ) {
      if (!camera.method_19333()) {
         float tickDelta = deltaTracker.method_60637(false);
         class_1297 e = camera.method_19331();
         Avatar avatar = AvatarManager.getAvatar(e);
         if (avatar != null && e instanceof class_1309 livingEntity) {
            class_897<class_1309, class_10042> entityRenderer = this.field_4109.method_3953(livingEntity);
            class_10042 state = (class_10042)entityRenderer.method_62425(
               livingEntity, deltaTracker.method_60637(class_310.method_1551().field_1687.method_54719().method_54746(e))
            );
            class_4598 bufferSource = this.field_20951.method_23000();
            avatar.firstPersonWorldRender(e, bufferSource, stack, camera, tickDelta);
            if (Configs.FIRST_PERSON_MATRICES.value) {
               Avatar.firstPerson = true;
               int size = ((PoseStackAccessor)stack).getPoseStack().size();
               stack.method_22903();
               class_243 offset = entityRenderer.method_23169(state);
               class_243 cam = camera.method_19326();
               stack.method_22904(
                  class_3532.method_16436(tickDelta, livingEntity.field_6038, livingEntity.method_23317()) - cam.method_10216() + offset.method_10216(),
                  class_3532.method_16436(tickDelta, livingEntity.field_5971, livingEntity.method_23318()) - cam.method_10214() + offset.method_10214(),
                  class_3532.method_16436(tickDelta, livingEntity.field_5989, livingEntity.method_23321()) - cam.method_10215() + offset.method_10215()
               );
               entityRenderer.method_3936(state, stack, bufferSource, 15728880);

               do {
                  stack.method_22909();
               } while (((PoseStackAccessor)stack).getPoseStack().size() > size);

               Avatar.firstPerson = false;
            }
         }
      }
   }

   @Inject(
      method = {"method_62214"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/RenderBuffers;bufferSource()Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;"
      )}
   )
   public void applyFiguraNormals(
      class_9958 fogParameters,
      class_9779 tracker,
      class_4184 camera,
      class_3695 profiler,
      Matrix4f matrix4f,
      Matrix4f matrix4f2,
      class_9925 resourceHandle,
      class_9925 resourceHandle2,
      class_9925 resourceHandle3,
      class_9925 resourceHandle4,
      boolean bl,
      class_4604 frustum,
      class_9925 resourceHandle5,
      CallbackInfo ci,
      @Local class_4587 poseStack
   ) {
      Avatar avatar = AvatarManager.getAvatar((class_1297)(this.field_4088.method_1560() == null ? this.field_4088.field_1724 : this.field_4088.method_1560()));
      if (RenderUtils.vanillaModelAndScript(avatar)) {
         FiguraMat3 normal = avatar.luaRuntime.renderer.cameraNormal;
         if (normal != null) {
            poseStack.method_23760().method_23762().set(normal.toMatrix3f());
         }
      }
   }
}
