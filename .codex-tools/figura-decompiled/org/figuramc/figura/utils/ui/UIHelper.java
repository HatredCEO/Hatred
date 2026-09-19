package org.figuramc.figura.utils.ui;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.class_10142;
import net.minecraft.class_10366;
import net.minecraft.class_1058;
import net.minecraft.class_1309;
import net.minecraft.class_156;
import net.minecraft.class_1921;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_2960;
import net.minecraft.class_308;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_5481;
import net.minecraft.class_7833;
import net.minecraft.class_898;
import net.minecraft.class_2568.class_5247;
import net.minecraft.class_4597.class_4598;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.avatar.Badges;
import org.figuramc.figura.config.Configs;
import org.figuramc.figura.gui.screens.AbstractPanelScreen;
import org.figuramc.figura.gui.screens.FiguraConfirmScreen;
import org.figuramc.figura.gui.widgets.ContextMenu;
import org.figuramc.figura.gui.widgets.FiguraWidget;
import org.figuramc.figura.math.vector.FiguraVec4;
import org.figuramc.figura.mixin.gui.GuiGraphicsAccessor;
import org.figuramc.figura.model.rendering.EntityRenderMode;
import org.figuramc.figura.utils.FiguraIdentifier;
import org.figuramc.figura.utils.RenderUtils;
import org.figuramc.figura.utils.TextUtils;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL30;

public final class UIHelper {
   public static final class_2960 OUTLINE_FILL = new FiguraIdentifier("textures/gui/outline_fill.png");
   public static final class_2960 OUTLINE = new FiguraIdentifier("textures/gui/outline.png");
   public static final class_2960 TOOLTIP = new FiguraIdentifier("textures/gui/tooltip.png");
   public static final class_2960 UI_FONT = new FiguraIdentifier("ui");
   public static final class_2960 SPECIAL_FONT = new FiguraIdentifier("special");
   public static final class_2561 UP_ARROW = class_2561.method_43470("^").method_27696(class_2583.field_24360.method_27704(UI_FONT));
   public static final class_2561 DOWN_ARROW = class_2561.method_43470("V").method_27696(class_2583.field_24360.method_27704(UI_FONT));
   private static final CustomFramebuffer FIGURA_FRAMEBUFFER = new CustomFramebuffer();
   private static int previousFBO = -1;
   public static boolean paperdoll = false;
   public static float fireRot = 0.0F;
   public static float dollScale = 1.0F;

   private UIHelper() {
   }

   public static void useFiguraGuiFramebuffer() {
      previousFBO = GL30.glGetInteger(36006);
      int width = class_310.method_1551().method_22683().method_4489();
      int height = class_310.method_1551().method_22683().method_4506();
      FIGURA_FRAMEBUFFER.setSize(width, height);
      GL30.glEnable(2960);
      GlStateManager._stencilMask(255);
      GlStateManager._glBindFramebuffer(36160, FIGURA_FRAMEBUFFER.getFbo());
      GlStateManager._clearStencil(0);
      GlStateManager._clearColor(0.0F, 0.0F, 0.0F, 1.0F);
      GlStateManager._clearDepth(1.0);
      GlStateManager._clear(17664);
      Matrix4f mf = RenderSystem.getProjectionMatrix();
      class_310.method_1551().method_1522().method_1237(width, height);
      RenderSystem.setProjectionMatrix(mf, class_10366.field_54954);
   }

   public static void useVanillaFramebuffer() {
      GlStateManager._enableDepthTest();
      GlStateManager._stencilFunc(514, 0, 255);
      GL30.glDisable(2960);
      GlStateManager._glBindFramebuffer(36009, previousFBO);
      RenderSystem.disableBlend();
      int windowWidth = class_310.method_1551().method_22683().method_4489();
      int windowHeight = class_310.method_1551().method_22683().method_4506();
      Matrix4f mf = RenderSystem.getProjectionMatrix();
      FIGURA_FRAMEBUFFER.drawToScreen(windowWidth, windowHeight);
      RenderSystem.setProjectionMatrix(mf, class_10366.field_54954);
      RenderSystem.enableBlend();
   }

