package moonward.free.api.mixins;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import moonward.free.Moonward;
import moonward.free.api.events.impl.LivingItemEvent;
import moonward.free.utils.network.ChatUtil;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.ItemPickupAnimationS2CPacket;
import net.minecraft.util.Formatting;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientPlayNetworkHandler.class})
public abstract class ClientPlayNetworkHandlerMixin {
   @Inject(
      method = {"sendChatMessage"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void sendChatMessage(@NotNull String message, CallbackInfo ci) {
      if (message.startsWith(Moonward.instance.commandManager.getText()) && !Moonward.instance.panic) {
         try {
            Moonward.instance.commandManager.getCommandDispatcher().execute(message.substring(Moonward.instance.commandManager.getText().length()), Moonward.instance.commandManager.getCommandSource());
         } catch (CommandSyntaxException var4) {
            String var10000 = String.valueOf(Formatting.RED);
            ChatUtil.sendClientMessage(var10000 + var4.getMessage());
         }

         ci.cancel();
      }

   }

   @Inject(
      method = {"onItemPickupAnimation"},
      at = {@At(
   value = "INVOKE_ASSIGN",
   target = "Lnet/minecraft/entity/ItemEntity;getStack()Lnet/minecraft/item/ItemStack;"
)}
   )
   private void onPickup(ItemPickupAnimationS2CPacket packet, CallbackInfo ci) {
      if (this instanceof ClientPlayNetworkHandler var4) {
         if (var4.getWorld() != null) {
            Entity var6 = var4.getWorld().getEntityById(packet.getCollectorEntityId());
            if (var6 instanceof LivingEntity) {
               LivingEntity var5 = (LivingEntity)var6;
               Entity var7 = var4.getWorld().getEntityById(packet.getEntityId());
               if (var7 instanceof ItemEntity) {
                  ItemEntity var8 = (ItemEntity)var7;
                  ItemStack var9 = var8.getStack();
                  Moonward.instance.eventHandler.post(new LivingItemEvent(var5, var9));
               }
            }
         }
      }

   }
}
