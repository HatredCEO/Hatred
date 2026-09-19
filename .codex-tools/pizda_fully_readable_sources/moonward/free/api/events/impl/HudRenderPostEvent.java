package moonward.free.api.events.impl;

import lombok.Generated;
import moonward.free.api.events.Event;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

public class HudRenderPostEvent extends Event {
   public DrawContext drawContext;
   public RenderTickCounter renderTickCounter;

   @Generated
   public HudRenderPostEvent(DrawContext context, RenderTickCounter tickCounter) {
      this.drawContext = context;
      this.renderTickCounter = tickCounter;
   }

   @Generated
   public DrawContext getDrawContext() {
      return this.drawContext;
   }

   @Generated
   public RenderTickCounter getRenderTickCounter() {
      return this.renderTickCounter;
   }
}
