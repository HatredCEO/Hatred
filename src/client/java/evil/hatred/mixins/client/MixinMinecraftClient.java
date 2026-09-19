/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.RunArgs
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.util.ActionResult
 *  net.minecraft.util.Hand
 *  net.minecraft.util.hit.BlockHitResult
 *  net.minecraft.util.hit.EntityHitResult
 *  net.minecraft.util.hit.HitResult
 *  net.minecraft.util.math.Direction
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.util.math.Vec3i
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package evil.hatred.mixins.client;

import evil.hatred.Hatred;
import evil.hatred.api.event.events.client.GameLoopEvent;
import evil.hatred.api.event.events.client.PostTickEvent;
import evil.hatred.api.event.events.client.TickEvent;
import evil.hatred.api.system.backend.SharedClass;
import evil.hatred.client.modules.impl.player.BetterPainting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.RunArgs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={MinecraftClient.class})
public class MixinMinecraftClient {
    @Unique
    private long lastHookTime = Util.getMeasuringTimeNano();
    @Unique
    private int accumulatedCalls = 0;
    @Inject(method={"render"}, at={@At(value="HEAD")})
    public void gameLoopHook(boolean tick, CallbackInfo ci) {
        long timeNano = Util.getMeasuringTimeNano();
        long deltaTime = timeNano - this.lastHookTime;
        this.accumulatedCalls += (int)(deltaTime / 4_166_666L);
        this.lastHookTime += (long)this.accumulatedCalls * 4_166_666L;

        for (this.accumulatedCalls = Math.min(this.accumulatedCalls, 240); this.accumulatedCalls > 0; --this.accumulatedCalls) {
            GameLoopEvent.getInstance().call();
        }
    }

    @Inject(method={"tick"}, at={@At(value="HEAD")})
    public void preTickHook(CallbackInfo ci) {
        if (SharedClass.player() == null) {
            return;
        }
        TickEvent.getInstance().call();
    }

    @Inject(method={"tick"}, at={@At(value="RETURN")})
    public void postTickHook(CallbackInfo ci) {
        if (SharedClass.player() == null) {
            return;
        }
        PostTickEvent.getInstance().call();
    }

    @Inject(method={"close"}, at={@At(value="HEAD")})
    public void closeHook(CallbackInfo ci) {
        Hatred.getInstance().onClose();
    }

    @Inject(method={"doItemUse"}, at={@At(value="HEAD")}, cancellable=true)
    private void doItemUseHead(CallbackInfo ci) {
        MinecraftClient client = (MinecraftClient)(Object)this;
        if (this.placeBetterPainting(client, ci)) {
            return;
        }
    }

    @Inject(method={"<init>"}, at={@At(value="RETURN")})
    public void initHook(RunArgs args, CallbackInfo ci) {
        Hatred.getInstance().postLoad();
    }

    @Unique
    private boolean placeBetterPainting(MinecraftClient client, CallbackInfo ci) {
        ActionResult result;
        EntityHitResult entityHit;
        if (client == null || client.player == null || client.world == null || client.interactionManager == null) {
            return false;
        }
        BetterPainting betterPainting = BetterPainting.getInstance();
        if (!betterPainting.shouldHandlePainting()) {
            return false;
        }
        HitResult current = client.crosshairTarget;
        if (current == null) {
            return false;
        }
        BlockHitResult target = null;
        if (current instanceof BlockHitResult) {
            BlockHitResult blockHit = (BlockHitResult)current;
            if (betterPainting.isCobweb(client.world.getBlockState(blockHit.getBlockPos()))) {
                target = betterPainting.skipCobwebs(1.0f, blockHit);
            }
        } else if (current instanceof EntityHitResult && (entityHit = (EntityHitResult)current).getEntity() instanceof PlayerEntity) {
            BlockHitResult hit = betterPainting.raycastFromCamera(1.0f, null);
            if (hit != null && betterPainting.isCobweb(client.world.getBlockState(hit.getBlockPos()))) {
                hit = betterPainting.skipCobwebs(1.0f, hit);
            }
            target = hit;
        }
        if (target == null) {
            return false;
        }
        BlockHitResult placeHit = target;
        Entity cameraEntity = client.getCameraEntity();
        if (cameraEntity != null) {
            Vec3d center = Vec3d.ofCenter((Vec3i)target.getBlockPos());
            Vec3d cameraPos = cameraEntity.getCameraPosVec(1.0f);
            Direction side = betterPainting.horizontalFaceTowardCamera(center, cameraPos);
            Vec3d hitPos = center.add((double)side.getOffsetX() * 0.5, (double)side.getOffsetY() * 0.5, (double)side.getOffsetZ() * 0.5);
            placeHit = new BlockHitResult(hitPos, side, target.getBlockPos(), false);
        }
        if ((result = client.interactionManager.interactBlock(client.player, Hand.MAIN_HAND, placeHit)).isAccepted()) {
            client.player.swingHand(Hand.MAIN_HAND);
        }
        ci.cancel();
        return true;
    }
}

