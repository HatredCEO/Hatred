package evil.hatred.client.commands.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import evil.hatred.api.system.configs.ConfigManager;
import net.minecraft.command.CommandSource;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class AnyConfigNameArgument implements ArgumentType<String> {
	public static AnyConfigNameArgument create() {
		return new AnyConfigNameArgument();
	}

	@Override
	public String parse(StringReader reader) {
		try {
			return reader.readString();
		} catch (CommandSyntaxException exception) {
			throw new RuntimeException(exception);
		}
	}

	@Override
	public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
		return CommandSource.suggestMatching(ConfigManager.getInstance().getConfigsNames(), builder);
	}

	@Override
	public Collection<String> getExamples() {
		List<String> examples = ConfigManager.getInstance().getConfigsNames().stream().limit(5).toList();
		return examples.isEmpty() ? List.of("eva", "donyka", "sex", "swag", "paris") : examples;
	}
}
