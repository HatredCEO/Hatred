package evil.hatred.api.event.events.player.move;

import evil.hatred.api.event.events.Event;

public final class MotionEvent extends Event<MotionEvent.Data> {
	public static final MotionEvent INSTANCE = new MotionEvent();

	private MotionEvent() {
	}

	public static MotionEvent getInstance() {
		return INSTANCE;
	}

	public static class Data {
		private double x;
		private double y;
		private double z;
		private double yaw;
		private double pitch;
		private boolean ground;

		public Data(double x, double y, double z, double yaw, double pitch, boolean ground) {
			this.x = x;
			this.y = y;
			this.z = z;
			this.yaw = yaw;
			this.pitch = pitch;
			this.ground = ground;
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

		public double getYaw() {
			return yaw;
		}

		public void setYaw(double yaw) {
			this.yaw = yaw;
		}

		public double getPitch() {
			return pitch;
		}

		public void setPitch(double pitch) {
			this.pitch = pitch;
		}

		public boolean isGround() {
			return ground;
		}

		public void setGround(boolean ground) {
			this.ground = ground;
		}
	}

	public static final class MotionEventData extends Data {
		public MotionEventData(double x, double y, double z, double yaw, double pitch, boolean ground) {
			super(x, y, z, yaw, pitch, ground);
		}
	}
}

