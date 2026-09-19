package org.figuramc.figura.gui.widgets;

import net.minecraft.class_124;
import net.minecraft.class_1921;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_4185.class_4241;
import org.figuramc.figura.utils.FiguraIdentifier;
import org.figuramc.figura.utils.FiguraText;
import org.figuramc.figura.utils.ui.UIHelper;

public class SwitchButton extends Button {
   public static final class_2960 SWITCH_TEXTURE = new FiguraIdentifier("textures/gui/switch.png");
   public static final class_2561 ON = FiguraText.of("gui.on");
   public static final class_2561 OFF = FiguraText.of("gui.off");
   protected boolean toggled = false;
   private boolean defaultTexture = false;
   private boolean underline = true;
   private float headPos = 0.0F;

   public SwitchButton(int x, int y, int width, int height, class_2561 text, class_2561 tooltip, class_4241 pressAction) {
      super(x, y, width, height, text, tooltip, pressAction);
   }

   public SwitchButton(
      int x,
      int y,
      int width,
      int height,
      int u,
      int v,
      int interactionOffset,
      class_2960 texture,
      int textureWidth,
      int textureHeight,
      class_2561 tooltip,
      class_4241 pressAction
   ) {
      super(x, y, width, height, u, v, interactionOffset, texture, textureWidth, textureHeight, tooltip, pressAction);
   }

   public SwitchButton(int x, int y, int width, int height, class_2561 text, boolean toggled) {
      super(x, y, width, height, text, null, button -> {});
      this.toggled = toggled;
      this.headPos = toggled ? 20.0F : 0.0F;
      this.defaultTexture = true;
   }

   public void method_25306() {
      this.toggled = !this.toggled;
      super.method_25306();
   }

   @Override
   protected void renderText(class_332 gui, float delta) {
      class_2561 text = (class_2561)(this.toggled && this.underline
         ? this.method_25369().method_27661().method_27692(class_124.field_1073)
         : this.method_25369());
      int x = this.method_46426() + 1;
      int width = this.method_25368() - 2;
      if (this.defaultTexture) {
         x += 31;
         width -= 31;
      }

      UIHelper.renderCenteredScrollingText(gui, text, x, this.method_46427(), width, this.method_25364(), this.getTextColor());
   }

   @Override
   protected void renderDefaultTexture(class_332 gui, float delta) {
      if (!this.defaultTexture) {
         super.renderDefaultTexture(gui, delta);
      } else {
         UIHelper.enableBlend();
         int x = this.method_46426();
         int y = this.method_46427();
         gui.method_25302(
            class_1921::method_62277,
            SWITCH_TEXTURE,
            x + 5,
            y + 5,
            10.0F,
            (this.toggled ? 20.0F : 0.0F) + (this.method_25367() ? 10.0F : 0.0F),
            20,
            10,
            20,
            10,
            30,
            40
         );
         this.headPos = (float)class_3532.method_16436(1.0 - Math.pow(0.2F, delta), this.headPos, this.toggled ? 20.0 : 0.0);
         gui.method_25302(
            class_1921::method_62277, SWITCH_TEXTURE, Math.round(x + this.headPos), y, 0.0F, this.method_25367() ? 20.0F : 0.0F, 10, 20, 10, 20, 30, 40
         );
      }
   }

   @Override
   protected int getV() {
      return this.isToggled() ? 1 : super.getV();
   }

   public boolean isToggled() {
      return this.toggled;
   }

   public void setToggled(boolean toggled) {
      this.toggled = toggled;
   }

   public void setUnderline(boolean underline) {
      this.underline = underline;
   }
}
