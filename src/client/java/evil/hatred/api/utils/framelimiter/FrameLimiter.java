package evil.hatred.api.utils.framelimiter;

import net.minecraft.client.MinecraftClient;

public class FrameLimiter {
	private long lastHookTime = System.nanoTime();
	private int accumulatedCalls;
	private final boolean useMcFrameRate;
	private int currentFps = 0;
	private long hookIntervalNs = 0L;

	public FrameLimiter(boolean useMcFrameRate) {
		this.useMcFrameRate = useMcFrameRate;
		this.accumulatedCalls = 0;
	}

	public void execute(int fps, IFrameCall... calls) {
		if (this.currentFps != fps) {
			this.hookIntervalNs = 1_000_000_000L / (long) fps;
			this.currentFps = fps;
		}

		long nanoTime = System.nanoTime();
		long elapsed = nanoTime - this.lastHookTime;
		this.accumulatedCalls += (int) (elapsed / this.hookIntervalNs);
		this.lastHookTime += (long) this.accumulatedCalls * this.hookIntervalNs;
		this.accumulatedCalls = Math.min(
			this.accumulatedCalls,
			this.useMcFrameRate ? Math.min(this.currentFps, MinecraftClient.getInstance().getCurrentFps()) : this.currentFps
		);
		while (this.accumulatedCalls > 0) {
			for (IFrameCall call : calls) {
				call.execute();
			}
			--this.accumulatedCalls;
		}
	}
}
