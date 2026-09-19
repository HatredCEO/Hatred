package evil.hatred.api.system.client;

import org.joml.Vector2i;

public class GpsManager {
	private static final GpsManager INSTANCE = new GpsManager();
	private Vector2i gpsPosition;

	public Vector2i getGpsPosition() {
		return this.gpsPosition;
	}

	public void setGpsPosition(Vector2i gpsPosition) {
		this.gpsPosition = gpsPosition;
	}

	public static GpsManager getInstance() {
		return INSTANCE;
	}
}
