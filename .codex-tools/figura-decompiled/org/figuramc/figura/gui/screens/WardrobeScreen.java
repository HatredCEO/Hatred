package org.figuramc.figura.gui.screens;

import java.nio.file.Path;
import java.util.List;
import net.minecraft.class_124;
import net.minecraft.class_2558;
import net.minecraft.class_2561;
import net.minecraft.class_2568;
import net.minecraft.class_2583;
import net.minecraft.class_310;
import net.minecraft.class_437;
import net.minecraft.class_5250;
import net.minecraft.class_2558.class_2559;
import net.minecraft.class_2568.class_5247;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.avatar.local.LocalAvatarFetcher;
import org.figuramc.figura.avatar.local.LocalAvatarLoader;
import org.figuramc.figura.backend2.NetworkStuff;
import org.figuramc.figura.config.Configs;
import org.figuramc.figura.gui.FiguraToast;
import org.figuramc.figura.gui.widgets.AvatarInfoWidget;
import org.figuramc.figura.gui.widgets.BackendMotdWidget;
import org.figuramc.figura.gui.widgets.Button;
import org.figuramc.figura.gui.widgets.EntityPreview;
import org.figuramc.figura.gui.widgets.Label;
import org.figuramc.figura.gui.widgets.LoadingErrorWidget;
import org.figuramc.figura.gui.widgets.StatusWidget;
import org.figuramc.figura.gui.widgets.lists.AvatarList;
import org.figuramc.figura.utils.FiguraIdentifier;
import org.figuramc.figura.utils.FiguraText;
import org.figuramc.figura.utils.IOUtils;
import org.figuramc.figura.utils.TextUtils;
import org.figuramc.figura.utils.ui.UIHelper;

public class WardrobeScreen extends AbstractPanelScreen {
   private static final class_2561 DEBUG_MOTD_FALLBACK = class_2561.method_43470("No motd could be loaded.\n\n")
      .method_27693(
         "Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam, quis nostrud exercitation ullamco laboris nisi ut aliquip ex ea commodo consequat. Duis aute irure dolor in reprehenderit in voluptate velit esse cillum dolore eu fugiat nulla pariatur. Excepteur sint occaecat cupidatat non proident, sunt in culpa qui officia deserunt mollit anim id est laborum.\n"
      )
      .method_27692(class_124.field_1080)
      .method_10852(
         class_2561.method_43470("(This is some text you can hover)\n")
            .method_27696(class_2583.field_24360.method_36139(-847456).method_10949(new class_2568(class_5247.field_24342, class_2561.method_43470("hi chat"))))
      )
      .method_10852(
         class_2561.method_43470("(This is some text you can click on)\n")
            .method_27696(class_2583.field_24360.method_10958(new class_2558(class_2559.field_11749, "https://github.com/FiguraMC/Figura")))
      )
      .method_10852(class_2561.method_43470("(This is only visible in debug mode)").method_27695(new class_124[]{class_124.field_1063, class_124.field_1056}));
   private Label panic;
   private Button upload;
   private Button delete;
   private Button back;
   private AvatarInfoWidget infoWidget;
   private BackendMotdWidget motdWidget;

   public WardrobeScreen(class_437 parentScreen) {
      super(parentScreen, FiguraText.of("gui.panels.title.wardrobe"));
   }

