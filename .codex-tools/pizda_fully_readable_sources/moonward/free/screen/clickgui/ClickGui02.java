package moonward.free.screen.clickgui;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import moonward.free.api.render.builders.RenderBuilder01;
import moonward.free.api.render.renderers.impl.Renderer05;
import moonward.free.modules.api.Module;
import moonward.free.modules.settings.Setting;
import moonward.free.modules.settings.api.Bind;
import moonward.free.modules.settings.impl.BindSetting;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.modules.settings.impl.ColorSetting;
import moonward.free.modules.settings.impl.MultiBooleanSetting;
import moonward.free.modules.settings.impl.SettingGroup;
import moonward.free.modules.settings.impl.SliderSetting;
import moonward.free.screen.clickgui.component.ClickGuiComponent01;
import moonward.free.screen.clickgui.component.ClickGuiComponent02;
import moonward.free.screen.clickgui.component.ClickGuiComponent03;
import moonward.free.screen.clickgui.component.ClickGuiComponent04;
import moonward.free.screen.clickgui.component.ClickGuiComponent06;
import moonward.free.screen.clickgui.component.ClickGuiComponent07;
import moonward.free.screen.clickgui.component.ClickGuiComponent08;
import moonward.free.utils.animations.Easing;
import moonward.free.utils.animations.infinity.InfinityAnimation;
import moonward.free.utils.math.MathUtil02;
import moonward.free.utils.render.RenderUtil01;
import moonward.free.utils.render.RenderUtil02;
import moonward.free.utils.render.RenderUtil05;
import moonward.free.utils.render.fonts.Font01;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;

public class ClickGui02 extends ClickGuiComponent04 {
   public Module module;
   public final ClickGui03 clickGui03;
   public boolean flag;
   public boolean flag2;
   public final ObjectArrayList<ClickGuiComponent04> objectArrayList = new ObjectArrayList();
   public InfinityAnimation infinityAnimation;
   public final InfinityAnimation infinityAnimation2;

   public ClickGui02(Module module, ClickGui03 panel) {
      this.infinityAnimation = new InfinityAnimation(Easing.VALUE_16);
      this.infinityAnimation2 = new InfinityAnimation(Easing.VALUE_16, 200L);
      this.module = module;
      this.clickGui03 = panel;

      for(Setting var4 : module.getSettings()) {
         if (var4 instanceof BooleanSetting var5) {
            this.objectArrayList.add(new ClickGuiComponent02(var5));
         }

         if (var4 instanceof SettingGroup var6) {
            this.objectArrayList.add(new ClickGuiComponent06(var6));
         }

         if (var4 instanceof MultiBooleanSetting var7) {
            this.objectArrayList.add(new ClickGuiComponent07(var7));
         }

         if (var4 instanceof SliderSetting var8) {
            this.objectArrayList.add(new ClickGuiComponent08(var8));
         }

         if (var4 instanceof ColorSetting var9) {
            this.objectArrayList.add(new ClickGuiComponent03(var9));
         }

         if (var4 instanceof BindSetting var10) {
            this.objectArrayList.add(new ClickGuiComponent01(var10));
         }
      }

   }

