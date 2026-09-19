package evil.hatred.client.commands.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import evil.hatred.api.system.configs.TargetListManager;
import net.minecraft.command.CommandSource;
import net.minecraft.text.Text;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class StrictlyTargetArgument implements ArgumentType<String> {
	public static StrictlyTargetArgument create() {
		return new StrictlyTargetArgument();
	}

	@Override
	public String parse(StringReader reader) {
		String target;
		try {
			target = reader.readString();
		} catch (CommandSyntaxException exception) {
			throw new RuntimeException(exception);
		}
		if (!TargetListManager.getInstance().contains(target)) {
			try {
				throw new DynamicCommandExceptionType(name -> Text.literal("Target not found: " + name)).create(target);
			} catch (CommandSyntaxException exception) {
				throw new RuntimeException(exception);
			}
		}
		return target;
	}

	@Override
	public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
		return CommandSource.suggestMatching(TargetListManager.getInstance().getData(), builder);
	}

	@Override
	public Collection<String> getExamples() {
		List<String> examples = TargetListManager.getInstance().getData().stream().limit(5).toList();
		return examples.isEmpty() ? List.of("AAA", "Player") : examples;
	}
}
