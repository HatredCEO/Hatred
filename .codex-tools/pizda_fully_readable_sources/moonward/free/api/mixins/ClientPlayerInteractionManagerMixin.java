package moonward.free.api.mixins;

import moonward.free.Moonward;
import moonward.free.api.events.impl.AttackEntityEvent;
import moonward.free.api.events.impl.InventoryClickEvent;
import moonward.free.modules.api.Module;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.slot.SlotActionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientPlayerInteractionManager.class})
public abstract class ClientPlayerInteractionManagerMixin {
   @Inject(
      method = {"attackEntity"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void attackEntity(PlayerEntity player, Entity target, CallbackInfo ci) {
      try {
         if (player != null && target != null) {
            AttackEntityEvent var4 = new AttackEntityEvent(player, target);
            Moonward.instance.eventHandler.post(var4);
            if (var4.isCancelled()) {
               ci.cancel();
            }
         }
      } catch (Exception var5) {
      }

   }

   @Inject(
      method = {"clickSlot"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void clickSlotHook(int syncId, int slotId, int button, SlotActionType actionType, PlayerEntity player, CallbackInfo ci) {
      if (!Module.isInputBlocked()) {
         InventoryClickEvent var7 = new InventoryClickEvent(actionType, slotId, button, syncId);
         Moonward.instance.eventHandler.post(var7);
         if (var7.isCancelled()) {
            ci.cancel();
         }

      }
   }
}
