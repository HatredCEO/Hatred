package moonward.free.commands.impl;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import moonward.free.commands.Command;
import native0.Loader;
import native0.hidden.Hidden0;
import net.minecraft.command.CommandSource;

public class Command07 extends Command {
   public Command07() {
      super(createString01("ERcBBwA=", '趇' - 37));
   }

   public native void execute01(LiteralArgumentBuilder<CommandSource> builder);

   public native void execute01();

   static {
      Loader.registerNativesForClass(17, Command07.class);
      Hidden0.special_clinit_17_100(Command07.class);
   }
}
