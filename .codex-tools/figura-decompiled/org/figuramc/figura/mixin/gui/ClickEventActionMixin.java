package org.figuramc.figura.mixin.gui;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.Arrays;
import net.minecraft.class_3542;
import net.minecraft.class_2558.class_2559;
import org.figuramc.figura.utils.TextUtils;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_2559.class})
public class ClickEventActionMixin {
   @Shadow
   @Final
   @Mutable
   private static class_2559[] field_11747;
   @Shadow
   @Final
   private String field_11742;
   @Shadow
   @Final
   @Mutable
   public static MapCodec<class_2559> field_46595;
   @Shadow
   @Final
   @Mutable
   public static MapCodec<class_2559> field_46596;

   @Invoker("<init>")
   public static class_2559 figura$invokeInit(String internalName, int internalId, String name, boolean user) {
      throw new AssertionError();
   }

   private static class_2559 figura$addVariant(String internalName, String name, boolean user) {
      ArrayList<class_2559> variants = new ArrayList<>(Arrays.asList(field_11747));
      class_2559 action = figura$invokeInit(internalName, variants.get(variants.size() - 1).ordinal() + 1, name, user);
      variants.add(action);
      field_11747 = variants.toArray(new class_2559[0]);
      field_46595 = class_3542.method_28140(class_2559::values).fieldOf("action");
      field_46596 = field_46595.validate(class_2559::method_54152);
      return action;
   }

   @Inject(
      at = {@At("HEAD")},
      method = {"isAllowedFromServer"},
      cancellable = true
   )
   private void isAllowedFromServer(CallbackInfoReturnable<Boolean> cir) {
      if (TextUtils.allowScriptEvents) {
         cir.setReturnValue(true);
      }
   }

   @Inject(
      at = {@At("HEAD")},
      method = {"filterForSerialization"},
      cancellable = true
   )
   private static void filterForSerialization(class_2559 action, CallbackInfoReturnable<DataResult<class_2559>> cir) {
      if (TextUtils.allowScriptEvents) {
         cir.setReturnValue(DataResult.success(action, Lifecycle.stable()));
      }
   }

   static {
      figura$addVariant("FIGURA_FUNCTION", "figura_function", false);
   }
}
