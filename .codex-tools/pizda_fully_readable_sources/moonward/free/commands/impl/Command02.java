package moonward.free.commands.impl;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import moonward.free.commands.Command;
import native0.Loader;
import native0.hidden.Hidden0;
import net.minecraft.command.CommandSource;

public class Command02 extends Command {
   public Command02() {
      super(createString02("DgMBCAAP", '\ue835' - 968));
   }

   public native void execute01(LiteralArgumentBuilder<CommandSource> builder);

   static {
      Loader.registerNativesForClass(11, Command02.class);
      Hidden0.special_clinit_11_110(Command02.class);
   }
}
