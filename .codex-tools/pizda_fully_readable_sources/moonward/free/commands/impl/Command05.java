package moonward.free.commands.impl;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import moonward.free.commands.Command;
import native0.Loader;
import native0.hidden.Hidden0;
import net.minecraft.command.CommandSource;

public class Command05 extends Command {
   public Command05() {
      super(createString01("oaytvac=", 31186 - 774));
   }

   public native void execute01(LiteralArgumentBuilder<CommandSource> builder);

   static {
      Loader.registerNativesForClass(12, Command05.class);
      Hidden0.special_clinit_12_100(Command05.class);
   }
}
