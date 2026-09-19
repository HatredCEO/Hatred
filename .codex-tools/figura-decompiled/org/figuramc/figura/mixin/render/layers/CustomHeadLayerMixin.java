package org.figuramc.figura.mixin.render.layers;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.function.Function;
import net.minecraft.class_10042;
import net.minecraft.class_10192;
import net.minecraft.class_10444;
import net.minecraft.class_1304;
import net.minecraft.class_1738;
import net.minecraft.class_1799;
import net.minecraft.class_1921;
import net.minecraft.class_310;
import net.minecraft.class_3882;
import net.minecraft.class_3883;
import net.minecraft.class_3887;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_4608;
import net.minecraft.class_5598;
import net.minecraft.class_583;
import net.minecraft.class_804;
import net.minecraft.class_836;
import net.minecraft.class_9296;
import net.minecraft.class_9334;
import net.minecraft.class_976;
import net.minecraft.class_2484.class_2485;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.ducks.FiguraEntityRenderStateExtension;
import org.figuramc.figura.ducks.FiguraItemStackRenderStateExtension;
import org.figuramc.figura.ducks.SkullBlockRendererAccessor;
import org.figuramc.figura.lua.api.world.ItemStackAPI;
import org.figuramc.figura.math.vector.FiguraVec3;
import org.figuramc.figura.model.ParentType;
import org.figuramc.figura.utils.RenderUtils;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_976.class})
public abstract class CustomHeadLayerMixin<S extends class_10042, M extends class_583<S> & class_3882> extends class_3887<S, M> {
   @Shadow
   @Final
   private Function<class_2485, class_5598> field_27771;
   @Unique
   private Avatar avatar;

   public CustomHeadLayerMixin(class_3883<S, M> renderLayerParent) {
      super(renderLayerParent);
   }

   @Inject(
      at = {@At("HEAD")},
      method = {"render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;FF)V"},
      cancellable = true
   )
   private void render(class_4587 matrices, class_4597 multiBufferSource, int light, S livingEntityRenderState, float f, float g, CallbackInfo ci) {
      class_10444 itemStackState = livingEntityRenderState.field_53467;
      if (((FiguraItemStackRenderStateExtension)itemStackState).figura$getItemStack() != null
         && !(
            ((FiguraItemStackRenderStateExtension)itemStackState).figura$getItemStack().method_7909() instanceof class_1738 armorItem
               && armorItem.method_57347().method_57832(class_9334.field_54196)
               && ((class_10192)armorItem.method_57347().method_57829(class_9334.field_54196)).comp_3174() == class_1304.field_6169
         )) {
         class_1799 itemStack = ((FiguraItemStackRenderStateExtension)itemStackState).figura$getItemStack();
         this.avatar = AvatarManager.getAvatar(livingEntityRenderState);
         if (RenderUtils.vanillaModel(this.avatar)) {
            if (this.avatar.luaRuntime != null && !this.avatar.luaRuntime.vanilla_model.HELMET_ITEM.checkVisible()) {
               ci.cancel();
            } else {
               if (livingEntityRenderState.field_55315 != null) {
                  class_9296 gameProfile = livingEntityRenderState.field_55316;
                  class_2485 type = livingEntityRenderState.field_55315;
                  class_5598 skullModelBase = this.field_27771.apply(type);
                  class_1921 renderType = class_836.method_65832(type, gameProfile);
                  if (this.avatar.pivotPartRender(ParentType.HelmetItemPivot, stack -> {
                     float s = 19.0F;
                     stack.method_22905(s, s, s);
                     stack.method_22904(-0.5, 0.0, -0.5);
                     SkullBlockRendererAccessor.setItem(itemStack);
                     Integer id = ((FiguraEntityRenderStateExtension)livingEntityRenderState).figura$getEntityId();
                     if (id != null) {
                        SkullBlockRendererAccessor.setEntity(class_310.method_1551().field_1687.method_8469(id));
                     }

                     SkullBlockRendererAccessor.setRenderMode(SkullBlockRendererAccessor.SkullRenderMode.HEAD);
                     class_836.method_32161(null, 0.0F, f, stack, multiBufferSource, light, skullModelBase, renderType);
                  })) {
                     ci.cancel();
                  }
               } else if (this.avatar
                  .pivotPartRender(
                     ParentType.HelmetItemPivot,
                     stack -> {
                        float s = 10.0F;
                        stack.method_22904(0.0, 4.0, 0.0);
                        stack.method_22905(s, s, s);
                        class_804 transform = itemStackState.method_65609();
                        if (!this.avatar
                           .itemRenderEvent(
                              ItemStackAPI.verify(((FiguraItemStackRenderStateExtension)itemStackState).figura$getItemStack()),
                              ((FiguraItemStackRenderStateExtension)itemStackState).figura$getDisplayContext().name(),
                              FiguraVec3.fromVec3f(transform.field_4286),
                              FiguraVec3.of(transform.field_4287.z, transform.field_4287.y, transform.field_4287.x),
                              FiguraVec3.fromVec3f(transform.field_4285),
                              ((FiguraItemStackRenderStateExtension)itemStackState).figura$isLeftHanded(),
                              stack,
                              multiBufferSource,
                              light,
                              class_4608.field_21444
                           )) {
                           itemStackState.method_65604(stack, multiBufferSource, light, class_4608.field_21444);
                        }
                     }
                  )) {
                  ci.cancel();
               }
            }
         }
      }
   }

   @WrapOperation(
      method = {"render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;FF)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V"
      )}
   )
   private void figuraItemEvent(class_10444 instance, class_4587 matrices, class_4597 vertexConsumers, int light, int overlay, Operation<Void> original) {
      class_804 transform = instance.method_65609();
      if (this.avatar == null
         || !this.avatar
            .itemRenderEvent(
               ItemStackAPI.verify(((FiguraItemStackRenderStateExtension)instance).figura$getItemStack()),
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

   @Inject(
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/blockentity/SkullBlockRenderer;renderSkull(Lnet/minecraft/core/Direction;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/model/SkullModelBase;Lnet/minecraft/client/renderer/RenderType;)V"
      )},
      method = {"render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;FF)V"}
   )
   private void renderSkull(class_4587 matrices, class_4597 vertexConsumers, int i, S livingEntityRenderState, float f, float g, CallbackInfo ci) {
      class_1799 stack = ((FiguraItemStackRenderStateExtension)livingEntityRenderState.field_53467).figura$getItemStack();
      if (stack != null) {
         SkullBlockRendererAccessor.setItem(stack);
         Integer id = ((FiguraEntityRenderStateExtension)livingEntityRenderState).figura$getEntityId();
         if (id != null && class_310.method_1551().field_1687 != null && class_310.method_1551().field_1687.method_8469(id) != null) {
            SkullBlockRendererAccessor.setEntity(class_310.method_1551().field_1687.method_8469(id));
         }

         SkullBlockRendererAccessor.setRenderMode(SkullBlockRendererAccessor.SkullRenderMode.HEAD);
      }
   }
}
