package evil.hatred.client.modules.impl.movement;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.player.other.MovementInputEvent;
import evil.hatred.api.event.events.player.other.UpdateEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.utils.player.DirectionalInput;
import evil.hatred.api.utils.player.MoveUtil;
import net.minecraft.block.BlockState;
import net.minecraft.block.StairsBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

@ModuleRegister(name = "Fast Stairs", category = Category.MOVEMENT)
public class FastStairs extends Module {
	private static final FastStairs INSTANCE = new FastStairs();
	private static final int JUMP_DELAY = 3;

	private int jumpDelay;
	private double lastY;

	private FastStairs() {
	}

	@Override
	public void onEnable() {
		this.jumpDelay = 0;
		this.lastY = mc.player != null ? mc.player.getY() : 0.0;
	}

	@Override
	public void onEvent() {
		EventListener movementInputEvent = MovementInputEvent.getInstance().subscribe(new Listener<>(event -> {
			if (this.jumpDelay > 0) {
				this.jumpDelay--;
			}
			if (this.shouldAutoJump(event.getDirectionalInput())) {
				event.setJump(true);
				this.jumpDelay = JUMP_DELAY;
			}
		}));
		EventListener updateEvent = UpdateEvent.INSTANCE.subscribe(new Listener<>(event -> {
			if (mc.player != null) {
				this.lastY = mc.player.getY();
			}
		}));
		this.addEvents(movementInputEvent, updateEvent);
	}

	private boolean shouldAutoJump(DirectionalInput input) {
		if (mc.player == null || mc.world == null) {
			return false;
		}
		return this.canAutoJump(input) && this.isOnOrNearStairs(input);
	}

	private boolean canAutoJump(DirectionalInput input) {
		return mc.player.isOnGround()
			&& this.jumpDelay <= 0
			&& mc.player.getY() >= this.lastY - 0.03
			&& input.isMoving()
			&& !mc.player.isSneaking()
			&& !mc.player.isTouchingWater()
			&& !mc.player.isInLava()
			&& !mc.player.isClimbing()
			&& !mc.player.isGliding()
			&& !mc.player.hasVehicle();
	}

	private boolean isOnOrNearStairs(DirectionalInput input) {
		Vec3d lookAhead = this.getMovementDirection(input).multiply(0.65);
		BlockPos ahead = BlockPos.ofFloored(mc.player.getPos().add(lookAhead.x, 0.0, lookAhead.z));
		return this.isStairs(ahead) || this.isStairs(ahead.up());
	}

	private Vec3d getMovementDirection(DirectionalInput input) {
		float forward = input.isForwards() ? 1.0F : input.isBackwards() ? -1.0F : 0.0F;
		float sideways = input.isLeft() ? 1.0F : input.isRight() ? -1.0F : 0.0F;
		double direction = MoveUtil.direction(mc.player.getYaw(), forward, sideways);
		return new Vec3d(-Math.sin(direction), 0.0, Math.cos(direction));
	}

	private boolean isStairs(BlockPos pos) {
		BlockState state = mc.world.getBlockState(pos);
		return state.getBlock() instanceof StairsBlock;
	}

	public static FastStairs getInstance() {
		return INSTANCE;
	}
}
