package org.figuramc.figura.gui.screens;

import java.util.UUID;
import net.minecraft.class_1937;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_437;
import net.minecraft.class_4587;
import net.minecraft.class_5250;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.gui.FiguraToast;
import org.figuramc.figura.gui.widgets.Button;
import org.figuramc.figura.gui.widgets.EntityPreview;
import org.figuramc.figura.gui.widgets.SliderWidget;
import org.figuramc.figura.gui.widgets.SwitchButton;
import org.figuramc.figura.gui.widgets.lists.PermissionsList;
import org.figuramc.figura.gui.widgets.lists.PlayerList;
import org.figuramc.figura.gui.widgets.permissions.AbstractPermPackElement;
import org.figuramc.figura.gui.widgets.permissions.PlayerPermPackElement;
import org.figuramc.figura.permissions.PermissionManager;
import org.figuramc.figura.permissions.PermissionPack;
import org.figuramc.figura.permissions.Permissions;
import org.figuramc.figura.utils.FiguraIdentifier;
import org.figuramc.figura.utils.FiguraText;
import org.figuramc.figura.utils.MathUtils;
import org.figuramc.figura.utils.ui.UIHelper;

public class PermissionsScreen extends AbstractPanelScreen {
   private PlayerList playerList;
   private EntityPreview entityWidget;
   private SliderWidget slider;
   private PermissionsList permissionsList;
   private SwitchButton expandButton;
   private Button reloadAll;
   private Button back;
   private Button resetButton;
   private SwitchButton precisePermissions;
   private float listYPrecise;
   private float expandYPrecise;
   private float resetYPrecise;
   private boolean expanded;
   private PlayerPermPackElement dragged = null;

   public PermissionsScreen(class_437 parentScreen) {
      super(parentScreen, FiguraText.of("gui.panels.title.permissions"));
   }

