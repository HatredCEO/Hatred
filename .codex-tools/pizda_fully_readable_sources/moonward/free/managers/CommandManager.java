package moonward.free.managers;

import com.mojang.brigadier.CommandDispatcher;
import java.util.ArrayList;
import java.util.List;
import lombok.Generated;
import moonward.free.commands.Command;
import moonward.free.commands.impl.Command01;
import moonward.free.commands.impl.Command02;
import moonward.free.commands.impl.Command03;
import moonward.free.commands.impl.Command04;
import moonward.free.commands.impl.Command05;
import moonward.free.commands.impl.Command06;
import moonward.free.commands.impl.Command07;
import moonward.free.utils.MinecraftAccess;
import moonward.free.utils.network.ChatUtil;
import net.minecraft.client.network.ClientCommandSource;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.command.CommandSource;

public class CommandManager implements MinecraftAccess {
   public final CommandDispatcher<CommandSource> commandDispatcher = new CommandDispatcher();
   public final CommandSource commandSource;
   public final List<Command> list;
   public String text;

   public CommandManager() {
      this.commandSource = new ClientCommandSource((ClientPlayNetworkHandler)null, client);
      this.list = new ArrayList();
      this.text = ".";
      this.getCommandDispatcher(new Command03(), new Command07(), new Command02(), new Command05(), new Command04(), new Command01(), new Command06());
   }

   public void execute01(String message) {
      ChatUtil.sendClientMessage(message);
   }

   public void getCommandDispatcher(Command... command) {
      for(Command var5 : command) {
         var5.register(this.commandDispatcher);
         this.list.add(var5);
      }

   }

   @Generated
   public CommandDispatcher<CommandSource> getCommandDispatcher() {
      return this.commandDispatcher;
   }

   @Generated
   public CommandSource getCommandSource() {
      return this.commandSource;
   }

   @Generated
   public List<Command> getList() {
      return this.list;
   }

   @Generated
   public String getText() {
      return this.text;
   }

   @Generated
   public void setText(String prefix) {
      this.text = prefix;
   }
}
