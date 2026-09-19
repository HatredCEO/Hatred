package org.figuramc.figura.gui.widgets.lists;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import net.minecraft.class_156;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_364;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.avatar.local.LocalAvatarFetcher;
import org.figuramc.figura.gui.screens.AbstractPanelScreen;
import org.figuramc.figura.gui.screens.AvatarWizardScreen;
import org.figuramc.figura.gui.widgets.Button;
import org.figuramc.figura.gui.widgets.SearchBar;
import org.figuramc.figura.gui.widgets.avatar.AbstractAvatarWidget;
import org.figuramc.figura.gui.widgets.avatar.AvatarFolderWidget;
import org.figuramc.figura.gui.widgets.avatar.AvatarWidget;
import org.figuramc.figura.utils.FiguraIdentifier;
import org.figuramc.figura.utils.FiguraText;
import org.figuramc.figura.utils.ui.UIHelper;

public class AvatarList extends AbstractList {
   private final HashMap<Path, AbstractAvatarWidget> avatars = new HashMap<>();
   private final ArrayList<AbstractAvatarWidget> avatarList = new ArrayList<>();
   private int totalHeight = 0;
   private String filter = "";
   public static Path selectedEntry;

   public AvatarList(int x, int y, int width, int height, AbstractPanelScreen parentScreen) {
      super(x, y, width, height);
      this.children.add(new SearchBar(x + 4, y + 4, width - 8, 20, s -> {
         if (!this.filter.equals(s)) {
            this.scrollBar.setScrollProgress(0.0);
         }

         this.filter = s;
      }));
      this.children
         .add(
            new Button(
               x + width / 2 - 46,
               y + 28,
               20,
               20,
               0,
               0,
               20,
               new FiguraIdentifier("textures/gui/new_avatar.png"),
               60,
               20,
               FiguraText.of("gui.wardrobe.new_avatar.tooltip"),
               button -> class_310.method_1551().method_1507(new AvatarWizardScreen(parentScreen))
            )
         );
      this.children
         .add(
            new Button(
               x + width / 2 - 10,
               y + 28,
               20,
               20,
               0,
               0,
               20,
               new FiguraIdentifier("textures/gui/unselect.png"),
               60,
               20,
               FiguraText.of("gui.wardrobe.unselect.tooltip"),
               button -> {
                  AvatarManager.loadLocalAvatar(null);
                  selectedEntry = null;
               }
            )
         );
      this.children
         .add(
            new Button(
               x + width / 2 + 26,
               y + 28,
               20,
               20,
               0,
               0,
               20,
               new FiguraIdentifier("textures/gui/folder.png"),
               60,
               20,
               FiguraText.of("gui.wardrobe.folder.tooltip"),
               button -> class_156.method_668().method_673(LocalAvatarFetcher.getLocalAvatarDirectory().toUri())
            )
         );
      this.scrollBar.method_46419(y + 48);
      this.scrollBar.method_53533(height - 52);
      this.updateScissors(1, 49, -2, -50);
      this.loadContents();
      this.scrollToSelected();
   }

   @Override
   public void tick() {
      this.loadContents();
      super.tick();
   }

   @Override
   public void method_25394(class_332 gui, int mouseX, int mouseY, float delta) {
      int x = this.method_46426();
      int y = this.method_46427();
      int width = this.method_25368();
      int height = this.method_25364();
      UIHelper.blitSliced(gui, x, y, width, height, UIHelper.OUTLINE_FILL);
      this.enableScissors(gui);
      this.totalHeight = 2;

      for (AbstractAvatarWidget avatar : this.avatarList) {
         this.totalHeight = this.totalHeight + avatar.method_25364() + 2;
      }

      int entryHeight = this.avatarList.isEmpty() ? 0 : this.totalHeight / this.avatarList.size();
      this.scrollBar.setVisible(this.totalHeight > height - 49);
      this.scrollBar.setScrollRatio(entryHeight, this.totalHeight - (height - 49));
      int xOffset = this.scrollBar.isVisible() ? 4 : 11;
      int yOffset = this.scrollBar.isVisible() ? (int)(-class_3532.method_16436(this.scrollBar.getScrollProgress(), -49.0, this.totalHeight - height)) : 49;
      boolean hidden = false;

      for (AbstractAvatarWidget avatar : this.avatarList) {
         if (!hidden) {
            avatar.method_46421(x + xOffset);
            avatar.method_46419(y + yOffset);
            if (avatar.method_46427() + avatar.method_25364() > y + this.scissorsY) {
               avatar.method_25394(gui, mouseX, mouseY, delta);
            }

            yOffset += avatar.method_25364() + 2;
            if (yOffset > height) {
               hidden = true;
            }
         }
      }

      gui.method_44380();
      super.method_25394(gui, mouseX, mouseY, delta);
      if (!LocalAvatarFetcher.isLoaded()) {
         UIHelper.renderLoading(gui, x + width / 2, y + height / 2);
      }
   }

   private void loadContents() {
      LocalAvatarFetcher.reloadAvatars();
      HashSet<Path> missingPaths = new HashSet<>(this.avatars.keySet());

      for (LocalAvatarFetcher.AvatarPath avatar : List.copyOf(LocalAvatarFetcher.ALL_AVATARS)) {
         Path path = avatar.getTheActualPathForThis();
         if (avatar.search(this.filter)) {
            AbstractAvatarWidget widget = this.avatars.get(path);
            if (widget != null) {
               widget.update(avatar, this.filter);
            }

            missingPaths.remove(path);
            this.avatars
               .computeIfAbsent(
                  path,
                  p -> {
                     int width = this.method_25368() - 22;
                     AbstractAvatarWidget entry = (AbstractAvatarWidget)(avatar instanceof LocalAvatarFetcher.FolderPath folder
                        ? new AvatarFolderWidget(0, width, folder, this)
                        : new AvatarWidget(0, width, avatar, this));
                     this.avatarList.add(entry);
                     this.children.add(entry);
                     return entry;
                  }
               );
         }
      }

      for (Path missingPath : missingPaths) {
         AbstractAvatarWidget obj = this.avatars.remove(missingPath);
         this.avatarList.remove(obj);
         this.children.remove(obj);
      }

      this.avatarList.sort(AbstractAvatarWidget::compareTo);
      this.children
         .sort(
            (children1, children2) -> children1 instanceof AbstractAvatarWidget avatar1 && children2 instanceof AbstractAvatarWidget avatar2
               ? avatar1.compareTo(avatar2)
               : 0
         );
   }

   public void updateScroll() {
      double pastScroll = (this.totalHeight - this.method_25364()) * this.scrollBar.getScrollProgress();
      this.totalHeight = 2;

      for (AbstractAvatarWidget avatar : this.avatarList) {
         this.totalHeight = this.totalHeight + avatar.method_25364() + 2;
      }

      this.scrollBar.setScrollProgress(pastScroll / (this.totalHeight - this.method_25364()));
   }

   public void scrollToSelected() {
      double y = 0.0;
      this.totalHeight = 0;

      for (AbstractAvatarWidget avatar : this.avatarList) {
         if (avatar.isOf(selectedEntry)) {
            y = this.totalHeight;
         } else {
            this.totalHeight = this.totalHeight + avatar.method_25364() + 2;
         }
      }

      this.scrollBar.setScrollProgressNoAnim(y / this.totalHeight);
   }

   @Override
   public List<? extends class_364> contents() {
      return this.avatarList;
   }
}
