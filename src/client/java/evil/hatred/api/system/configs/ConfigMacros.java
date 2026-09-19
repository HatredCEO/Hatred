package evil.hatred.api.system.configs;

import ru.metaculture.sdk.Compile;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.Reader;
import java.lang.reflect.Type;
import java.util.List;

public class ConfigMacros {
	private static final ConfigMacros INSTANCE = new ConfigMacros();
	private final GsonBuilder gson = new GsonBuilder().setPrettyPrinting();

	@Compile
	public void load(File file, List<MacroManager.Macro> macros) {
		if (!file.exists()) {
			try {
				File parentDir = file.getParentFile();
				if (parentDir != null) {
					parentDir.mkdirs();
				}
				file.createNewFile();
			} catch (Exception exception) {
				System.out.println(exception.getMessage());
				return;
			}
		}

		try (FileReader reader = new FileReader(file)) {
			Type type = new TypeToken<List<MacroManager.Macro>>() {}.getType();
			List<MacroManager.Macro> loaded = this.gson.create().fromJson((Reader) reader, type);
			macros.clear();
			if (loaded != null) {
				macros.addAll(loaded);
			}
		} catch (Exception exception) {
			System.out.println(exception.getMessage());
		}
	}

	@Compile
	public void save(File file, List<MacroManager.Macro> macros) {
		File parentDir = file.getParentFile();
		if (parentDir != null) {
			parentDir.mkdirs();
		}
		if (!file.exists()) {
			try {
				file.createNewFile();
			} catch (Exception exception) {
				System.out.println(exception.getMessage());
				return;
			}
		}

		try (FileWriter writer = new FileWriter(file)) {
			this.gson.create().toJson(macros, writer);
		} catch (Exception exception) {
			System.out.println(exception.getMessage());
		}
	}

	@Compile
	public static ConfigMacros getInstance() {
		return INSTANCE;
	}
}
