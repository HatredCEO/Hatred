/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package evil.hatred.client.modules.impl.combat;

import evil.hatred.api.system.configs.FriendManager;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import lombok.Generated;
import net.minecraft.entity.Entity;

@ModuleRegister(name="No Friend Hurt", category=Category.COMBAT)
public class NoFriendHurt
extends Module {
    private static final NoFriendHurt instance = new NoFriendHurt();

    @Override
    public void onEvent() {
    }

    public boolean shouldCancelAttack(Entity entity) {
        return this.isEnabled() && entity != null && FriendManager.getInstance().contains(entity.getName().getString());
    }

    @Generated
    public static NoFriendHurt getInstance() {
        return instance;
    }
}
