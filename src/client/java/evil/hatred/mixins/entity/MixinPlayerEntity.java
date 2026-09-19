/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.util.math.Vec3d
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package evil.hatred.mixins.entity;

import evil.hatred.api.event.events.player.move.TravelEvent;
import evil.hatred.api.event.events.player.world.AttackEvent;
import evil.hatred.api.system.backend.SharedClass;
import evil.hatred.mixins.entity.MixinLivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={PlayerEntity.class})
public abstract class MixinPlayerEntity
extends MixinLivingEntity {
    @Inject(method={"attack"}, at={@At(value="HEAD")})
    public void attackEventHook(Entity target, CallbackInfo ci) {
        if (SharedClass.player() == null) {
            return;
        }
        if ((PlayerEntity)(Object)this == SharedClass.player()) {
            AttackEvent.getInstance().call(new AttackEvent.AttackEventData(target));
        }
    }

    @Inject(method={"travel"}, at={@At(value="HEAD")})
    public void travelHook(Vec3d movementInput, CallbackInfo ci) {
        if ((PlayerEntity)(Object)this != SharedClass.player()) {
            return;
        }
        TravelEvent.getInstance().call();
    }
}

