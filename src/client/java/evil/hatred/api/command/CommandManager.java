package evil.hatred.api.command;

import ru.metaculture.sdk.Compile;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import evil.hatred.client.commands.CommandConfig;
import evil.hatred.client.commands.CommandFriend;
import evil.hatred.client.commands.CommandGps;
import evil.hatred.client.commands.CommandMacro;
import evil.hatred.client.commands.CommandRecord;
import evil.hatred.client.commands.CommandStaffs;
import evil.hatred.client.commands.CommandTarget;
import evil.hatred.client.commands.CommandTp;
import evil.hatred.client.commands.CommandVClipGrim;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientCommandSource;
import net.minecraft.command.CommandSource;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

public class CommandManager {
	private static final CommandManager INSTANCE = new CommandManager();

	private final CommandDispatcher<CommandSource> dispatcher;
	private final ClientCommandSource source;
	private final List<Command> commands = new ArrayList<>();
	private boolean commandsEnabled = true;

	private CommandManager() {
		this.dispatcher = new CommandDispatcher<>();
		this.source = new ClientCommandSource(null, MinecraftClient.getInstance());
	}

	@Compile
	public void load() {
		this.commands.clear();
		this.register(
			new CommandConfig(),
			new CommandFriend(),
			new CommandStaffs(),
			new CommandTarget(),
			new CommandMacro(),
			new CommandGps(),
			new CommandRecord(),
			new CommandTp(),
			new CommandVClipGrim()
		);
	}

	@Compile
	public void register(Command... commands) {
		for (Command command : commands) {
			command.register(this.dispatcher);
			this.commands.add(command);
		}
	}

	@Compile
	public String getPrefix() {
		return ".";
	}

	@Compile
	public void executeCommands(String message, CallbackInfo ci) {
		if (!this.commandsEnabled) {
			return;
		}

		if (!message.startsWith(this.getPrefix())) {
			return;
		}

		try {
			this.dispatcher.execute(message.substring(this.getPrefix().length()), this.source);
		} catch (CommandSyntaxException ignored) {
		}

		ci.cancel();
	}

	@Compile
	public CommandDispatcher<CommandSource> getDispatcher() {
		return this.dispatcher;
	}

	@Compile
	public ClientCommandSource getSource() {
		return this.source;
	}

	@Compile
	public List<Command> getCommands() {
		return this.commands;
	}

	@Compile
	public boolean isCommandsEnabled() {
		return this.commandsEnabled;
	}

	@Compile
	public void setCommandsEnabled(boolean commandsEnabled) {
		this.commandsEnabled = commandsEnabled;
	}

	@Compile
	public static CommandManager getInstance() {
		return INSTANCE;
	}
}
