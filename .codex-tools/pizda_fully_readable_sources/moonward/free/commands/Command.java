package moonward.free.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import lombok.Generated;
import moonward.free.utils.MinecraftAccess;
import native0.Loader;
import native0.hidden.Hidden0;
import net.minecraft.command.CommandSource;

public abstract class Command implements MinecraftAccess {
   public final String text;

   public Command(String command) {
      this.text = command;
   }

   public abstract void execute01(LiteralArgumentBuilder<CommandSource> var1);

   public native void register(CommandDispatcher<CommandSource> dispatcher);

   public native <T> RequiredArgumentBuilder<CommandSource, T> argument(String name, ArgumentType<T> type);

   public native LiteralArgumentBuilder<CommandSource> literal(String name);

   @Generated
   public native String getName();

   static {
      Loader.registerNativesForClass(1, Command.class);
      Hidden0.special_clinit_1_60(Command.class);
   }
}
