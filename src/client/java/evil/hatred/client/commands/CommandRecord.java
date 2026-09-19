package evil.hatred.client.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import evil.hatred.api.command.Command;
import evil.hatred.api.command.CommandRegister;
import evil.hatred.client.services.AimRecordService;
import net.minecraft.command.CommandSource;

@CommandRegister(name = "record")
public class CommandRecord extends Command {
    @Override
    public void execute(LiteralArgumentBuilder<CommandSource> builder) {
        builder.then(literal("start").executes(context -> {
            AimRecordService.getInstance().start();
            this.print("Aim record started. Hit/track a player manually, then use .record save <name>");
            return this.SINGLE_SUCCESS;
        }));

        builder.then(literal("save").then(argument("name", StringArgumentType.word()).executes(context -> {
            String name = StringArgumentType.getString(context, "name");
            AimRecordService.SaveResult result = AimRecordService.getInstance().save(name);
            this.print("Aim record saved as '" + result.name() + "'. Session samples: " + result.samples() + ". OTND: " + result.otndFile());
            return this.SINGLE_SUCCESS;
        })));

        builder.then(literal("stop").executes(context -> {
            AimRecordService.SaveResult result = AimRecordService.getInstance().save("default");
            this.print("Aim record saved as 'default'. Session samples: " + result.samples() + ". OTND: " + result.otndFile());
            return this.SINGLE_SUCCESS;
        }));

        builder.then(literal("status").executes(context -> {
            AimRecordService service = AimRecordService.getInstance();
            this.print("Aim record: "
                    + (service.isRecording() ? "recording" : "idle")
                    + ", session samples="
                    + service.getSessionSamples()
                    + ", session attacks="
                    + service.getSessionAttacks()
                    + ", total samples="
                    + service.getTotalSamplesOnDisk());
            return this.SINGLE_SUCCESS;
        }));

        builder.then(literal("clear").executes(context -> {
            AimRecordService.getInstance().clear();
            this.print("Aim record samples and profile cleared");
            return this.SINGLE_SUCCESS;
        }));
    }
}
