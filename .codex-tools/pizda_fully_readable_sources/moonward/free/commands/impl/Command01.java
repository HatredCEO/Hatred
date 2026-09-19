package moonward.free.commands.impl;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.concurrent.CompletableFuture;
import moonward.free.commands.Command;
import native0.Loader;
import native0.hidden.Hidden0;
import net.minecraft.command.CommandSource;

public class Command01 extends Command {
   public Command01() {
      super(createString01("fnRwew==", 11398 - 362));
   }

   public native void execute01(LiteralArgumentBuilder<CommandSource> builder);

   public native CompletableFuture<Suggestions> createCompletableFuture01(CommandContext<CommandSource> ctx, SuggestionsBuilder builder);

   public native CompletableFuture<Suggestions> createCompletableFuture02(CommandContext<CommandSource> ctx, SuggestionsBuilder builder);

   static {
      Loader.registerNativesForClass(14, Command01.class);
      Hidden0.special_clinit_14_120(Command01.class);
   }
}
