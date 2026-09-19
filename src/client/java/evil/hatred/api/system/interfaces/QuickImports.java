/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.network.SequencedPacketCreator
 *  net.minecraft.network.packet.Packet
 */
package evil.hatred.api.system.interfaces;

import evil.hatred.api.utils.other.NetworkUtil;
import evil.hatred.api.utils.other.TextUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.SequencedPacketCreator;
import net.minecraft.network.packet.Packet;

public interface QuickImports {
    public static final MinecraftClient mc = MinecraftClient.getInstance();

    default public void print(String message) {
        TextUtil.sendMessage(message);
    }

    default public void sendPacket(SequencedPacketCreator packet) {
        NetworkUtil.sendPacket(packet);
    }

    default public void sendSilentPacket(SequencedPacketCreator packet) {
        NetworkUtil.sendSilentPacket(packet);
    }

    default public void sendPacket(Packet<?> packet) {
        NetworkUtil.sendPacket(packet);
    }

    default public void sendSilentPacket(Packet<?> packet) {
        NetworkUtil.sendSilentPacket(packet);
    }
}