   public static void drawEntity(
      float x, float y, float scale, float pitch, float yaw, class_1309 entity, class_332 gui, Vector3f offset, EntityRenderMode renderMode
   ) {
      float headX = entity.method_36455();
      float headY = entity.field_6241;
      boolean invisible = entity.method_5767();
      float bodyY = entity.field_6283;
      if (entity.method_5854() instanceof class_1309 l) {
         bodyY = l.field_6283;
      }

      double xPos = 0.0;
      double yPos = 0.0;
      float xRot;
      float yRot;
      switch (renderMode) {
         case PAPERDOLL:
            xRot = pitch;
            yRot = yaw + bodyY + 180.0F;
            yPos--;
            if (entity.method_6128()) {
               xPos += class_3532.method_24504((float)Math.toRadians(270.0), (float) (Math.PI * 2));
            }

            if (entity.method_6123() || entity.method_20232() || entity.method_6128()) {
               yPos++;
               entity.method_36457(0.0F);
            }

            class_308.method_34742();
            if (Configs.PAPERDOLL_INVISIBLE.value) {
               entity.method_5648(false);
            }
            break;
         case FIGURA_GUI:
            xRot = pitch;
            yRot = yaw + bodyY + 180.0F;
            if (!Configs.PREVIEW_HEAD_ROTATION.value) {
               entity.method_36457(0.0F);
               entity.field_6241 = bodyY;
            }

            yPos--;
            class_308.method_24210();
            RenderSystem.setShaderLights(
               (Vector3f)class_156.method_654(new Vector3f(-0.2F, -1.0F, 1.0F), Vector3f::normalize),
               (Vector3f)class_156.method_654(new Vector3f(-0.2F, 0.4F, 0.3F), Vector3f::normalize)
            );
            entity.method_5648(false);
            break;
         default:
            xRot = pitch;
            yRot = yaw + bodyY + 180.0F;
            entity.method_36457(-pitch);
            entity.field_6241 = -yaw + bodyY;
            class_308.method_34742();
      }

      class_4587 pose = gui.method_51448();
      pose.method_22903();
      pose.method_22904(x, y, 250.0);
      pose.method_22905(scale, scale, -scale);
      Avatar avatar = AvatarManager.getAvatar(entity);
      if (RenderUtils.vanillaModelAndScript(avatar) && !avatar.luaRuntime.renderer.getRootRotationAllowed()) {
         yRot = yaw;
      }

      Quaternionf quaternion = class_7833.field_40718.rotationDegrees(180.0F);
      Quaternionf quaternion2 = class_7833.field_40716.rotationDegrees(yRot);
      Quaternionf quaternion3 = class_7833.field_40714.rotationDegrees(xRot);
      quaternion3.mul(quaternion2);
      quaternion.mul(quaternion3);
      pose.method_22907(quaternion);
      quaternion3.conjugate();
      pose.method_46416(offset.x, offset.y, offset.z);
      class_310 minecraft = class_310.method_1551();
      class_898 dispatcher = minecraft.method_1561();
      boolean renderHitboxes = dispatcher.method_3958();
      dispatcher.method_3955(false);
      dispatcher.method_3948(false);
      dispatcher.method_24196(quaternion3);
      paperdoll = true;
      fireRot = -yRot;
      dollScale = scale;
      if (avatar != null) {
         avatar.renderMode = renderMode;
      }

      double finalXPos = xPos;
      double finalYPos = yPos;
      gui.method_64039(multiBufferSource -> dispatcher.method_62424(entity, finalXPos, finalYPos, 0.0, 1.0F, pose, multiBufferSource, 15728880));
      paperdoll = false;
      dispatcher.method_3955(renderHitboxes);
      dispatcher.method_3948(true);
      pose.method_22909();
      class_308.method_24211();
      entity.method_36457(headX);
      entity.field_6241 = headY;
      entity.method_5648(invisible);
   }

   public static void enableBlend() {
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
   }

   private static void prepareTexture(class_2960 texture) {
      enableBlend();
      RenderSystem.setShaderTexture(0, texture);
      RenderSystem.setShader(class_10142.field_53880);
   }

