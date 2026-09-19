
package evil.hatred.mixins.input;

import evil.hatred.api.system.interfaces.IPlayerInput;
import net.minecraft.client.input.Input;
import net.minecraft.util.PlayerInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value={Input.class})
public abstract class MixinInput
implements IPlayerInput {
    @Unique
    protected PlayerInput untransformed = PlayerInput.DEFAULT;

    @Override
    public PlayerInput evelina$getUntransformed() {
        return this.untransformed;
    }
}

