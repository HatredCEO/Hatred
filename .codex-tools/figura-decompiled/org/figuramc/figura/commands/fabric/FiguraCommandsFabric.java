package org.figuramc.figura.commands.fabric;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import org.figuramc.figura.commands.FiguraCommands;

public class FiguraCommandsFabric {
   public static void init() {
      ClientCommandRegistrationCallback.EVENT
         .register((ClientCommandRegistrationCallback)(dispatcher, registryAccess) -> dispatcher.register(FiguraCommands.getCommandRoot()));
   }
}
