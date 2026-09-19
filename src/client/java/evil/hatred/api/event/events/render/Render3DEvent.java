package evil.hatred.api.event.events.render;

import evil.hatred.api.event.events.Event;
import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import net.minecraft.client.util.math.MatrixStack;

public class Render3DEvent extends Event<Render3DEvent.Data> {
	public static final Render3DEvent INSTANCE = new Render3DEvent();

	private Render3DEvent() {
	}

	public static Render3DEvent getInstance() {
		return INSTANCE;
	}

	public static class Data {
		private final MatrixStack matrixStack;
		private final float partialTicks;

		public Data(MatrixStack matrixStack, float partialTicks) {
			this.matrixStack = matrixStack;
			this.partialTicks = partialTicks;
		}

		public MatrixStack matrixStack() {
			return matrixStack;
		}

		public float partialTicks() {
			return partialTicks;
		}
	}

	public static final class Render3DEventData extends Data {
		public Render3DEventData(MatrixStack matrixStack, float partialTicks) {
			super(matrixStack, partialTicks);
		}
	}

	public boolean call(Render3DEventData payload) {
		return call((Data) payload);
	}
}


