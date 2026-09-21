package evil.hatred.api.event.events.render;

import evil.hatred.api.event.events.Event;

public final class CameraEvent extends Event<CameraEvent.Data> {
    public static final CameraEvent INSTANCE = new CameraEvent();

    private CameraEvent() {
    }

    public static CameraEvent getInstance() {
        return INSTANCE;
    }

    public static final class Data {
        private boolean cameraClip;
        private float distance;
        private float yaw;
        private float pitch;

        public Data(boolean cameraClip, float distance, float yaw, float pitch) {
            this.cameraClip = cameraClip;
            this.distance = distance;
            this.yaw = yaw;
            this.pitch = pitch;
        }

        public boolean isCameraClip() {
            return cameraClip;
        }

        public void setCameraClip(boolean cameraClip) {
            this.cameraClip = cameraClip;
        }

        public float getDistance() {
            return distance;
        }

        public void setDistance(float distance) {
            this.distance = distance;
        }

        public float getYaw() {
            return yaw;
        }

        public void setYaw(float yaw) {
            this.yaw = yaw;
        }

        public float getPitch() {
            return pitch;
        }

        public void setPitch(float pitch) {
            this.pitch = pitch;
        }
    }
}
