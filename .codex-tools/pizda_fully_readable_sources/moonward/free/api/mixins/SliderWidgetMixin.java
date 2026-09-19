package moonward.free.api.mixins;

import moonward.free.Moonward;
import moonward.free.utils.render.RenderUtil01;
import moonward.free.utils.render.RenderUtil02;
import moonward.free.utils.render.fonts.Font01;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({SliderWidget.class})
public abstract class SliderWidgetMixin extends ClickableWidget {
   @Shadow
   protected double value;

   public SliderWidgetMixin(int x, int y, int width, int height, Text message) {
      super(x, y, width, height, message);
   }

   @Inject(
      method = {"renderWidget"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void renderWidget(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      if (!Moonward.instance.panic) {
         ci.cancel();
         RenderUtil02.render09((float)this.getX(), (float)this.getY(), (float)this.getWidth(), (float)this.getHeight(), 1.5F, RenderUtil01.calculateValue06(0, 0, 0, this.active ? 150.0 : 0.0), 255);
         RenderUtil02.render09((float)((double)this.getX() + this.value * (double)(this.getWidth() - 8)), (float)this.getY(), 8.0F, (float)this.getHeight(), 1.5F, RenderUtil01.calculateValue06(0, 0, 0, this.active ? 175.0 : 0.0), 255);
         if (!this.getMessage().getString().isEmpty()) {
            RenderUtil02.render33(Font01.fontRenderer3.getFont(8.0F), this.getMessage().getString(), (float)this.getX() - Font01.fontRenderer3.getWidth(this.getMessage().getString(), 8.0F) / 2.0F + (float)this.getWidth() / 2.0F, (float)this.getY() + 5.0F, -1);
         }

      }
   }
}
