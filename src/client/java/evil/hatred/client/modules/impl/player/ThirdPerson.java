package evil.hatred.client.modules.impl.player;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.TickEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BindSetting;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.system.backend.KeyStorage;
import evil.hatred.api.utils.rotation.FreeLookComponent;
import net.minecraft.client.option.Perspective;
import org.lwjgl.glfw.GLFW;

@ModuleRegister(name = "Third Person", category = Category.PLAYER, description = "Свободный обзор от третьего лица без изменения направления движения")
public class ThirdPerson extends Module {
    private static final ThirdPerson INSTANCE = new ThirdPerson();

    private static final String MODE_PRESS = "Press";
    private static final String MODE_HOLD = "Hold";

    private final ModeSetting activationMode = new ModeSetting("Activation")
            .value(MODE_PRESS)
            .values(MODE_PRESS, MODE_HOLD);
    private final BindSetting lookKey = new BindSetting("Look Key")
            .value(GLFW.GLFW_KEY_LEFT_ALT);

    private boolean active;
    private boolean previousKeyPressed;
    private Perspective previousPerspective = Perspective.FIRST_PERSON;

    private ThirdPerson() {
        this.addSettings(this.activationMode, this.lookKey);
    }

    @Override
    public void onDisable() {
        this.setActive(false);
        this.previousKeyPressed = false;
    }

    @Override
    public void onEvent() {
        EventListener tickEvent = TickEvent.getInstance().subscribe(new Listener<>(event -> this.onTick()));
        this.addEvents(tickEvent);
    }

    private void onTick() {
        if (mc.player == null || mc.world == null) {
            this.setActive(false);
            this.previousKeyPressed = false;
            return;
        }

        if (mc.currentScreen != null) {
            this.setActive(false);
            this.previousKeyPressed = false;
            return;
        }

        boolean keyPressed = KeyStorage.isPressed(this.lookKey.getValue());

        if (this.activationMode.is(MODE_HOLD)) {
            this.setActive(keyPressed);
        } else if (keyPressed && !this.previousKeyPressed) {
            this.setActive(!this.active);
        }

        this.previousKeyPressed = keyPressed;

        if (this.active && mc.options.getPerspective() != Perspective.THIRD_PERSON_BACK) {
            mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
        }
    }

    private void setActive(boolean active) {
        if (this.active == active) {
            return;
        }

        this.active = active;

        if (active) {
            this.previousPerspective = mc.options.getPerspective();
            if (mc.player != null) {
                FreeLookComponent.syncToPlayer(mc.player.getYaw(), mc.player.getPitch());
            }
            FreeLookComponent.setActive(true);
            mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
            return;
        }

        FreeLookComponent.setActive(false);
        if (mc.options.getPerspective() == Perspective.THIRD_PERSON_BACK) {
            mc.options.setPerspective(this.previousPerspective);
        }
    }

    public boolean isLookActive() {
        return this.active;
    }

    public static ThirdPerson getInstance() {
        return INSTANCE;
    }
}
