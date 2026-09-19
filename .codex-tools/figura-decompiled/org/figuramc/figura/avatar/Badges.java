package org.figuramc.figura.avatar;

import com.mojang.datafixers.util.Pair;
import java.util.BitSet;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_2568;
import net.minecraft.class_2583;
import net.minecraft.class_2960;
import net.minecraft.class_5250;
import net.minecraft.class_5348;
import net.minecraft.class_2568.class_5247;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.config.Configs;
import org.figuramc.figura.lua.api.sound.SoundAPI;
import org.figuramc.figura.permissions.PermissionManager;
import org.figuramc.figura.permissions.Permissions;
import org.figuramc.figura.utils.ColorUtils;
import org.figuramc.figura.utils.FiguraIdentifier;
import org.figuramc.figura.utils.FiguraText;
import org.figuramc.figura.utils.TextUtils;
import org.figuramc.figura.utils.ui.UIHelper;

public class Badges {
   public static final class_2960 FONT = new FiguraIdentifier("badges");

   public static class_2561 fetchBadges(UUID id) {
      if (PermissionManager.get(id).getCategory() == Permissions.Category.BLOCKED) {
         return class_2561.method_43473();
      } else {
         Pair<BitSet, BitSet> pair = AvatarManager.getBadges(id);
         if (pair == null) {
            return class_2561.method_43473();
         } else {
            class_5250 badges = class_2561.method_43473()
               .method_27696(class_2583.field_24360.method_27704(FONT).method_10977(class_124.field_1068).method_36141(false));
            Avatar avatar = AvatarManager.getAvatarForPlayer(id);
            if (avatar != null) {
               if (!avatar.loaded) {
                  badges.method_10852(class_2561.method_43470(Integer.toHexString(Math.abs(FiguraMod.ticks) % 16)));
               } else if (avatar.nbt != null) {
                  BitSet prideSet = (BitSet)pair.getFirst();
                  Badges.Pride[] pride = Badges.Pride.values();
                  int i = pride.length - 1;

                  while (true) {
                     if (i < 0) {
                        badges.method_10852(
                           Badges.System.DEFAULT
                              .badge
                              .method_27661()
                              .method_27696(class_2583.field_24360.method_36139(ColorUtils.rgbToInt(ColorUtils.userInputHex(avatar.color))))
                        );
                        break;
                     }

                     if (prideSet.get(i)) {
                        badges.method_10852(pride[i].badge);
                        break;
                     }

                     i--;
                  }

                  if (avatar.scriptError) {
                     if (avatar.errorText == null) {
                        badges.method_10852(Badges.System.ERROR.badge);
                     } else {
                        badges.method_10852(
                           Badges.System.ERROR
                              .badge
                              .method_27661()
                              .method_27696(
                                 class_2583.field_24360
                                    .method_10949(
                                       new class_2568(
                                          class_5247.field_24342, Badges.System.ERROR.desc.method_27661().method_27693("\n\n").method_10852(avatar.errorText)
                                       )
                                    )
                              )
                        );
                     }
                  }

                  if (avatar.versionStatus > 0) {
                     badges.method_10852(Badges.System.WARNING.badge);
                  }

                  if (!avatar.noPermissions.isEmpty()) {
                     class_5250 badge = Badges.System.PERMISSIONS.badge.method_27661();
                     class_5250 desc = Badges.System.PERMISSIONS.desc.method_27661().method_27693("\n");

                     for (Permissions t : avatar.noPermissions) {
                        desc.method_27693("\n• ").method_10852(FiguraText.of("badges.no_permissions." + t.name.toLowerCase(Locale.US)));
                     }

                     badges.method_10852(badge.method_27696(class_2583.field_24360.method_10949(new class_2568(class_5247.field_24342, desc))));
                  }
               }
            }

            if (avatar != null) {
               BitSet specialSet = (BitSet)pair.getSecond();
               Badges.Special[] specialValues = Badges.Special.values();

               for (int i = specialValues.length - 1; i >= 0; i--) {
                  if (specialSet.get(i)) {
                     Badges.Special special = specialValues[i];
                     Integer color = special.color;
                     if (avatar.badgeToColor.containsKey(special.name().toLowerCase(Locale.US))) {
                        color = ColorUtils.rgbToInt(ColorUtils.userInputHex(avatar.badgeToColor.get(special.name().toLowerCase(Locale.US))));
                     }

                     class_2561 badge = (class_2561)(color != null
                        ? special.badge.method_27661().method_27696(class_2583.field_24360.method_36139(color))
                        : special.badge);
                     badges.method_10852(badge);
                  }
               }
            }

            if (avatar != null && Configs.SOUND_BADGE.value) {
               if (avatar.lastPlayingSound > 0) {
                  badges.method_10852(Badges.System.SOUND.badge);
               } else if (SoundAPI.getSoundEngine().figura$isPlaying(id)) {
                  avatar.lastPlayingSound = 20;
                  badges.method_10852(Badges.System.SOUND.badge);
               }
            }

            return badges;
         }
      }
   }

