package org.figuramc.figura.gui;

import net.minecraft.class_1041;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_310;
import net.minecraft.class_332;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.config.Configs;
import org.figuramc.figura.model.rendering.EntityRenderMode;
import org.figuramc.figura.utils.ui.UIHelper;
import org.joml.Vector3f;

public class PaperDoll {
   private static Long lastActivityTime = 0L;

   public static void render(class_332 gui, boolean force) {
      class_310 minecraft = class_310.method_1551();
      class_1309 entity = minecraft.method_1560() instanceof class_1309 e ? e : null;
      if ((Configs.HAS_PAPERDOLL.value || force)
         && entity != null
         && class_310.method_1498()
         && !minecraft.method_53526().method_53536()
         && (!Configs.FIRST_PERSON_PAPERDOLL.value || minecraft.field_1690.method_31044().method_31034() || force)
         && !entity.method_6113()) {
         Avatar avatar;
         if (!Configs.PAPERDOLL_ALWAYS_ON.value
            && !force
            && (avatar = AvatarManager.getAvatar(entity)) != null
            && avatar.luaRuntime != null
            && !avatar.luaRuntime.renderer.forcePaperdoll) {
            if (!entity.method_5624()
               && !entity.method_18276()
               && !entity.method_6123()
               && !entity.method_20232()
               && !entity.method_6128()
               && !entity.method_6039()
               && !entity.method_6101()
               && !(entity instanceof class_1657 p && p.method_31549().field_7479)) {
               if (System.currentTimeMillis() - lastActivityTime > 1000L) {
                  return;
               }
            } else {
               lastActivityTime = System.currentTimeMillis();
            }
         }

         class_1041 window = minecraft.method_22683();
         float screenWidth = window.method_4489();
         float screenHeight = window.method_4506();
         float guiScale = (float)window.method_4495();
         float scale = Configs.PAPERDOLL_SCALE.tempValue;
         float x = scale * 25.0F;
         float y = scale * 45.0F;
         x += Configs.PAPERDOLL_X.tempValue / 100.0F * screenWidth / guiScale;
         y += Configs.PAPERDOLL_Y.tempValue / 100.0F * screenHeight / guiScale;
         UIHelper.drawEntity(
            x, y, scale * 30.0F, Configs.PAPERDOLL_PITCH.tempValue, Configs.PAPERDOLL_YAW.tempValue, entity, gui, new Vector3f(), EntityRenderMode.PAPERDOLL
         );
      }
   }
}
