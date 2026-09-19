package evil.hatred.client.modules.impl.other;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.player.other.UpdateEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.SliderSetting;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@ModuleRegister(name = "PacketMine", category = Category.OTHER)
public class PacketMine extends Module {
    private static final PacketMine INSTANCE = new PacketMine();

    private final SliderSetting speed = new SliderSetting("Speed")
            .value(67.0F)
            .range(1.0F, 100.0F)
            .step(1.0F);

    private BlockPos currentPos;
    private Direction currentSide;
    private long lastUpdateTime;
    private float mineCredit;

    private PacketMine() {
        this.addSettings(this.speed);
    }

    @Override
    public void onEnable() {
        this.reset();
    }

    @Override
    public void onDisable() {
        this.reset();
    }

    @Override
    public void onEvent() {
        EventListener update = UpdateEvent.getInstance().subscribe(new Listener<UpdateEvent>(event -> this.onUpdate()));
        this.addEvents(update);
    }

    private void onUpdate() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null || mc.getNetworkHandler() == null) {
            this.resetTarget();
            return;
        }
        if (!(mc.crosshairTarget instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
            this.resetTarget();
            return;
        }

        BlockPos pos = hit.getBlockPos().toImmutable();
        BlockState state = mc.world.getBlockState(pos);
        if (state.isAir() || !mc.world.isInBuildLimit(pos)) {
            this.resetTarget();
            return;
        }

        Direction side = hit.getSide();
        boolean newTarget = !pos.equals(this.currentPos) || side != this.currentSide;
        if (newTarget) {
            this.currentPos = pos;
            this.currentSide = side;
            this.mineCredit = Math.max(this.mineCredit, 1.0F);
        }

        this.updateMineCredit();
        int attempts = Math.min(10, (int) this.mineCredit);
        if (attempts <= 0) {
            return;
        }

        this.mineCredit -= attempts;
        for (int i = 0; i < attempts; i++) {
            this.packetMine(pos, side);
        }
        mc.player.swingHand(Hand.MAIN_HAND);
    }

    private void updateMineCredit() {
        long now = System.currentTimeMillis();
        if (this.lastUpdateTime == 0L) {
            this.lastUpdateTime = now;
            return;
        }

        long elapsed = Math.max(0L, now - this.lastUpdateTime);
        this.lastUpdateTime = now;
        this.mineCredit = Math.min(20.0F, this.mineCredit + this.speed.getValue() * elapsed / 1000.0F);
    }

    private void packetMine(BlockPos pos, Direction side) {
        mc.interactionManager.sendSequencedPacket(mc.world, sequence -> new PlayerActionC2SPacket(
                PlayerActionC2SPacket.Action.START_DESTROY_BLOCK,
                pos,
                side,
                sequence
        ));
        mc.interactionManager.sendSequencedPacket(mc.world, sequence -> new PlayerActionC2SPacket(
                PlayerActionC2SPacket.Action.STOP_DESTROY_BLOCK,
                pos,
                side,
                sequence
        ));
    }

    private void resetTarget() {
        this.currentPos = null;
        this.currentSide = null;
        this.mineCredit = 0.0F;
        this.lastUpdateTime = 0L;
    }

    private void reset() {
        this.resetTarget();
    }

    public static PacketMine getInstance() {
        return INSTANCE;
    }
}
