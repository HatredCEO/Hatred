package evil.hatred.api.event.events.player.world;

import evil.hatred.api.event.events.Event;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.BlockPos;

public final class BlockPlaceEvent extends Event<BlockPlaceEvent.Data> {
	public static final BlockPlaceEvent INSTANCE = new BlockPlaceEvent();

	private BlockPlaceEvent() {
	}

	public record Data(Block block, BlockState state, BlockPos pos, LivingEntity placer) {
	}
}

