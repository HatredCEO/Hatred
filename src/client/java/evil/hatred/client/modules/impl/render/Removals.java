package evil.hatred.client.modules.impl.render;

import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.MultiBooleanSetting;

@ModuleRegister(name = "Removals", category = Category.RENDER, description = "Убирает выбранные визуальные эффекты и элементы игры")
public final class Removals extends Module {
    private static final Removals INSTANCE = new Removals();

    private final MultiBooleanSetting remove = new MultiBooleanSetting("Remove").value(
            new BooleanSetting("Hurt Camera").value(true),
            new BooleanSetting("Scoreboard").value(false),
            new BooleanSetting("Boss Bar").value(false),
            new BooleanSetting("Portal").value(true),
            new BooleanSetting("Fire").value(true),
            new BooleanSetting("Camera Clip").value(true),
            new BooleanSetting("Break Particles").value(false),
            new BooleanSetting("Black Hearts").value(true),
            new BooleanSetting("Weather Particles").value(false),
            new BooleanSetting("Water/Lava Overlay").value(false),
            new BooleanSetting("Nausea").value(true),
            new BooleanSetting("Blindness").value(true),
            new BooleanSetting("Pumpkin").value(true),
            new BooleanSetting("Glow").value(true),
            new BooleanSetting("Darkness").value(true),
            new BooleanSetting("Fishing Rod").value(false)
    );

    private Removals() {
        addSettings(remove);
    }

    @Override
    public void onEvent() {
    }

    public boolean isHurtCamera() {
        return isRemoved("Hurt Camera");
    }

    public boolean isScoreboard() {
        return isRemoved("Scoreboard");
    }

    public boolean isBossBar() {
        return isRemoved("Boss Bar");
    }

    public boolean isPortal() {
        return isRemoved("Portal");
    }

    public boolean isFire() {
        return isRemoved("Fire");
    }

    public boolean isCameraClip() {
        return isRemoved("Camera Clip");
    }

    public boolean isBreakParticles() {
        return isRemoved("Break Particles");
    }

    public boolean isBlackHearts() {
        return isRemoved("Black Hearts");
    }

    public boolean isWeatherParticles() {
        return isRemoved("Weather Particles");
    }

    public boolean isWaterLavaOverlay() {
        return isRemoved("Water/Lava Overlay");
    }

    public boolean isNausea() {
        return isRemoved("Nausea");
    }

    public boolean isBlindness() {
        return isRemoved("Blindness");
    }

    public boolean isPumpkin() {
        return isRemoved("Pumpkin");
    }

    public boolean isGlow() {
        return isRemoved("Glow");
    }

    public boolean isDarkness() {
        return isRemoved("Darkness");
    }

    public boolean isFishingRod() {
        return isRemoved("Fishing Rod");
    }

    public boolean isFireOverlay() {
        return isFire();
    }

    public boolean isInwallOverlay() {
        return isCameraClip();
    }

    public boolean isWaterOverlay() {
        return isWaterLavaOverlay();
    }

    public boolean isGlowEffect() {
        return isGlow();
    }

    public boolean isBadEffects() {
        return isNausea();
    }

    private boolean isRemoved(String name) {
        return isEnabled() && remove.isEnabled(name);
    }

    public static Removals getInstance() {
        return INSTANCE;
    }
}
