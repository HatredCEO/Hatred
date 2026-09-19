package org.figuramc.figura.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.function.Function;
import net.minecraft.class_1041;
import net.minecraft.class_124;
import net.minecraft.class_1799;
import net.minecraft.class_1921;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_4587;
import net.minecraft.class_5250;
import net.minecraft.class_7833;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.config.Configs;
import org.figuramc.figura.font.Emojis;
import org.figuramc.figura.lua.api.action_wheel.Action;
import org.figuramc.figura.lua.api.action_wheel.Page;
import org.figuramc.figura.math.vector.FiguraVec3;
import org.figuramc.figura.utils.FiguraIdentifier;
import org.figuramc.figura.utils.FiguraText;
import org.figuramc.figura.utils.TextUtils;
import org.figuramc.figura.utils.ui.UIHelper;

public class ActionWheel {
   private static final class_2960 TEXTURE = new FiguraIdentifier("textures/gui/action_wheel.png");
   private static final class_2960 ICONS = new FiguraIdentifier("textures/gui/action_wheel_icons.png");
   private static final double DISTANCE = 41.0;
   private static final double DEADZONE = 19.0;
   private static boolean enabled = false;
   private static int selected = -1;
   private static class_310 minecraft;
   private static int slots;
   private static int leftSlots;
   private static int rightSlots;
   private static float scale;
   private static int x;
   private static int y;
   private static double mouseX;
   private static double mouseY;

   public static void render(class_332 gui) {
      if (isEnabled()) {
         minecraft = class_310.method_1551();
         class_1041 window = minecraft.method_22683();
         x = (int)(window.method_4486() / 2.0);
         y = (int)(window.method_4502() / 2.0);
         class_4587 pose = gui.method_51448();
         pose.method_22903();
         pose.method_22904(x, y, 0.0);
         scale = Configs.ACTION_WHEEL_SCALE.value;
         pose.method_22905(scale, scale, scale);
         Avatar avatar = AvatarManager.getAvatarForPlayer(FiguraMod.getLocalPlayerUUID());
         if (avatar != null && avatar.luaRuntime != null) {
            Page currentPage = avatar.luaRuntime.action_wheel.currentPage;
            if (avatar.luaRuntime.action_wheel.currentPage != null) {
               slots = currentPage.getSize();
               leftSlots = (int)Math.floor(slots / 2.0);
               rightSlots = (int)Math.ceil(slots / 2.0);
               mouseX = minecraft.field_1729.method_1603() * window.method_4486() / window.method_4480();
               mouseY = minecraft.field_1729.method_1604() * window.method_4502() / window.method_4507();
               FiguraMod.pushProfiler("selectedSlot");
               calculateSelected();
               FiguraMod.popPushProfiler("wheel");
               renderTextures(gui, currentPage);
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
               FiguraMod.popPushProfiler("items");
               renderItemsAndIcons(gui, currentPage);
               pose.method_22909();
               FiguraMod.popPushProfiler("texts");
               renderTexts(gui, currentPage);
               FiguraMod.popProfiler();
               return;
            }
         }

         renderEmpty(gui, avatar == null);
      }
   }

   private static double getAngle(int i) {
      double angle;
      if (i < rightSlots) {
         angle = 180.0 / rightSlots * (i - (rightSlots - 1) * 0.5);
      } else {
         angle = 180.0 / leftSlots * (i - rightSlots - (leftSlots - 1) * 0.5F + leftSlots);
      }

      return Math.toRadians(angle);
   }

   private static void renderEmpty(class_332 gui, boolean avatar) {
      ActionWheel.TextureData data = ActionWheel.OverlayTexture.values()[0].data[0];
      data.render(gui, null, false);
      data.render(gui, null, true);
      gui.method_51448().method_22909();
      class_2561 component = FiguraText.of("gui.error." + (avatar ? "no_avatar" : "no_wheel_page")).method_27692(class_124.field_1054);
      class_327 font = minecraft.field_1772;
      UIHelper.renderOutlineText(gui, font, component, x - font.method_27525(component) / 2, y - 9 / 2, 16777215, 0);
   }

