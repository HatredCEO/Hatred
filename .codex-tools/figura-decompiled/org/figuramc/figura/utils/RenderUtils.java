package org.figuramc.figura.utils;

import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import net.minecraft.class_10034;
import net.minecraft.class_1058;
import net.minecraft.class_1059;
import net.minecraft.class_1304;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_979;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.lua.api.vanilla_model.VanillaPart;
import org.figuramc.figura.model.ParentType;
import org.figuramc.figura.permissions.Permissions;
import org.figuramc.figura.utils.fabric.RenderUtilsImpl;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public class RenderUtils {
   public static boolean vanillaModel(Avatar avatar) {
      return avatar != null && avatar.permissions.get(Permissions.VANILLA_MODEL_EDIT) >= 1;
   }

   public static boolean vanillaModelAndScript(Avatar avatar) {
      return avatar != null && avatar.luaRuntime != null && avatar.permissions.get(Permissions.VANILLA_MODEL_EDIT) >= 1;
   }

   public static class_1058 firstFireLayer(Avatar avatar) {
      if (!vanillaModelAndScript(avatar)) {
         return null;
      } else {
         class_2960 layer = avatar.luaRuntime.renderer.fireLayer1;
         return layer != null ? (class_1058)class_310.method_1551().method_1549(class_1059.field_5275).apply(layer) : null;
      }
   }

   public static class_1058 secondFireLayer(Avatar avatar) {
      if (!vanillaModelAndScript(avatar)) {
         return null;
      } else {
         class_2960 layer1 = avatar.luaRuntime.renderer.fireLayer1;
         class_2960 layer2 = avatar.luaRuntime.renderer.fireLayer2;
         if (layer2 != null) {
            return (class_1058)class_310.method_1551().method_1549(class_1059.field_5275).apply(layer2);
         } else {
            return layer1 != null ? (class_1058)class_310.method_1551().method_1549(class_1059.field_5275).apply(layer1) : null;
         }
      }
   }

   public static VanillaPart partFromSlot(Avatar avatar, class_1304 equipmentSlot) {
      if (!vanillaModelAndScript(avatar)) {
         return null;
      } else {
         return switch (equipmentSlot) {
            case field_6169 -> avatar.luaRuntime.vanilla_model.HELMET;
            case field_6174 -> avatar.luaRuntime.vanilla_model.CHESTPLATE;
            case field_6172 -> avatar.luaRuntime.vanilla_model.LEGGINGS;
            case field_6166 -> avatar.luaRuntime.vanilla_model.BOOTS;
            default -> null;
         };
      }
   }

   public static VanillaPart pivotToPart(Avatar avatar, ParentType type) {
      if (!vanillaModelAndScript(avatar)) {
         return null;
      } else {
         return (VanillaPart)(switch (type) {
            case HelmetPivot -> avatar.luaRuntime.vanilla_model.HELMET;
            case ChestplatePivot -> avatar.luaRuntime.vanilla_model.CHESTPLATE;
            case LeftShoulderPivot -> avatar.luaRuntime.vanilla_model.CHESTPLATE_LEFT_ARM;
            case RightShoulderPivot -> avatar.luaRuntime.vanilla_model.CHESTPLATE_RIGHT_ARM;
            case LeggingsPivot -> avatar.luaRuntime.vanilla_model.LEGGINGS;
            case LeftLeggingPivot -> avatar.luaRuntime.vanilla_model.LEGGINGS_LEFT_LEG;
            case RightLeggingPivot -> avatar.luaRuntime.vanilla_model.LEGGINGS_RIGHT_LEG;
            case LeftBootPivot -> avatar.luaRuntime.vanilla_model.BOOTS_LEFT_LEG;
            case RightBootPivot -> avatar.luaRuntime.vanilla_model.BOOTS_RIGHT_LEG;
            case LeftElytraPivot -> avatar.luaRuntime.vanilla_model.LEFT_ELYTRA;
            case RightElytraPivot -> avatar.luaRuntime.vanilla_model.RIGHT_ELYTRA;
            default -> null;
         });
      }
   }

   public static class_1304 slotFromPart(ParentType type) {
      switch (type) {
         case HelmetPivot:
         case Head:
         case HelmetItemPivot:
         case Skull:
            return class_1304.field_6169;
         case ChestplatePivot:
         case LeftShoulderPivot:
         case RightShoulderPivot:
         case LeftElytraPivot:
         case RightElytraPivot:
         case Body:
         case LeftElytra:
         case RightElytra:
            return class_1304.field_6174;
         case LeggingsPivot:
         case LeftLeggingPivot:
         case RightLeggingPivot:
         case LeftLeg:
         case RightLeg:
            return class_1304.field_6172;
         case LeftBootPivot:
         case RightBootPivot:
            return class_1304.field_6166;
         case LeftArm:
         case LeftItemPivot:
         case LeftSpyglassPivot:
            return class_1304.field_6171;
         case RightArm:
         case RightItemPivot:
         case RightSpyglassPivot:
            return class_1304.field_6173;
         default:
            return null;
      }
   }

   public static boolean renderArmItem(Avatar avatar, boolean lefty, CallbackInfo ci) {
      if (!vanillaModel(avatar)) {
         return false;
      } else if (avatar.luaRuntime == null
         || (!lefty || avatar.luaRuntime.vanilla_model.LEFT_ITEM.checkVisible()) && (lefty || avatar.luaRuntime.vanilla_model.RIGHT_ITEM.checkVisible())) {
         return true;
      } else {
         ci.cancel();
         return false;
      }
   }

   @ExpectPlatform
   @Transformed
   public static class_2960 getPlayerSkinTexture(class_979<?, ?> wingsLayer, class_10034 renderState) {
      return RenderUtilsImpl.getPlayerSkinTexture(wingsLayer, renderState);
   }
}