   public static void blit(class_332 gui, int x, int y, int width, int height, class_2960 texture) {
      gui.method_25302(class_1921::method_62277, texture, x, y, 0.0F, 0.0F, width, height, 1, 1, 1, 1);
   }

   public static void renderAnimatedBackground(
      class_332 gui, class_2960 texture, float x, float y, float width, float height, float textureWidth, float textureHeight, double speed, float delta
   ) {
      if (speed != 0.0) {
         double d = (FiguraMod.ticks + delta) * speed;
         x = (float)(x - d % textureWidth);
         y = (float)(y - d % textureHeight);
      }

      width += textureWidth;
      height += textureHeight;
      if (speed < 0.0) {
         x -= textureWidth;
         y -= textureHeight;
      }

      renderBackgroundTexture(gui, texture, x, y, width, height, textureWidth, textureHeight);
   }

   public static void renderBackgroundTexture(
      class_332 gui, class_2960 texture, float x, float y, float width, float height, float textureWidth, float textureHeight
   ) {
      class_4588 vertexConsumer = ((GuiGraphicsAccessor)gui).getBufferSource().getBuffer(class_1921.method_62277(texture));
      float u1 = width / textureWidth;
      float v1 = height / textureHeight;
      quad(vertexConsumer, gui.method_51448().method_23760().method_23761(), x, y, width, height, -999.0F, 0.0F, u1, 0.0F, v1);
      ((GuiGraphicsAccessor)gui).getBufferSource().method_22993();
   }

   public static void fillRounded(class_332 gui, int x, int y, int width, int height, int color) {
      gui.method_25294(x + 1, y, x + width - 1, y + 1, color);
      gui.method_25294(x, y + 1, x + width, y + height - 1, color);
      gui.method_25294(x + 1, y + height - 1, x + width - 1, y + height, color);
   }

   public static void fillOutline(class_332 gui, int x, int y, int width, int height, int color) {
      gui.method_25294(x + 1, y, x + width - 1, y + 1, color);
      gui.method_25294(x, y + 1, x + 1, y + height - 1, color);
      gui.method_25294(x + width - 1, y + 1, x + width, y + height - 1, color);
      gui.method_25294(x + 1, y + height - 1, x + width - 1, y + height, color);
   }

   public static void blitSliced(class_332 gui, int x, int y, int width, int height, class_2960 texture) {
      blitSliced(gui, x, y, width, height, 0.0F, 0.0F, 15, 15, 15, 15, texture);
   }

