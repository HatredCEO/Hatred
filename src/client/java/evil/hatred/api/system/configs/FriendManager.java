package evil.hatred.api.system.configs;

import java.util.HashSet;
import java.util.Set;

public class FriendManager {
	private static final FriendManager INSTANCE = new FriendManager();
	private final Set<String> friends = new HashSet<>();

	private FriendManager() {
	}

	public boolean contains(String name) {
		return name != null && this.friends.contains(name.toLowerCase());
	}

	public void add(String name) {
		if (name != null && !name.isBlank()) {
			this.friends.add(name.toLowerCase());
		}
	}

	public void remove(String name) {
		if (name != null) {
			this.friends.remove(name.toLowerCase());
		}
	}

	public void clear() {
		this.friends.clear();
	}

	public Set<String> getData() {
		return this.friends;
	}

	public static FriendManager getInstance() {
		return INSTANCE;
	}
}