   public void perform01(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
      this.infinityAnimation.setTimestamp(this.flag ? 1.0 : 0.0, 250L);
      this.infinityAnimation2.perform01(MathUtil02.checkCondition01(this.floatValue, this.floatValue2, this.floatValue3, this.floatValue4, (float)mouseX, (float)mouseY));
      String var5 = "Нема";
      if (this.module.getBind().getIndex() != -1) {
         var5 = this.module.getBind().getIndex();
      }

      float var6 = this.module.getToggleAnimation().getTimestamp();
      float var7 = this.infinityAnimation2.getDoubleValue3();
      long var8 = System.currentTimeMillis();
      float var10 = (float)(var8 % 6000L) / 2000.0F * 6.2831855F;
      int var11 = RenderUtil01.calculateValue15();
      int var12 = RenderUtil01.calculateValue16();
      float var13 = (float)((Math.sin((double)var10 + 3.9269908169872414) + 1.0) * 0.5);
      float var14 = (float)((Math.sin((double)var10 + 5.497787143782138) + 1.0) * 0.5);
      float var15 = (float)((Math.sin((double)var10 + 0.7853981633974483) + 1.0) * 0.5);
      float var16 = (float)((Math.sin((double)var10 + 2.356194490192345) + 1.0) * 0.5);
      int var17 = (int)(20.0F + var7 * 20.0F + var6 * (72.0F + var7 * 24.0F));
      int var18 = RenderUtil01.calculateValue08(RenderUtil01.calculateValue29(var11, var12, var13), var17);
      int var19 = RenderUtil01.calculateValue08(RenderUtil01.calculateValue29(var11, var12, var14), var17);
      int var20 = RenderUtil01.calculateValue08(RenderUtil01.calculateValue29(var11, var12, var15), var17);
      int var21 = RenderUtil01.calculateValue08(RenderUtil01.calculateValue29(var11, var12, var16), var17);
      RenderUtil02.render16(this.floatValue + 1.2F, this.floatValue2 + 1.2F, this.floatValue3 - 2.4F, this.floatValue4 - 2.4F, 4.0F, var18, var19, var20, var21);
      RenderUtil05.getList();
      RenderUtil05.render02((double)this.floatValue, (double)this.floatValue2, (double)(this.floatValue3 - 14.0F), (double)this.floatValue4);
      int var22 = RenderUtil01.calculateValue29(RenderUtil01.calculateValue06(160, 160, 160, 255.0), -1, var6);
      RenderUtil02.render34(Font01.fontRenderer2.getFont(8.0F), this.flag2 ? "[" + var5 + "] " + this.module.getName() : this.module.getName(), this.floatValue + 5.0F, this.floatValue2 + 6.0F, var22);
      RenderUtil05.getInner01();
      RenderUtil05.getList2();
      if (MathUtil02.checkCondition01(this.floatValue, this.floatValue2, this.floatValue3, 17.0F, (float)mouseX, (float)mouseY)) {
         String var23 = this.module.getDescription();
         if (var23 != null && !var23.isEmpty()) {
            this.clickGui03.getClickGui01(var23);
         }
      }

      if (!this.module.getSettings().isEmpty()) {
         float var28 = this.floatValue + this.floatValue3 - 14.0F;
         float var24 = this.floatValue2 + 6.0F;
         MatrixStack var25 = new MatrixStack();
         var25.translate(var28 + 4.0F, var24 + 4.0F, 0.0F);
         var25.translate(-2.0F, -5.0F, 0.0F);
         Matrix4f var26 = var25.peek().getPositionMatrix();
         Renderer05 var27 = (Renderer05)RenderBuilder01.getRenderBuilder05().setMsdf02(Font01.fontRenderer4.font()).setFloatValue(7.5F).setText("...").setFloatValue2(0.05F).setIndex(RenderUtil01.calculateValue08(-1, 255)).createObject01();
         RenderUtil05.render02((double)this.floatValue, (double)this.floatValue2, (double)this.floatValue3, (double)this.floatValue4);
         var27.render(var26, 0.0F, -0.5F, 0.0F);
      }

      float var29 = 0.0F;
      if (this.infinityAnimation.getDoubleValue3() > 0.0F) {
         ObjectListIterator var30 = this.objectArrayList.iterator();

         while(var30.hasNext()) {
            ClickGuiComponent04 var31 = (ClickGuiComponent04)var30.next();
            if (this.flag) {
               if (var31.checkCondition01()) {
                  var31.infinityAnimation.setTimestamp(1.0, 250L);
                  var31.infinityAnimation2.setTimestamp(0.0, 250L);
               } else {
                  var31.infinityAnimation.setTimestamp(0.0, 250L);
                  var31.infinityAnimation2.setTimestamp(1.0, 250L);
               }
            } else {
               var31.infinityAnimation.setTimestamp(0.0, 250L);
            }

            if (var31.checkCondition01() || var31.infinityAnimation.getDoubleValue3() > 0.0F) {
               var31.setFloatValue(this.floatValue - 1.0F);
               var31.setFloatValue2((float)((double)this.floatValue2 + 12.5 + (double)((5.0F + var29) * this.infinityAnimation.getDoubleValue3()) - (double)(var31.infinityAnimation2.getDoubleValue3() * var31.getFloatValue4())));
               var31.setFloatValue3(this.floatValue3);
               RenderUtil05.getList();
               RenderUtil05.render02((double)this.floatValue, (double)this.floatValue2, (double)this.floatValue3, (double)this.floatValue4);
               var31.perform01(matrixStack, mouseX, mouseY, partialTicks);
               RenderUtil05.getInner01();
               RenderUtil05.getList2();
               var29 += var31.getFloatValue4() * (this.infinityAnimation.getDoubleValue3() == 1.0F ? var31.infinityAnimation.getDoubleValue3() : 1.0F);
            }
         }
      }

      super.perform01(matrixStack, mouseX, mouseY, partialTicks);
   }

