package moonward.free.hud.windows.components;

import lombok.Generated;
import moonward.free.screen.clickgui.component.ClickGuiComponent04;
import moonward.free.utils.animations.Animation;

public abstract class WindowComponent01 extends ClickGuiComponent04 {
   public Animation animation;

   @Generated
   public Animation getAnimation() {
      return this.animation;
   }

   @Generated
   public void setAnimation(Animation animation) {
      this.animation = animation;
   }
}
