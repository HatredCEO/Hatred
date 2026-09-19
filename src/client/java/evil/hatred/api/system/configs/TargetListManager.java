package evil.hatred.api.system.configs;

import java.util.HashSet;
import java.util.Set;

public class TargetListManager {
	private static final TargetListManager INSTANCE = new TargetListManager();
	private final Set<String> targets = new HashSet<>();

	private TargetListManager() {
	}

	public boolean contains(String name) {
		return name != null && this.targets.contains(name.toLowerCase());
	}

	public boolean isEmpty() {
		return this.targets.isEmpty();
	}

	public void add(String name) {
		if (name != null && !name.isBlank()) {
			this.targets.add(name.toLowerCase());
		}
	}

	public void remove(String name) {
		if (name != null) {
			this.targets.remove(name.toLowerCase());
		}
	}

	public void clear() {
		this.targets.clear();
	}

	public Set<String> getData() {
		return this.targets;
	}

	public static TargetListManager getInstance() {
		return INSTANCE;
	}
}