   @Override
   protected void method_25426() {
      super.method_25426();
      int middle = this.field_22789 / 2;
      int listWidth = Math.min(middle - 6, 208);
      int lineHeight = 9;
      int entitySize = (int)Math.min(this.field_22790 - 95 - lineHeight * 1.5 - (FiguraMod.debugModeEnabled() ? 24 : 0), (double)listWidth);
      int modelSize = 11 * entitySize / 29;
      int entityX = Math.max(middle + (listWidth - entitySize) / 2 + 1, middle + 2);
      this.entityWidget = new EntityPreview(entityX, 28, entitySize, entitySize, modelSize, -15.0F, 30.0F, class_310.method_1551().field_1724, this);
      this.slider = new SliderWidget(
         middle + 2, (int)(this.entityWidget.method_46427() + this.entityWidget.method_25364() + lineHeight * 1.5 + 20.0), listWidth, 11, 1.0, 5, true
      ) {
         @Override
         public void method_48579(class_332 gui, int mouseX, int mouseY, float delta) {
            super.method_48579(gui, mouseX, mouseY, delta);
            PermissionPack selectedPack = PermissionsScreen.this.playerList.selectedEntry.getPack();
            class_5250 text = selectedPack.getCategoryName();
            int x = (int)(this.method_46426() + this.method_25368() / 2.0F - PermissionsScreen.this.field_22793.method_27525(text) * 0.75F);
            int y = this.method_46427() - 4 - 9 * 2;
            class_4587 pose = gui.method_51448();
            pose.method_22903();
            pose.method_46416(x, y, 0.0F);
            pose.method_22905(1.5F, 1.5F, 1.0F);
            UIHelper.renderOutlineText(gui, PermissionsScreen.this.field_22793, text, 0, 0, 16777215, 2105376);
            pose.method_22909();
            class_5250 info = class_2561.method_43470("?").method_27696(class_2583.field_24360.method_27704(UIHelper.UI_FONT));
            int color = 4210752;
            int width = PermissionsScreen.this.field_22793.method_27525(info);
            x = Math.min(
               (int)(x + PermissionsScreen.this.field_22793.method_27525(text) * 1.5F + PermissionsScreen.this.field_22793.method_1727("  ")),
               PermissionsScreen.this.field_22789 - width
            );
            y = (int)(y + 9.0F * 0.25F);
            if (UIHelper.isMouseOver(x, y, width, 9, mouseX, mouseY)) {
               color = 16777215;
               UIHelper.setTooltip(selectedPack.getCategory().info);
            }

            gui.method_27535(PermissionsScreen.this.field_22793, info, x, y, color);
         }
      };
      this.permissionsList = new PermissionsList(middle + 2, this.field_22790, listWidth, this.field_22790 - 54);
      this.method_37063(this.playerList = new PlayerList(middle - listWidth - 2, 28, listWidth, this.field_22790 - 32, this));
      this.method_37063(this.entityWidget);
      this.method_37063(this.slider);
      int bottomButtonsWidth = (listWidth - 24) / 2 - 2;
      this.method_37063(
         this.reloadAll = new Button(middle + 2, this.field_22790 - 24, bottomButtonsWidth, 20, FiguraText.of("gui.permissions.reload_all"), null, bx -> {
            AvatarManager.clearAllAvatars();
            FiguraToast.sendToast(FiguraText.of("toast.reload_all"));
         })
      );
      this.method_37063(
         this.back = new Button(
            middle + 6 + bottomButtonsWidth, this.field_22790 - 24, bottomButtonsWidth, 20, FiguraText.of("gui.done"), null, bx -> this.method_25419()
         )
      );
      this.method_37063(
         this.expandButton = new SwitchButton(
            middle + listWidth - 18,
            this.field_22790 - 24,
            20,
            20,
            0,
            0,
            20,
            new FiguraIdentifier("textures/gui/expand_v.png"),
            60,
            40,
            FiguraText.of("gui.permissions.expand_permissions.tooltip"),
            btn -> {
               this.expanded = this.expandButton.isToggled();
               this.entityWidget.setVisible(!this.expanded);
               this.slider.setVisible(!this.expanded);
               this.slider.setActive(!this.expanded);
               this.reloadAll.setVisible(!this.expanded);
               this.back.setVisible(!this.expanded);
               this.expandButton
                  .setTooltip(
                     this.expanded
                        ? FiguraText.of("gui.permissions.minimize_permissions.tooltip")
                        : FiguraText.of("gui.permissions.expand_permissions.tooltip")
                  );
               this.resetButton.setActive(this.expanded);
            }
         )
      );
      this.method_37063(this.resetButton = new Button(middle + 2, this.field_22790, 60, 20, FiguraText.of("gui.permissions.reset"), null, btn -> {
         PermissionPack pack = this.playerList.selectedEntry.getPack();
         pack.clear();
         this.updatePermissions(pack);
      }));
      this.method_37063(
         this.precisePermissions = new SwitchButton(middle + 66, this.field_22790, listWidth - 88, 20, FiguraText.of("gui.permissions.precise"), false) {
            @Override
            public void method_25306() {
               super.method_25306();
               PermissionsScreen.this.permissionsList.precise = this.isToggled();
               PermissionsScreen.this.permissionsList.updateList(PermissionsScreen.this.playerList.selectedEntry.getPack());
            }
         }
      );
      this.precisePermissions.setUnderline(false);
      this.method_37063(this.permissionsList);
      this.listYPrecise = this.permissionsList.method_46427();
      this.expandYPrecise = this.expandButton.method_46427();
      this.resetYPrecise = this.resetButton.method_46427();
   }