   public static class_2561 noBadges4U(class_2561 text) {
      return TextUtils.replaceInText(
         text,
         "[-*/+=❗❌\ud83d\udee1★☆❤文✒\ud83d\uddff0-9a-f]",
         TextUtils.UNKNOWN,
         (s, style) -> style.method_27708().equals(FONT) || style.method_27708().equals(UIHelper.UI_FONT),
         Integer.MAX_VALUE
      );
   }

   public static Pair<BitSet, BitSet> emptyBadges() {
      return Pair.of(new BitSet(Badges.Pride.values().length), new BitSet(Badges.Special.values().length));
   }

   public static boolean hasCustomBadges(class_2561 text) {
      return text.method_27658(
            (style, string) -> !string.contains("${badges}") && !string.contains("${segdab}") ? Optional.empty() : class_5348.field_25309,
            class_2583.field_24360
         )
         .isPresent();
   }

   public static class_2561 appendBadges(class_2561 text, UUID id, boolean allow) {
      class_2561 badges = (class_2561)(allow ? fetchBadges(id) : class_2561.method_43473());
      boolean custom = hasCustomBadges(text);
      if (!custom) {
         return (class_2561)(badges.getString().isBlank() ? text : text.method_27661().method_27693(" ").method_10852(badges));
      } else {
         text = TextUtils.replaceInText(text, "\\$\\{badges\\}(?s)", badges);
         return TextUtils.replaceInText(text, "\\$\\{segdab\\}(?s)", TextUtils.reverse(badges));
      }
   }

   public static enum Pride {
      AGENDER("ᚠ"),
      AROACE("ᚡ"),
      AROMANTIC("ᚢ"),
      ASEXUAL("ᚣ"),
      BIGENDER("ᚤ"),
      BISEXUAL("ᚥ"),
      DEMIBOY("ᚦ"),
      DEMIGENDER("ᚧ"),
      DEMIGIRL("ᚨ"),
      DEMIROMANTIC("ᚩ"),
      DEMISEXUAL("ᚪ"),
      DISABILITY("ᚫ"),
      FINSEXUAL("ᚬ"),
      GAYMEN("ᚭ"),
      GENDERFAE("ᚮ"),
      GENDERFLUID("ᚯ"),
      GENDERQUEER("ᚰ"),
      INTERSEX("ᚱ"),
      LESBIAN("ᚲ"),
      NONBINARY("ᚳ"),
      PANSEXUAL("ᚴ"),
      PLURAL("ᚵ"),
      POLYSEXUAL("ᚶ"),
      PRIDE("ᚷ"),
      TRANSGENDER("ᚸ");

      public final class_2561 badge;
      public final class_2561 desc = FiguraText.of("badges.pride." + this.name().toLowerCase(Locale.US));

      private Pride(String unicode) {
         this.badge = class_2561.method_43470(unicode).method_27696(class_2583.field_24360.method_10949(new class_2568(class_5247.field_24342, this.desc)));
      }
   }

   public static enum Special {
      DEV("★"),
      DISCORD_STAFF("☆", ColorUtils.Colors.DISCORD.hex),
      CONTEST("☆", ColorUtils.Colors.AWESOME_BLUE.hex),
      DONATOR("❤", ColorUtils.Colors.AWESOME_BLUE.hex),
      TRANSLATOR("文"),
      TEXTURE_ARTIST("✒"),
      IMMORTALIZED("\ud83d\uddff");

      public final class_2561 badge;
      public final class_2561 desc = FiguraText.of("badges.special." + this.name().toLowerCase(Locale.US));
      public final Integer color;

      private Special(String unicode) {
         this(unicode, null);
      }

      private Special(String unicode, Integer color) {
         class_2583 style = class_2583.field_24360.method_10949(new class_2568(class_5247.field_24342, this.desc));
         if (color != null) {
            style = style.method_36139(color);
         }

         this.color = color;
         this.badge = class_2561.method_43470(unicode).method_27696(style);
      }
   }

   public static enum System {
      DEFAULT("△"),
      PERMISSIONS("\ud83d\udee1"),
      WARNING("❗"),
      ERROR("❌"),
      SOUND("\ud83d\udd0a");

      public final class_2561 badge;
      public final class_2561 desc = FiguraText.of("badges.system." + this.name().toLowerCase(Locale.US));

      private System(String unicode) {
         this.badge = class_2561.method_43470(unicode).method_27696(class_2583.field_24360.method_10949(new class_2568(class_5247.field_24342, this.desc)));
      }
   }
}
