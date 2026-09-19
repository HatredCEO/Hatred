package evil.hatred.api.event.events;

import evil.hatred.api.event.Flora;
import lombok.Generated;

public class Event<T> extends Flora<T> {
	private boolean cancel;

	@SuppressWarnings("unchecked")
	protected T getSelf() {
		return (T) this;
	}

	public boolean call() {
		cancel = false;
		notify(getSelf());
		return cancel;
	}

	public boolean call(T payload) {
		cancel = false;
		notify(payload);
		return cancel;
	}

    @Generated
    public boolean isCancel() {
        return cancel;
    }

    @Generated
    public void setCancel(boolean cancel) {
        this.cancel = cancel;
    }
}

