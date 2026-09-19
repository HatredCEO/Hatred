package evil.hatred.mixins.input;

import evil.hatred.api.utils.rotation.FreeLookComponent;
import evil.hatred.client.services.AimRecordService;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.util.math.Smoother;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public abstract class MixinMouseFreeLook {
    @Shadow @Final private MinecraftClient client;
    @Shadow private double cursorDeltaX;
    @Shadow private double cursorDeltaY;
    @Shadow @Final private Smoother cursorXSmoother;
    @Shadow @Final private Smoother cursorYSmoother;

    @Inject(method = "updateMouse", at = @At("HEAD"), cancellable = true)
    private void onUpdateMouse(double timeDelta, CallbackInfo ci) {
        if (client.player == null) {
            return;
        }

        double sensitivity = client.options.getMouseSensitivity().getValue() * 0.6 + 0.2;
        double scaled = sensitivity * sensitivity * sensitivity * 8.0;
        double yawDelta;
        double pitchDelta;

        if (client.options.smoothCameraEnabled) {
            yawDelta = cursorXSmoother.smooth(cursorDeltaX * scaled, timeDelta * scaled);
            pitchDelta = cursorYSmoother.smooth(cursorDeltaY * scaled, timeDelta * scaled);
        } else if (client.options.getPerspective().isFirstPerson() && client.player.isUsingSpyglass()) {
            cursorXSmoother.clear();
            cursorYSmoother.clear();
            yawDelta = cursorDeltaX * sensitivity * sensitivity * sensitivity;
            pitchDelta = cursorDeltaY * sensitivity * sensitivity * sensitivity;
        } else {
            cursorXSmoother.clear();
            cursorYSmoother.clear();
            yawDelta = cursorDeltaX * scaled;
            pitchDelta = cursorDeltaY * scaled;
        }

        int invert = client.options.getInvertYMouse().getValue() ? -1 : 1;
        pitchDelta *= invert;

        if (Math.abs(yawDelta) > 0.01 || Math.abs(pitchDelta) > 0.01) {
            evil.hatred.client.modules.impl.combat.KillAura.lastPhysicalMoveTime = System.currentTimeMillis();
        }

        boolean cancelled = FreeLookComponent.onLook(yawDelta, pitchDelta);
        if (!cancelled) {
            AimRecordService.getInstance().recordMouseTurn(yawDelta, pitchDelta);
            client.getTutorialManager().onUpdateMouse(yawDelta, pitchDelta);
            client.player.changeLookDirection(yawDelta, pitchDelta);
        }

        cursorDeltaX = 0.0;
        cursorDeltaY = 0.0;
        ci.cancel();
    }
}