   private static void calculateSelected() {
      double mouseDistance = Math.sqrt(Math.pow(x - mouseX, 2.0) + Math.pow(y - mouseY, 2.0));
      if (rightSlots != 0 && !(mouseDistance < 19.0 * scale)) {
         double angle = Math.toDegrees(Math.atan2(mouseY - y, mouseX - x)) + 90.0;
         if (angle < 0.0) {
            angle += 360.0;
         }

         if (angle < 180.0) {
            selected = (int)Math.floor(rightSlots / 180.0 * angle);
         } else {
            selected = (int)Math.floor(leftSlots / 180.0 * (angle - 180.0)) + rightSlots;
         }
      } else {
         selected = -1;
      }
   }

   private static void renderTextures(class_332 gui, Page page) {
      for (int i = 0; i < slots; i++) {
         Action action = page.slots()[i];
         boolean left = i >= rightSlots;
         int type = left ? leftSlots : rightSlots;
         int relativeIndex = left ? i - rightSlots : i;
         FiguraVec3 color = action == null ? null : action.getColor(selected == i);
         ActionWheel.OverlayTexture.values()[type - 1].data[relativeIndex].render(gui, color, left);
         if (action != null) {
            double angle = getAngle(i);
            double x = Math.cos(angle) * 15.0 - 4.0;
            double y = Math.sin(angle) * 15.0 - 4.0;
            UIHelper.enableBlend();
            if (color != null) {
               RenderSystem.setShaderColor((float)color.x, (float)color.y, (float)color.z, 1.0F);
            }

            gui.method_25302(
               class_1921::method_62277,
               ICONS,
               (int)Math.round(x),
               (int)Math.round(y),
               action.scroll != null ? 24.0F : (action.toggle != null ? (action.isToggled() ? 16.0F : 8.0F) : 0.0F),
               color == null ? 0.0F : 8.0F,
               8,
               8,
               8,
               8,
               32,
               16
            );
         }
      }
   }

   private static void renderItemsAndIcons(class_332 gui, Page page) {
      for (int i = 0; i < slots; i++) {
         Action action = page.slots()[i];
         if (action != null) {
            boolean isSelected = selected == i;
            double angle = getAngle(i);
            double xOff = Math.cos(angle) * 41.0;
            double yOff = Math.sin(angle) * 41.0;
            Action.TextureData texture = action.getTexture(isSelected);
            if (texture != null) {
               UIHelper.enableBlend();
               gui.method_25302(
                  class_1921::method_62277,
                  texture.texture.getLocation(),
                  (int)Math.round(xOff - texture.width * texture.scale / 2.0),
                  (int)Math.round(yOff - texture.height * texture.scale / 2.0),
                  (float)texture.u,
                  (float)texture.v,
                  (int)Math.round(texture.width * texture.scale),
                  (int)Math.round(texture.height * texture.scale),
                  texture.width,
                  texture.height,
                  texture.texture.getWidth(),
                  texture.texture.getHeight()
               );
            }

            class_1799 item = action.getItem(isSelected);
            if (item != null && !item.method_7960()) {
               gui.method_51427(item, (int)Math.round(xOff - 8.0), (int)Math.round(yOff - 8.0));
               if (Configs.ACTION_WHEEL_DECORATIONS.value) {
                  gui.method_51431(minecraft.field_1772, item, (int)Math.round(xOff - 8.0), (int)Math.round(yOff - 8.0));
               }
            }
         }
      }
   }

