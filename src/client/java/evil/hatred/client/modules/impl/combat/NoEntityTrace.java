/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  net.minecraft.entity.Entity
 */
package evil.hatred.client.modules.impl.combat;

import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.system.configs.FriendManager;
import evil.hatred.client.modules.impl.combat.NoFriendHurt;
import lombok.Generated;
import net.minecraft.entity.Entity;

@ModuleRegister(name="No Entity Trace", category=Category.COMBAT)
public class NoEntityTrace
extends Module {
    private static final NoEntityTrace instance = new NoEntityTrace();

    @Override
    public void onEvent() {
    }

    public boolean shouldCancelResult(Entity entity) {
        boolean noFriendHurt = NoFriendHurt.getInstance().isEnabled() && entity != null && FriendManager.getInstance().contains(entity.getName().getString());
        return noFriendHurt || this.isEnabled();
    }

    @Generated
    public static NoEntityTrace getInstance() {
        return instance;
    }
}
