package moonward.free.screen.clickgui;

import moonward.free.Moonward;
import moonward.free.managers.theme.Theme;
import moonward.free.modules.impl.render.HUD;
import moonward.free.modules.settings.impl.ModeSetting;
import moonward.free.utils.math.MathUtil02;
import moonward.free.utils.render.RenderUtil01;
import moonward.free.utils.render.RenderUtil02;
import net.minecraft.client.util.math.MatrixStack;

public class ClickGui04 {
   public static final float floatValue = 18.0F;
   public static final float floatValue2 = 5.0F;
   public static final float floatValue3 = 2.5F;
   public static final float floatValue4 = 14.0F;
   public static final float floatValue5 = 10.0F;
   public static final float floatValue6 = 2.0F;
   public final ModeSetting modeSetting;
   public float floatValue7;
   public float floatValue8;
   public float floatValue9;
   public float floatValue10;
   public int index;
   public float floatValue11;
   public float floatValue12;

   public ClickGui04(ModeSetting setting) {
      this.modeSetting = setting;
      this.getModeSetting();
   }

   public void getModeSetting() {
      if (this.modeSetting != null && this.modeSetting.values != null && this.modeSetting.values.length != 0) {
         this.index = Math.min(8, this.modeSetting.values.length);
         int var1 = (int)Math.ceil((double)((float)this.modeSetting.values.length / (float)this.index));
         this.floatValue11 = (float)this.index * 18.0F + (float)Math.max(0, this.index - 1) * 5.0F;
         this.floatValue12 = (float)var1 * 18.0F + (float)Math.max(0, var1 - 1) * 5.0F;
         this.floatValue9 = Math.max(250.0F, this.floatValue11 + 28.0F);
         this.floatValue10 = this.floatValue12 + 20.0F + 10.0F;
      } else {
         this.floatValue9 = 0.0F;
         this.floatValue10 = 0.0F;
         this.index = 0;
         this.floatValue11 = 0.0F;
         this.floatValue12 = 0.0F;
      }
   }

   public void getModeSetting(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
      if (this.modeSetting != null && this.modeSetting.values != null && this.modeSetting.values.length != 0) {
         this.getModeSetting();
         RenderUtil02.render07(this.floatValue7 + 30.0F, this.floatValue8 + 5.0F, this.floatValue9 - 60.0F, this.floatValue10 - 20.0F, 8.0F, 20.0F, RenderUtil01.calculateValue06(125, 125, 125, 255.0));
         float var5 = this.floatValue7 + (this.floatValue9 - this.floatValue11) / 2.0F;
         float var6 = this.floatValue8 + 10.0F;

         for(int var7 = 0; var7 < this.modeSetting.values.length; ++var7) {
            Theme var8 = this.modeSetting.values[var7];
            int var9 = var7 / this.index;
            int var10 = var7 % this.index;
            float var11 = var5 + (float)var10 * 23.0F;
            float var12 = var6 + (float)var9 * 23.0F;
            int var13 = RenderUtil01.calculateValue06(30, 30, 38, 240.0);
            RenderUtil02.render10(var11, var12, 18.0F, 18.0F, 4.0F, 1.5F, var13);
            RenderUtil02.render11(var11 + 2.5F, var12 + 2.5F, 13.0F, 13.0F, 3.0F, 1.5F, RenderUtil01.calculateValue08(var8.index, 255), RenderUtil01.calculateValue08(var8.index2, 255), RenderUtil01.calculateValue08(var8.index, 255), RenderUtil01.calculateValue08(var8.index2, 255));
            boolean var14 = this.modeSetting.getTheme() == var8;
            var8.infinityAnimation2.setTimestamp(var14 ? 1.0 : 0.0, 250L);
            float var15 = var8.infinityAnimation2.getDoubleValue3();
            if (var15 > 0.01F) {
               float var16 = 4.5F + var15 * 2.5F;
               float var17 = var11 + (18.0F - var16) / 2.0F;
               float var18 = var12 + (18.0F - var16) / 2.0F;
               int var19 = RenderUtil01.calculateValue08(-1, (int)(230.0F * var15));
               RenderUtil02.render10(var17, var18, var16, var16, var16 / 2.0F, 1.2F, var19);
            }
         }

      }
   }

   public void getModeSetting(double mouseX, double mouseY, int button) {
      if (button == 0 && this.modeSetting != null && this.modeSetting.values != null && this.modeSetting.values.length != 0) {
         this.getModeSetting();
         float var6 = this.floatValue7 + (this.floatValue9 - this.floatValue11) / 2.0F;
         float var7 = this.floatValue8 + 10.0F;

         for(int var8 = 0; var8 < this.modeSetting.values.length; ++var8) {
            Theme var9 = this.modeSetting.values[var8];
            int var10 = var8 / this.index;
            int var11 = var8 % this.index;
            float var12 = var6 + (float)var11 * 23.0F;
            float var13 = var7 + (float)var10 * 23.0F;
            if (MathUtil02.checkCondition01(var12 - 2.0F, var13 - 2.0F, 22.0F, 22.0F, (float)mouseX, (float)mouseY)) {
               if (this.modeSetting.getTheme() != var9) {
                  var9.infinityAnimation.setDoubleValue3(0.0);
                  this.modeSetting.getTheme(var9);
               }

               return;
            }
         }

      }
   }

   public void setFloatValue7(float x, float y) {
      this.floatValue7 = x;
      this.floatValue8 = y;
   }

   public float getFloatValue9() {
      return this.floatValue9;
   }

   public float getFloatValue10() {
      return this.floatValue10;
   }

   public static ClickGui04 createClickGui0401() {
      HUD var0 = (HUD)Moonward.instance.moduleManager.getList(HUD.class);
      return var0 == null ? null : new ClickGui04(var0.modeSetting);
   }
}