   private static void renderTexts(class_332 gui, Page page) {
      class_327 font = minecraft.field_1772;
      int titlePosition = Configs.ACTION_WHEEL_TITLE.value;
      int indicatorPosition = Configs.ACTION_WHEEL_SLOTS_INDICATOR.value;
      class_4587 pose = gui.method_51448();
      Action selectedTitleAction = selected == -1 ? null : page.slots()[selected];
      String selectedTitle = selectedTitleAction == null ? null : selectedTitleAction.getTitle();
      int groupCount = page.getGroupCount();
      if (groupCount > 1 && (selectedTitle == null || indicatorPosition != titlePosition - 2)) {
         pose.method_22903();
         pose.method_22904(0.0, 0.0, 999.0);
         int index = page.getSlotsShift();
         int greatest = page.getGreatestSlot() + 1;
         class_5250 indicator = class_2561.method_43473();
         int extraWidth = 0;
         if (index > 1) {
            class_2561 arrow = UIHelper.UP_ARROW.method_27661().method_27693(" ");
            indicator.method_10852(arrow);
            extraWidth -= font.method_27525(arrow);
         }

         indicator.method_10852(
            FiguraText.of(
               "gui.action_wheel.slots_indicator",
               class_2561.method_43470(String.valueOf((index - 1) * 8 + 1)).method_27696(FiguraMod.getAccentColor()),
               class_2561.method_43470(String.valueOf(Math.min(index * 8, greatest))).method_27696(FiguraMod.getAccentColor()),
               class_2561.method_43470(String.valueOf(greatest)).method_27696(FiguraMod.getAccentColor())
            )
         );
         if (index < groupCount) {
            class_2561 arrow = class_2561.method_43470(" ").method_10852(UIHelper.DOWN_ARROW);
            indicator.method_10852(arrow);
            extraWidth += font.method_27525(arrow);
         }

         gui.method_27535(
            font,
            indicator,
            x - (int)((font.method_27525(indicator) - extraWidth) / 2.0F),
            (int)ActionWheel.Position.index(indicatorPosition).apply(9.0),
            16777215
         );
         pose.method_22909();
      }

      if (titlePosition >= 5) {
         boolean internal = titlePosition == 5;
         double distance = (internal ? 41.0 : 66.0) * scale;
         pose.method_22903();
         pose.method_46416(0.0F, 0.0F, 999.0F);

         for (int i = 0; i < slots; i++) {
            Action action = page.slots()[i];
            if (action != null) {
               String title = action.getTitle();
               if (title != null) {
                  double angle = getAngle(i);
                  double xOff = Math.cos(angle) * distance;
                  double yOff = Math.sin(angle) * distance;
                  int textX = x + (int)Math.round(xOff);
                  int textY = ActionWheel.y + (int)Math.round(yOff + (internal ? 9.0F * scale : -9 / 2.0F));
                  class_2561 text = TextUtils.replaceInText(Emojis.applyEmojis(TextUtils.tryParseJson(title)), "\n|\\\\n", " ");
                  int textWidth = font.method_27525(text);
                  if (internal) {
                     textX = (int)(textX - textWidth / 2.0F);
                     if (i >= rightSlots) {
                        textX = Math.min(textX, x - textWidth - 1);
                     } else {
                        textX = Math.max(textX, x + 1);
                     }
                  } else if (i >= rightSlots) {
                     textX -= textWidth;
                  }

                  gui.method_27535(font, text, textX, textY, 16777215);
               }
            }
         }

         pose.method_22909();
      } else if (selectedTitle != null) {
         class_2561 text = Emojis.applyEmojis(TextUtils.tryParseJson(selectedTitle));
         List<class_2561> list = TextUtils.splitText(text, "\n");
         int height = 9 * list.size();
         if (titlePosition < 2) {
            UIHelper.renderTooltip(gui, text, (int)mouseX, (int)mouseY, titlePosition == 0);
         } else {
            pose.method_22903();
            pose.method_22904(0.0, 0.0, 999.0);
            int y = (int)ActionWheel.Position.index(titlePosition - 2).apply(height);

            for (int ix = 0; ix < list.size(); ix++) {
               class_2561 component = list.get(ix);
               gui.method_27535(font, component, x - (int)(font.method_27525(component) / 2.0F), y + 9 * ix, 16777215);
            }

            pose.method_22909();
         }
      }
   }

   public static void execute(int index, boolean left) {
      Avatar avatar;
      if (!isEnabled() || (avatar = AvatarManager.getAvatarForPlayer(FiguraMod.getLocalPlayerUUID())) == null || avatar.luaRuntime == null) {
         selected = -1;
      } else if (!avatar.luaRuntime.action_wheel.execute(avatar, left)) {
         if (index >= 0 && index <= 7 && avatar.luaRuntime != null) {
            Page currentPage = avatar.luaRuntime.action_wheel.currentPage;
            if (avatar.luaRuntime.action_wheel.currentPage != null) {
               Action action = currentPage.slots()[index];
               if (action != null) {
                  action.execute(avatar, left);
               }

               selected = -1;
               return;
            }
         }

         selected = -1;
      }
   }

