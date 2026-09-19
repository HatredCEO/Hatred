package org.figuramc.figura.mixin.render.layers.items;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.class_10426;
import net.minecraft.class_10444;
import net.minecraft.class_1297;
import net.minecraft.class_1306;
import net.minecraft.class_1747;
import net.minecraft.class_1799;
import net.minecraft.class_2190;
import net.minecraft.class_3881;
import net.minecraft.class_3883;
import net.minecraft.class_3887;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_4608;
import net.minecraft.class_583;
import net.minecraft.class_7833;
import net.minecraft.class_804;
import net.minecraft.class_989;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.ducks.FiguraItemStackRenderStateExtension;
import org.figuramc.figura.ducks.SkullBlockRendererAccessor;
import org.figuramc.figura.lua.api.world.ItemStackAPI;
import org.figuramc.figura.math.vector.FiguraVec3;
import org.figuramc.figura.model.ParentType;
import org.figuramc.figura.utils.RenderUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_989.class})
public abstract class ItemInHandLayerMixin<S extends class_10426, M extends class_583<S> & class_3881> extends class_3887<S, M> {
   @Unique
   private Avatar avatar;

   public ItemInHandLayerMixin(class_3883<S, M> renderLayerParent) {
      super(renderLayerParent);
   }

   @Inject(
      method = {"renderArmWithItem"},
      at = {@At("HEAD")},
      cancellable = true
   )
   protected void renderArmWithItemInject(
      S state, class_10444 itemStackRenderState, class_1306 humanoidArm, class_4587 matrices, class_4597 multiBufferSource, int light, CallbackInfo ci
   ) {
      this.avatar = AvatarManager.getAvatar(state);
      if (!itemStackRenderState.method_65606()) {
         boolean left = humanoidArm == class_1306.field_6182;
         if (RenderUtils.renderArmItem(this.avatar, left, ci)) {
            if (this.avatar
               .pivotPartRender(
                  left ? ParentType.LeftItemPivot : ParentType.RightItemPivot,
                  stack -> {
                     float s = 16.0F;
                     stack.method_22905(16.0F, 16.0F, 16.0F);
                     stack.method_22907(class_7833.field_40714.rotationDegrees(-90.0F));
                     if (((FiguraItemStackRenderStateExtension)itemStackRenderState).figura$getItemStack().method_7909() instanceof class_1747 bl
                        && bl.method_7711() instanceof class_2190) {
                        class_1297 entity = AvatarManager.getEntity(state);
                        SkullBlockRendererAccessor.setEntity(entity);

                        SkullBlockRendererAccessor.setRenderMode(
                           switch (((FiguraItemStackRenderStateExtension)itemStackRenderState).figura$getDisplayContext()) {
                              case field_4321 -> SkullBlockRendererAccessor.SkullRenderMode.FIRST_PERSON_LEFT_HAND;
                              case field_4322 -> SkullBlockRendererAccessor.SkullRenderMode.FIRST_PERSON_RIGHT_HAND;
                              case field_4323 -> SkullBlockRendererAccessor.SkullRenderMode.THIRD_PERSON_LEFT_HAND;
                              case field_4320 -> SkullBlockRendererAccessor.SkullRenderMode.THIRD_PERSON_RIGHT_HAND;
                              default -> left
                                 ? SkullBlockRendererAccessor.SkullRenderMode.THIRD_PERSON_LEFT_HAND
                                 : SkullBlockRendererAccessor.SkullRenderMode.THIRD_PERSON_RIGHT_HAND;
                           }
                        );
                     }

                     class_804 transform = itemStackRenderState.method_65609();
                     if (this.avatar == null
                        || !this.avatar
                           .itemRenderEvent(
                              ItemStackAPI.verify(((FiguraItemStackRenderStateExtension)itemStackRenderState).figura$getItemStack()),
                              ((FiguraItemStackRenderStateExtension)itemStackRenderState).figura$getDisplayContext().name(),
                              FiguraVec3.fromVec3f(transform.field_4286),
                              FiguraVec3.of(transform.field_4287.z, transform.field_4287.y, transform.field_4287.x),
                              FiguraVec3.fromVec3f(transform.field_4285),
                              ((FiguraItemStackRenderStateExtension)itemStackRenderState).figura$isLeftHanded(),
                              stack,
                              multiBufferSource,
                              light,
                              class_4608.field_21444
                           )) {
                        itemStackRenderState.method_65604(stack, multiBufferSource, light, class_4608.field_21444);
                     }
                  }
               )) {
               ci.cancel();
            }
         }
      }
   }

   @WrapOperation(
      method = {"renderArmWithItem"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V"
      )}
   )
   private void figuraItemEvent(
      class_10444 instance,
      class_4587 matrices,
      class_4597 vertexConsumers,
      int light,
      int overlay,
      Operation<Void> original,
      @Local(argsOnly = true) S armedState
   ) {
      class_1799 stack = ((FiguraItemStackRenderStateExtension)instance).figura$getItemStack();
      class_1297 entity = AvatarManager.getEntity(armedState);
      if (this.avatar != null && stack != null && entity != null && stack.method_7909() instanceof class_1747 bl && bl.method_7711() instanceof class_2190 sk) {
         SkullBlockRendererAccessor.setEntity(entity);

         SkullBlockRendererAccessor.setRenderMode(
            switch (((FiguraItemStackRenderStateExtension)instance).figura$getDisplayContext()) {
               case field_4321 -> SkullBlockRendererAccessor.SkullRenderMode.FIRST_PERSON_LEFT_HAND;
               case field_4322 -> SkullBlockRendererAccessor.SkullRenderMode.FIRST_PERSON_RIGHT_HAND;
               case field_4323 -> SkullBlockRendererAccessor.SkullRenderMode.THIRD_PERSON_LEFT_HAND;
               case field_4320 -> SkullBlockRendererAccessor.SkullRenderMode.THIRD_PERSON_RIGHT_HAND;
               default -> ((FiguraItemStackRenderStateExtension)instance).figura$isLeftHanded()
                  ? SkullBlockRendererAccessor.SkullRenderMode.THIRD_PERSON_LEFT_HAND
                  : SkullBlockRendererAccessor.SkullRenderMode.THIRD_PERSON_RIGHT_HAND;
            }
         );
      }

      class_804 transform = instance.method_65609();
      if (this.avatar == null
         || !this.avatar
            .itemRenderEvent(
               ItemStackAPI.verify(stack),
               ((FiguraItemStackRenderStateExtension)instance).figura$getDisplayContext().name(),
               FiguraVec3.fromVec3f(transform.field_4286),
               FiguraVec3.of(transform.field_4287.z, transform.field_4287.y, transform.field_4287.x),
               FiguraVec3.fromVec3f(transform.field_4285),
               ((FiguraItemStackRenderStateExtension)instance).figura$isLeftHanded(),
               matrices,
               vertexConsumers,
               light,
               overlay
            )) {
         original.call(new Object[]{instance, matrices, vertexConsumers, light, overlay});
      }
   }
}
