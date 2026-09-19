package evil.hatred.mixins.entity;

import evil.hatred.api.event.events.player.move.TravelEvent;
import evil.hatred.api.event.events.player.world.AttackEvent;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public class PlayerMixin {
	@Inject(method = "attack", at = @At("HEAD"))
	private void hatred$onAttack(Entity target, CallbackInfo ci) {
		if ((Object) this == MinecraftClient.getInstance().player) {
			AttackEvent.getInstance().call(new AttackEvent.AttackEventData(target));
		}
	}

	@Inject(method = "travel", at = @At("HEAD"))
	private void hatred$onTravel(Vec3d travelVector, CallbackInfo ci) {
		if ((Object) this == MinecraftClient.getInstance().player) {
			TravelEvent.getInstance().call();
		}
	}
}


