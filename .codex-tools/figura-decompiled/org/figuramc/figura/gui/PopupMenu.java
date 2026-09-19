package org.figuramc.figura.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.class_1041;
import net.minecraft.class_124;
import net.minecraft.class_1297;
import net.minecraft.class_1921;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_4587;
import net.minecraft.class_5250;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.avatar.Badges;
import org.figuramc.figura.config.Configs;
import org.figuramc.figura.math.vector.FiguraVec3;
import org.figuramc.figura.math.vector.FiguraVec4;
import org.figuramc.figura.permissions.PermissionManager;
import org.figuramc.figura.permissions.PermissionPack;
import org.figuramc.figura.utils.FiguraIdentifier;
import org.figuramc.figura.utils.FiguraText;
import org.figuramc.figura.utils.MathUtils;
import org.figuramc.figura.utils.ui.UIHelper;

public class PopupMenu {
   private static final FiguraIdentifier BACKGROUND = new FiguraIdentifier("textures/gui/popup.png");
   private static final FiguraIdentifier ICONS = new FiguraIdentifier("textures/gui/popup_icons.png");
   private static final class_5250 VERSION_WARN = class_2561.method_43473()
      .method_10852(Badges.System.WARNING.badge.method_27661().method_27696(class_2583.field_24360.method_27704(Badges.FONT)))
      .method_27693(" ")
      .method_10852(Badges.System.WARNING.desc.method_27661().method_27692(class_124.field_1054));
   private static final class_5250 ERROR_WARN = class_2561.method_43473()
      .method_10852(Badges.System.ERROR.badge.method_27661().method_27696(class_2583.field_24360.method_27704(Badges.FONT)))
      .method_27693(" ")
      .method_10852(Badges.System.ERROR.desc.method_27661().method_27692(class_124.field_1061));
   private static final class_5250 PERMISSION_WARN = class_2561.method_43473()
      .method_10852(Badges.System.PERMISSIONS.badge.method_27661().method_27696(class_2583.field_24360.method_27704(Badges.FONT)))
      .method_27693(" ")
      .method_10852(Badges.System.PERMISSIONS.desc.method_27661().method_27692(class_124.field_1078));
   private static final List<Pair<class_2561, Consumer<UUID>>> BUTTONS = List.of(
      Pair.of(FiguraText.of("popup_menu.cancel"), (Consumer<UUID>)id -> {}), Pair.of(FiguraText.of("popup_menu.reload"), (Consumer<UUID>)id -> {
         AvatarManager.reloadAvatar(id);
         FiguraToast.sendToast(FiguraText.of("toast.reload"));
      }), Pair.of(FiguraText.of("popup_menu.increase_permissions"), (Consumer<UUID>)id -> {
         PermissionPack pack = PermissionManager.get(id);
         if (PermissionManager.increaseCategory(pack)) {
            FiguraToast.sendToast(FiguraText.of("toast.permission_change"), pack.getCategoryName());
         }
      }), Pair.of(FiguraText.of("popup_menu.decrease_permissions"), (Consumer<UUID>)id -> {
         PermissionPack pack = PermissionManager.get(id);
         if (PermissionManager.decreaseCategory(pack)) {
            FiguraToast.sendToast(FiguraText.of("toast.permission_change"), pack.getCategoryName());
         }
      })
   );
   private static final int LENGTH = BUTTONS.size();
   private static int index = 0;
   private static boolean enabled = false;
   private static class_1297 entity;
   private static UUID id;

