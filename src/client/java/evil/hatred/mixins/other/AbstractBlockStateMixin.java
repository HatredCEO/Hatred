package evil.hatred.mixins.other;

import evil.hatred.api.event.events.player.move.CollisionEvent;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractBlock.AbstractBlockState.class)
public class AbstractBlockStateMixin {
	@Inject(
		method = "getCollisionShape(Lnet/minecraft/world/BlockView;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/ShapeContext;)Lnet/minecraft/util/shape/VoxelShape;",
		at = @At("RETURN"),
		cancellable = true
	)
	private void hatred$onGetCollisionShape(BlockView level, BlockPos pos, ShapeContext context, CallbackInfoReturnable<VoxelShape> cir) {
		if (!CollisionEvent.INSTANCE.call()) {
			return;
		}

		VoxelShape originalShape = cir.getReturnValue();
		if (originalShape.isEmpty()) {
			return;
		}

		double minY = originalShape.getMin(net.minecraft.util.math.Direction.Axis.Y);
		double maxY = originalShape.getMax(net.minecraft.util.math.Direction.Axis.Y);
		if (maxY <= minY) {
			maxY = minY + 0.001D;
		}

		cir.setReturnValue(VoxelShapes.cuboid(0.0D, minY, 0.0D, 1.0E-6D, maxY, 1.0E-6D));
	}
}

