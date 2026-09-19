package evil.hatred.client.commands;

import ru.metaculture.sdk.Compile;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import evil.hatred.api.command.Command;
import evil.hatred.api.command.CommandRegister;
import evil.hatred.api.system.configs.FriendManager;
import evil.hatred.client.commands.arguments.AnyNameArgument;
import evil.hatred.client.commands.arguments.StrictlyFriendArgument;
import net.minecraft.command.CommandSource;

@CommandRegister(name = "friend")
public class CommandFriend extends Command {
	@Override
	@Compile
	public void execute(LiteralArgumentBuilder<CommandSource> builder) {
		builder.then(literal("clear").executes(context -> {
			if (!FriendManager.getInstance().getData().isEmpty()) {
				FriendManager.getInstance().clear();
				this.print("Friend list cleared.");
			} else {
				this.print("Friend list is empty.");
			}
			return this.SINGLE_SUCCESS;
		}));

		builder.then(literal("list").executes(context -> {
			if (FriendManager.getInstance().getData().isEmpty()) {
				this.print("Friend list is empty.");
			} else {
				this.print("Friends: " + String.join(", ", FriendManager.getInstance().getData()));
			}
			return this.SINGLE_SUCCESS;
		}));

		builder.then(literal("add").then(argument("player", AnyNameArgument.create()).executes(context -> {
			String nickname = context.getArgument("player", String.class);
			if (FriendManager.getInstance().contains(nickname)) {
				this.print(nickname + " is already in friends.");
			} else {
				FriendManager.getInstance().add(nickname);
				this.print(nickname + " added to friends.");
			}
			return this.SINGLE_SUCCESS;
		})));

		builder.then(literal("remove").then(argument("player", StrictlyFriendArgument.create()).executes(context -> {
			String nickname = context.getArgument("player", String.class);
			if (!FriendManager.getInstance().contains(nickname)) {
				this.print(nickname + " is not in friends.");
			} else {
				FriendManager.getInstance().remove(nickname);
				this.print(nickname + " removed from friends.");
			}
			return this.SINGLE_SUCCESS;
		})));
	}
}
