package moonward.free.api.mixins;

import moonward.free.Moonward;
import moonward.free.modules.impl.misc.NameProtect;
import moonward.free.utils.other.ClientUtil07;
import net.minecraft.client.MinecraftClient;
import net.minecraft.scoreboard.Team;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin({Team.class})
public class TeamMixin {
   @ModifyArg(
      method = {"decorateName(Lnet/minecraft/text/Text;)Lnet/minecraft/text/MutableText;"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/text/MutableText;append(Lnet/minecraft/text/Text;)Lnet/minecraft/text/MutableText;",
   ordinal = 0
),
      index = 0
   )
   private Text modify(Text original) {
      if (MinecraftClient.getInstance().player == null) {
         return original;
      } else {
         NameProtect var2 = (NameProtect)Moonward.instance.moduleManager.getList(NameProtect.class);
         if (var2 != null && var2.isEnabled()) {
            String var3 = MinecraftClient.getInstance().player.getName().getString();
            String var4 = var2.getBooleanSetting(var3);
            return var3.equals(var4) ? original : ClientUtil07.createText01(original, var3, var4);
         } else {
            return original;
         }
      }
   }
}
