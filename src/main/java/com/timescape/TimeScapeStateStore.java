package com.timescape;

import net.runelite.client.config.ConfigManager;

final class TimeScapeStateStore {
	static final String CONFIG_GROUP = "timescape";
	static final String LEGACY_REMAINING_KEY = "remainingMillis";

	private static final String MODE_KEY = "mode";
	private static final String REMAINING_KEY = "accountRemainingMillis";

	private final ConfigManager configManager;

	TimeScapeStateStore(ConfigManager configManager) {
		this.configManager = configManager;
	}

	StoredState load(String profileKey) {
		TimeScapeMode mode = configManager.getConfiguration(CONFIG_GROUP, profileKey, MODE_KEY, TimeScapeMode.class);
		if (mode == null) {
			return new StoredState(TimeScapeAccountState.uninitialized(), 0L);
		}

		Long remainingMillis = configManager.getConfiguration(CONFIG_GROUP, profileKey, REMAINING_KEY, Long.class);
		return new StoredState(
				TimeScapeAccountState.active(mode),
				remainingMillis == null ? mode.getStartingMillis() : remainingMillis);
	}

	void save(String profileKey, TimeScapeAccountState state, long remainingMillis) {
		if (state.getMode() == null) {
			clear(profileKey);
			return;
		}

		configManager.setConfiguration(CONFIG_GROUP, profileKey, MODE_KEY, state.getMode());
		configManager.setConfiguration(CONFIG_GROUP, profileKey, REMAINING_KEY, Math.max(0L, remainingMillis));
	}

	void clear(String profileKey) {
		configManager.unsetConfiguration(CONFIG_GROUP, profileKey, MODE_KEY);
		configManager.unsetConfiguration(CONFIG_GROUP, profileKey, REMAINING_KEY);
	}

	Long getLegacyRemainingMillis() {
		return configManager.getConfiguration(CONFIG_GROUP, LEGACY_REMAINING_KEY, Long.class);
	}

	void clearLegacyRemainingMillis() {
		configManager.unsetConfiguration(CONFIG_GROUP, LEGACY_REMAINING_KEY);
	}

	static final class StoredState {
		private final TimeScapeAccountState accountState;
		private final long remainingMillis;

		StoredState(TimeScapeAccountState accountState, long remainingMillis) {
			this.accountState = accountState;
			this.remainingMillis = Math.max(0L, remainingMillis);
		}

		TimeScapeAccountState getAccountState() {
			return accountState;
		}

		long getRemainingMillis() {
			return remainingMillis;
		}
	}
}