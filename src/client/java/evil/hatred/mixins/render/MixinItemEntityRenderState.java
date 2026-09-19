package evil.hatred.mixins.render;

import evil.hatred.api.mixin.IItemEntityRenderState;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ItemEntityRenderState.class)
public abstract class MixinItemEntityRenderState implements IItemEntityRenderState {
    @Unique
    private boolean hatred$onGround;

    @Override
    public boolean hatred$isOnGround() {
        return hatred$onGround;
    }

    @Override
    public void hatred$setOnGround(boolean onGround) {
        this.hatred$onGround = onGround;
    }
}
