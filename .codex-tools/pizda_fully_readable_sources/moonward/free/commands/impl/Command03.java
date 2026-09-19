package moonward.free.commands.impl;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import moonward.free.commands.Command;
import native0.Loader;
import native0.hidden.Hidden0;
import net.minecraft.command.CommandSource;

public class Command03 extends Command {
   public Command03() {
      super(createString01("5/Lq5+vg", '웝' ^ 604));
   }

   public native void execute01(LiteralArgumentBuilder<CommandSource> builder);

   static {
      Loader.registerNativesForClass(10, Command03.class);
      Hidden0.special_clinit_10_90(Command03.class);
   }
}