   @Override
   public void method_25394(class_332 gui, int mouseX, int mouseY, float delta) {
      AbstractPermPackElement entity = this.playerList.selectedEntry;
      class_1937 world = class_310.method_1551().field_1687;
      if (world != null && entity instanceof PlayerPermPackElement player) {
         this.entityWidget.setEntity(world.method_18470(UUID.fromString(player.getPack().name)));
      } else {
         this.entityWidget.setEntity(null);
      }

      float lerpDelta = MathUtils.magicDelta(0.6F, delta);
      this.listYPrecise = class_3532.method_16439(lerpDelta, this.listYPrecise, this.expandButton.isToggled() ? 50.0F : this.field_22790 + 1);
      this.permissionsList.method_46419((int)this.listYPrecise);
      this.expandYPrecise = class_3532.method_16439(
         lerpDelta, this.expandYPrecise, this.expandButton.isToggled() ? this.listYPrecise - 22.0F : this.listYPrecise - 24.0F
      );
      this.expandButton.method_46419((int)this.expandYPrecise);
      this.resetYPrecise = class_3532.method_16439(lerpDelta, this.resetYPrecise, this.expandButton.isToggled() ? this.listYPrecise - 22.0F : this.field_22790);
      this.resetButton.method_46419((int)this.resetYPrecise);
      this.precisePermissions.method_46419((int)this.resetYPrecise);
      super.method_25394(gui, mouseX, mouseY, delta);
   }

   @Override
   public void renderOverlays(class_332 gui, int mouseX, int mouseY, float delta) {
      if (this.dragged != null && this.dragged.dragged) {
         this.dragged.renderDragged(gui, mouseX, mouseY, delta);
      }

      super.renderOverlays(gui, mouseX, mouseY, delta);
   }

   public void method_25432() {
      PermissionManager.saveToDisk();
      super.method_25432();
   }

   @Override
   public boolean method_25404(int keyCode, int scanCode, int modifiers) {
      if (keyCode == 256 && this.expandButton.isToggled()) {
         this.expandButton.method_25306();
         return true;
      } else {
         return super.method_25404(keyCode, scanCode, modifiers);
      }
   }

   @Override
   public boolean method_25402(double mouseX, double mouseY, int button) {
      boolean bool = super.method_25402(mouseX, mouseY, button);
      this.dragged = null;
      if (button == 0 && this.playerList.selectedEntry instanceof PlayerPermPackElement element && element.method_25405(mouseX, mouseY)) {
         this.dragged = element;
         element.anchorX = (int)mouseX;
         element.anchorY = (int)mouseY;
         element.initialY = element.method_46427();
      }

      return bool;
   }

   @Override
   public boolean method_25403(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
      if (this.dragged != null) {
         this.dragged.index = this.playerList.getCategoryAt(mouseY);
         this.dragged.dragged = true;
         return true;
      } else {
         return super.method_25403(mouseX, mouseY, button, deltaX, deltaY);
      }
   }

   @Override
   public boolean method_25406(double mouseX, double mouseY, int button) {
      boolean bool = super.method_25406(mouseX, mouseY, button);
      if (this.dragged != null && this.dragged.dragged) {
         PermissionPack pack = this.dragged.getPack();
         Permissions.Category category = Permissions.Category.indexOf(Math.min(this.dragged.index, Permissions.Category.values().length - 1));
         pack.setCategory(PermissionManager.CATEGORIES.get(category));
         this.updatePermissions(pack);
         this.dragged.dragged = false;
         this.dragged = null;
         return bool;
      } else {
         return bool;
      }
   }

   public void updatePermissions(PermissionPack pack) {
      this.slider.setAction(null);
      this.slider.setActive(pack instanceof PermissionPack.PlayerPermissionPack && !this.expanded);
      this.slider.setMax(Permissions.Category.values().length);
      this.slider.setScrollProgress(pack.getCategory().index / (this.slider.getMax() - 1.0));
      this.slider.setAction(scroll -> {
         Permissions.Category category = Permissions.Category.indexOf(((SliderWidget)scroll).getIntValue());
         pack.setCategory(PermissionManager.CATEGORIES.get(category));
         this.permissionsList.updateList(pack);
      });
      this.permissionsList.updateList(pack);
   }
}
