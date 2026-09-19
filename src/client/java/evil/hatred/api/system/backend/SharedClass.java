/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.hud.BossBarHud
 *  net.minecraft.client.gui.hud.ClientBossBar
 *  net.minecraft.client.network.ClientPlayerEntity
 *  net.minecraft.client.world.ClientWorld
 */
package evil.hatred.api.system.backend;

import evil.hatred.api.system.interfaces.QuickImports;
import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import lombok.Generated;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.BossBarHud;
import net.minecraft.client.gui.hud.ClientBossBar;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;

public final class SharedClass
implements QuickImports {
    public static ClientPlayerEntity player() {
        return MinecraftClient.getInstance().player;
    }

    public static ClientWorld world() {
        return MinecraftClient.getInstance().world;
    }

    public static boolean inPvp() {
        if (mc == null || SharedClass.mc.inGameHud == null) {
            return false;
        }
        BossBarHud bossOverlayGui = SharedClass.mc.inGameHud.getBossBarHud();
        Map<?, ClientBossBar> bossBars = bossOverlayGui.bossBars;
        for (ClientBossBar bossInfo : bossBars.values()) {
            String nameStrLower = bossInfo.getName().getString().toLowerCase(Locale.ROOT);
            if (!nameStrLower.contains("pvp") && !nameStrLower.contains("\u043f\u0432\u043f")) continue;
            return true;
        }
        return false;
    }

    public static boolean openFolder(String path) {
        block7: {
            String os = SharedClass.getOSName().toLowerCase();
            try {
                String[] fileManagers;
                if (os.contains("win")) {
                    Runtime.getRuntime().exec("explorer \"" + path + "\"");
                    return true;
                }
                if (os.contains("mac")) {
                    Runtime.getRuntime().exec(new String[]{"open", path});
                    return true;
                }
                if (!os.contains("lin")) break block7;
                for (String manager : fileManagers = new String[]{"thunar", "dolphin", "nautilus", "nemo", "pcmanfm", "caja", "konqueror"}) {
                    try {
                        Process p = Runtime.getRuntime().exec(new String[]{manager, path});
                        if (!p.isAlive()) continue;
                        return true;
                    }
                    catch (IOException iOException) {
                        // empty catch block
                    }
                }
            }
            catch (IOException e) {
                e.printStackTrace();
            }
        }
        return false;
    }

    public static String getOSName() {
        if (System.getProperty("java.vendor").toLowerCase().contains("android") || System.getProperty("java.vm.vendor").toLowerCase().contains("android")) {
            return "Android";
        }
        String osName = System.getProperty("os.name").toLowerCase();
        if (osName.contains("win")) {
            return "Windows";
        }
        if (osName.contains("mac")) {
            return "MacOS";
        }
        if (osName.contains("lin")) {
            return "Linux";
        }
        if (osName.contains("nix") || osName.contains("nux") || osName.contains("aix")) {
            return "Linux/Unix";
        }
        return "Unknown";
    }

    @Generated
    private SharedClass() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}

