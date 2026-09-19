/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  net.minecraft.block.BlockState
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.projectile.ProjectileUtil
 *  net.minecraft.util.hit.BlockHitResult
 *  net.minecraft.util.hit.EntityHitResult
 *  net.minecraft.util.hit.HitResult$Type
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.world.BlockView
 *  net.minecraft.world.RaycastContext
 *  net.minecraft.world.RaycastContext$FluidHandling
 *  net.minecraft.world.RaycastContext$ShapeType
 */
package evil.hatred.api.utils.rotation;

import evil.hatred.api.system.interfaces.QuickImports;
import evil.hatred.api.utils.rotation.manager.Rotation;
import java.util.function.Predicate;
import lombok.Generated;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.RaycastContext;

public final class RaytracingUtil
implements QuickImports {
    private static boolean shouldBlockHitCancel(Vec3d start, Vec3d entityPos, BlockHitResult blockHit) {
        if (blockHit == null || blockHit.getType() != HitResult.Type.BLOCK) {
            return false;
        }
        if (RaytracingUtil.mc.world == null) {
            return false;
        }
        BlockState blockState = RaytracingUtil.mc.world.getBlockState(blockHit.getBlockPos());
        if (blockState == null) {
            return false;
        }
        if (!blockState.getCollisionShape((BlockView)RaytracingUtil.mc.world, blockHit.getBlockPos()).isEmpty()) {
            Vec3d blockPos = blockHit.getPos();
            return blockPos.squaredDistanceTo(start) < entityPos.squaredDistanceTo(start);
        }
        return false;
    }

    public static BlockHitResult raycast(Rotation rotation, double range, boolean includeFluids, float tickDelta) {
        return evil.hatred.api.utils.player.combat.RaytraceUtil.raycast(
                RaytracingUtil.mc.player.getCameraPosVec(tickDelta),
                range,
                rotation,
                includeFluids
        );
    }

    public static BlockHitResult raycast(double range, boolean includeFluids, Vec3d start, Vec3d direction, Entity entity) {
        Vec3d end = start.add(direction.x * range, direction.y * range, direction.z * range);
        return RaytracingUtil.mc.world.raycast(new RaycastContext(start, end, RaycastContext.ShapeType.OUTLINE, includeFluids ? RaycastContext.FluidHandling.ANY : RaycastContext.FluidHandling.NONE, entity));
    }

    public static EntityHitResult raytraceEntity(double range, Rotation rotation, boolean ignoreWalls) {
        return RaytracingUtil.raytraceEntity(range, rotation, ignoreWalls, entity -> true, 0.0f);
    }

    public static EntityHitResult raytraceEntity(double range, Rotation rotation, boolean ignoreWalls, float expand) {
        return RaytracingUtil.raytraceEntity(range, rotation, ignoreWalls, entity -> true, expand);
    }

    public static EntityHitResult raytraceEntity(double range, Rotation rotation, boolean ignoreWalls, Predicate<Entity> filter, float expand) {
        return evil.hatred.api.utils.player.combat.RaytraceUtil.raytraceEntity(
                range,
                rotation,
                entity -> entity.canHit() && entity.isAlive() && filter.test(entity)
        );
    }

    @Generated
    private RaytracingUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
