package evil.hatred.mixins.render;

import evil.hatred.api.utils.other.TimerManager;
import it.unimi.dsi.fastutil.floats.FloatUnaryOperator;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(RenderTickCounter.Dynamic.class)
public class RenderTickCounterDynamicMixin {
    @Redirect(
            method = "beginRenderTick(J)I",
            at = @At(
                    value = "INVOKE",
                    target = "Lit/unimi/dsi/fastutil/floats/FloatUnaryOperator;apply(F)F"
            )
    )
    private float timerModify(FloatUnaryOperator operator, float tickTime) {
        float msPerTick = operator.apply(tickTime);

        if (TimerManager.getTimer() != 1.0f) {
            return msPerTick / TimerManager.getTimer();
        }

        return msPerTick;
    }
}
