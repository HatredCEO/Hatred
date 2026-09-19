package evil.hatred.client.commands;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import evil.hatred.api.command.Command;
import evil.hatred.api.command.CommandRegister;
import evil.hatred.client.commands.arguments.AnyNameArgument;
import evil.hatred.client.services.TpGrimService;
import net.minecraft.command.CommandSource;

@CommandRegister(name = "tp")
public class CommandTp extends Command {
    @Override
    public void execute(LiteralArgumentBuilder<CommandSource> builder) {
        builder.executes(context -> {
            this.printHelp();
            return this.SINGLE_SUCCESS;
        });

        builder.then(literal("help").executes(context -> {
            this.printHelp();
            return this.SINGLE_SUCCESS;
        }));

        builder.then(literal("stop").executes(context -> {
            TpGrimService.getInstance().stop();
            return this.SINGLE_SUCCESS;
        }));

        builder.then(literal("status").executes(context -> {
            TpGrimService.getInstance().status();
            return this.SINGLE_SUCCESS;
        }));

        builder.then(literal("to").then(argument("player", AnyNameArgument.create()).executes(context -> {
            String player = context.getArgument("player", String.class);
            TpGrimService.getInstance().startToPlayer(player);
            return this.SINGLE_SUCCESS;
        })));

        builder.then(argument("player", AnyNameArgument.create()).executes(context -> {
            String player = context.getArgument("player", String.class);
            TpGrimService.getInstance().startToPlayer(player);
            return this.SINGLE_SUCCESS;
        }));

        builder.then(argument("x", DoubleArgumentType.doubleArg()).then(argument("y", DoubleArgumentType.doubleArg()).then(argument("z", DoubleArgumentType.doubleArg()).executes(context -> {
            double x = DoubleArgumentType.getDouble(context, "x");
            double y = DoubleArgumentType.getDouble(context, "y");
            double z = DoubleArgumentType.getDouble(context, "z");
            TpGrimService.getInstance().start(x, y, z);
            return this.SINGLE_SUCCESS;
        }))));
    }

    private void printHelp() {
        this.print(".tp <x> <y> <z> | .tp <player> | .tp to <player> | .tp stop | .tp status");
    }
}
