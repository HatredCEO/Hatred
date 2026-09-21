package evil.hatred.mixins.render;

import evil.hatred.api.event.events.render.CameraEvent;
import evil.hatred.api.event.events.render.CameraPositionEvent;
import evil.hatred.api.utils.rotation.FreeLookComponent;
import evil.hatred.client.modules.impl.player.FreeCamera;
import evil.hatred.client.modules.impl.render.Removals;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow
    protected abstract void setRotation(float yaw, float pitch);

    @Shadow
    protected abstract void setPos(Vec3d pos);

    @Redirect(
            method = "update",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/Camera;setRotation(FF)V"
            )
    )
    private void redirectSetRotation(Camera instance, float yaw, float pitch, BlockView area, Entity focusedEntity, boolean thirdPerson, boolean inverseView, float tickDelta) {
        FreeCamera freeCamera = FreeCamera.getInstance();
        if (freeCamera.isEnabled()) {
            this.setRotation(freeCamera.getFakeYaw(tickDelta), freeCamera.getFakePitch(tickDelta));
            return;
        }

        float[] values = FreeLookComponent.onCameraRotation(yaw, pitch);
        float newYaw = values[0];
        float newPitch = values[1];

        CameraEvent.Data event = new CameraEvent.Data(false, 4.0F, newYaw, newPitch);
        CameraEvent.INSTANCE.call(event);
        this.setRotation(event.getYaw(), event.getPitch());
    }

    @ModifyVariable(method = "setPos(Lnet/minecraft/util/math/Vec3d;)V", at = @At("HEAD"), argsOnly = true)
    private Vec3d modifyCameraPosition(Vec3d position) {
        CameraPositionEvent.Data event = new CameraPositionEvent.Data(position);
        CameraPositionEvent.INSTANCE.call(event);
        return event.getPos();
    }

    @Inject(method = "update", at = @At("TAIL"))
    private void updateFreeCameraPosition(BlockView area, Entity focusedEntity, boolean thirdPerson, boolean inverseView, float tickDelta, CallbackInfo ci) {
        FreeCamera freeCamera = FreeCamera.getInstance();
        Vec3d position = freeCamera.isEnabled() ? freeCamera.getCameraPosition(tickDelta) : null;
        if (position != null) {
            this.setPos(position);
        }
    }

    @Inject(method = "isThirdPerson", at = @At("HEAD"), cancellable = true)
    private void renderSelfInFreeCamera(CallbackInfoReturnable<Boolean> cir) {
        if (FreeCamera.getInstance().isEnabled()) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "getSubmersionType", at = @At("HEAD"), cancellable = true)
    private void onGetSubmersionType(CallbackInfoReturnable<CameraSubmersionType> cir) {
        if (Removals.getInstance().isWaterLavaOverlay()) {
            cir.setReturnValue(CameraSubmersionType.NONE);
        }
    }

    @Inject(method = "clipToSpace", at = @At("HEAD"), cancellable = true)
    private void onClipToSpace(float desiredCameraDistance, CallbackInfoReturnable<Float> cir) {
        if (Removals.getInstance().isCameraClip()) {
            cir.setReturnValue(desiredCameraDistance);
        }
    }
}
