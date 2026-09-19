package evil.hatred.client.commands;

import ru.metaculture.sdk.Compile;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import evil.hatred.api.command.Command;
import evil.hatred.api.command.CommandRegister;
import evil.hatred.api.system.configs.TargetListManager;
import evil.hatred.client.commands.arguments.AnyNameArgument;
import evil.hatred.client.commands.arguments.StrictlyTargetArgument;
import net.minecraft.command.CommandSource;

@CommandRegister(name = "target")
public class CommandTarget extends Command {
	@Override
	@Compile
	public void execute(LiteralArgumentBuilder<CommandSource> builder) {
		builder.then(literal("clear").executes(context -> {
			if (!TargetListManager.getInstance().getData().isEmpty()) {
				TargetListManager.getInstance().clear();
				this.print("Target list cleared.");
			} else {
				this.print("Target list is empty.");
			}
			return this.SINGLE_SUCCESS;
		}));

		builder.then(literal("list").executes(context -> {
			if (TargetListManager.getInstance().getData().isEmpty()) {
				this.print("Target list is empty.");
			} else {
				this.print("Targets: " + String.join(", ", TargetListManager.getInstance().getData()));
			}
			return this.SINGLE_SUCCESS;
		}));

		builder.then(literal("add").then(argument("player", AnyNameArgument.create()).executes(context -> {
			String nickname = context.getArgument("player", String.class);
			if (TargetListManager.getInstance().contains(nickname)) {
				this.print("Target already exists.");
			} else {
				TargetListManager.getInstance().add(nickname);
				this.print("Target Added");
			}
			return this.SINGLE_SUCCESS;
		})));

		builder.then(literal("remove").then(argument("player", StrictlyTargetArgument.create()).executes(context -> {
			String nickname = context.getArgument("player", String.class);
			if (!TargetListManager.getInstance().contains(nickname)) {
				this.print("Target not found.");
			} else {
				TargetListManager.getInstance().remove(nickname);
				this.print(nickname + " removed from targets.");
			}
			return this.SINGLE_SUCCESS;
		})));
	}
}
