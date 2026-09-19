package evil.hatred.api.system.backend;

import evil.hatred.api.system.interfaces.QuickImports;
import org.lwjgl.glfw.GLFW;

import java.lang.reflect.Field;

public final class KeyStorage implements QuickImports {
	private static final int MOUSE_BIND_OFFSET = -100;

	private KeyStorage() {
		throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
	}

	public static boolean isPressed(int keyCode) {
		if (keyCode == -1 || keyCode == -999) {
			return false;
		}
		if (isMouseBind(keyCode)) {
			return GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), bindToMouseButton(keyCode)) == GLFW.GLFW_PRESS;
		}
		return GLFW.glfwGetKey(mc.getWindow().getHandle(), keyCode) == GLFW.GLFW_PRESS;
	}

	public static int mouseButtonToBind(int mouseButton) {
		return MOUSE_BIND_OFFSET + mouseButton;
	}

	public static int bindToMouseButton(int bind) {
		return bind - MOUSE_BIND_OFFSET;
	}

	public static boolean isMouseBind(int bind) {
		int mouseButton = bindToMouseButton(bind);
		return mouseButton >= GLFW.GLFW_MOUSE_BUTTON_1 && mouseButton <= GLFW.GLFW_MOUSE_BUTTON_LAST;
	}

	public static int normalizeBind(int bind) {
		if (bind >= GLFW.GLFW_MOUSE_BUTTON_1 && bind <= GLFW.GLFW_MOUSE_BUTTON_LAST) {
			return mouseButtonToBind(bind);
		}
		return bind;
	}

	public static int getBind(String s) {
		if (s == null || s.isEmpty() || s.equalsIgnoreCase("None")) {
			return -1;
		}
		if (s.startsWith("Mouse")) {
			try {
				int mouseIndex = Integer.parseInt(s.substring(5)) - 1;
				if (mouseIndex >= GLFW.GLFW_MOUSE_BUTTON_1 && mouseIndex <= GLFW.GLFW_MOUSE_BUTTON_LAST) {
					return mouseButtonToBind(mouseIndex);
				}
			} catch (NumberFormatException ignored) {
			}
			return -1;
		}

		try {
			for (Field field : GLFW.class.getDeclaredFields()) {
				if (!field.getName().startsWith("GLFW_KEY_") || field.getType() != Integer.TYPE) {
					continue;
				}
				String fieldName = field.getName().substring("GLFW_KEY_".length());
				if (formatKeyLabel(fieldName).equalsIgnoreCase(s) || fieldName.equalsIgnoreCase(s)) {
					return field.getInt(null);
				}
			}
		} catch (IllegalAccessException exception) {
			exception.printStackTrace();
		}

		return -1;
	}

	public static String getBind(int key) {
		if (key == -1 || key == -999) {
			return "None";
		}
		for (int i = GLFW.GLFW_MOUSE_BUTTON_1; i <= GLFW.GLFW_MOUSE_BUTTON_LAST; i++) {
			if (key == mouseButtonToBind(i)) {
				return "Mouse" + (i + 1);
			}
		}

		try {
			for (Field field : GLFW.class.getDeclaredFields()) {
				if (!field.getName().startsWith("GLFW_KEY_") || field.getType() != Integer.TYPE || field.getInt(null) != key) {
					continue;
				}
				return formatKeyLabel(field.getName().substring("GLFW_KEY_".length()));
			}
		} catch (IllegalAccessException exception) {
			exception.printStackTrace();
		}

		return "None";
	}

	private static String formatKeyLabel(String input) {
		if (input == null || input.isEmpty()) {
			return input;
		}
		if (input.startsWith("LEFT_")) {
			return "L" + formatWord(input.substring(5));
		}
		if (input.startsWith("RIGHT_")) {
			return "R" + formatWord(input.substring(6));
		}
		if (input.startsWith("KP_")) {
			return "Numpad" + formatWord(input.substring(3));
		}

		return switch (input) {
			case "PRINT_SCREEN" -> "PrintScreen";
			case "CAPS_LOCK" -> "CapsLock";
			case "NUM_LOCK" -> "NumLock";
			case "PAGE_UP" -> "PageUp";
			case "PAGE_DOWN" -> "PageDown";
			default -> formatWord(input.replace("_", ""));
		};
	}

	private static String formatWord(String raw) {
		if (raw == null || raw.isEmpty()) {
			return "";
		}

		String s = raw.toLowerCase();
		s = s.replace("accent", "");
		s = s.replace("control", "ctrl");
		s = s.replace("super", "Super");
		s = s.replace("minus", "Minus");
		s = s.replace("equals", "Equals");
		return Character.toUpperCase(s.charAt(0)) + s.substring(1);
	}
}
