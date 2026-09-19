package evil.hatred.client.modules.impl.render;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.player.render.HandViewEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.RunSetting;
import evil.hatred.api.module.setting.SliderSetting;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Hand;

@ModuleRegister(name = "View Model", category = Category.RENDER, description = "Изменяет положение и размер предметов в руке")
public final class ViewModel extends Module {
    private static final ViewModel INSTANCE = new ViewModel();

    private final SliderSetting mainHandX = new SliderSetting("Main Hand X").value(0.0F).range(-2.0F, 2.0F).step(0.1F);
    private final SliderSetting mainHandY = new SliderSetting("Main Hand Y").value(0.0F).range(-2.0F, 2.0F).step(0.1F);
    private final SliderSetting mainHandZ = new SliderSetting("Main Hand Z").value(0.0F).range(-2.0F, 2.0F).step(0.1F);
    private final SliderSetting mainHandScale = new SliderSetting("Main Hand Scale").value(1.0F).range(0.1F, 3.0F).step(0.1F);
    private final SliderSetting otherHandX = new SliderSetting("Other Hand X").value(0.0F).range(-2.0F, 2.0F).step(0.1F);
    private final SliderSetting otherHandY = new SliderSetting("Other Hand Y").value(0.0F).range(-2.0F, 2.0F).step(0.1F);
    private final SliderSetting otherHandZ = new SliderSetting("Other Hand Z").value(0.0F).range(-2.0F, 2.0F).step(0.1F);
    private final SliderSetting otherHandScale = new SliderSetting("Other Hand Scale").value(1.0F).range(0.1F, 3.0F).step(0.1F);
    private final RunSetting resetPositions = new RunSetting("Reset Positions").value(this::resetDefaults);

    private ViewModel() {
        addSettings(
                mainHandX, mainHandY, mainHandZ, mainHandScale,
                otherHandX, otherHandY, otherHandZ, otherHandScale,
                resetPositions
        );
    }

    @Override
    public void onEvent() {
        EventListener handView = HandViewEvent.getInstance().subscribe(new Listener<>(this::onHandView));
        addEvents(handView);
    }

    private void onHandView(HandViewEvent.HandViewEventData event) {
        MatrixStack matrices = event.matrices();
        if (event.hand() == Hand.MAIN_HAND) {
            applyMainHand(matrices);
            return;
        }

        applyOtherHand(matrices);
    }

    private void applyMainHand(MatrixStack matrices) {
        float scale = mainHandScale.getValue();
        matrices.translate(mainHandX.getValue(), mainHandY.getValue(), mainHandZ.getValue());
        matrices.scale(scale, scale, scale);
    }

    private void applyOtherHand(MatrixStack matrices) {
        float scale = otherHandScale.getValue();
        matrices.translate(otherHandX.getValue(), otherHandY.getValue(), otherHandZ.getValue());
        matrices.scale(scale, scale, scale);
    }

    private void resetDefaults() {
        mainHandX.setValue(0.0F);
        mainHandY.setValue(0.0F);
        mainHandZ.setValue(0.0F);
        mainHandScale.setValue(1.0F);
        otherHandX.setValue(0.0F);
        otherHandY.setValue(0.0F);
        otherHandZ.setValue(0.0F);
        otherHandScale.setValue(1.0F);
    }

    public static ViewModel getInstance() {
        return INSTANCE;
    }
}
