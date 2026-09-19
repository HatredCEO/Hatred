package org.figuramc.figura.gui.widgets;

import java.util.Objects;
import net.minecraft.class_10415;
import net.minecraft.class_1144;
import net.minecraft.class_2561;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_6381;
import net.minecraft.class_6382;
import org.figuramc.figura.utils.ClickableTextHelper;
import org.figuramc.figura.utils.ui.UIHelper;

public class BackendMotdWidget extends class_10415 {
   private final class_327 font;
   private final ClickableTextHelper textHelper;
   private int maxWidth;
   private boolean mouseDown = false;

   public BackendMotdWidget(int i, int j, int k, int l, class_2561 text, class_327 font) {
      super(i, j, k, l, text);
      this.font = font;
      this.textHelper = new ClickableTextHelper();
      this.maxWidth = this.method_25368() - this.method_65512();
   }

   public void method_25355(class_2561 message) {
      super.method_25355(message);
      this.textHelper.setMessage(message);
   }

   public void method_25358(int value) {
      super.method_25358(value);
      int prevWidth = this.maxWidth;
      this.maxWidth = this.method_25368() - this.method_65512();
      if (this.maxWidth != prevWidth) {
         this.textHelper.markDirty();
      }
   }

   protected int method_44391() {
      Objects.requireNonNull(this.font);
      return this.textHelper.lineCount() * 9;
   }

   protected double method_44393() {
      Objects.requireNonNull(this.font);
      return 9.0;
   }

   protected void method_65511(class_332 graphics, int x, int y, int width, int height) {
      UIHelper.blitSliced(
         graphics,
         this.method_46426() - this.method_65509(),
         this.method_46427() - this.method_65509(),
         this.method_25368() + this.method_65512(),
         this.method_25364() + this.method_65512(),
         UIHelper.OUTLINE_FILL
      );
   }

   protected void method_44386(class_332 graphics) {
      UIHelper.blitSliced(
         graphics,
         this.method_46426() - this.method_65509(),
         this.method_46427() - this.method_65509(),
         this.method_25368() + this.method_65512(),
         this.method_25364() + this.method_65512(),
         UIHelper.OUTLINE_FILL
      );
   }

   public void method_48579(class_332 graphics, int mouseX, int mouseY, float delta) {
      if (this.field_22764) {
         if (!this.method_44392()) {
            this.method_44386(graphics);
            this.method_44389(graphics, mouseX, mouseY, delta);
         } else {
            super.method_48579(graphics, mouseX, mouseY, delta);
         }
      }
   }

   protected void method_44389(class_332 graphics, int mouseX, int mouseY, float delta) {
      int xx = this.method_46426() + this.method_65509();
      int yy = this.method_46427() + this.method_65509();
      int scroll = (int)this.method_44387();
      this.textHelper.update(this.font, this.maxWidth);
      this.textHelper
         .visit(
            (text, style, x, y, textWidth, textHeight) -> graphics.method_27535(
               this.font, class_2561.method_43470(text).method_10862(style), xx + x, yy + y, -1
            )
         );
      if (this.withinContentAreaPoint(mouseX, mouseY)) {
         class_2561 tooltip = this.textHelper.getHoverTooltip(xx, yy, mouseX, mouseY + scroll);
         if (tooltip != null) {
            UIHelper.setTooltip(tooltip);
         }

         if (this.mouseDown) {
            String link = this.textHelper.getClickLink(xx, yy, mouseX, mouseY + scroll);
            if (link != null) {
               UIHelper.openURL(link).run();
            }

            this.mouseDown = false;
         }
      }
   }

   public void method_25354(class_1144 soundManager) {
   }

   public boolean method_25402(double mouseX, double mouseY, int button) {
      this.mouseDown = super.method_25402(mouseX, mouseY, button);
      return this.mouseDown;
   }

   protected void method_47399(class_6382 builder) {
      builder.method_37034(class_6381.field_33788, this.method_25369());
   }

   public void method_53533(int height) {
      this.field_22759 = height;
   }

   public boolean shouldRender() {
      return this.getScrollBarHeight() > 0 && this.field_22759 >= 48;
   }

   private int getScrollBarHeight() {
      return class_3532.method_15340((int)((float)(this.field_22759 * this.field_22759) / this.method_44395()), 32, this.field_22759);
   }

   protected boolean withinContentAreaPoint(double d, double e) {
      return d >= this.method_46426() && d < this.method_46426() + this.field_22758 && e >= this.method_46427() && e < this.method_46427() + this.field_22759;
   }
}
