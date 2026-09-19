package moonward.free.commands.impl;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import moonward.free.commands.Command;
import native0.Loader;
import native0.hidden.Hidden0;
import net.minecraft.command.CommandSource;

public class Command04 extends Command {
   public Command04() {
      super(createString01("AhQU", '\uec22' + 835));
   }

   public native void execute01(LiteralArgumentBuilder<CommandSource> builder);

   static {
      Loader.registerNativesForClass(13, Command04.class);
      Hidden0.special_clinit_13_70(Command04.class);
   }
}
