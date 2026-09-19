package moonward.free.api.mixins;

import moonward.free.Moonward;
import moonward.free.utils.animations.Animation;
import moonward.free.utils.animations.Easing;
import moonward.free.utils.render.RenderUtil01;
import moonward.free.utils.render.RenderUtil02;
import moonward.free.utils.render.fonts.Font01;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({PressableWidget.class})
public abstract class PressableWidgetMixin extends ClickableWidget {
   @Unique
   private final Animation animation;

   public PressableWidgetMixin(int x, int y, int width, int height, Text message) {
      super(x, y, width, height, message);
      this.animation = new Animation(300L, 1.0, false, Easing.VALUE_33);
   }

   @Inject(
      method = {"renderWidget"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void renderWidget(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      if (!Moonward.instance.panic) {
         ci.cancel();
         this.animation.getFlag(this.isHovered());
         RenderUtil02.render09((float)this.getX(), (float)this.getY(), (float)this.getWidth(), (float)this.getHeight(), 1.5F, RenderUtil01.calculateValue06(0, 0, 0, this.active ? 150.0 : 0.0), 255);
         if (this.active) {
            RenderUtil02.render01((float)this.getX() + ((float)this.getWidth() - (float)this.getWidth() * this.animation.getTimestamp()) / 2.0F, (float)this.getY() + ((float)this.getHeight() - (float)this.getHeight() * this.animation.getTimestamp()) / 2.0F, (float)this.getWidth() * this.animation.getTimestamp(), (float)this.getHeight() * this.animation.getTimestamp(), 1.5F, RenderUtil01.calculateValue13(MathHelper.clamp((int)(200.0F * this.animation.getTimestamp()), 0, 255)));
         }

         if (!(Font01.fontRenderer3.getWidth(this.getMessage().getString(), 8.0F) > (float)this.getWidth()) && !this.getMessage().getString().isEmpty()) {
            RenderUtil02.render33(Font01.fontRenderer3.getFont(8.0F), this.getMessage().getString(), (float)this.getX() - Font01.fontRenderer3.getWidth(this.getMessage().getString(), 8.0F) / 2.0F + (float)this.getWidth() / 2.0F, (float)this.getY() + 5.0F, -1);
         }

      }
   }
}
