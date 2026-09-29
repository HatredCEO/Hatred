package evil.hatred.api.utils.other;

public final class TimerManager {
    private static float timer = 1.0f;

    private TimerManager() {
    }

    public static float getTimer() {
        return timer;
    }

    public static void setTimer(float value) {
        timer = value;
    }
}
