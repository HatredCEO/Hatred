package evil.hatred.api.utils.clickgui.cursor;

import org.lwjgl.glfw.GLFW;

public class CursorManager {
    private static boolean hand = false;
    private static boolean iBeam = false;
    private static boolean click = false;
    private static long arrowCursor;
    private static long handCursor;
    private static long iBeamCursor;
    private static long clickCursor;

    public static void requestHand() {
        hand = true;
    }
    public static void requestIBeam() {
        iBeam = true;
    }
    public static void requestClick() {
        click = true;
    }

    public static boolean shouldBeHand() {
        return hand;
    }
    public static boolean shouldIBeam() {
        return iBeam;
    }
    public static boolean shouldClick() {
        return click;
    }

    public static void reset() {
        hand = false;
    }
    public static void resetIBeam() {
        iBeam = false;
    }
    public static void resetClick() {
        click = false;
    }

    public static void resetRequests() {
        hand = false;
        iBeam = false;
        click = false;
    }

    public static void apply(long window) {
        ensureCursors();

        if (hand) {
            GLFW.glfwSetCursor(window, handCursor);
        } else if (iBeam) {
            GLFW.glfwSetCursor(window, iBeamCursor);
        } else if (click) {
            GLFW.glfwSetCursor(window, clickCursor);
        } else {
            GLFW.glfwSetCursor(window, arrowCursor);
        }
    }

    public static void restoreDefault(long window) {
        resetRequests();
        GLFW.glfwSetCursor(window, 0L);
    }

    private static void ensureCursors() {
        if (arrowCursor == 0L) {
            arrowCursor = GLFW.glfwCreateStandardCursor(GLFW.GLFW_ARROW_CURSOR);
        }
        if (handCursor == 0L) {
            handCursor = GLFW.glfwCreateStandardCursor(GLFW.GLFW_HAND_CURSOR);
        }
        if (iBeamCursor == 0L) {
            iBeamCursor = GLFW.glfwCreateStandardCursor(GLFW.GLFW_IBEAM_CURSOR);
        }
        if (clickCursor == 0L) {
            clickCursor = GLFW.glfwCreateStandardCursor(GLFW.GLFW_POINTING_HAND_CURSOR);
        }
    }
}
