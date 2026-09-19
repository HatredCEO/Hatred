package org.figuramc.figura.gui.widgets.lists;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Predicate;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_364;
import net.minecraft.class_4587;
import net.minecraft.class_5250;
import net.minecraft.class_5251;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.gui.widgets.FiguraWidget;
import org.figuramc.figura.gui.widgets.SliderWidget;
import org.figuramc.figura.gui.widgets.SwitchButton;
import org.figuramc.figura.gui.widgets.TextField;
import org.figuramc.figura.permissions.PermissionManager;
import org.figuramc.figura.permissions.PermissionPack;
import org.figuramc.figura.permissions.Permissions;
import org.figuramc.figura.utils.ColorUtils;
import org.figuramc.figura.utils.FiguraText;
import org.figuramc.figura.utils.ui.UIHelper;

public class PermissionsList extends AbstractList {
   public boolean precise = false;
   private final Map<class_2561, List<class_364>> permissions = new LinkedHashMap<>();

   public PermissionsList(int x, int y, int width, int height) {
      super(x, y, width, height);
   }

   @Override
   public void method_25394(class_332 gui, int mouseX, int mouseY, float delta) {
      int x = this.method_46426();
      int y = this.method_46427();
      int width = this.method_25368();
      int height = this.method_25364();
      UIHelper.blitSliced(gui, x, y, width, height, UIHelper.OUTLINE_FILL);
      this.enableScissors(gui);
      class_327 font = class_310.method_1551().field_1772;
      int lineHeight = 9;
      int entryHeight = 27 + lineHeight;
      int titleHeight = 16 + lineHeight;
      int size = 0;

      for (List<class_364> value : this.permissions.values()) {
         size += value.size();
      }

      int totalHeight = size * entryHeight;
      boolean titles = this.permissions.size() > 1;
      if (titles) {
         totalHeight += this.permissions.size() * titleHeight;
      }

      this.scrollBar.method_46419(y + 4);
      this.scrollBar.setVisible(totalHeight > height);
      this.scrollBar.setScrollRatio(entryHeight, totalHeight - height);
      int xOffset = this.scrollBar.isVisible() ? 8 : 15;
      int yOffset = this.scrollBar.isVisible() ? (int)(-class_3532.method_16436(this.scrollBar.getScrollProgress(), -16.0, totalHeight - height)) : 16;

      for (Entry<class_2561, List<class_364>> entry : this.permissions.entrySet()) {
         if (titles) {
            gui.method_27534(font, entry.getKey(), x + (width - xOffset) / 2, y + yOffset, 16777215);
            yOffset += titleHeight;
         }

         for (class_364 widget : entry.getValue()) {
            ((FiguraWidget)widget).method_46421(x + xOffset);
            ((FiguraWidget)widget).method_46419(y + yOffset);
            yOffset += entryHeight;
         }
      }

      super.method_25394(gui, mouseX, mouseY, delta);
      gui.method_44380();
   }

   public void updateList(PermissionPack container) {
      for (List<class_364> list : this.permissions.values()) {
         list.forEach(this.children::remove);
      }

      this.permissions.clear();
      this.permissions.put(FiguraText.of(), this.generateWidgets(container, Permissions.DEFAULT, "figura"));

      for (Entry<String, Collection<Permissions>> entry : PermissionManager.CUSTOM_PERMISSIONS.entrySet()) {
         this.permissions.put(class_2561.method_43471(entry.getKey()), this.generateWidgets(container, entry.getValue(), entry.getKey()));
      }
   }

   private List<class_364> generateWidgets(PermissionPack container, Collection<Permissions> coll, String id) {
      List<class_364> list = new ArrayList<>();
      int x = this.method_46426();
      int y = this.method_25368();
      int width = this.method_25368();

      for (Permissions permissions : coll) {
         int lineHeight = 9;
         String text = id + ".permissions.value." + permissions.name.toLowerCase(Locale.US);
         class_364 widget;
         if (!permissions.isToggle) {
            if (!this.precise) {
               widget = new PermissionsList.PermissionSlider(x + 8, y, width - 30, 11 + lineHeight, container, permissions, this, id, text);
            } else {
               widget = new PermissionsList.PermissionField(x + 8, y, width - 30, 11 + lineHeight, container, permissions, this, id, text);
            }
         } else {
            widget = new PermissionsList.PermissionSwitch(x + 8, y, width - 30, 20 + lineHeight, container, permissions, this, id, text);
         }

         list.add(widget);
         this.children.add(widget);
      }

      return list;
   }

   private static class PermissionField extends TextField {
      private static final Predicate<String> validator = s -> {
         try {
            Integer i = Integer.parseInt(s);
            return i >= 0;
         } catch (Exception var2) {
            return false;
         }
      };
      private final PermissionPack container;
      private final Permissions permissions;
      private final PermissionsList parent;
      private final String text;
      private class_2561 value;
      private boolean changed;

