package evil.hatred.client.commands;

import ru.metaculture.sdk.Compile;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import evil.hatred.api.command.Command;
import evil.hatred.api.command.CommandRegister;
import evil.hatred.api.system.configs.StaffManager;
import evil.hatred.client.commands.arguments.AnyNameArgument;
import evil.hatred.client.commands.arguments.StrictlyStaffArgument;
import net.minecraft.command.CommandSource;

@CommandRegister(name = "staffs")
public class CommandStaffs extends Command {
	@Override
	@Compile
	public void execute(LiteralArgumentBuilder<CommandSource> builder) {
		builder.then(literal("clear").executes(context -> {
			if (!StaffManager.getInstance().getData().isEmpty()) {
				StaffManager.getInstance().clear();
				this.print("Staff list cleared.");
			} else {
				this.print("Staff list is empty.");
			}
			return this.SINGLE_SUCCESS;
		}));

		builder.then(literal("list").executes(context -> {
			if (StaffManager.getInstance().getData().isEmpty()) {
				this.print("Staff list is empty.");
			} else {
				this.print("Staffs: " + String.join(", ", StaffManager.getInstance().getData()));
			}
			return this.SINGLE_SUCCESS;
		}));

		builder.then(literal("add").then(argument("player", AnyNameArgument.create()).executes(context -> {
			String nickname = context.getArgument("player", String.class);
			if (StaffManager.getInstance().contains(nickname)) {
				this.print("This player is already in staff list.");
			} else {
				StaffManager.getInstance().add(nickname);
				this.print(nickname + " added to staff list.");
			}
			return this.SINGLE_SUCCESS;
		})));

		builder.then(literal("remove").then(argument("player", StrictlyStaffArgument.create()).executes(context -> {
			String nickname = context.getArgument("player", String.class);
			if (!StaffManager.getInstance().contains(nickname)) {
				this.print("Player not found in staff list.");
			} else {
				StaffManager.getInstance().remove(nickname);
				this.print(nickname + " removed from staff list.");
			}
			return this.SINGLE_SUCCESS;
		})));
	}
}
