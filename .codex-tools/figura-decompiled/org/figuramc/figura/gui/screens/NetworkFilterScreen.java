package org.figuramc.figura.gui.screens;

import net.minecraft.class_332;
import net.minecraft.class_437;
import org.figuramc.figura.config.ConfigManager;
import org.figuramc.figura.config.ConfigType;
import org.figuramc.figura.config.Configs;
import org.figuramc.figura.gui.widgets.Label;
import org.figuramc.figura.gui.widgets.lists.NetworkFilterList;
import org.figuramc.figura.utils.FiguraText;
import org.figuramc.figura.utils.TextUtils;

public class NetworkFilterScreen extends AbstractPanelScreen {
   private final ConfigType.NetworkFilterConfig config = Configs.NETWORK_FILTER;
   private final Label titleLabel = new Label(this.method_25440(), 0, 0, TextUtils.Alignment.CENTER);
   private NetworkFilterList networkFilterList;

   public NetworkFilterScreen(class_437 parentScreen) {
      super(parentScreen, FiguraText.of("gui.network_filter"));
   }

   @Override
   protected void method_25426() {
      this.titleLabel.method_46421(this.field_22789 / 2);
      this.titleLabel.method_46419(8 + this.titleLabel.method_25364() / 2);
      int listWidth = Math.min(420, this.field_22789 - 8);
      this.method_37063(
         this.networkFilterList = new NetworkFilterList(
            (this.field_22789 - listWidth) / 2,
            this.titleLabel.method_46427() + this.titleLabel.method_25364() / 2 + 8,
            listWidth,
            this.field_22790 - (this.titleLabel.method_46427() + this.titleLabel.method_25364() / 2 + 16),
            this.config
         )
      );
      this.method_37060(this.titleLabel);
   }

   @Override
   public void method_25394(class_332 gui, int mouseX, int mouseY, float delta) {
      super.method_25394(gui, mouseX, mouseY, delta);
   }

   protected void method_48640() {
      this.titleLabel.method_46421(this.field_22789 / 2);
      this.titleLabel.method_46419(8 + this.titleLabel.method_25364() / 2);
      int listWidth = Math.min(420, this.field_22789 - 8);
      this.networkFilterList.method_46421((this.field_22789 - listWidth) / 2);
      this.networkFilterList.method_46419(this.titleLabel.method_46427() + this.titleLabel.method_25364() / 2 + 8);
      this.networkFilterList.method_25358(listWidth);
      this.networkFilterList.method_53533(this.field_22790 - (this.titleLabel.method_46427() + this.titleLabel.method_25364() / 2 + 16));
   }

   public void method_25432() {
      ConfigManager.applyConfig();
      ConfigManager.saveConfig();
   }
}
