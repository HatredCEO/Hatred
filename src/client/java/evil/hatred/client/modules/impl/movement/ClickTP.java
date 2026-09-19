package evil.hatred.client.modules.impl.movement;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.PostTickEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.SliderSetting;
import net.minecraft.block.BlockState;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;

@ModuleRegister(name = "Click TP", category = Category.MOVEMENT)
public class ClickTP extends Module {
    private static final ClickTP INSTANCE = new ClickTP();

    private final SliderSetting maxDistance = new SliderSetting("Max Distance").value(5.0F).range(1.0F, 200.0F).step(0.1F);

    private ClickTP() {
        addSettings(maxDistance);
    }

    @Override
    public void onEvent() {
        EventListener tickEvent = PostTickEvent.getInstance().subscribe(new Listener<>(event -> onTick()));
        addEvents(tickEvent);
    }

    private void onTick() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) {
            return;
        }

        if (mc.player.isUsingItem()) {
            return;
        }

        if (!mc.options.useKey.isPressed()) {
            return;
        }

        HitResult hitResult = mc.player.raycast(maxDistance.getValue(), 1.0f / 20.0f, false);

        if (hitResult.getType() == HitResult.Type.ENTITY
                && hitResult instanceof EntityHitResult entityHit
                && mc.player.interact(entityHit.getEntity(), Hand.MAIN_HAND) != ActionResult.PASS) {
            return;
        }

        if (hitResult.getType() != HitResult.Type.BLOCK || !(hitResult instanceof BlockHitResult blockHitResult)) {
            return;
        }

        BlockPos pos = blockHitResult.getBlockPos();
        Direction side = blockHitResult.getSide();

        if (mc.world.getBlockState(pos).onUse(mc.world, mc.player, blockHitResult) != ActionResult.PASS) {
            return;
        }

        BlockState state = mc.world.getBlockState(pos);

        VoxelShape shape = state.getCollisionShape(mc.world, pos);
        if (shape.isEmpty()) shape = state.getOutlineShape(mc.world, pos);

        double height = shape.isEmpty() ? 1 : shape.getMax(Direction.Axis.Y);

        mc.player.setPosition(pos.getX() + 0.5 + side.getOffsetX(), pos.getY() + height, pos.getZ() + 0.5 + side.getOffsetZ());
    }

    public static ClickTP getInstance() {
        return INSTANCE;
    }
}
