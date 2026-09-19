package org.figuramc.figura.gui.widgets.lists;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_4185;
import org.figuramc.figura.config.ConfigType;
import org.figuramc.figura.gui.widgets.AbstractContainerElement;
import org.figuramc.figura.gui.widgets.Button;
import org.figuramc.figura.gui.widgets.IconButton;
import org.figuramc.figura.gui.widgets.ScrollBarWidget;
import org.figuramc.figura.gui.widgets.TextField;
import org.figuramc.figura.lua.api.net.NetworkingAPI;
import org.figuramc.figura.utils.FiguraText;
import org.figuramc.figura.utils.ui.UIHelper;

public class NetworkFilterList extends AbstractList {
   private static final int LIST_ELEMENT_Y_GAP = 4;
   private final ConfigType.NetworkFilterConfig config;
   private final List<NetworkFilterList.NetworkFilterEntry> entries = new ArrayList<>();
   private final Button addEntryButton;
   private final TextField searchTextField;
   private int scroll;
   private int listElementsHeightDifference;

   public NetworkFilterList(int x, int y, int width, int height, ConfigType.NetworkFilterConfig config) {
      super(x, y, width, height);
      this.scrollBar.setVisible(true);
      this.scrollBar.method_53533(height - 56);
      this.scrollBar.method_46419(y + 28);
      this.scrollBar.setAction(this::onScroll);
      this.config = config;
      this.children
         .add(
            this.addEntryButton = new Button(
               x + 4, y + height - 24, width - 8, 20, FiguraText.of("gui.network_filter.list.add_filter_entry"), null, this::onEntryAddClick
            )
         );

      for (NetworkingAPI.Filter filter : config.getFilters()) {
         NetworkFilterList.NetworkFilterEntry entry;
         this.entries.add(entry = new NetworkFilterList.NetworkFilterEntry(this, x, y, width - 8 - this.scrollBar.method_25368(), 20, filter));
         this.children.add(entry);
      }

      this.children.add(this.searchTextField = new TextField(x + 4, y + 4, width - 8, 20, TextField.HintType.SEARCH, this::onSearch));
      this.repositionContents();
      this.updateContentsHeightDiff();
      this.updateScrollBar();
   }

   private void onSearch(String s) {
      if (!s.isBlank() && !s.isEmpty()) {
         this.entries.forEach(e -> e.setVisible(e.getSourceFilter().getSource().contains(s)));
      } else {
         this.entries.forEach(e -> e.setVisible(true));
      }

      this.repositionContents();
      this.updateContentsHeightDiff();
      this.updateScrollBar();
   }

   private void onScroll(ScrollBarWidget scrollBarWidget) {
      this.scroll = (int)(scrollBarWidget.getScrollProgress() * this.listElementsHeightDifference);
      this.repositionContents();
   }

   private void onDelete(NetworkFilterList.NetworkFilterEntry networkFilterEntry) {
      this.entries.remove(networkFilterEntry);
      this.children.remove(networkFilterEntry);
      this.config.getFilters().remove(networkFilterEntry.getSourceFilter());
      this.repositionContents();
      this.updateContentsHeightDiff();
      this.updateScrollBar();
   }

   private void onEntryAddClick(class_4185 button) {
      NetworkFilterList.NetworkFilterEntry entry = new NetworkFilterList.NetworkFilterEntry(
         this, this.method_46426() + 4, this.entries.size() * 24, this.method_25368() - 22, 20
      );
      this.entries.add(entry);
      this.children.add(entry);
      this.config.getFilters().add(entry.getSourceFilter());
      this.repositionContents();
      this.updateContentsHeightDiff();
      this.updateScrollBar();
   }

   @Override
   public void method_25394(class_332 gui, int mouseX, int mouseY, float delta) {
      int x = this.method_46426();
      int y = this.method_46427();
      int width = this.method_25368();
      int height = this.method_25364();
      UIHelper.blitSliced(gui, x, y, width, height, UIHelper.OUTLINE_FILL);
      super.method_25394(gui, mouseX, mouseY, delta);
      this.updateScissors(4, 28, -18, -56);
      this.enableScissors(gui);

      for (NetworkFilterList.NetworkFilterEntry entry : this.contents()) {
         if (entry.isVisible()) {
            entry.method_25394(gui, mouseX, mouseY, delta);
         }
      }

      gui.method_44380();
   }

   @Override
   public void method_25358(int width) {
      super.method_25358(width);
      this.repositionChildren();
   }

   @Override
   public void method_53533(int height) {
      super.method_53533(height);
      this.repositionChildren();
      this.updateContentsHeightDiff();
      this.updateScrollBar();
   }

   @Override
   public void method_46421(int x) {
      super.method_46421(x);
      this.repositionChildren();
   }

