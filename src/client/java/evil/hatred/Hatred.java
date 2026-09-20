package evil.hatred;

import evil.hatred.api.command.CommandManager;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.KeyEvent;
import evil.hatred.api.event.events.client.TickEvent;
import evil.hatred.api.module.ModuleManager;
import evil.hatred.api.system.configs.ConfigManager;
import evil.hatred.api.system.configs.MacroManager;
import ru.metaculture.sdk.Compile;
import evil.hatred.api.utils.other.SlownessManager;
import evil.hatred.api.utils.player.combat.IdealHitUtils;
import evil.hatred.api.utils.rotation.RotationComponent;
import evil.hatred.api.utils.rotation.manager.RotationManager;
import evil.hatred.client.modules.impl.combat.AimAssist2;
import evil.hatred.client.modules.impl.render.ESP;
import evil.hatred.client.modules.impl.other.Cleaner;
import evil.hatred.client.services.AimRecordService;
import evil.hatred.client.services.RenderService;
import evil.hatred.client.services.TpGrimService;
import evil.hatred.client.render.ChamsDepthCapture;
import evil.hatred.client.render.ChamsGlowRenderer;
import evil.hatred.client.modules.impl.render.Chams;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

public class Hatred implements ClientModInitializer {
	private static Hatred instance = new Hatred();
	private static final String AUTO_CONFIG = "autocfg";
	private static final String LEGACY_AUTO_CONFIG = "Default";
	private boolean shutdownHookRegistered;

	@Override
	@Compile
	public void onInitializeClient() {
		instance = this;
		this.loadManagers();
		this.loadServices();
		this.registerLifecycleHooks();
	}

	@Compile
	public void postLoad() {
		ModuleManager.getInstance().getModules().sort((a, b) -> Integer.compare(b.getName().length(), a.getName().length()));
	}

	@Compile
	private void loadManagers() {
		RotationManager.getInstance().load();
		RotationComponent.getInstance().load();
		IdealHitUtils.getInstance().load();
		ModuleManager.getInstance().load();
		this.loadAutoConfig();
		CommandManager.getInstance().load();
		MacroManager.getInstance().load();
		Cleaner.getInstance().restorePersistentState();
	}

	@Compile
	private void loadServices() {
		WorldRenderEvents.BEFORE_ENTITIES.register(context -> {
			ChamsGlowRenderer.beginFrame();
			if (Chams.getInstance().isEnabled()) {
				ChamsDepthCapture.capture();
			} else {
				ChamsDepthCapture.invalidate();
			}
		});
		WorldRenderEvents.LAST.register(ChamsGlowRenderer::render);
		AimRecordService.getInstance().load();
		RenderService.getInstance().load();
		TickEvent.getInstance().subscribe(new Listener<TickEvent>(event -> SlownessManager.tick()));
		TickEvent.getInstance().subscribe(new Listener<TickEvent>(event -> TpGrimService.getInstance().tick()));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> this.saveAutoConfig());

		KeyEvent.INSTANCE.subscribe(new Listener<KeyEvent.Data>(event -> {
			if (Cleaner.getInstance().handleKeyPress(event.key(), event.action(), event.mouse())) {
				return;
			}

			if ((event.action() != GLFW.GLFW_PRESS && event.action() != GLFW.GLFW_RELEASE) || event.key() == -999 || event.key() == -1) {
				return;
			}

			int key = event.mouse() ? evil.hatred.api.system.backend.KeyStorage.mouseButtonToBind(event.key()) : event.key();
			if (event.action() == GLFW.GLFW_PRESS) {
				MacroManager.getInstance().onKeyPressed(key);
			}
			if (MinecraftClient.getInstance().currentScreen == null) {
				for (var module : ModuleManager.getInstance().getModules()) {
					if (module.hasBind() && module.getBind() == key) {
						if (module instanceof AimAssist2 aimAssist2 && aimAssist2.isHoldBindMode()) {
							module.setEnabled(event.action() == GLFW.GLFW_PRESS);
						} else if (module instanceof ESP esp && esp.isHoldBindMode()) {
							module.setEnabled(event.action() == GLFW.GLFW_PRESS);
						} else if (event.action() == GLFW.GLFW_PRESS) {
							module.toggle();
						}
					}
				}
			}
		}));
	}

	private void registerLifecycleHooks() {
		if (this.shutdownHookRegistered) {
			return;
		}
		this.shutdownHookRegistered = true;
		Runtime.getRuntime().addShutdownHook(new Thread(this::onClose, "Hatred Auto Config Save"));
	}

	public void onClose() {
		this.saveAutoConfig();
		MacroManager.getInstance().save();
	}

	public void loadAutoConfig() {
		ConfigManager.getInstance().unblockAutoSave();
		if (ConfigManager.getInstance().exists(AUTO_CONFIG)) {
			ConfigManager.getInstance().load(AUTO_CONFIG);
		} else {
			ConfigManager.getInstance().load(LEGACY_AUTO_CONFIG);
		}
		CommandManager.getInstance().setCommandsEnabled(true);
	}

	public void saveAutoConfig() {
		ConfigManager.getInstance().saveAuto(AUTO_CONFIG);
	}

	public void saveBeforeCleaner() {
		ConfigManager.getInstance().saveBeforeCleaner(AUTO_CONFIG);
	}

	@Compile
	public static Hatred getInstance() {
		return instance;
	}
}
