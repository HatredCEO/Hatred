package evil.hatred.client.commands;

import ru.metaculture.sdk.Compile;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import evil.hatred.api.command.Command;
import evil.hatred.api.command.CommandRegister;
import evil.hatred.api.utils.rotation.RotationComponent;
import evil.hatred.api.utils.rotation.manager.Rotation;
import net.minecraft.command.CommandSource;

@CommandRegister(name = "r")
public class RotationCommand extends Command {
    @Override
    @Compile
    public void execute(LiteralArgumentBuilder<CommandSource> builder) {
        builder.then(literal("yaw").then(argument("value", FloatArgumentType.floatArg(-180.0f, 180.0f)).executes(context -> {
            if (mc.player == null) {
                return this.SINGLE_SUCCESS;
            }

            float yaw = FloatArgumentType.getFloat(context, "value");
            RotationComponent.getInstance().stopRotation();
            RotationComponent.update(new Rotation(yaw, mc.player.getPitch()), 360.0f, 360.0f, 360.0f, 360.0f, 0, 999999, true);
            this.print("Yaw set to " + yaw);
            return this.SINGLE_SUCCESS;
        })));

        builder.then(literal("pitch").then(argument("value", FloatArgumentType.floatArg(-90.0f, 90.0f)).executes(context -> {
            if (mc.player == null) {
                return this.SINGLE_SUCCESS;
            }

            float pitch = FloatArgumentType.getFloat(context, "value");
            RotationComponent.getInstance().stopRotation();
            RotationComponent.update(new Rotation(mc.player.getYaw(), pitch), 360.0f, 360.0f, 360.0f, 360.0f, 0, 999999, true);
            this.print("Pitch set to " + pitch);
            return this.SINGLE_SUCCESS;
        })));
    }
}
