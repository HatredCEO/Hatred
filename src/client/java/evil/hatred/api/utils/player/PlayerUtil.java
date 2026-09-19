/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  net.minecraft.block.Block
 *  net.minecraft.block.Blocks
 *  net.minecraft.component.DataComponentTypes
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.hit.BlockHitResult
 *  net.minecraft.util.hit.HitResult$Type
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.util.math.Vec3i
 *  net.minecraft.world.RaycastContext
 *  net.minecraft.world.RaycastContext$FluidHandling
 *  net.minecraft.world.RaycastContext$ShapeType
 */
package evil.hatred.api.utils.player;

import evil.hatred.api.system.interfaces.QuickImports;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import lombok.Generated;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.RaycastContext;

public final class PlayerUtil
implements QuickImports {
    private static final Pattern namePattern = Pattern.compile("^\\w{3,16}$");

    public static boolean isEating() {
        return PlayerUtil.mc.player.isUsingItem() && PlayerUtil.mc.player.getActiveItem().getComponents().contains(DataComponentTypes.FOOD);
    }

    public static boolean canSee(Vec3d to) {
        BlockHitResult hitResult = PlayerUtil.mc.world.raycast(new RaycastContext(mc.getCameraEntity().getEyePos(), to, RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, mc.getCameraEntity()));
        return hitResult == null || hitResult.getType() == HitResult.Type.MISS;
    }

    public static boolean isAboveWater() {
        if (PlayerUtil.mc.player == null) {
            return false;
        }
        if (PlayerUtil.mc.world == null) {
            return false;
        }
        return PlayerUtil.mc.player.isSubmergedInWater() || PlayerUtil.mc.world.getBlockState(PlayerUtil.mc.player.getBlockPos().add(0, 0, 0)).getBlock() == Blocks.WATER;
    }

    public static boolean isInWeb() {
        if (PlayerUtil.mc.player == null) {
            return false;
        }
        Box playerBox = PlayerUtil.mc.player.getBoundingBox();
        BlockPos playerPosition = PlayerUtil.mc.player.getBlockPos();
        return PlayerUtil.getNearbyBlockPositions(playerPosition).stream().anyMatch(pos -> PlayerUtil.isBlockCobweb(playerBox, pos));
    }

    private static boolean isBlockCobweb(Box playerBox, BlockPos blockPos) {
        return playerBox.intersects(new Box(blockPos)) && PlayerUtil.mc.world != null && PlayerUtil.mc.world.getBlockState(blockPos).getBlock() == Blocks.COBWEB;
    }

    public static List<BlockPos> getNearbyBlockPositions(BlockPos center) {
        ArrayList<BlockPos> positions = new ArrayList<BlockPos>();
        for (int x = center.getX() - 2; x <= center.getX() + 2; ++x) {
            for (int y = center.getY() - 1; y <= center.getY() + 4; ++y) {
                for (int z = center.getZ() - 2; z <= center.getZ() + 2; ++z) {
                    positions.add(new BlockPos(x, y, z));
                }
            }
        }
        return positions;
    }

    public static Block getBlock(float x, float y, float z) {
        Vec3d pos = PlayerUtil.mc.player.getPos();
        return PlayerUtil.mc.world.getBlockState(new BlockPos(new Vec3i((int)(pos.x + (double)x), (int)(pos.y + (double)y), (int)(pos.z + (double)z)))).getBlock();
    }

    public static boolean hasCollisionWith(Entity entity) {
        return PlayerUtil.hasCollisionWith(entity, 0.0f);
    }

    public static boolean hasCollisionWith(Entity entity, float expand) {
        Box box = PlayerUtil.mc.player.getBoundingBox();
        Box targetbox = entity.getBoundingBox().expand((double)expand, 0.0, (double)expand);
        return box.maxX > targetbox.minX && box.maxY > targetbox.minY && box.maxZ > targetbox.minZ && box.minX < targetbox.maxX && box.minY < targetbox.maxY && box.minZ < targetbox.maxZ;
    }

    public static boolean isValidName(String name) {
        return namePattern.matcher(name).matches();
    }

    @Generated
    private PlayerUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}

