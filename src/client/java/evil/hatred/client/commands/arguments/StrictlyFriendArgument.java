package evil.hatred.client.commands.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import evil.hatred.api.system.configs.FriendManager;
import net.minecraft.command.CommandSource;
import net.minecraft.text.Text;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class StrictlyFriendArgument implements ArgumentType<String> {
	public static StrictlyFriendArgument create() {
		return new StrictlyFriendArgument();
	}

	@Override
	public String parse(StringReader reader) {
		String friend;
		try {
			friend = reader.readString();
		} catch (CommandSyntaxException exception) {
			throw new RuntimeException(exception);
		}
		if (!FriendManager.getInstance().contains(friend)) {
			try {
				throw new DynamicCommandExceptionType(name -> Text.literal("Friend not found: " + name)).create(friend);
			} catch (CommandSyntaxException exception) {
				throw new RuntimeException(exception);
			}
		}
		return friend;
	}

	@Override
	public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
		return CommandSource.suggestMatching(FriendManager.getInstance().getData(), builder);
	}

	@Override
	public Collection<String> getExamples() {
		List<String> examples = FriendManager.getInstance().getData().stream().limit(5).toList();
		return examples.isEmpty() ? List.of("eva", "donyka", "sex", "swag", "paris") : examples;
	}
}
