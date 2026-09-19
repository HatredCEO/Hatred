package evil.hatred.client.commands;

import ru.metaculture.sdk.Compile;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import evil.hatred.api.command.Command;
import evil.hatred.api.command.CommandRegister;
import evil.hatred.api.system.backend.ClientInfo;
import evil.hatred.api.system.backend.SharedClass;
import evil.hatred.api.system.configs.ConfigManager;
import evil.hatred.client.commands.arguments.AnyConfigNameArgument;
import evil.hatred.client.commands.arguments.StrictlyConfigNameArgument;
import net.minecraft.command.CommandSource;

import java.util.List;

@CommandRegister(name = "config")
public class CommandConfig extends Command {
	@Override
	@Compile
	public void execute(LiteralArgumentBuilder<CommandSource> builder) {
		builder.then(literal("list").executes(context -> {
			List<String> configs = ConfigManager.getInstance().getConfigsNames();
			if (configs.isEmpty()) {
				this.print("Config list is empty.");
			} else {
				this.print("Configs: " + String.join(", ", configs));
			}
			return this.SINGLE_SUCCESS;
		}));

		builder.then(literal("remove").then(argument("config", StrictlyConfigNameArgument.create()).executes(context -> {
			String config = StringArgumentType.getString(context, "config");
			if (ConfigManager.getInstance().exists(config)) {
				ConfigManager.getInstance().remove(config);
				this.print("Config " + config + " removed.");
			} else {
				this.print("Config not found.");
			}
			return this.SINGLE_SUCCESS;
		})));

		builder.then(literal("load").then(argument("config", StrictlyConfigNameArgument.create()).executes(context -> {
			String config = StringArgumentType.getString(context, "config");
			ConfigManager.getInstance().load(config);
			if (ConfigManager.getInstance().exists(config)) {
				this.print("Loaded config: " + config);
			} else {
				this.print("Config not found.");
			}
			return this.SINGLE_SUCCESS;
		})));

		builder.then(literal("save").then(argument("config", AnyConfigNameArgument.create()).executes(context -> {
			String config = StringArgumentType.getString(context, "config");
			ConfigManager.getInstance().save(config);
			this.print("Saved config: " + config);
			return this.SINGLE_SUCCESS;
		})));

		builder.then(literal("folder").executes(context -> {
			if (SharedClass.openFolder(ClientInfo.CONFIG_PATH_MAIN)) {
				this.print("Opening config folder...");
			} else {
				this.print("Failed to open config folder.");
			}
			return this.SINGLE_SUCCESS;
		}));
	}
}
