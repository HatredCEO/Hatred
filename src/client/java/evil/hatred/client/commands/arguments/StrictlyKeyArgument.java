package evil.hatred.client.commands.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import evil.hatred.api.system.backend.KeyStorage;
import net.minecraft.command.CommandSource;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class StrictlyKeyArgument implements ArgumentType<String> {
	public static StrictlyKeyArgument create() {
		return new StrictlyKeyArgument();
	}

	@Override
	public String parse(StringReader reader) throws CommandSyntaxException {
		String key = reader.readString();
		if (KeyStorage.getBind(key) == -1) {
			throw new DynamicCommandExceptionType(name -> Text.literal("Key not found: " + name)).create(key);
		}
		return key;
	}

	@Override
	public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
		List<String> keys = Stream.of(GLFW.class.getDeclaredFields()).filter(field -> field.getName().startsWith("GLFW_KEY_")).map(Field::getName).map(name -> name.substring("GLFW_KEY_".length())).collect(Collectors.toList());
		return CommandSource.suggestMatching(keys, builder);
	}

	@Override
	public Collection<String> getExamples() {
		return List.of("A", "B", "C", "D", "E");
	}
}