   public void perform02(double mouseX, double mouseY, int button) {
      if (this.flag) {
         ObjectListIterator var6 = this.objectArrayList.iterator();

         while(var6.hasNext()) {
            ClickGuiComponent04 var7 = (ClickGuiComponent04)var6.next();
            if (var7.infinityAnimation.getDoubleValue3() > 0.9F) {
               var7.perform02(mouseX, mouseY, button);
            }
         }
      }

      if (!this.flag2) {
         if (MathUtil02.checkCondition01(this.floatValue, this.floatValue2, this.floatValue3, 19.0F, (float)mouseX, (float)mouseY) && button == 0) {
            this.module.setEnabled(!this.module.isEnabled());
         }

         if (MathUtil02.checkCondition01(this.floatValue, this.floatValue2, this.floatValue3, 19.0F, (float)mouseX, (float)mouseY) && button == 1 && !this.module.getSettings().isEmpty()) {
            this.flag = !this.flag;
         }
      }

      if (button == 2 && this.flag2) {
         this.flag2 = false;
      } else {
         if (this.flag2) {
            this.module.setBind(new Bind(button, true));
            this.flag2 = false;
         }

         if (MathUtil02.checkCondition01(this.floatValue, this.floatValue2, this.floatValue3, 19.0F, (float)mouseX, (float)mouseY) && button == 2) {
            this.flag2 = true;
         }

         super.perform02(mouseX, mouseY, button);
      }
   }

   public void perform03(double mouseX, double mouseY, int button) {
      if (this.flag) {
         ObjectListIterator var6 = this.objectArrayList.iterator();

         while(var6.hasNext()) {
            ClickGuiComponent04 var7 = (ClickGuiComponent04)var6.next();
            if (var7.infinityAnimation.getDoubleValue3() > 0.9F) {
               var7.perform03(mouseX, mouseY, button);
            }
         }
      }

   }

   public void perform05(int keyCode, int scanCode, int modifiers) {
      if (this.flag) {
         ObjectListIterator var4 = this.objectArrayList.iterator();

         while(var4.hasNext()) {
            ClickGuiComponent04 var5 = (ClickGuiComponent04)var4.next();
            if (var5.infinityAnimation.getDoubleValue3() > 0.9F) {
               var5.perform05(keyCode, scanCode, modifiers);
            }
         }
      }

      if (this.flag2) {
         if (keyCode != 256 && keyCode != 261) {
            this.module.setBind(new Bind(keyCode, false));
         }

         if (keyCode == 261) {
            this.module.setBind(new Bind(-1, false));
         }

         this.flag2 = false;
      }

   }
}
