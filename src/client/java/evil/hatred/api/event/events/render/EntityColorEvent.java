package evil.hatred.api.event.events.render;

import evil.hatred.api.event.events.Event;

public final class EntityColorEvent extends Event<EntityColorEvent.Data> {
	public static final EntityColorEvent INSTANCE = new EntityColorEvent();

	private EntityColorEvent() {
	}

	public static EntityColorEvent getInstance() {
		return INSTANCE;
	}

	public static class Data {
		private int color;

		public Data(int color) {
			this.color = color;
		}

		public int getColor() {
			return color;
		}

		public int color() {
			return color;
		}

		public void setColor(int color) {
			this.color = color;
		}
	}

	public static final class EntityColorEventData extends Data {
		public EntityColorEventData(int color) {
			super(color);
		}
	}
}