   public static void blitSliced(
      class_332 gui,
      int x,
      int y,
      int width,
      int height,
      float u,
      float v,
      int regionWidth,
      int regionHeight,
      int textureWidth,
      int textureHeight,
      class_2960 texture
   ) {
      class_4588 vertexConsumer = ((GuiGraphicsAccessor)gui).getBufferSource().getBuffer(class_1921.method_62277(texture));
      Matrix4f pose = gui.method_51448().method_23760().method_23761();
      float rWidthThird = regionWidth / 3.0F;
      float rHeightThird = regionHeight / 3.0F;
      quad(vertexConsumer, pose, x, y, rWidthThird, rHeightThird, u, v, rWidthThird, rHeightThird, textureWidth, textureHeight);
      quad(
         vertexConsumer,
         pose,
         x + rWidthThird,
         y,
         width - rWidthThird * 2.0F,
         rHeightThird,
         u + rWidthThird,
         v,
         rWidthThird,
         rHeightThird,
         textureWidth,
         textureHeight
      );
      quad(
         vertexConsumer,
         pose,
         x + width - rWidthThird,
         y,
         rWidthThird,
         rHeightThird,
         u + rWidthThird * 2.0F,
         v,
         rWidthThird,
         rHeightThird,
         textureWidth,
         textureHeight
      );
      quad(
         vertexConsumer,
         pose,
         x,
         y + rHeightThird,
         rWidthThird,
         height - rHeightThird * 2.0F,
         u,
         v + rHeightThird,
         rWidthThird,
         rHeightThird,
         textureWidth,
         textureHeight
      );
      quad(
         vertexConsumer,
         pose,
         x + rWidthThird,
         y + rHeightThird,
         width - rWidthThird * 2.0F,
         height - rHeightThird * 2.0F,
         u + rWidthThird,
         v + rHeightThird,
         rWidthThird,
         rHeightThird,
         textureWidth,
         textureHeight
      );
      quad(
         vertexConsumer,
         pose,
         x + width - rWidthThird,
         y + rHeightThird,
         rWidthThird,
         height - rHeightThird * 2.0F,
         u + rWidthThird * 2.0F,
         v + rHeightThird,
         rWidthThird,
         rHeightThird,
         textureWidth,
         textureHeight
      );
      quad(
         vertexConsumer,
         pose,
         x,
         y + height - rHeightThird,
         rWidthThird,
         rHeightThird,
         u,
         v + rHeightThird * 2.0F,
         rWidthThird,
         rHeightThird,
         textureWidth,
         textureHeight
      );
      quad(
         vertexConsumer,
         pose,
         x + rWidthThird,
         y + height - rHeightThird,
         width - rWidthThird * 2.0F,
         rHeightThird,
         u + rWidthThird,
         v + rHeightThird * 2.0F,
         rWidthThird,
         rHeightThird,
         textureWidth,
         textureHeight
      );
      quad(
         vertexConsumer,
         pose,
         x + width - rWidthThird,
         y + height - rHeightThird,
         rWidthThird,
         rHeightThird,
         u + rWidthThird * 2.0F,
         v + rHeightThird * 2.0F,
         rWidthThird,
         rHeightThird,
         textureWidth,
         textureHeight
      );
      ((GuiGraphicsAccessor)gui).getBufferSource().method_22993();
   }

   public static void renderHalfTexture(class_332 gui, int x, int y, int width, int height, int textureWidth, class_2960 texture) {
      renderHalfTexture(gui, x, y, width, height, 0.0F, 0.0F, textureWidth, 1, textureWidth, 1, texture);
   }

   public static void renderHalfTexture(
      class_332 gui,
      int x,
      int y,
      int width,
      int height,
      float u,
      float v,
      int regionWidth,
      int regionHeight,
      int textureWidth,
      int textureHeight,
      class_2960 texture
   ) {
      enableBlend();
      int w = width / 2;
      gui.method_25302(class_1921::method_62277, texture, x, y, u, v, w, height, w, regionHeight, textureWidth, textureHeight);
      x += w;
      if (width % 2 == 1) {
         w++;
      }

      gui.method_25302(class_1921::method_62277, texture, x, y, u + regionWidth - w, v, w, height, w, regionHeight, textureWidth, textureHeight);
   }

   public static void renderSprite(class_332 gui, int x, int y, int z, int width, int height, class_1058 sprite) {
      class_4588 vertexConsumer = ((GuiGraphicsAccessor)gui).getBufferSource().getBuffer(class_1921.method_62277(sprite.method_45852()));
      quad(
         vertexConsumer,
         gui.method_51448().method_23760().method_23761(),
         x,
         y,
         width,
         height,
         z,
         sprite.method_4594(),
         sprite.method_4577(),
         sprite.method_4593(),
         sprite.method_4575()
      );
      ((GuiGraphicsAccessor)gui).getBufferSource().method_22993();
   }

   private static void quad(
      class_4588 bufferBuilder,
      Matrix4f pose,
      float x,
      float y,
      float width,
      float height,
      float u,
      float v,
      float regionWidth,
      float regionHeight,
      int textureWidth,
      int textureHeight
   ) {
      float u0 = u / textureWidth;
      float v0 = v / textureHeight;
      float u1 = (u + regionWidth) / textureWidth;
      float v1 = (v + regionHeight) / textureHeight;
      quad(bufferBuilder, pose, x, y, width, height, 0.0F, u0, u1, v0, v1);
   }