   public static void hotbarKeyPressed(int i) {
      execute(i, true);
   }

   public static void scroll(double delta) {
      Avatar avatar;
      if (isEnabled() && (avatar = AvatarManager.getAvatarForPlayer(FiguraMod.getLocalPlayerUUID())) != null && avatar.luaRuntime != null) {
         if (!avatar.luaRuntime.action_wheel.mouseScroll(avatar, delta)) {
            if (avatar.luaRuntime != null) {
               Page currentPage = avatar.luaRuntime.action_wheel.currentPage;
               if (avatar.luaRuntime.action_wheel.currentPage != null) {
                  if (selected >= 0 && selected <= 7) {
                     Action action = currentPage.slots()[selected];
                     if (action != null && action.scroll != null) {
                        action.mouseScroll(avatar, delta);
                        return;
                     }
                  }

                  currentPage.setSlotsShift(currentPage.getSlotsShift() - (int)Math.signum(delta));
                  return;
               }
            }
         }
      }
   }

   public static void setEnabled(boolean enabled) {
      ActionWheel.enabled = enabled;
   }

   public static boolean isEnabled() {
      return enabled;
   }

   public static int getSelected() {
      return selected;
   }

   private static enum OverlayTexture {
      ONE(new ActionWheel.TextureData(true, -64, 0.0F, 0.0F, 0)),
      TWO(new ActionWheel.TextureData(64.0F, 0.0F), new ActionWheel.TextureData(64.0F, 0.0F, 90)),
      THREE(new ActionWheel.TextureData(128.0F, 0.0F), new ActionWheel.TextureData(-32, 128.0F, 64.0F, 0), new ActionWheel.TextureData(0, 64.0F, 64.0F, 0)),
      FOUR(
         new ActionWheel.TextureData(192.0F, 0.0F),
         new ActionWheel.TextureData(192.0F, 64.0F),
         new ActionWheel.TextureData(192.0F, 0.0F, 90),
         new ActionWheel.TextureData(192.0F, 64.0F, 90)
      );

      private final ActionWheel.TextureData[] data;

      private OverlayTexture(ActionWheel.TextureData... data) {
         this.data = data;
      }
   }

   private static enum Position {
      TOP(height -> Math.max(ActionWheel.y - 64.0F * ActionWheel.scale - 4.0F - height, 4.0)),
      MID(height -> ActionWheel.y - height / 2.0),
      BOT(height -> Math.min(ActionWheel.y + 64.0F * ActionWheel.scale + 4.0F + height, (double)(ActionWheel.y * 2 - 4)) - height);

      private final Function<Double, Double> function;

      private Position(Function<Double, Double> function) {
         this.function = function;
      }

      public static ActionWheel.Position index(int i) {
         return values()[i];
      }

      public double apply(double d) {
         return this.function.apply(d);
      }
   }

   private static class TextureData {
      private final int y;
      private final int h;
      private final int rh;
      private final float u;
      private final float v;
      private final int rotation;

      public TextureData(boolean large, int y, float u, float v, int rotation) {
         this.y = y;
         this.h = large ? 128 : 64;
         this.u = u;
         this.v = v;
         this.rh = large ? 128 : 64;
         this.rotation = rotation;
      }

      public TextureData(int y, float u, float v, int rotation) {
         this(false, y, u, v, rotation);
      }

      public TextureData(float u, float v, int rotation) {
         this(-64, u, v, rotation);
      }

      public TextureData(float u, float v) {
         this(u, v, 0);
      }

      public void render(class_332 gui, FiguraVec3 color, boolean left) {
         class_4587 pose = gui.method_51448();
         pose.method_22903();
         pose.method_22907(class_7833.field_40718.rotationDegrees(this.rotation + (left ? 180 : 0)));
         UIHelper.enableBlend();
         if (color != null) {
            RenderSystem.setShaderColor((float)color.x, (float)color.y, (float)color.z, 1.0F);
         }

         gui.method_25302(
            class_1921::method_62277, ActionWheel.TEXTURE, 0, this.y, this.u, color == null ? this.v : this.v + 128.0F, 64, this.h, 64, this.rh, 256, 256
         );
         pose.method_22909();
      }
   }
}
