package org.figuramc.figura.entries;

import net.minecraft.class_437;
import org.figuramc.figura.gui.widgets.PanelSelectorWidget;

public interface FiguraScreen {
   class_437 getScreen(class_437 var1);

   default PanelSelectorWidget.PanelIcon getPanelIcon() {
      return PanelSelectorWidget.PanelIcon.OTHER;
   }
}
