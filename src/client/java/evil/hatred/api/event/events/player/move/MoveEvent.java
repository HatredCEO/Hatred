package evil.hatred.api.event.events.player.move;

import evil.hatred.api.event.events.Event;
import net.minecraft.util.math.Vec3d;

public final class MoveEvent extends Event<MoveEvent.Data> {
	public static final MoveEvent INSTANCE = new MoveEvent();

	private MoveEvent() {
	}

	public static MoveEvent getInstance() {
		return INSTANCE;
	}

	public static class Data {
		private double x;
		private double y;
		private double z;

		public Data(double x, double y, double z) {
			this.x = x;
			this.y = y;
			this.z = z;
		}

		public double getX() {
			return x;
		}

		public void setX(double x) {
			this.x = x;
		}

		public double getY() {
			return y;
		}

		public void setY(double y) {
			this.y = y;
		}

		public double getZ() {
			return z;
		}

		public void setZ(double z) {
			this.z = z;
		}

		public void set(Vec3d vec3) {
			this.x = vec3.x;
			this.y = vec3.y;
			this.z = vec3.z;
		}
	}

	public static final class MoveEventData extends Data {
		public MoveEventData(double x, double y, double z) {
			super(x, y, z);
		}
	}
}

