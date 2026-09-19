package evil.hatred.client.cosmetics;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;

public final class CosmeticRenderState {
    private static final ThreadLocal<Boolean> PREVIEW_HIDE_VANILLA_PLAYER = new ThreadLocal<>();
    private static volatile boolean hideVanillaPlayerModel;

    private CosmeticRenderState() {
    }

    public static void setHideVanillaPlayerModel(boolean hide) {
        hideVanillaPlayerModel = hide;
    }

    public static void clear() {
        hideVanillaPlayerModel = false;
    }

    public static void withHiddenVanillaPlayerModel(boolean hide, Runnable action) {
        if (action == null) {
            return;
        }
        if (!hide) {
            action.run();
            return;
        }

        Boolean previous = PREVIEW_HIDE_VANILLA_PLAYER.get();
        PREVIEW_HIDE_VANILLA_PLAYER.set(Boolean.TRUE);
        try {
            action.run();
        } finally {
            if (previous == null) {
                PREVIEW_HIDE_VANILLA_PLAYER.remove();
            } else {
                PREVIEW_HIDE_VANILLA_PLAYER.set(previous);
            }
        }
    }

    public static boolean shouldHideVanillaPlayerModel(LivingEntityRenderState state) {
        if (!(state instanceof PlayerEntityRenderState playerState)) {
            return false;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        return client.player != null
                && playerState.id == client.player.getId()
                && (hideVanillaPlayerModel || Boolean.TRUE.equals(PREVIEW_HIDE_VANILLA_PLAYER.get()));
    }
}