   @Override
   protected void method_25426() {
      super.method_25426();
      class_310 minecraft = class_310.method_1551();
      int middle = this.field_22789 / 2;
      int panels = this.getPanels();
      int modelBgSize = Math.min(this.field_22789 - panels * 2 - 16, this.field_22790 - 96);
      panels = Math.max((this.field_22789 - modelBgSize) / 2 - 8, panels);
      AvatarList avatarList = new AvatarList(4, 28, panels, this.field_22790 - 32, this);
      this.method_37063(avatarList);
      int entitySize = 11 * modelBgSize / 29;
      int entityX = middle - modelBgSize / 2;
      int entityY = this.field_22790 / 2 - modelBgSize / 2;
      EntityPreview entity = new EntityPreview(entityX, entityY, modelBgSize, modelBgSize, entitySize, -15.0F, 30.0F, minecraft.field_1724, this);
      this.method_37063(entity);
      int buttX = entity.method_46426() + entity.method_25368() / 2;
      int buttY = entity.method_46427() + entity.method_25364() + 4;
      this.method_37063(
         this.upload = new Button(
            buttX - 48,
            buttY,
            24,
            24,
            0,
            0,
            24,
            new FiguraIdentifier("textures/gui/upload.png"),
            72,
            24,
            FiguraText.of("gui.wardrobe.upload.tooltip"),
            button -> {
               Avatar avatar = AvatarManager.getAvatarForPlayer(FiguraMod.getLocalPlayerUUID());

               try {
                  LocalAvatarLoader.loadAvatar(null, null);
               } catch (Exception var3x) {
               }

               NetworkStuff.uploadAvatar(avatar);
               AvatarList.selectedEntry = null;
            }
         )
      );
      this.upload.setActive(false);
      this.method_37063(
         new Button(
            buttX - 12,
            buttY,
            24,
            24,
            0,
            0,
            24,
            new FiguraIdentifier("textures/gui/reload.png"),
            72,
            24,
            FiguraText.of("gui.wardrobe.reload.tooltip"),
            button -> {
               AvatarManager.clearAvatars(FiguraMod.getLocalPlayerUUID());

               try {
                  LocalAvatarLoader.loadAvatar(null, null);
               } catch (Exception var2x) {
               }

               AvatarManager.localUploaded = true;
               AvatarList.selectedEntry = null;
               NetworkStuff.auth();
            }
         )
      );
      this.method_37063(
         this.delete = new Button(
            buttX + 24,
            buttY,
            24,
            24,
            0,
            0,
            24,
            new FiguraIdentifier("textures/gui/delete.png"),
            72,
            24,
            FiguraText.of("gui.wardrobe.delete.tooltip"),
            button -> NetworkStuff.deleteAvatar(null)
         )
      );
      this.delete.setActive(false);
      StatusWidget statusWidget = new StatusWidget(entity.method_46426() + entity.method_25368() - 64, 0, 64);
      statusWidget.method_46419(entity.method_46427() - statusWidget.method_25364() - 4);
      this.method_37060(statusWidget);
      this.method_37060(new LoadingErrorWidget(statusWidget.method_46426() - 18, statusWidget.method_46427(), 14));
      class_5250 versionText = FiguraText.of().method_27693(" " + FiguraMod.VERSION.noBuildString()).method_27692(class_124.field_1056);
      int versionStatus = NetworkStuff.latestVersion != null ? NetworkStuff.latestVersion.compareTo(FiguraMod.VERSION) : 0;
      boolean oldVersion = versionStatus > 0;
      if (oldVersion) {
         versionText.method_27693(" ")
            .method_10852(
               class_2561.method_43470("=")
                  .method_27696(class_2583.field_24360.method_27704(UIHelper.UI_FONT).method_10978(false).method_27707(class_124.field_1068))
            )
            .method_27696(
               class_2583.field_24360
                  .method_27706(class_124.field_1075)
                  .method_10949(
                     new class_2568(
                        class_5247.field_24342,
                        FiguraText.of(
                           "gui.new_version.tooltip", class_2561.method_43470(NetworkStuff.latestVersion.toString()).method_27692(class_124.field_1060)
                        )
                     )
                  )
                  .method_10958(
                     new TextUtils.FiguraClickEvent(
                        UIHelper.openURL(
                           NetworkStuff.latestVersion.pre == null ? FiguraMod.Links.Modrinth.url + "/versions" : FiguraMod.Links.Github.url + "/releases"
                        )
                     )
                  )
            );
      } else if (versionStatus < 0) {
         versionText.method_27696(
            class_2583.field_24360
               .method_10949(
                  new class_2568(
                     class_5247.field_24342,
                     FiguraText.of("gui.old_version.tooltip", class_2561.method_43470(NetworkStuff.latestVersion.toString()).method_27692(class_124.field_1076))
                  )
               )
         );
      }

      Label version = new Label(versionText, middle, this.field_22790 - 4, TextUtils.Alignment.CENTER);
      this.method_37063(version);
      if (!oldVersion) {
         version.setAlpha(51);
      }

      version.method_46419(version.getRawY() - version.method_25364());
      int rightSide = Math.min(panels, 134);
      this.back = new Button(this.field_22789 - rightSide - 4, this.field_22790 - 24, rightSide, 20, FiguraText.of("gui.done"), null, bx -> this.method_25419());
      this.method_37063(this.back);
      rightSide = panels / 2 + 52;
      Button avatarSettings;
      this.method_37063(
         avatarSettings = new Button(
            this.field_22789 - rightSide,
            28,
            24,
            24,
            0,
            0,
            24,
            new FiguraIdentifier("textures/gui/avatar_settings.png"),
            72,
            24,
            FiguraText.of("gui.avatar_settings.tooltip")
               .method_27693("\n")
               .method_10852(FiguraText.of("gui.not_available_yet").method_27692(class_124.field_1061)),
            bx -> {}
         )
      );
      avatarSettings.setActive(false);
      Button sounds = new Button(
         this.field_22789 - rightSide + 36,
         28,
         24,
         24,
         0,
         0,
         24,
         new FiguraIdentifier("textures/gui/sound.png"),
         72,
         24,
         FiguraText.of("gui.wardrobe.sound.tooltip"),
         button -> class_310.method_1551().method_1507(new SoundScreen(this))
      );
      this.method_37063(sounds);
      Button keybinds = new Button(
         this.field_22789 - rightSide + 72,
         28,
         24,
         24,
         0,
         0,
         24,
         new FiguraIdentifier("textures/gui/keybind.png"),
         72,
         24,
         FiguraText.of("gui.wardrobe.keybind.tooltip"),
         button -> class_310.method_1551().method_1507(new KeybindScreen(this))
      );
      this.method_37063(keybinds);
      this.method_37060(this.infoWidget = new AvatarInfoWidget(this.field_22789 - panels - 4, 56, panels, this.back.method_46427() - 60));
      if (this.motdWidget != null) {
         this.method_37066(this.motdWidget);
         this.motdWidget = null;
      }

      this.updateMotdWidget();
      this.method_37063(
         this.panic = new Label(
            FiguraText.of("gui.panic", Configs.PANIC_BUTTON.keyBind.method_16007()).method_27692(class_124.field_1054),
            middle,
            version.getRawY(),
            TextUtils.Alignment.CENTER,
            0
         )
      );
      this.panic.method_46419(this.panic.getRawY() - this.panic.method_25364());
      this.panic.setVisible(false);
   }

