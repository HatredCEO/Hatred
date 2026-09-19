package evil.hatred.api.system.interfaces;

import net.minecraft.util.PlayerInput;

public interface IPlayerInput {
    default PlayerInput hatred$getUntransformedInput() {
        return this.evelina$getUntransformed();
    }

    default PlayerInput evelina$getUntransformed() {
        return this.hatred$getUntransformedInput();
    }
}
