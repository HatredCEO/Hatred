package org.figuramc.figura.gui.screens;

import net.minecraft.class_1309;
import net.minecraft.class_437;
import org.figuramc.figura.gui.widgets.EntityPreview;
import org.figuramc.figura.utils.FiguraText;

public class AvatarScreen extends AbstractPanelScreen {
   private final float scale;
   private final float pitch;
   private final float yaw;
   private final class_1309 entity;

   public AvatarScreen(float scale, float pitch, float yaw, class_1309 entity, class_437 parentScreen) {
      super(parentScreen, FiguraText.of("gui.panels.title.avatar"));
      this.scale = scale;
      this.pitch = pitch;
      this.yaw = yaw;
      this.entity = entity;
   }

   @Override
   public Class<? extends class_437> getSelectedPanel() {
      return (Class<? extends class_437>)this.parentScreen.getClass();
   }

   @Override
   protected void method_25426() {
      super.method_25426();
      this.method_37066(this.panels);
      EntityPreview widget = new EntityPreview(0, 0, this.field_22789, this.field_22790, this.scale, this.pitch, this.yaw, this.entity, this.parentScreen);
      widget.setToggled(true);
      this.method_37063(widget);
   }
}
