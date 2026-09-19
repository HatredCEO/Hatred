package org.figuramc.figura.backend2;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.resources.FiguraRuntimeResources;
import org.figuramc.figura.utils.FiguraClientCommandSource;

public class BackendCommands {
   public static LiteralArgumentBuilder<FiguraClientCommandSource> getCommand() {
      LiteralArgumentBuilder<FiguraClientCommandSource> backend = LiteralArgumentBuilder.literal("backend2");
      LiteralArgumentBuilder<FiguraClientCommandSource> connect = LiteralArgumentBuilder.literal("connect");
      connect.executes(context -> {
         NetworkStuff.reAuth();
         return 1;
      });
      backend.then(connect);
      LiteralArgumentBuilder<FiguraClientCommandSource> run = LiteralArgumentBuilder.literal("run");
      run.executes(context -> runRequest(context, ""));
      RequiredArgumentBuilder<FiguraClientCommandSource, String> request = RequiredArgumentBuilder.argument("request", StringArgumentType.greedyString());
      request.executes(context -> runRequest(context, StringArgumentType.getString(context, "request")));
      run.then(request);
      backend.then(run);
      LiteralArgumentBuilder<FiguraClientCommandSource> debug = LiteralArgumentBuilder.literal("debug");
      debug.executes(
         context -> {
            NetworkStuff.debug = !NetworkStuff.debug;
            FiguraMod.sendChatMessage(
               class_2561.method_43470("Backend Debug Mode set to: " + NetworkStuff.debug)
                  .method_27692(NetworkStuff.debug ? class_124.field_1060 : class_124.field_1061)
            );
            return 1;
         }
      );
      backend.then(debug);
      LiteralArgumentBuilder<FiguraClientCommandSource> resources = LiteralArgumentBuilder.literal("checkResources");
      resources.executes(
         context -> {
            ((FiguraClientCommandSource)context.getSource()).figura$sendFeedback(class_2561.method_43470("Checking for resources..."));
            FiguraRuntimeResources.init()
               .thenRun(() -> ((FiguraClientCommandSource)context.getSource()).figura$sendFeedback(class_2561.method_43470("Resources checked!")));
            return 1;
         }
      );
      backend.then(resources);
      return backend;
   }

   private static int runRequest(CommandContext<FiguraClientCommandSource> context, String request) {
      try {
         HttpAPI.runString(NetworkStuff.api.header(request).build(), (code, data) -> FiguraMod.sendChatMessage(class_2561.method_43470(data)));
         return 1;
      } catch (Exception var3) {
         ((FiguraClientCommandSource)context.getSource()).figura$sendError(class_2561.method_43470(var3.getMessage()));
         return 0;
      }
   }
}
