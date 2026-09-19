package evil.hatred.api.event.events.other;

import evil.hatred.api.event.events.Event;

public class RotationEvent extends Event<RotationEvent> {
    private static final RotationEvent instance = new RotationEvent();

    private float yaw;
    private float pitch;
    private float partialTicks;

    public static RotationEvent getInstance() {
        return instance;
    }

    public boolean call(float yaw, float pitch, float partialTicks) {
        this.yaw = yaw;
        this.pitch = pitch;
        this.partialTicks = partialTicks;
        return super.call(this);
    }

    public float getYaw() {
        return this.yaw;
    }

    public void setYaw(float yaw) {
        this.yaw = yaw;
    }

    public float getPitch() {
        return this.pitch;
    }

    public void setPitch(float pitch) {
        this.pitch = pitch;
    }

    public float getPartialTicks() {
        return this.partialTicks;
    }

    public void setPartialTicks(float partialTicks) {
        this.partialTicks = partialTicks;
    }
}
