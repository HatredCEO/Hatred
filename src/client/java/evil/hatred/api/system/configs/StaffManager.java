package evil.hatred.api.system.configs;

import java.util.HashSet;
import java.util.Set;

public class StaffManager {
	private static final StaffManager INSTANCE = new StaffManager();
	private final Set<String> staffs = new HashSet<>();

	private StaffManager() {
	}

	public boolean contains(String name) {
		return name != null && this.staffs.contains(name.toLowerCase());
	}

	public static boolean isStaff(String name) {
		return getInstance().contains(name);
	}

	public void add(String name) {
		if (name != null && !name.isBlank()) {
			this.staffs.add(name.toLowerCase());
		}
	}

	public void remove(String name) {
		if (name != null) {
			this.staffs.remove(name.toLowerCase());
		}
	}

	public void clear() {
		this.staffs.clear();
	}

	public Set<String> getData() {
		return this.staffs;
	}

	public static StaffManager getInstance() {
		return INSTANCE;
	}
}
