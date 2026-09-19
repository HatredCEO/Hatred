package evil.hatred.client.commands;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import evil.hatred.api.command.Command;
import evil.hatred.api.command.CommandRegister;
import evil.hatred.client.services.TpGrimService;
import net.minecraft.command.CommandSource;

@CommandRegister(name = "vclipgrim")
public class CommandVClipGrim extends Command {
    @Override
    public void execute(LiteralArgumentBuilder<CommandSource> builder) {
        builder.executes(context -> {
            this.print(".vclipgrim <blocks>");
            return this.SINGLE_SUCCESS;
        });

        builder.then(argument("blocks", DoubleArgumentType.doubleArg()).executes(context -> {
            double blocks = DoubleArgumentType.getDouble(context, "blocks");
            TpGrimService.getInstance().vclip(blocks);
            return this.SINGLE_SUCCESS;
        }));
    }
}
