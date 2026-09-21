package evil.hatred.api.event.events.render;

import evil.hatred.api.event.events.Event;
import net.minecraft.util.math.Vec3d;

public final class CameraPositionEvent extends Event<CameraPositionEvent.Data> {
    public static final CameraPositionEvent INSTANCE = new CameraPositionEvent();

    private CameraPositionEvent() {
    }

    public static CameraPositionEvent getInstance() {
        return INSTANCE;
    }

    public static final class Data {
        private Vec3d pos;

        public Data(Vec3d pos) {
            this.pos = pos;
        }

        public Vec3d getPos() {
            return pos;
        }

        public void setPos(Vec3d pos) {
            this.pos = pos;
        }
    }
}