   private static void quad(
      class_4588 bufferBuilder, Matrix4f pose, float x, float y, float width, float height, float z, float u0, float u1, float v0, float v1
   ) {
      float x1 = x + width;
      float y1 = y + height;
      bufferBuilder.method_22918(pose, x, y1, z).method_22913(u0, v1).method_39415(-1);
      bufferBuilder.method_22918(pose, x1, y1, z).method_22913(u1, v1).method_39415(-1);
      bufferBuilder.method_22918(pose, x1, y, z).method_22913(u1, v0).method_39415(-1);
      bufferBuilder.method_22918(pose, x, y, z).method_22913(u0, v0).method_39415(-1);
   }

   public static void renderWithoutScissors(class_332 gui, Consumer<class_332> toRun) {
      gui.method_44379(0, 0, 1, 1);
      RenderSystem.disableScissor();
      toRun.accept(gui);
      gui.method_44380();
   }

   public static void highlight(class_332 gui, FiguraWidget widget, class_2561 text) {
      if (class_310.method_1551().field_1755 instanceof AbstractPanelScreen panel) {
         int screenW = panel.field_22789;
         int screenH = panel.field_22790;
         int var16 = widget.method_46426();
         int y = widget.method_46427();
         int width = widget.method_25368();
         int height = widget.method_25364();
         int color = -587202560;
         gui.method_25294(0, 0, var16, y + height, color);
         gui.method_25294(var16 + width, y, screenW, screenH, color);
         gui.method_25294(var16, 0, screenW, y, color);
         gui.method_25294(0, y + height, var16 + width, screenH, color);
         fillOutline(gui, Math.max(var16 - 1, 0), Math.max(y - 1, 0), Math.min(width + 2, screenW), Math.min(height + 2, screenH), -1);
         if (text != null) {
            int bottomDistance = screenH - (y + height);
            int rightDistance = screenW - (var16 + width);
            int verArea = y * screenW - bottomDistance * screenW;
            int horArea = var16 * screenH - rightDistance * screenH;
            FiguraVec4 square = new FiguraVec4();
            if (Math.abs(verArea) > Math.abs(horArea)) {
               if (verArea >= 0) {
                  square.set(0.0, 0.0, screenW, y);
               } else {
                  square.set(0.0, y + height, screenW, bottomDistance);
               }
            } else if (horArea >= 0) {
               square.set(0.0, 0.0, var16, screenH);
            } else {
               square.set(var16 + width, 0.0, rightDistance, screenH);
            }
         }
      }
   }

   public static boolean isMouseOver(int x, int y, int width, int height, double mouseX, double mouseY) {
      return isMouseOver(x, y, width, height, mouseX, mouseY, false);
   }

   public static boolean isMouseOver(int x, int y, int width, int height, double mouseX, double mouseY, boolean force) {
      ContextMenu context = force ? null : getContext();
      return (context == null || !context.isVisible()) && mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
   }

   public static void renderOutlineText(class_332 gui, class_327 textRenderer, class_2561 text, int x, int y, int color, int outline) {
      class_4598 bufferSource = ((GuiGraphicsAccessor)gui).getBufferSource();
      textRenderer.method_37296(text.method_30937(), x, y, color, outline, gui.method_51448().method_23760().method_23761(), bufferSource, 15728880);
      bufferSource.method_22993();
   }

   public static void renderTooltip(class_332 gui, class_2561 tooltip, int mouseX, int mouseY, boolean background) {
      class_310 minecraft = class_310.method_1551();
      int screenX = minecraft.method_22683().method_4486();
      int screenY = minecraft.method_22683().method_4502();
      boolean reduced = Configs.REDUCED_MOTION.value;
      int x = reduced ? 0 : mouseX;
      int y = reduced ? screenY : mouseY - 12;
      class_327 font = minecraft.field_1772;
      List<class_5481> text = TextUtils.wrapTooltip(tooltip, font, x, screenX, 12);
      int height = 9 * text.size();
      x += 12;
      y = Math.min(Math.max(y, 0), screenY - height);
      int width = TextUtils.getWidth(text, font);
      if (x + width > screenX) {
         x = Math.max(x - width - 24, 0);
      }

      if (reduced) {
         x += (screenX - width) / 2;
         if (background) {
            y -= 4;
         }
      }

      gui.method_51448().method_22903();
      gui.method_51448().method_22904(0.0, 0.0, 999.0);
      if (background) {
         blitSliced(gui, x - 4, y - 4, width + 8, height + 8, TOOLTIP);
      }

      for (int i = 0; i < text.size(); i++) {
         class_5481 charSequence = text.get(i);
         gui.method_35720(font, charSequence, x, y + 9 * i, 16777215);
      }

      gui.method_51448().method_22909();
   }

