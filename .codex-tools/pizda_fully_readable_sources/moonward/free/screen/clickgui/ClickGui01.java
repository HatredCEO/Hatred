package moonward.free.screen.clickgui;

import java.util.ArrayList;
import java.util.List;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.utils.MinecraftAccess;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class ClickGui01 extends Screen implements MinecraftAccess {
   public String text = null;
   public List<ClickGui03> list = new ArrayList();
   public final ClickGui04 clickGui04 = ClickGui04.createClickGui0401();

   public void setHoveredDescription(String desc) {
      this.text = desc;
   }

   public ClickGui01() {
      super(Text.of("Frame"));

      for(ModuleCategory var4 : ModuleCategory.values()) {
         if (!var4.name().equals("Hud")) {
            this.list.add(new ClickGui03(var4, this));
         }
      }

   }

   public void render(DrawContext context, int mouseX, int mouseY, float delta) {
      for(ClickGui03 var6 : this.list) {
         var6.setFloatValue((float)(client.getWindow().getScaledWidth() / 2 + var6.moduleCategory.ordinal() * 118) - 300.0F);
         var6.setFloatValue2((float)(client.getWindow().getScaledHeight() / 2) - 130.5F);
         var6.getFloatValue(context.getMatrices(), mouseX, mouseY, delta);
      }

      if (this.clickGui04 != null) {
         float var7 = (float)(client.getWindow().getScaledHeight() / 2) + 150.0F;
         this.clickGui04.setFloatValue7(((float)client.getWindow().getScaledWidth() - this.clickGui04.getFloatValue9()) / 2.0F, var7);
         this.clickGui04.getModeSetting(context.getMatrices(), mouseX, mouseY, delta);
         this.clickGui04.setFloatValue7(((float)client.getWindow().getScaledWidth() - this.clickGui04.getFloatValue9()) / 2.0F, var7);
      }

   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      for(ClickGui03 var7 : this.list) {
         var7.getFloatValue(mouseX, mouseY, button);
      }

      if (this.clickGui04 != null) {
         this.clickGui04.getModeSetting(mouseX, mouseY, button);
      }

      return super.mouseClicked(mouseX, mouseY, button);
   }

   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      for(ClickGui03 var7 : this.list) {
         var7.getList(mouseX, mouseY, button);
      }

      return super.mouseReleased(mouseX, mouseY, button);
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      for(ClickGui03 var10 : this.list) {
         var10.getFloatValue(mouseX, mouseY, horizontalAmount, verticalAmount);
      }

      return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      for(ClickGui03 var5 : this.list) {
         var5.getList(keyCode, scanCode, modifiers);
      }

      return super.keyPressed(keyCode, scanCode, modifiers);
   }

   public boolean shouldPause() {
      return false;
   }
}
