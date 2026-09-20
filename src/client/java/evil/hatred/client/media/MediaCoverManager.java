package evil.hatred.client.media;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

import java.util.Base64;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class MediaCoverManager {
    private static final ExecutorService DECODER = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "Hatred-MediaCover");
        thread.setDaemon(true);
        return thread;
    });
    private static volatile String requested = "";
    private static volatile Identifier textureId;

    private MediaCoverManager() {}

    public static void request(String encoded) {
        String normalized = normalize(encoded);
        if (normalized.equals(requested)) return;
        requested = normalized;
        if (normalized.isEmpty()) {
            textureId = null;
            return;
        }
        DECODER.execute(() -> decode(normalized));
    }

    public static Identifier textureId() {
        return textureId;
    }

    private static void decode(String encoded) {
        try {
            NativeImage image = NativeImage.read(Base64.getDecoder().decode(encoded));
            MinecraftClient.getInstance().execute(() -> {
                if (!encoded.equals(requested)) {
                    image.close();
                    return;
                }
                Identifier id = Identifier.of("hatred", "dynamic/media/" + Integer.toHexString(encoded.hashCode()));
                NativeImageBackedTexture texture = new NativeImageBackedTexture(image);
                texture.setFilter(true, false);
                MinecraftClient.getInstance().getTextureManager().registerTexture(id, texture);
                textureId = id;
            });
        } catch (Throwable ignored) {
            if (encoded.equals(requested)) textureId = null;
        }
    }

    private static String normalize(String value) {
        if (value == null || value.isBlank()) return "";
        int comma = value.indexOf(',');
        return value.startsWith("data:") && comma >= 0 ? value.substring(comma + 1) : value;
    }
}
