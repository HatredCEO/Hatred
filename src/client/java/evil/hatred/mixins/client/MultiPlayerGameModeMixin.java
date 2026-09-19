package evil.hatred.mixins.client;

import evil.hatred.api.event.events.player.world.ClickSlotEvent;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.slot.SlotActionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerInteractionManager.class)
public class MultiPlayerGameModeMixin {
	@Inject(method = "clickSlot", at = @At("HEAD"), cancellable = true)
	private void hatred$onHandleInventoryMouseClick(int syncId, int slotId, int button, SlotActionType clickType, PlayerEntity player, CallbackInfo ci) {
		ClickSlotEvent.ClickSlotEventData event = new ClickSlotEvent.ClickSlotEventData(clickType, slotId, button, syncId);
		if (ClickSlotEvent.getInstance().call(event)) {
			ci.cancel();
		}
	}
}


