package evil.hatred.api.utils.math;

public class TimerUtil {
	private long millis;

	public TimerUtil() {
		this.reset();
	}

	public boolean finished(float delay) {
		return System.currentTimeMillis() - this.millis >= (long) delay;
	}

	public boolean finished(long delay) {
		return System.currentTimeMillis() - this.millis >= delay;
	}

	public void reset() {
		this.millis = System.currentTimeMillis();
	}

	public long getElapsedTime() {
		return System.currentTimeMillis() - this.millis;
	}

	public long getMillis() {
		return this.millis;
	}

	public void setMillis(long millis) {
		this.millis = millis;
	}
}
