package moonward.free.screen.clickgui;

import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.ArrayList;
import java.util.List;
import lombok.Generated;
import moonward.free.Moonward;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.screen.clickgui.component.ClickGuiComponent04;
import moonward.free.utils.animations.Easing;
import moonward.free.utils.animations.infinity.InfinityAnimation;
import moonward.free.utils.math.MathUtil02;
import moonward.free.utils.render.RenderUtil01;
import moonward.free.utils.render.RenderUtil02;
import moonward.free.utils.render.RenderUtil05;
import moonward.free.utils.render.fonts.Font01;
import moonward.free.utils.render.fonts.FontLoader;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

public class ClickGui03 {
   public float floatValue = 177.0F;
   public float floatValue2 = 177.0F;
   public float floatValue3 = 117.0F;
   public float floatValue4 = 275.0F;
   public final ModuleCategory moduleCategory;
   public List<ClickGui02> list = new ArrayList();
   public InfinityAnimation infinityAnimation;
   public float floatValue5;
   public float floatValue6;
   public final ClickGui01 clickGui01;

   public ClickGui03(ModuleCategory category, ClickGui01 parent) {
      this.infinityAnimation = new InfinityAnimation(Easing.VALUE_22);
      this.moduleCategory = category;
      this.clickGui01 = parent;
      Moonward.instance.moduleManager.getList().stream().filter((m) -> m.getCategory() == this.moduleCategory).forEach((m) -> this.list.add(new ClickGui02(m, this)));
   }

   public void getClickGui01(String desc) {
      if (this.clickGui01 != null) {
         this.clickGui01.setHoveredDescription(desc);
      }

   }

   public void getFloatValue(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
      RenderUtil02.render07(this.floatValue, this.floatValue2, this.floatValue3, this.floatValue4, 6.0F, 20.0F, RenderUtil01.calculateValue06(100, 100, 100, 255.0));
      String var5 = this.moduleCategory.name();
      FontLoader var6 = Font01.fontRenderer2.getFont(13.0F);
      float var7 = var6.font().getMap(var5, var6.size());
      float var8 = this.floatValue + this.floatValue3 / 2.0F - var7 / 2.0F;
      RenderUtil02.render33(var6, var5, var8, this.floatValue2 + 5.0F, RenderUtil01.calculateValue08(-1, 230));
      float var9 = -1.0F;

      for(ClickGui02 var11 : this.list) {
         var11.setFloatValue(this.floatValue + 6.0F);
         var11.setFloatValue2(this.floatValue2 + 24.0F + var9 + this.infinityAnimation.getDoubleValue3());
         var11.setFloatValue3(this.floatValue3 - 12.0F);
         var11.setFloatValue4(20.0F);
         if (var11.infinityAnimation.getDoubleValue3() > 0.0F) {
            float var12 = 0.0F;
            ObjectListIterator var13 = var11.objectArrayList.iterator();

            while(var13.hasNext()) {
               ClickGuiComponent04 var14 = (ClickGuiComponent04)var13.next();
               if (var14.checkCondition01() || var14.infinityAnimation.getDoubleValue3() > 0.0F) {
                  var12 += var14.getFloatValue4() * var14.infinityAnimation.getDoubleValue3();
               }
            }

            var12 *= var11.infinityAnimation.getDoubleValue3();
            var11.setFloatValue4(var11.getFloatValue4() + var12);
         }

         RenderUtil05.getList();
         RenderUtil05.render02((double)this.floatValue, (double)(this.floatValue2 + 22.0F), (double)this.floatValue3, (double)(this.floatValue4 - 26.0F));
         var11.perform01(matrixStack, mouseX, mouseY, partialTicks);
         RenderUtil05.getInner01();
         RenderUtil05.getList2();
         var9 += var11.getFloatValue4();
      }

      this.floatValue6 = Math.max(0.0F, var9 - (this.floatValue4 - 34.0F));
      if (this.floatValue5 < -this.floatValue6) {
         this.floatValue5 = -this.floatValue6;
      }

      this.infinityAnimation.setTimestamp((double)MathHelper.clamp(this.floatValue5, -this.floatValue6, 0.0F), 250L);
   }

   public void getFloatValue(double mouseX, double mouseY, int button) {
      if (MathUtil02.checkCondition01(this.floatValue, this.floatValue2 + 15.0F, this.floatValue3, this.floatValue4 - 20.0F, (float)mouseX, (float)mouseY)) {
         for(ClickGui02 var7 : this.list) {
            var7.perform02(mouseX, mouseY, button);
         }
      }

   }

   public void getList(double mouseX, double mouseY, int button) {
      for(ClickGui02 var7 : this.list) {
         var7.perform03(mouseX, mouseY, button);
      }

   }

   public void getFloatValue(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      if (MathUtil02.checkCondition01(this.floatValue, this.floatValue2, this.floatValue3, this.floatValue4, (float)mouseX, (float)mouseY)) {
         this.floatValue5 = (float)((double)this.floatValue5 + verticalAmount * 10.0);
         this.floatValue5 = Math.min(this.floatValue5, 0.0F);
      }

   }

   public void getList(int keyCode, int scanCode, int modifiers) {
      for(ClickGui02 var5 : this.list) {
         var5.perform05(keyCode, scanCode, modifiers);
      }

   }

   @Generated
   public float getFloatValue() {
      return this.floatValue;
   }

   @Generated
   public float getFloatValue2() {
      return this.floatValue2;
   }

   @Generated
   public float getFloatValue3() {
      return this.floatValue3;
   }

   @Generated
   public float getFloatValue4() {
      return this.floatValue4;
   }

   @Generated
   public ModuleCategory getModuleCategory() {
      return this.moduleCategory;
   }

   @Generated
   public List<ClickGui02> getList() {
      return this.list;
   }

   @Generated
   public InfinityAnimation getInfinityAnimation() {
      return this.infinityAnimation;
   }

   @Generated
   public float getFloatValue5() {
      return this.floatValue5;
   }

   @Generated
   public float getFloatValue6() {
      return this.floatValue6;
   }

   @Generated
   public ClickGui01 getClickGui01() {
      return this.clickGui01;
   }

   @Generated
   public void setFloatValue(float x) {
      this.floatValue = x;
   }

   @Generated
   public void setFloatValue2(float y) {
      this.floatValue2 = y;
   }

   @Generated
   public void setFloatValue3(float width) {
      this.floatValue3 = width;
   }

   @Generated
   public void setFloatValue4(float height) {
      this.floatValue4 = height;
   }

   @Generated
   public void setList(List<ClickGui02> moduleComponents) {
      this.list = moduleComponents;
   }

   @Generated
   public void setInfinityAnimation(InfinityAnimation animation) {
      this.infinityAnimation = animation;
   }

   @Generated
   public void setFloatValue5(float scroll) {
      this.floatValue5 = scroll;
   }

   @Generated
   public void setFloatValue6(float maxScroll) {
      this.floatValue6 = maxScroll;
   }
}
