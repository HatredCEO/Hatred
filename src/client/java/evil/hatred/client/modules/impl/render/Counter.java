package evil.hatred.client.modules.impl.render;

import evil.hatred.api.system.interfaces.QuickImports;

final class Counter implements QuickImports {
    private static int currentFps;

    private Counter() {
    }

    static void updateFPS() {
        currentFps = mc.getCurrentFps();
    }

    static int getCurrentFPS() {
        return currentFps;
    }
}
