/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.v2.WrapWithCondition
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.projectile.FishingBobberEntity
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 */
package evil.hatred.mixins.entity;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import evil.hatred.api.system.backend.SharedClass;
import evil.hatred.client.modules.impl.movement.NoPush;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value={FishingBobberEntity.class})
public abstract class MixinFishingBobberEntity {
    @WrapWithCondition(method={"handleStatus"}, at={@At(value="INVOKE", target="Lnet/minecraft/entity/projectile/FishingBobberEntity;pullHookedEntity(Lnet/minecraft/entity/Entity;)V")})
    private boolean noPushByFishingRodHook(FishingBobberEntity instance, Entity entity) {
        return entity != SharedClass.player() || !NoPush.getInstance().cancelFishingRod();
    }
}