   private int getPanels() {
      return Math.min(this.field_22789 / 3, 256) - 8;
   }

   private void updateMotdWidget() {
      int panels = this.getPanels();
      int infoBottom = this.infoWidget.method_46427() + this.infoWidget.method_25364();
      int width = panels - 8;
      int height = this.back.method_46427() - infoBottom - 16;
      int x = this.field_22789 - panels;
      int y = infoBottom + 8;
      this.infoWidget.tick();
      if (this.motdWidget == null) {
         class_2561 motd = NetworkStuff.motd == null ? DEBUG_MOTD_FALLBACK : NetworkStuff.motd;
         if (!FiguraMod.debugModeEnabled() && motd == DEBUG_MOTD_FALLBACK) {
            return;
         }

         this.motdWidget = (BackendMotdWidget)this.method_37063(new BackendMotdWidget(x, y, width, height, motd, this.field_22793));
      } else {
         this.motdWidget.method_48229(x, y);
         this.motdWidget.method_25358(width);
         this.motdWidget.method_53533(height);
         class_2561 motd = NetworkStuff.motd == null ? DEBUG_MOTD_FALLBACK : NetworkStuff.motd;
         if (!FiguraMod.debugModeEnabled() && motd == DEBUG_MOTD_FALLBACK) {
            return;
         }

         this.motdWidget.method_25355(motd);
      }

      this.motdWidget.field_22764 = this.motdWidget.method_25364() > 48;
   }

   @Override
   public void method_25393() {
      super.method_25393();
      this.panic.setVisible(AvatarManager.panic);
      Avatar avatar = null;
      this.upload
         .setActive(
            NetworkStuff.canUpload()
               && !AvatarManager.localUploaded
               && (avatar = AvatarManager.getAvatarForPlayer(FiguraMod.getLocalPlayerUUID())) != null
               && avatar.nbt != null
               && avatar.loaded
               && (!avatar.scriptError || Configs.ALLOW_UPLOADING_ERRORED_AVATARS.value)
         );
      boolean isErrorBlockingUpload = avatar != null && avatar.scriptError && !Configs.ALLOW_UPLOADING_ERRORED_AVATARS.value;
      this.upload
         .setTooltip(
            isErrorBlockingUpload
               ? FiguraText.of("gui.wardrobe.upload.errored", avatar.errorText).method_27692(class_124.field_1061)
               : FiguraText.of("gui.wardrobe.upload.tooltip")
         );
      this.delete.setActive(NetworkStuff.isConnected() && AvatarManager.localUploaded);
      this.updateMotdWidget();
   }

   public void method_25432() {
      super.method_25432();
      LocalAvatarFetcher.save();
   }

   public void method_29638(List<Path> paths) {
      super.method_29638(paths);
      StringBuilder packs = new StringBuilder();

      for (int i = 0; i < paths.size(); i++) {
         if (i > 0) {
            packs.append("\n");
         }

         packs.append(IOUtils.getFileNameOrEmpty(paths.get(i)));
      }

      this.field_22787.method_1507(new FiguraConfirmScreen(confirmed -> {
         if (confirmed) {
            try {
               LocalAvatarFetcher.loadExternal(paths);
               FiguraToast.sendToast(FiguraText.of("toast.wardrobe_copy.success", paths.size()));
            } catch (Exception var4) {
               FiguraToast.sendToast(FiguraText.of("toast.wardrobe_copy.error"), FiguraToast.ToastType.ERROR);
               FiguraMod.LOGGER.error("Failed to copy files", var4);
            }
         }

         this.field_22787.method_1507(this);
      }, FiguraText.of("gui.wardrobe.drop_files"), packs.toString(), this));
   }
}
