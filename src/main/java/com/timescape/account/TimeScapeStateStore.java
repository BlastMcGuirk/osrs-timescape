package com.timescape.account;

import java.util.Collections;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import net.runelite.client.config.ConfigManager;

/**
 * Persists each RuneScape profile's mode, timer balance, and purchased item
 * IDs.
 */
public final class TimeScapeStateStore {
	static final String CONFIG_GROUP = "timescape";

	private static final String MODE_KEY = "mode";
	private static final String REMAINING_KEY = "accountRemainingMillis";
	private static final String PURCHASED_ITEMS_KEY = "purchasedItems";

	private final ConfigManager configManager;

	public TimeScapeStateStore(ConfigManager configManager) {
		this.configManager = configManager;
	}

	/**
	 * Loads a profile and supplies migration defaults for settings saved by older
	 * versions.
	 */
	public StoredState load(String profileKey) {
		TimeScapeMode mode = configManager.getConfiguration(CONFIG_GROUP, profileKey, MODE_KEY, TimeScapeMode.class);
		if (mode == null) {
			return new StoredState(TimeScapeAccountState.uninitialized(), 0L, Collections.emptySet());
		}

		Long remainingMillis = configManager.getConfiguration(CONFIG_GROUP, profileKey, REMAINING_KEY, Long.class);
		String purchasedItems = configManager.getConfiguration(CONFIG_GROUP, profileKey, PURCHASED_ITEMS_KEY);
		return new StoredState(
				TimeScapeAccountState.active(mode),
				remainingMillis == null ? mode.getStartingMillis() : remainingMillis,
				decodePurchasedItems(purchasedItems));
	}

	public void save(String profileKey, TimeScapeAccountState state, long remainingMillis,
			Set<Integer> purchasedItems) {
		if (state.getMode() == null) {
			clear(profileKey);
			return;
		}

		configManager.setConfiguration(CONFIG_GROUP, profileKey, MODE_KEY, state.getMode());
		configManager.setConfiguration(CONFIG_GROUP, profileKey, REMAINING_KEY, Math.max(0L, remainingMillis));
		configManager.setConfiguration(CONFIG_GROUP, profileKey, PURCHASED_ITEMS_KEY,
				encodePurchasedItems(purchasedItems));
	}

	public void clear(String profileKey) {
		configManager.unsetConfiguration(CONFIG_GROUP, profileKey, MODE_KEY);
		configManager.unsetConfiguration(CONFIG_GROUP, profileKey, REMAINING_KEY);
		configManager.unsetConfiguration(CONFIG_GROUP, profileKey, PURCHASED_ITEMS_KEY);
	}

	static String encodePurchasedItems(Set<Integer> purchasedItems) {
		return purchasedItems.stream()
				.sorted()
				.map(String::valueOf)
				.collect(Collectors.joining(","));
	}

	/**
	 * Decodes valid IDs while tolerating malformed entries in an otherwise usable
	 * profile.
	 */
	static Set<Integer> decodePurchasedItems(String encodedItems) {
		if (encodedItems == null || encodedItems.trim().isEmpty()) {
			return Collections.emptySet();
		}

		Set<Integer> purchasedItems = new TreeSet<>();
		for (String encodedItem : encodedItems.split(",")) {
			try {
				purchasedItems.add(Integer.parseInt(encodedItem.trim()));
			} catch (NumberFormatException ignored) {
				// Ignore a malformed entry without discarding the rest of the profile state.
			}
		}
		return Collections.unmodifiableSet(purchasedItems);
	}

	/** Immutable snapshot loaded from the RuneLite configuration store. */
	public static final class StoredState {
		private final TimeScapeAccountState accountState;
		private final long remainingMillis;
		private final Set<Integer> purchasedItems;

		StoredState(TimeScapeAccountState accountState, long remainingMillis, Set<Integer> purchasedItems) {
			this.accountState = accountState;
			this.remainingMillis = Math.max(0L, remainingMillis);
			this.purchasedItems = Collections.unmodifiableSet(new TreeSet<>(purchasedItems));
		}

		public TimeScapeAccountState getAccountState() {
			return accountState;
		}

		public long getRemainingMillis() {
			return remainingMillis;
		}

		public Set<Integer> getPurchasedItems() {
			return purchasedItems;
		}
	}
}