      public PermissionField(
         int x, int y, int width, int height, PermissionPack container, Permissions permissions, PermissionsList parent, String id, String text
      ) {
         super(x, y, width, height, null, null);
         this.container = container;
         this.permissions = permissions;
         this.parent = parent;
         this.text = text;
         String val = String.valueOf(container.get(permissions));
         this.value = class_2561.method_43470(val);
         this.changed = container.isChanged(permissions);
         this.getField().method_1852(val);
         this.getField().method_1863(txt -> {
            if (validator.test(txt)) {
               int value = Integer.parseInt(txt);
               container.insert(permissions, value, id);
               this.changed = container.isChanged(permissions);
               this.value = class_2561.method_43470(String.valueOf(value));
            }
         });
      }

      @Override
      public void method_25394(class_332 gui, int mouseX, int mouseY, float delta) {
         class_327 font = class_310.method_1551().field_1772;
         int color = 16777215;
         String text = this.getField().method_1882();
         if (!validator.test(text)) {
            color = 16733525;
         } else if (this.changed) {
            class_5251 textColor = FiguraMod.getAccentColor().method_10973();
            color = textColor == null ? ColorUtils.Colors.AWESOME_BLUE.hex : textColor.method_27716();
         }

         this.setColor(color);
         this.setBorderColour(-16777216 + color);
         super.method_25394(gui, mouseX, mouseY, delta);
         class_5250 name = class_2561.method_43471(this.text);
         if (this.changed) {
            name = class_2561.method_43470("*").method_10862(FiguraMod.getAccentColor()).method_10852(name).method_27693("*");
         }

         int valueX = this.method_46426() + this.method_25368() - font.method_27525(this.value) - 1;
         int x = this.method_46426() + 1;
         int y = this.method_46427() + 1 - 9;
         int width = valueX - this.method_46426() - 2;
         UIHelper.renderScrollingText(gui, name, x, y, width, 16777215);
         gui.method_27535(font, this.value.method_27661().method_10862(FiguraMod.getAccentColor()), valueX, this.method_46427() + 1 - 9, 16777215);
         if (this.parent.isInsideScissors(mouseX, mouseY) && UIHelper.isMouseOver(x, y, width, 9, mouseX, mouseY)) {
            UIHelper.setTooltip(class_2561.method_43471(this.text + ".tooltip"));
         }
      }

      @Override
      public boolean method_25402(double mouseX, double mouseY, int button) {
         if (!this.isEnabled() || !this.method_25405(mouseX, mouseY)) {
            return false;
         } else if (button == 1) {
            this.container.reset(this.permissions);
            this.parent.updateList(this.container);
            this.getField().method_25354(class_310.method_1551().method_1483());
            return true;
         } else {
            return super.method_25402(mouseX, mouseY, button);
         }
      }

      @Override
      public boolean method_25405(double mouseX, double mouseY) {
         return this.parent.isInsideScissors(mouseX, mouseY) && super.method_25405(mouseX, mouseY);
      }
   }

   private static class PermissionSlider extends SliderWidget {
      private static final class_2561 INFINITY = FiguraText.of("permissions.infinity");
      private final PermissionPack container;
      private final Permissions permissions;
      private final PermissionsList parent;
      private final String text;
      private class_2561 value;
      private boolean changed;

      public PermissionSlider(
         int x, int y, int width, int height, PermissionPack container, Permissions permissions, PermissionsList parent, String id, String text
      ) {
         super(
            x,
            y,
            width,
            height,
            class_3532.method_15350(container.get(permissions) / (permissions.max.intValue() + 1.0), 0.0, 1.0),
            permissions.max / permissions.stepSize + 1,
            permissions.showSteps()
         );
         this.container = container;
         this.permissions = permissions;
         this.parent = parent;
         this.text = text;
         this.value = (class_2561)(container.get(permissions) == Integer.MAX_VALUE
            ? INFINITY
            : class_2561.method_43470(String.valueOf(container.get(permissions))));
         this.changed = container.isChanged(permissions);
         this.setAction(
            slider -> {
               int value = this.showSteps
                  ? ((SliderWidget)slider).getIntValue() * permissions.stepSize
                  : (int)((permissions.max.intValue() + 1.0) * slider.getScrollProgress());
               boolean infinity = permissions.checkInfinity(value);
               container.insert(permissions, infinity ? Integer.MAX_VALUE : value, id);
               this.changed = container.isChanged(permissions);
               this.value = (class_2561)(infinity ? INFINITY : class_2561.method_43470(String.valueOf(value)));
            }
         );
      }

