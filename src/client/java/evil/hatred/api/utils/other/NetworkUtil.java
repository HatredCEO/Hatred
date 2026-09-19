package evil.hatred.api.utils.other;

import evil.hatred.api.system.backend.SharedClass;
import java.lang.reflect.Method;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.PendingUpdateManager;
import net.minecraft.client.network.SequencedPacketCreator;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.packet.Packet;

public final class NetworkUtil {
    private static boolean silentPacket = false;
    private static Method predictionHandlerMethod;

    private NetworkUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static boolean silentPacket() {
        return silentPacket;
    }

    public static void sendPacket(Packet<?> packet) {
        ClientPlayerEntity player = player();
        if (player == null) {
            return;
        }

        player.networkHandler.sendPacket(packet);
    }

    public static void sendPacket(SequencedPacketCreator packet) {
        ClientPlayerEntity player = player();
        if (player == null) {
            return;
        }

        try (PendingUpdateManager ignored = getPredictionHandler((ClientWorld) player.getWorld()).incrementSequence()) {
            PendingUpdateManager handler = getPredictionHandler((ClientWorld) player.getWorld());
            int sequence = handler.getSequence();
            player.networkHandler.sendPacket(packet.predict(sequence));
        }
    }

    public static void sendSilentPacket(Packet<?> packet) {
        try {
            silentPacket = true;
            sendPacket(packet);
        } finally {
            silentPacket = false;
        }
    }

    public static void sendSilentPacket(SequencedPacketCreator packet) {
        try {
            silentPacket = true;
            sendPacket(packet);
        } finally {
            silentPacket = false;
        }
    }

    private static ClientPlayerEntity player() {
        return SharedClass.player();
    }

    private static PendingUpdateManager getPredictionHandler(ClientWorld level) {
        try {
            if (predictionHandlerMethod == null) {
                predictionHandlerMethod = ClientWorld.class.getDeclaredMethod("getBlockStatePredictionHandler");
                predictionHandlerMethod.setAccessible(true);
            }
            return (PendingUpdateManager) predictionHandlerMethod.invoke(level);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Unable to access block state prediction handler", exception);
        }
    }
}
