package moonward.free.api.mixins;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import moonward.free.Moonward;
import net.minecraft.client.gui.screen.ChatInputSuggestor;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.command.CommandSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ChatInputSuggestor.class})
public abstract class ChatInputSuggestorMixin {
   @Final
   @Shadow
   TextFieldWidget textField;
   @Shadow
   boolean completingSuggestions;
   @Shadow
   private ParseResults<CommandSource> parse;
   @Shadow
   private CompletableFuture<Suggestions> pendingSuggestions;
   @Shadow
   private ChatInputSuggestor.SuggestionWindow window;

   @Shadow
   public abstract void show(boolean var1);

   @Inject(
      method = {"refresh"},
      at = {@At(
   value = "INVOKE",
   target = "Lcom/mojang/brigadier/StringReader;canRead()Z",
   remap = false
)},
      cancellable = true
   )
   public void refresh(CallbackInfo ci, @Local StringReader reader) {
      String var3 = Moonward.instance.commandManager.getText();
      if (reader.canRead(var3.length()) && reader.getString().startsWith(var3, reader.getCursor()) && !Moonward.instance.panic) {
         reader.setCursor(reader.getCursor() + var3.length());
         CommandDispatcher var5 = Moonward.instance.commandManager.getCommandDispatcher();
         if (this.parse == null) {
            this.parse = var5.parse(reader, Moonward.instance.commandManager.getCommandSource());
         }

         int var4;
         if ((var4 = this.textField.getCursor()) >= 1 && (this.window == null || !this.completingSuggestions)) {
            this.pendingSuggestions = var5.getCompletionSuggestions(this.parse, var4);
            this.pendingSuggestions.thenRun(() -> {
               if (this.pendingSuggestions.isDone()) {
                  this.show(false);
               }

            });
         }

         ci.cancel();
      }

   }
}
