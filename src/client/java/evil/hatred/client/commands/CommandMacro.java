package evil.hatred.client.commands;

import ru.metaculture.sdk.Compile;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import evil.hatred.api.command.Command;
import evil.hatred.api.command.CommandRegister;
import evil.hatred.api.system.backend.KeyStorage;
import evil.hatred.api.system.configs.MacroManager;
import evil.hatred.client.commands.arguments.AnyStringArgument;
import evil.hatred.client.commands.arguments.StrictlyKeyArgument;
import evil.hatred.client.commands.arguments.StrictlyMacroNameArgument;
import net.minecraft.command.CommandSource;
import net.minecraft.util.Formatting;

@CommandRegister(name = "macro")
public class CommandMacro extends Command {
	private final MacroManager macroManager = MacroManager.getInstance();

	@Override
	@Compile
	public void execute(LiteralArgumentBuilder<CommandSource> builder) {
		builder.then(literal("add").then(argument("name", AnyStringArgument.create()).then(argument("key", StrictlyKeyArgument.create()).then(argument("message", StringArgumentType.greedyString()).executes(context -> {
			String name = StringArgumentType.getString(context, "name");
			String keyName = StringArgumentType.getString(context, "key");
			String message = StringArgumentType.getString(context, "message");
			int keyCode = KeyStorage.getBind(keyName);
			if (keyCode == -1) {
				this.print("Key " + keyName + " not found.");
				return 0;
			}
			if (this.macroManager.has(name)) {
				this.print("Macro with this name already exists.");
				return 0;
			}
			this.macroManager.add(name, message, keyCode);
			this.print("Macro added: " + name + " -> " + keyName);
			return this.SINGLE_SUCCESS;
		})))));

		builder.then(literal("remove").then(argument("name", new StrictlyMacroNameArgument()).executes(context -> {
			String name = StringArgumentType.getString(context, "name");
			if (!this.macroManager.has(name)) {
				this.print("Macro not found.");
				return 0;
			}
			this.macroManager.remove(name);
			this.print("Macro removed: " + name);
			return this.SINGLE_SUCCESS;
		})));

		builder.then(literal("clear").executes(context -> {
			this.macroManager.clear();
			this.print("All macros removed.");
			return this.SINGLE_SUCCESS;
		}));

		builder.then(literal("list").executes(context -> {
			if (this.macroManager.getMacros().isEmpty()) {
				this.print("Macro list is empty.");
				return 0;
			}
			this.macroManager.getMacros().forEach(macro -> this.print(
				"Name: " + Formatting.WHITE + macro.getName() + Formatting.GRAY +
				", Message: " + Formatting.WHITE + macro.getMessage() + Formatting.GRAY +
				", Key: " + Formatting.WHITE + KeyStorage.getBind(macro.getKey())
			));
			return this.SINGLE_SUCCESS;
		}));
	}
}
