package evil.hatred.client.modules.impl.render;

import evil.hatred.api.system.interfaces.QuickImports;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

final class Server implements QuickImports {
    private Server() {
    }

    static int getPing(PlayerEntity player) {
        if (player == null || mc.getNetworkHandler() == null) {
            return 0;
        }

        PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(player.getUuid());
        return entry == null ? 0 : entry.getLatency();
    }

    static float getHealth(LivingEntity entity, boolean absorption) {
        return entity.getHealth() + (absorption ? entity.getAbsorptionAmount() : 0.0f);
    }
}
