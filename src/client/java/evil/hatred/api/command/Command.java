package evil.hatred.api.command;

import ru.metaculture.sdk.Compile;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import evil.hatred.api.system.interfaces.QuickImports;
import net.minecraft.command.CommandSource;

public abstract class Command implements QuickImports {
	private final String name;
	public final int SINGLE_SUCCESS = 1;

	protected Command() {
		CommandRegister metadata = this.getClass().getAnnotation(CommandRegister.class);
		if (metadata == null) {
			throw new IllegalStateException("No @CommandRegister for " + this.getClass().getName());
		}
		this.name = metadata.name();
	}

	@Compile
	public abstract void execute(LiteralArgumentBuilder<CommandSource> builder);

	@Compile
	public final void register(CommandDispatcher<CommandSource> dispatcher) {
		LiteralArgumentBuilder<CommandSource> builder = LiteralArgumentBuilder.literal(this.name);
		this.execute(builder);
		dispatcher.register(builder);
	}

	@Compile
	public static <T> RequiredArgumentBuilder<CommandSource, T> argument(String name, ArgumentType<T> type) {
		return RequiredArgumentBuilder.argument(name, type);
	}

	@Compile
	public static LiteralArgumentBuilder<CommandSource> literal(String name) {
		return LiteralArgumentBuilder.literal(name);
	}

	@Compile
	public String getName() {
		return this.name;
	}
}
