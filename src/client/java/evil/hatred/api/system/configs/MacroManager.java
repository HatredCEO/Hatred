package evil.hatred.api.system.configs;

import ru.metaculture.sdk.Compile;
import evil.hatred.api.system.backend.ClientInfo;
import evil.hatred.api.system.interfaces.QuickImports;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class MacroManager implements QuickImports {
	private static final MacroManager INSTANCE = new MacroManager();
	private final File file = new File(ClientInfo.CONFIG_PATH_OTHER + "/macros.json");
	private final List<Macro> macros = new ArrayList<>();

	@Compile
	public void load() {
		ConfigMacros.getInstance().load(this.file, this.macros);
	}

	@Compile
	public void save() {
		ConfigMacros.getInstance().save(this.file, this.macros);
	}

	public void add(String name, String message, int key) {
		this.macros.add(new Macro(name, message, key));
		this.save();
	}

	public void remove(String name) {
		this.macros.removeIf(macro -> macro.getName().equalsIgnoreCase(name));
		this.save();
	}

	public boolean has(String name) {
		return this.macros.stream().anyMatch(macro -> macro.getName().equalsIgnoreCase(name));
	}

	public void clear() {
		this.macros.clear();
		this.save();
	}

	public void onKeyPressed(int key) {
		if (mc.player == null || mc.currentScreen != null) {
			return;
		}

		this.macros.stream().filter(macro -> macro.getKey() == key).findFirst().ifPresent(macro -> {
			if (macro.message.startsWith("/")) {
				mc.player.networkHandler.sendChatCommand(macro.message.substring(1));
			} else {
				mc.player.networkHandler.sendChatMessage(macro.message);
			}
		});
	}

	public File getFile() {
		return this.file;
	}

	public List<Macro> getMacros() {
		return this.macros;
	}

	@Compile
	public static MacroManager getInstance() {
		return INSTANCE;
	}

	public static final class Macro {
		private final String name;
		private final String message;
		private final int key;

		public Macro(String name, String message, int key) {
			this.name = name;
			this.message = message;
			this.key = key;
		}

		public String getName() {
			return this.name;
		}

		public String getMessage() {
			return this.message;
		}

		public int getKey() {
			return this.key;
		}
	}
}