   public static void renderScrollingText(class_332 gui, class_2561 text, int x, int y, int width, int color) {
      class_327 font = class_310.method_1551().field_1772;
      int textWidth = font.method_27525(text);
      if (textWidth <= width) {
         gui.method_27535(font, text, x, y, color);
      } else {
         int textX = x + getTextScrollingOffset(textWidth, width, false);
         gui.method_44379(x, y, x + width, y + 9);
         gui.method_27535(font, text, textX, y, color);
         gui.method_44380();
      }
   }

   public static void renderCenteredScrollingText(class_332 gui, class_2561 text, int x, int y, int width, int height, int color) {
      class_327 font = class_310.method_1551().field_1772;
      int textWidth = font.method_27525(text);
      int textX = x + width / 2;
      int textY = y + height / 2 - 9 / 2;
      if (textWidth <= width) {
         gui.method_27534(font, text, textX, textY, color);
      } else {
         textX += getTextScrollingOffset(textWidth, width, true);
         gui.method_44379(x, y, x + width, y + height);
         gui.method_27534(font, text, textX, textY, color);
         gui.method_44380();
      }
   }

   private static int getTextScrollingOffset(int textWidth, int width, boolean centered) {
      float speed = Configs.TEXT_SCROLL_SPEED.tempValue;
      int scrollLen = textWidth - width;
      int startingOffset = (int)Math.ceil(scrollLen / 2.0);
      int stopDelay = (int)(Configs.TEXT_SCROLL_DELAY.tempValue.intValue() * speed);
      int time = scrollLen + stopDelay;
      int totalTime = time * 2;
      int ticks = (int)(FiguraMod.ticks * speed);
      int currentTime = ticks % time;
      int dir = ticks % totalTime > time - 1 ? 1 : -1;
      int clamp = Math.min(Math.max(currentTime - stopDelay, 0), scrollLen);
      return (startingOffset - clamp) * dir - (centered ? 0 : startingOffset);
   }

   public static Runnable openURL(String url) {
      class_310 minecraft = class_310.method_1551();
      return () -> minecraft.method_1507(new FiguraConfirmScreen.FiguraConfirmLinkScreen(bl -> {
         if (bl) {
            class_156.method_668().method_670(url);
         }
      }, url, minecraft.field_1755));
   }

   public static void renderLoading(class_332 gui, int x, int y) {
      class_2561 text = class_2561.method_43470(Integer.toHexString(Math.abs(FiguraMod.ticks) % 16))
         .method_27696(class_2583.field_24360.method_27704(Badges.FONT));
      class_327 font = class_310.method_1551().field_1772;
      gui.method_51439(font, text, x - font.method_27525(text) / 2, y - 9 / 2, -1, false);
   }

   public static void setContext(ContextMenu context) {
      if (class_310.method_1551().field_1755 instanceof AbstractPanelScreen panelScreen) {
         panelScreen.contextMenu = context;
      }
   }

   public static ContextMenu getContext() {
      return class_310.method_1551().field_1755 instanceof AbstractPanelScreen panelScreen ? panelScreen.contextMenu : null;
   }

   public static void setTooltip(class_2561 text) {
      if (class_310.method_1551().field_1755 instanceof AbstractPanelScreen panelScreen) {
         panelScreen.tooltip = text;
      }
   }

   public static void setTooltip(class_2583 style) {
      if (style != null && style.method_10969() != null) {
         class_2561 text = (class_2561)style.method_10969().method_10891(class_5247.field_24342);
         if (text != null) {
            setTooltip(text);
         }
      }
   }
}
