package moonward.free.commands.impl;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import moonward.free.commands.Command;
import native0.Loader;
import native0.hidden.Hidden0;
import net.minecraft.command.CommandSource;

public class Command06 extends Command {
   public Command06() {
      super(createString01("2cnZ3tQ=", '핝' + 76));
   }

   public native void execute01(LiteralArgumentBuilder<CommandSource> builder);

   static {
      Loader.registerNativesForClass(15, Command06.class);
      Hidden0.special_clinit_15_100(Command06.class);
   }
}
