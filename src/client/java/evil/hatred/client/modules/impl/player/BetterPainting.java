/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  net.minecraft.block.Block
 *  net.minecraft.block.BlockState
 *  net.minecraft.block.CobwebBlock
 *  net.minecraft.block.TripwireBlock
 *  net.minecraft.block.VineBlock
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.decoration.painting.PaintingEntity
 *  net.minecraft.entity.projectile.ProjectileUtil
 *  net.minecraft.item.Items
 *  net.minecraft.util.hit.BlockHitResult
 *  net.minecraft.util.hit.EntityHitResult
 *  net.minecraft.util.hit.HitResult$Type
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.math.Direction
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.util.math.Vec3i
 *  net.minecraft.world.RaycastContext
 *  net.minecraft.world.RaycastContext$FluidHandling
 *  net.minecraft.world.RaycastContext$ShapeType
 */
package evil.hatred.client.modules.impl.player;

import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import lombok.Generated;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.CobwebBlock;
import net.minecraft.block.TripwireBlock;
import net.minecraft.block.VineBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.RaycastContext;

@ModuleRegister(name="Better Painting", category=Category.PLAYER)
public class BetterPainting
extends Module {
    private static final BetterPainting instance = new BetterPainting();

    @Override
    public void onEvent() {
    }

    public boolean shouldHandlePainting() {
        return this.isEnabled() && BetterPainting.mc.player != null && BetterPainting.mc.player.getMainHandStack().isOf(Items.PAINTING);
    }

    public boolean isPassThroughBlock(BlockState state) {
        if (state == null) {
            return false;
        }
        Block block = state.getBlock();
        return block instanceof CobwebBlock || block instanceof VineBlock || block instanceof TripwireBlock;
    }

    public boolean isCobweb(BlockState state) {
        return state != null && state.getBlock() instanceof CobwebBlock;
    }

    public BlockHitResult raycastFromCamera(float tickDelta, Vec3d startOverride) {
        double range;
        Vec3d direction;
        Vec3d end;
        if (BetterPainting.mc.world == null) {
            return null;
        }
        Entity cameraEntity = mc.getCameraEntity();
        if (cameraEntity == null) {
            return null;
        }
        Vec3d start = startOverride != null ? startOverride : cameraEntity.getCameraPosVec(tickDelta);
        BlockHitResult hitResult = BetterPainting.mc.world.raycast(new RaycastContext(start, end = start.add((direction = cameraEntity.getRotationVec(tickDelta)).multiply(range = BetterPainting.mc.player != null ? BetterPainting.mc.player.getBlockInteractionRange() : 4.5)), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, cameraEntity));
        if (hitResult instanceof BlockHitResult) {
            BlockHitResult blockHit = hitResult;
            if (hitResult.getType() == HitResult.Type.BLOCK) {
                return blockHit;
            }
        }
        return null;
    }

    public BlockHitResult skipPassThrough(float tickDelta, BlockHitResult initial) {
        if (BetterPainting.mc.world == null || initial == null) {
            return null;
        }
        if (!this.isPassThroughBlock(BetterPainting.mc.world.getBlockState(initial.getBlockPos()))) {
            return initial;
        }
        Vec3d start = this.offsetPastHit(initial);
        for (int i = 0; i < 8 && start != null; ++i) {
            BlockHitResult hit = this.raycastFromCamera(tickDelta, start);
            if (hit == null) {
                return null;
            }
            if (!this.isPassThroughBlock(BetterPainting.mc.world.getBlockState(hit.getBlockPos()))) {
                return hit;
            }
            start = this.offsetPastHit(hit);
        }
        return null;
    }

    public BlockHitResult skipCobwebs(float tickDelta, BlockHitResult initial) {
        if (BetterPainting.mc.world == null || initial == null) {
            return null;
        }
        if (!this.isCobweb(BetterPainting.mc.world.getBlockState(initial.getBlockPos()))) {
            return initial;
        }
        Vec3d start = this.offsetPastHit(initial);
        for (int i = 0; i < 8 && start != null; ++i) {
            BlockHitResult hit = this.raycastFromCamera(tickDelta, start);
            if (hit == null) {
                return null;
            }
            if (!this.isCobweb(BetterPainting.mc.world.getBlockState(hit.getBlockPos()))) {
                return hit;
            }
            start = this.offsetPastHit(hit);
        }
        return null;
    }

    public EntityHitResult raycastPainting(Vec3d start, Vec3d direction, double range) {
        if (BetterPainting.mc.player == null || start == null || direction == null) {
            return null;
        }
        Vec3d end = start.add(direction.multiply(range));
        return ProjectileUtil.raycast((Entity)BetterPainting.mc.player, (Vec3d)start, (Vec3d)end, (Box)BetterPainting.mc.player.getBoundingBox().stretch(direction.multiply(range)).expand(1.0), entity -> entity instanceof PaintingEntity && !entity.isSpectator() && entity.canHit(), (double)(range * range));
    }

    public Direction horizontalFaceTowardCamera(Vec3d blockCenter, Vec3d cameraPos) {
        double az;
        if (blockCenter == null || cameraPos == null) {
            return Direction.NORTH;
        }
        Vec3d toCam = cameraPos.subtract(blockCenter);
        double ax = Math.abs(toCam.x);
        if (ax >= (az = Math.abs(toCam.z))) {
            return toCam.x >= 0.0 ? Direction.EAST : Direction.WEST;
        }
        return toCam.z >= 0.0 ? Direction.SOUTH : Direction.NORTH;
    }

    public Vec3d offsetPastHit(BlockHitResult hit) {
        if (hit == null) {
            return null;
        }
        Direction side = hit.getSide().getOpposite();
        Vec3d center = Vec3d.ofCenter((Vec3i)hit.getBlockPos());
        return center.add((double)side.getOffsetX() * 0.51, (double)side.getOffsetY() * 0.51, (double)side.getOffsetZ() * 0.51);
    }

    @Generated
    public static BetterPainting getInstance() {
        return instance;
    }
}

