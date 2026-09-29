package evil.hatred.mixins.entity;

import evil.hatred.client.modules.impl.movement.ElytraBooster;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(FireworkRocketEntity.class)
public abstract class MixinFireworkRocketEntity {
    @Redirect(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/LivingEntity;setVelocity(Lnet/minecraft/util/math/Vec3d;)V",
                    ordinal = 0
            )
    )
    private void applyElytraBooster(LivingEntity entity, Vec3d velocity) {
        ElytraBooster booster = ElytraBooster.getInstance();
        if (booster.isEnabled() && entity == MinecraftClient.getInstance().player) {
            double speed = booster.getSpeed() - 0.03F;
            Vec3d rotation = entity.getRotationVector();
            Vec3d currentVelocity = entity.getVelocity();
            entity.setVelocity(currentVelocity.add(
                    rotation.x * 0.1 + (rotation.x * speed - currentVelocity.x) * 0.5,
                    rotation.y * 0.1 + (rotation.y * speed - currentVelocity.y) * 0.5,
                    rotation.z * 0.1 + (rotation.z * speed - currentVelocity.z) * 0.5
            ));
            return;
        }
        entity.setVelocity(velocity);
    }
}
