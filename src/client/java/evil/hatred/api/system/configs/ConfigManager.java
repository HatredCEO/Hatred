package evil.hatred.api.system.configs;

import ru.metaculture.sdk.Compile;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleManager;
import evil.hatred.api.module.setting.BindSetting;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.ColorSetting;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.MultiBooleanSetting;
import evil.hatred.api.module.setting.Setting;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.api.module.setting.RangeSetting;
import evil.hatred.api.module.setting.StringSetting;
import evil.hatred.api.system.backend.ClientInfo;
import evil.hatred.api.system.backend.KeyStorage;
import evil.hatred.api.utils.draggable.DragManager;
import evil.hatred.api.utils.draggable.Draggable;

import java.awt.Color;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import com.google.gson.JsonArray;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class ConfigManager {
	private static final ConfigManager INSTANCE = new ConfigManager();
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private final Path configDir = Paths.get(ClientInfo.CONFIG_PATH_MAIN);
	private boolean autoSaveBlocked;

	private ConfigManager() {
		try {
			Files.createDirectories(this.configDir);
		} catch (IOException exception) {
			throw new RuntimeException("Failed to create config dir", exception);
		}
	}

	public List<String> getConfigsNames() {
		File dir = new File(ClientInfo.CONFIG_PATH_MAIN);
		if (!dir.exists()) {
			return Collections.emptyList();
		}
		File[] files = dir.listFiles((ignored, name) -> name.endsWith(".json"));
		if (files == null) {
			return Collections.emptyList();
		}
		return Arrays.stream(files).map(file -> file.getName().replace(".json", "")).collect(Collectors.toList());
	}

	private Path getConfigFile(String name) {
		return this.configDir.resolve(name + ".json");
	}

	@Compile
	public void save(String name) {
		this.save(name, false);
	}

	private void save(String name, boolean cleanerSnapshot) {
		JsonObject root = new JsonObject();
		JsonObject modulesJson = new JsonObject();
		for (Module module : ModuleManager.getInstance().getModules()) {
			JsonObject moduleJson = this.createConfigFromModule(module);
			if (cleanerSnapshot && module.getName().equalsIgnoreCase("Cleaner")) {
				moduleJson.addProperty("enabled", false);
			}
			modulesJson.add(module.getName(), moduleJson);
		}
		root.add("Modules", modulesJson);
		root.add("Draggables", this.createConfigFromDraggables());
		root.add("Friends", this.createConfigFromFriends());
		root.add("Targets", this.createConfigFromTargets());

		Path file = this.getConfigFile(name);
		try {
			if (!Files.exists(file)) {
				Files.createFile(file);
			}
			Files.writeString(file, GSON.toJson(root));
		} catch (IOException exception) {
			System.err.printf("Failed to save config %s: %s%n", name, exception.getMessage());
		}
	}

	@Compile
	public void load(String name) {
		Path file = this.getConfigFile(name);
		if (!Files.exists(file)) {
			return;
		}
		try {
			JsonObject root = GSON.fromJson(Files.readString(file), JsonObject.class);
			if (root == null || !root.has("Modules")) {
				return;
			}
			JsonObject modulesJson = root.getAsJsonObject("Modules");
			modulesJson.entrySet().forEach(entry -> {
				Module module = ModuleManager.getInstance().getModules().stream()
					.filter(current -> current.getName().equalsIgnoreCase(entry.getKey()))
					.findFirst()
					.orElse(null);
				if (module != null) {
					this.applyConfigToModule(module, entry.getValue().getAsJsonObject());
				}
			});
			if (root.has("Draggables")) {
				this.applyConfigToDraggables(root.getAsJsonObject("Draggables"));
			}
			if (root.has("Friends")) {
				this.applyConfigToFriends(root.getAsJsonArray("Friends"));
			}
			if (root.has("Targets")) {
				this.applyConfigToTargets(root.getAsJsonArray("Targets"));
			}
		} catch (IOException exception) {
			System.err.printf("Failed to load config %s: %s%n", name, exception.getMessage());
		}
	}

	public boolean saveAuto(String name) {
		if (this.autoSaveBlocked) {
			return false;
		}
		this.save(name);
		return true;
	}

	public void saveBeforeCleaner(String name) {
		this.save(name, true);
		this.autoSaveBlocked = true;
	}

	public void unblockAutoSave() {
		this.autoSaveBlocked = false;
	}

	public void remove(String name) {
		try {
			Files.deleteIfExists(this.getConfigFile(name));
		} catch (IOException exception) {
			System.err.printf("Failed to remove config %s: %s%n", name, exception.getMessage());
		}
	}

	public boolean exists(String name) {
		return Files.exists(this.getConfigFile(name));
	}

	private JsonObject createConfigFromModule(Module module) {
		JsonObject json = new JsonObject();
		json.addProperty("enabled", module.isEnabled());
		json.addProperty("bind", module.getBind());
		JsonObject settings = new JsonObject();
		module.getSettings().forEach(setting -> {
			JsonElement value = this.serializeSetting(setting);
			if (value != null) {
				settings.add(setting.getName(), value);
			}
		});
		json.add("settings", settings);
		return json;
	}

	private JsonObject createConfigFromDraggables() {
		JsonObject json = new JsonObject();
		for (Draggable draggable : DragManager.getDraggables()) {
			JsonObject draggableJson = new JsonObject();
			draggableJson.addProperty("x", draggable.getX());
			draggableJson.addProperty("y", draggable.getY());
			json.add(draggable.getName(), draggableJson);
		}
		return json;
	}

	private JsonArray createConfigFromFriends() {
		JsonArray json = new JsonArray();
		FriendManager.getInstance().getData().stream().sorted().forEach(json::add);
		return json;
	}

	private JsonArray createConfigFromTargets() {
		JsonArray json = new JsonArray();
		TargetListManager.getInstance().getData().stream().sorted().forEach(json::add);
		return json;
	}

	private void applyConfigToModule(Module module, JsonObject json) {
		if (json.has("bind")) {
			module.setBind(KeyStorage.normalizeBind(json.get("bind").getAsInt()));
		}
		if (json.has("settings")) {
			JsonObject settings = json.getAsJsonObject("settings");
			module.getSettings().forEach(setting -> {
				if (settings.has(setting.getName())) {
					this.deserializeSetting(setting, settings.get(setting.getName()));
				}
			});
		}
		if (json.has("enabled")) {
			module.setEnabled(json.get("enabled").getAsBoolean(), true);
		}
	}

	private void applyConfigToDraggables(JsonObject json) {
		for (Draggable draggable : DragManager.getDraggables()) {
			if (!json.has(draggable.getName())) {
				continue;
			}
			try {
				JsonObject draggableJson = json.getAsJsonObject(draggable.getName());
				if (draggableJson.has("x")) {
					draggable.setX(draggableJson.get("x").getAsFloat());
				}
				if (draggableJson.has("y")) {
					draggable.setY(draggableJson.get("y").getAsFloat());
				}
			} catch (Exception exception) {
				System.err.printf("Failed to deserialize draggable %s: %s%n", draggable.getName(), exception.getMessage());
			}
		}
	}

	private void applyConfigToFriends(JsonArray json) {
		FriendManager.getInstance().clear();
		json.forEach(element -> FriendManager.getInstance().add(element.getAsString()));
	}

	private void applyConfigToTargets(JsonArray json) {
		TargetListManager.getInstance().clear();
		json.forEach(element -> TargetListManager.getInstance().add(element.getAsString()));
	}

	private JsonElement serializeSetting(Setting<?> setting) {
		if (setting instanceof BooleanSetting booleanSetting) {
			return GSON.toJsonTree(booleanSetting.getValue());
		}
		if (setting instanceof ModeSetting modeSetting) {
			return GSON.toJsonTree(modeSetting.getValue());
		}
		if (setting instanceof RangeSetting rangeSetting) {
			JsonObject obj = new JsonObject();
			obj.addProperty("min", rangeSetting.getFirstValue());
			obj.addProperty("max", rangeSetting.getSecondValue());
			return obj;
		}
		if (setting instanceof SliderSetting sliderSetting) {
			return GSON.toJsonTree(sliderSetting.getValue());
		}
		if (setting instanceof BindSetting bindSetting) {
			return GSON.toJsonTree(bindSetting.getValue());
		}
		if (setting instanceof StringSetting stringSetting) {
			return GSON.toJsonTree(stringSetting.getValue());
		}
		if (setting instanceof MultiBooleanSetting multiBooleanSetting) {
			JsonObject obj = new JsonObject();
			multiBooleanSetting.getValue().forEach(value -> obj.addProperty(value.getName(), value.getValue()));
			return obj;
		}
		if (setting instanceof ColorSetting colorSetting) {
			Color color = colorSetting.getValue();
			JsonObject obj = new JsonObject();
			obj.addProperty("r", color.getRed());
			obj.addProperty("g", color.getGreen());
			obj.addProperty("b", color.getBlue());
			obj.addProperty("a", color.getAlpha());
			return obj;
		}
		return null;
	}

	private void deserializeSetting(Setting<?> setting, JsonElement element) {
		try {
			if (setting instanceof BooleanSetting booleanSetting) {
				booleanSetting.setValue(element.getAsBoolean());
				return;
			}
			if (setting instanceof ModeSetting modeSetting) {
				modeSetting.setValue(element.getAsString());
				return;
			}
			if (setting instanceof RangeSetting rangeSetting) {
				if (element.isJsonObject()) {
					JsonObject obj = element.getAsJsonObject();
					float min = obj.has("min") ? obj.get("min").getAsFloat() : rangeSetting.getMin();
					float max = obj.has("max") ? obj.get("max").getAsFloat() : rangeSetting.getMax();
					rangeSetting.setValues(min, max);
				} else {
					float v = element.getAsFloat();
					rangeSetting.setValues(v, v);
				}
				return;
			}
			if (setting instanceof SliderSetting sliderSetting) {
				sliderSetting.setValue(element.getAsFloat());
				return;
			}
			if (setting instanceof BindSetting bindSetting) {
				bindSetting.setValue(KeyStorage.normalizeBind(element.getAsInt()));
				return;
			}
			if (setting instanceof StringSetting stringSetting) {
				stringSetting.setValue(element.getAsString());
				return;
			}
			if (setting instanceof MultiBooleanSetting multiBooleanSetting) {
				JsonObject obj = element.getAsJsonObject();
				multiBooleanSetting.getValue().forEach(value -> {
					if (obj.has(value.getName())) {
						value.setValue(obj.get(value.getName()).getAsBoolean());
					}
				});
				return;
			}
			if (setting instanceof ColorSetting colorSetting) {
				JsonObject obj = element.getAsJsonObject();
				colorSetting.setValue(new Color(
					obj.get("r").getAsInt(),
					obj.get("g").getAsInt(),
					obj.get("b").getAsInt(),
					obj.get("a").getAsInt()
				));
			}
		} catch (Exception exception) {
			System.err.printf("Failed to deserialize %s: %s%n", setting.getName(), exception.getMessage());
		}
	}

	@Compile
	public static ConfigManager getInstance() {
		return INSTANCE;
	}
}
