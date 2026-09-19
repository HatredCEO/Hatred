package evil.hatred.api.system.client;

public final class ThreadManager {
	private ThreadManager() {
		throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
	}

	public static Thread run(Runnable runnable) {
		Thread thread = new Thread(runnable);
		thread.start();
		return thread;
	}
}