   @Override
   public void method_46419(int y) {
      super.method_46419(y);
      this.repositionChildren();
   }

   private void updateScrollBar() {
      if (!this.entries.isEmpty() && this.listElementsHeightDifference > 0) {
         this.scrollBar.setVisible(true);
         this.scrollBar.setScrollProgress(Math.min(1.0, (double)this.scroll / this.listElementsHeightDifference));
         this.scrollBar.setScrollRatio(20.0, this.listElementsHeightDifference);
      } else {
         this.scrollBar.setVisible(false);
      }
   }

   private void repositionChildren() {
      int x = this.method_46426();
      int y = this.method_46427();
      int width = this.method_25368();
      int height = this.method_25364();
      this.scrollBar.method_46421(x + width - 14);
      this.scrollBar.method_46419(y + 28);
      this.scrollBar.method_53533(height - 56);
      this.addEntryButton.method_46421(x + 4);
      this.addEntryButton.method_46419(y + height - 24);
      this.addEntryButton.method_25358(width - 8);
      this.searchTextField.method_46421(x + 4);
      this.searchTextField.method_46419(y + 4);
      this.searchTextField.method_25358(width - 8);
      this.repositionContents();
   }

   private void updateContentsHeightDiff() {
      int listElementsTotalHeight = 0;

      for (NetworkFilterList.NetworkFilterEntry entry : this.entries) {
         if (entry.isVisible()) {
            listElementsTotalHeight += 24;
         }
      }

      if (listElementsTotalHeight > 0) {
         listElementsTotalHeight -= 4;
      }

      this.listElementsHeightDifference = Math.max(0, listElementsTotalHeight - (this.method_25364() - 60));
   }

   private void repositionContents() {
      int x = this.method_46426();
      int y = this.method_46427();
      int width = this.method_25368();
      int yOffset = 28 - this.scroll;

      for (NetworkFilterList.NetworkFilterEntry entry : this.contents()) {
         if (entry.isVisible()) {
            entry.method_46421(x + 4);
            entry.method_46419(y + yOffset);
            entry.method_25358(width - 22);
            yOffset += 24;
         }
      }
   }

   @Override
   public List<NetworkFilterList.NetworkFilterEntry> contents() {
      return this.entries;
   }

   public static class NetworkFilterEntry extends AbstractContainerElement {
      private static final class_2960 deleteButtonLocation = new class_2960("figura", "textures/gui/delete.png");
      private final NetworkingAPI.Filter sourceFilter;
      private final IconButton deleteButton;
      private final TextField filterTextField;
      private final NetworkFilterList parent;

      public NetworkFilterEntry(NetworkFilterList parent, int x, int y, int width, int height) {
         this(parent, x, y, width, height, new NetworkingAPI.Filter("example.com"));
      }

      public NetworkFilterEntry(NetworkFilterList parent, int x, int y, int width, int height, NetworkingAPI.Filter sourceFilter) {
         super(x, y, width, height);
         this.parent = parent;
         this.sourceFilter = sourceFilter;
         this.children.add(this.filterTextField = new TextField(x, y, width - 118, 20, TextField.HintType.IP, this::onSourceChange));
         this.children
            .add(
               this.deleteButton = new IconButton(
                  x + width - 20, y, 20, 20, 0, 0, 24, deleteButtonLocation, 72, 24, FiguraText.of("gui.network_filter.list.delete"), null, this::onDelete
               )
            );
         this.filterTextField.getField().method_1852(sourceFilter.getSource());
      }

      private void onDelete(class_4185 button) {
         this.parent.onDelete(this);
      }

      @Override
      public void method_25394(class_332 gui, int mouseX, int mouseY, float delta) {
         super.method_25394(gui, mouseX, mouseY, delta);
      }

      @Override
      public int method_25364() {
         return 20;
      }

      private void onSourceChange(String s) {
         this.sourceFilter.setSource(s);
      }

      private void repositionChildren() {
         int x = this.method_46426();
         int y = this.method_46427();
         int width = this.method_25368();
         this.filterTextField.method_46421(x);
         this.filterTextField.method_46419(y);
         this.filterTextField.method_25358(width - 118);
         this.deleteButton.method_46421(x + width - 20);
         this.deleteButton.method_46419(y);
      }

      @Override
      public void method_46421(int x) {
         super.method_46421(x);
         this.repositionChildren();
      }

      @Override
      public void method_46419(int y) {
         super.method_46419(y);
         this.repositionChildren();
      }

      @Override
      public void method_25358(int width) {
         super.method_25358(width);
         this.repositionChildren();
      }

      @Override
      public void method_53533(int height) {
         super.method_53533(height);
         this.repositionChildren();
      }

      public NetworkingAPI.Filter getSourceFilter() {
         return this.sourceFilter;
      }
   }
}