   public static void render(class_332 gui) {
      if (isEnabled()) {
         if (entity == null) {
            id = null;
         } else {
            id = entity.method_5667();
            class_310 minecraft = class_310.method_1551();
            if (minecraft.field_1724 != null && (!entity.method_5756(minecraft.field_1724) || entity == minecraft.field_1724)) {
               RenderSystem.disableDepthTest();
               class_4587 pose = gui.method_51448();
               pose.method_22903();
               FiguraVec3 worldPos = FiguraVec3.fromVec3(entity.method_30950(minecraft.method_61966().method_60637(false)));
               worldPos.add(0.0, entity.method_17682() + 0.1F, 0.0);
               FiguraVec4 vec = MathUtils.worldToScreenSpace(worldPos);
               if (!(vec.z < 1.0)) {
                  class_1041 window = minecraft.method_22683();
                  double w = window.method_4486();
                  double h = window.method_4502();
                  double s = Configs.POPUP_SCALE.value.floatValue()
                     * Math.max(
                        Math.min(window.method_4506() * 0.035 / vec.w * (1.0 / window.method_4495()), (double)Configs.POPUP_MAX_SIZE.value.floatValue()),
                        (double)Configs.POPUP_MIN_SIZE.value.floatValue()
                     );
                  pose.method_22904((vec.x + 1.0) / 2.0 * w, (vec.y + 1.0) / 2.0 * h, -100.0);
                  pose.method_22905((float)(s * 0.5), (float)(s * 0.5), 1.0F);
                  int width = LENGTH * 18;
                  UIHelper.enableBlend();
                  int frame = Configs.REDUCED_MOTION.value ? 0 : (int)(FiguraMod.ticks / 5.0F % 4.0F);
                  gui.method_25302(class_1921::method_62275, BACKGROUND, width / -2, -24, 0.0F, frame * 26, width, 26, width, 26, width, 104);
                  pose.method_46416(0.0F, 0.0F, -2.0F);
                  UIHelper.enableBlend();

                  for (int i = 0; i < LENGTH; i++) {
                     gui.method_25302(class_1921::method_62275, ICONS, width / -2 + 18 * i, -24, 18 * i, i == index ? 18.0F : 0.0F, 18, 18, 18, 18, width, 36);
                  }

                  class_327 font = minecraft.field_1772;
                  class_2561 title = (class_2561)BUTTONS.get(index).getFirst();
                  PermissionPack tc = PermissionManager.get(id);
                  class_5250 permissionName = tc.getCategoryName().method_27693(tc.hasChanges() ? "*" : "");
                  class_5250 name = entity.method_5477().method_27661();
                  boolean error = false;
                  boolean version = false;
                  boolean noPermissions = false;
                  class_2561 badges = Badges.fetchBadges(id);
                  if (!badges.getString().isEmpty()) {
                     name.method_27693(" ").method_10852(badges);
                  }

                  Avatar avatar = AvatarManager.getAvatarForPlayer(id);
                  if (avatar != null) {
                     error = avatar.scriptError;
                     version = avatar.versionStatus > 0;
                     noPermissions = !avatar.noPermissions.isEmpty();
                  }

                  UIHelper.renderOutlineText(gui, font, name, -font.method_27525(name) / 2, -36, 16777215, 2105376);
                  pose.method_22905(0.5F, 0.5F, 0.5F);
                  pose.method_46416(0.0F, 0.0F, -1.0F);
                  UIHelper.renderOutlineText(gui, font, permissionName, -font.method_27525(permissionName) / 2, -54, 16777215, 2105376);
                  gui.method_27535(font, title, -width + 4, -12, 16777215);
                  if (error) {
                     UIHelper.renderOutlineText(gui, font, ERROR_WARN, -font.method_27525(ERROR_WARN) / 2, 0, 16777215, 2105376);
                  }

                  if (version) {
                     UIHelper.renderOutlineText(gui, font, VERSION_WARN, -font.method_27525(VERSION_WARN) / 2, error ? 9 : 0, 16777215, 2105376);
                  }

                  if (noPermissions) {
                     UIHelper.renderOutlineText(
                        gui, font, PERMISSION_WARN, -font.method_27525(PERMISSION_WARN) / 2, (error ? 9 : 0) + (version ? 9 : 0), 16777215, 2105376
                     );
                  }

                  pose.method_22909();
               }
            } else {
               entity = null;
               id = null;
            }
         }
      }
   }

   public static void scroll(double d) {
      index = (int)(index - d + LENGTH) % LENGTH;
   }

   public static void hotbarKeyPressed(int i) {
      if (i < LENGTH && i >= 0) {
         index = i;
      }
   }

   public static void run() {
      if (id != null) {
         ((Consumer)BUTTONS.get(index).getSecond()).accept(id);
      }

      enabled = false;
      entity = null;
      id = null;
      index = 0;
   }

   public static boolean isEnabled() {
      return enabled;
   }

   public static void setEnabled(boolean enabled) {
      PopupMenu.enabled = enabled;
   }

   public static boolean hasEntity() {
      return entity != null;
   }

   public static void setEntity(class_1297 entity) {
      PopupMenu.entity = entity;
   }

   public static UUID getEntityId() {
      return id;
   }
}
