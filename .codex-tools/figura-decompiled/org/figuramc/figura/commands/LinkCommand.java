package org.figuramc.figura.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_124;
import net.minecraft.class_2558;
import net.minecraft.class_2561;
import net.minecraft.class_2568;
import net.minecraft.class_2583;
import net.minecraft.class_5250;
import net.minecraft.class_2558.class_2559;
import net.minecraft.class_2568.class_5247;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.utils.ColorUtils;
import org.figuramc.figura.utils.FiguraClientCommandSource;
import org.figuramc.figura.utils.FiguraText;

class LinkCommand {
   private static final List<FiguraMod.Links> LINKS = new ArrayList<FiguraMod.Links>() {
      {
         this.add(FiguraMod.Links.Wiki);
         this.add(FiguraMod.Links.Kofi);
         this.add(FiguraMod.Links.OpenCollective);
         this.add(null);
         this.add(FiguraMod.Links.Discord);
         this.add(FiguraMod.Links.Github);
         this.add(null);
         this.add(FiguraMod.Links.Modrinth);
         this.add(FiguraMod.Links.Curseforge);
      }
   };

   public static LiteralArgumentBuilder<FiguraClientCommandSource> getCommand() {
      LiteralArgumentBuilder<FiguraClientCommandSource> links = LiteralArgumentBuilder.literal("links");
      links.executes(
         context -> {
            class_5250 message = class_2561.method_43473()
               .method_27696(ColorUtils.Colors.AWESOME_BLUE.style)
               .method_10852(class_2561.method_43470("•*+•* ").method_10852(FiguraText.of()).method_27693(" Links *•+*•").method_27692(class_124.field_1073))
               .method_27693("\n");

            for (FiguraMod.Links link : LINKS) {
               message.method_27693("\n");
               if (link != null) {
                  message.method_10852(
                     class_2561.method_43470("• [" + link.name() + "]")
                        .method_27696(link.style)
                        .method_27696(class_2583.field_24360.method_10958(new class_2558(class_2559.field_11749, link.url)))
                        .method_27696(class_2583.field_24360.method_10949(new class_2568(class_5247.field_24342, class_2561.method_43470(link.url))))
                  );
               }
            }

            FiguraMod.sendChatMessage(message);
            return 1;
         }
      );
      return links;
   }
}
