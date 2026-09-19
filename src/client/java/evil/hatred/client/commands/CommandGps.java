package evil.hatred.client.commands;

import ru.metaculture.sdk.Compile;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import evil.hatred.api.command.Command;
import evil.hatred.api.command.CommandRegister;
import evil.hatred.api.system.client.GpsManager;
import net.minecraft.command.CommandSource;
import org.joml.Vector2i;

@CommandRegister(name = "gps")
public class CommandGps extends Command {
	@Override
	@Compile
	public void execute(LiteralArgumentBuilder<CommandSource> builder) {
		builder.then(literal("off").executes(context -> {
			if (GpsManager.getInstance().getGpsPosition() == null) {
				this.print("GPS is already disabled.");
			} else {
				GpsManager.getInstance().setGpsPosition(null);
				this.print("GPS route removed.");
			}
			return this.SINGLE_SUCCESS;
		}));

		builder.then(literal("add").then(argument("x", IntegerArgumentType.integer()).then(argument("z", IntegerArgumentType.integer()).executes(context -> {
			int x = IntegerArgumentType.getInteger(context, "x");
			int z = IntegerArgumentType.getInteger(context, "z");
			if (x == 0 && z == 0) {
				this.print("Zero coordinates are not allowed.");
			} else {
				Vector2i newPos = new Vector2i(x, z);
				if (newPos.equals(GpsManager.getInstance().getGpsPosition())) {
					this.print("This GPS point is already set.");
				} else {
					GpsManager.getInstance().setGpsPosition(newPos);
					this.print("GPS set to: " + newPos.x + " " + newPos.y);
				}
			}
			return this.SINGLE_SUCCESS;
		}))));
	}
}
