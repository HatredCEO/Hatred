package org.figuramc.figura.gui.widgets.avatar;

import java.nio.file.Path;
import java.util.Locale;
import net.minecraft.class_156;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.avatar.local.LocalAvatarFetcher;
import org.figuramc.figura.gui.FiguraToast;
import org.figuramc.figura.gui.widgets.AbstractContainerElement;
import org.figuramc.figura.gui.widgets.Button;
import org.figuramc.figura.gui.widgets.ContextMenu;
import org.figuramc.figura.gui.widgets.lists.AvatarList;
import org.figuramc.figura.utils.FiguraText;
import org.figuramc.figura.utils.ui.UIHelper;
import org.jetbrains.annotations.NotNull;

public abstract class AbstractAvatarWidget extends AbstractContainerElement implements Comparable<AbstractAvatarWidget> {
   protected static final int SPACING = 6;
   protected static final class_2561 FAVOURITE = class_2561.method_43470("★").method_27696(class_2583.field_24360.method_27704(UIHelper.UI_FONT));
   protected static final class_2561 ADD_FAVOURITE = FiguraText.of("gui.context.favorite.add");
   protected static final class_2561 REMOVE_FAVOURITE = FiguraText.of("gui.context.favorite.remove");
   protected final AvatarList parent;
   protected final int depth;
   protected final ContextMenu context;
   protected LocalAvatarFetcher.AvatarPath avatar;
   protected Button button;
   protected String filter = "";
   protected boolean favourite;

   public AbstractAvatarWidget(int depth, int width, int height, LocalAvatarFetcher.AvatarPath avatar, AvatarList parent) {
      super(0, 0, width, height);
      this.parent = parent;
      this.avatar = avatar;
      this.depth = depth;
      this.context = new ContextMenu(this);
      this.favourite = avatar.isFavourite();
      this.context.addAction(this.favourite ? REMOVE_FAVOURITE : ADD_FAVOURITE, null, button -> {
         this.favourite = !this.favourite;
         avatar.setFavourite(this.favourite);
         button.method_25355(this.favourite ? REMOVE_FAVOURITE : ADD_FAVOURITE);
         this.context.updateDimensions();
      });
      this.context.addAction(FiguraText.of("gui.context.open_folder"), null, button -> {
         try {
            class_156.method_668().method_673(avatar.getFSPath().toUri());
         } catch (Exception var3) {
            FiguraMod.debug("failed to open avatar folder: ", var3.getMessage());
            class_156.method_668().method_673(LocalAvatarFetcher.getLocalAvatarDirectory().toUri());
         }
      });
      this.context.addAction(FiguraText.of("gui.context.copy_path"), null, button -> {
         class_310.method_1551().field_1774.method_1455(avatar.getFSPath().toString());
         FiguraToast.sendToast(FiguraText.of("toast.clipboard"));
      });
   }

   @Override
   public void method_25394(class_332 gui, int mouseX, int mouseY, float delta) {
      if (this.isVisible() && this.button.isVisible()) {
         super.method_25394(gui, mouseX, mouseY, delta);
         if (this.favourite) {
            class_327 font = class_310.method_1551().field_1772;
            int width = font.method_27525(FAVOURITE);
            int x = this.method_46426() + this.method_25368() - width;
            int y = this.method_46427() + 2;
            gui.method_51439(font, FAVOURITE, x, y, 16777215, false);
            if (mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + 9) {
               UIHelper.setTooltip(FiguraText.of("gui.favorited").method_27693(" ").method_10852(FAVOURITE));
            }
         }
      }
   }

   @Override
   public boolean method_25402(double mouseX, double mouseY, int button) {
      if (!this.method_25405(mouseX, mouseY)) {
         return false;
      } else if (super.method_25402(mouseX, mouseY, button)) {
         return true;
      } else if (button == 1) {
         this.context.method_46421((int)mouseX);
         this.context.method_46419((int)mouseY);
         this.context.setVisible(true);
         UIHelper.setContext(this.context);
         return true;
      } else {
         if (UIHelper.getContext() == this.context) {
            this.context.setVisible(false);
         }

         return false;
      }
   }

   @Override
   public boolean method_25405(double mouseX, double mouseY) {
      return this.parent.isInsideScissors(mouseX, mouseY) && super.method_25405(mouseX, mouseY);
   }

   public void update(LocalAvatarFetcher.AvatarPath path, String filter) {
      this.avatar = path;
      this.filter = filter.toLowerCase(Locale.US);
   }

   public class_2561 getName() {
      return class_2561.method_43470(this.avatar.getName());
   }

   @Override
   public void method_46421(int x) {
      super.method_46421(x);
      this.button.method_46421(x);
   }

   @Override
   public void method_46419(int y) {
      super.method_46419(y);
      this.button.method_46419(y);
   }

   public boolean filtered() {
      return this.getName().getString().toLowerCase(Locale.US).contains(this.filter.toLowerCase(Locale.US));
   }

   @Override
   public void setVisible(boolean visible) {
      super.setVisible(visible && this.filtered());
   }

   public int compareTo(@NotNull AbstractAvatarWidget other) {
      if (this.favourite && !other.favourite) {
         return -1;
      } else if (other.favourite && !this.favourite) {
         return 1;
      } else if (this instanceof AvatarFolderWidget && other instanceof AvatarWidget) {
         return -1;
      } else {
         return this instanceof AvatarWidget && other instanceof AvatarFolderWidget
            ? 1
            : this.getName().getString().toLowerCase(Locale.US).compareTo(other.getName().getString().toLowerCase(Locale.US));
      }
   }

   @Override
   public boolean equals(Object obj) {
      return obj == this
         || obj instanceof AbstractAvatarWidget other && other.avatar != null && this.avatar != null && this.avatar.getPath().equals(other.avatar.getPath());
   }

   public boolean isOf(Path path) {
      return this.avatar != null && this.avatar.getTheActualPathForThis().equals(path);
   }
}