      @Override
      public void method_48579(class_332 gui, int mouseX, int mouseY, float delta) {
         class_4587 pose = gui.method_51448();
         class_327 font = class_310.method_1551().field_1772;
         pose.method_22903();
         pose.method_46416(0.0F, 9.0F, 0.0F);
         super.method_48579(gui, mouseX, mouseY, delta);
         pose.method_22909();
         class_5250 name = class_2561.method_43471(this.text);
         if (this.changed) {
            name = class_2561.method_43470("*").method_10862(FiguraMod.getAccentColor()).method_10852(name).method_27693("*");
         }

         int valueX = this.method_46426() + this.method_25368() - font.method_27525(this.value) - 1;
         int x = this.method_46426() + 1;
         int y = this.method_46427() + 1;
         int width = valueX - this.method_46426() - 2;
         UIHelper.renderScrollingText(gui, name, x, y, width, 16777215);
         gui.method_27535(font, this.value.method_27661().method_10862(FiguraMod.getAccentColor()), valueX, this.method_46427() + 1, 16777215);
         if (this.parent.isInsideScissors(mouseX, mouseY) && UIHelper.isMouseOver(x, y, width, 9, mouseX, mouseY)) {
            UIHelper.setTooltip(class_2561.method_43471(this.text + ".tooltip"));
         }
      }

      @Override
      public boolean method_25402(double mouseX, double mouseY, int button) {
         if (!this.method_37303() || !this.method_25367() || !this.method_25405(mouseX, mouseY)) {
            return false;
         } else if (button == 1) {
            this.container.reset(this.permissions);
            this.parent.updateList(this.container);
            this.method_25354(class_310.method_1551().method_1483());
            return true;
         } else {
            return super.method_25402(mouseX, mouseY, button);
         }
      }

      @Override
      public boolean method_25405(double mouseX, double mouseY) {
         return this.parent.isInsideScissors(mouseX, mouseY) && super.method_25405(mouseX, mouseY);
      }
   }

   private static class PermissionSwitch extends SwitchButton {
      private final PermissionPack container;
      private final Permissions permissions;
      private final PermissionsList parent;
      private final String id;
      private final String text;
      private class_2561 value;
      private boolean changed;

      public PermissionSwitch(
         int x, int y, int width, int height, PermissionPack container, Permissions permissions, PermissionsList parent, String id, String text
      ) {
         super(x, y, width, height, class_2561.method_43471(text), permissions.asBoolean(container.get(permissions)));
         this.container = container;
         this.permissions = permissions;
         this.parent = parent;
         this.id = id;
         this.text = text;
         this.changed = container.isChanged(permissions);
         this.value = FiguraText.of("permissions." + (this.toggled ? "enabled" : "disabled"));
      }

      @Override
      public void method_25306() {
         boolean value = !this.isToggled();
         this.container.insert(this.permissions, value ? 1 : 0, this.id);
         this.changed = this.container.isChanged(this.permissions);
         this.value = FiguraText.of("permissions." + (value ? "enabled" : "disabled"));
         super.method_25306();
      }

      @Override
      public void method_48579(class_332 gui, int mouseX, int mouseY, float delta) {
         super.method_48579(gui, mouseX, mouseY, delta);
         if (this.parent.isInsideScissors(mouseX, mouseY)
            && UIHelper.isMouseOver(this.method_46426() + 1, this.method_46427() + 1, this.method_25368() - 2, 9, mouseX, mouseY)) {
            UIHelper.setTooltip(class_2561.method_43471(this.text + ".tooltip"));
         }
      }

      @Override
      protected void renderDefaultTexture(class_332 gui, float delta) {
         class_4587 pose = gui.method_51448();
         class_327 font = class_310.method_1551().field_1772;
         pose.method_22903();
         pose.method_46416(0.0F, 9.0F, 0.0F);
         super.renderDefaultTexture(gui, delta);
         pose.method_22909();
      }

      @Override
      protected void renderText(class_332 gui, float delta) {
         class_327 font = class_310.method_1551().field_1772;
         class_5250 name = this.method_25369().method_27661();
         if (this.changed) {
            name = class_2561.method_43470("*").method_10862(FiguraMod.getAccentColor()).method_10852(name).method_27693("*");
         }

         int valueX = this.method_46426() + this.method_25368() - font.method_27525(this.value) - 1;
         int valueY = this.method_46427() + 9 + 11 - 9 / 2;
         UIHelper.renderScrollingText(gui, name, this.method_46426() + 1, this.method_46427() + 1, this.method_25368() - 2, 16777215);
         gui.method_27535(font, this.value.method_27661().method_10862(FiguraMod.getAccentColor()), valueX, valueY, 16777215);
      }

      @Override
      public boolean method_25402(double mouseX, double mouseY, int button) {
         if (!this.method_37303() || !this.method_25367() || !this.method_25405(mouseX, mouseY)) {
            return false;
         } else if (button == 1) {
            this.container.reset(this.permissions);
            this.parent.updateList(this.container);
            this.method_25354(class_310.method_1551().method_1483());
            return true;
         } else {
            return super.method_25402(mouseX, mouseY, button);
         }
      }

      @Override
      public boolean method_25405(double mouseX, double mouseY) {
         return this.parent.isInsideScissors(mouseX, mouseY) && super.method_25405(mouseX, mouseY);
      }
   }
}
