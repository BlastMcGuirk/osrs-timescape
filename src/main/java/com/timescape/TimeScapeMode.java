package com.timescape;

enum TimeScapeMode {
	NORMAL("Normal", 120, 60, 30),
	HARDMODE("Hardmode", 60, 45, 45),
	IMPOSSIBLE("Impossible", 30, 30, 60);

	static final int XP_REWARD_INTERVAL = 1_000;

	private static final long MILLIS_PER_MINUTE = 60_000L;
	private static final long MILLIS_PER_SECOND = 1_000L;

	private final String displayName;
	private final long startingMillis;
	private final long xpRewardMillis;
	private final long deathPenaltyMillis;

	TimeScapeMode(
			String displayName,
			long startingMinutes,
			long xpRewardSeconds,
			long deathPenaltyMinutes) {
		this.displayName = displayName;
		this.startingMillis = startingMinutes * MILLIS_PER_MINUTE;
		this.xpRewardMillis = xpRewardSeconds * MILLIS_PER_SECOND;
		this.deathPenaltyMillis = deathPenaltyMinutes * MILLIS_PER_MINUTE;
	}

	String getDisplayName() {
		return displayName;
	}

	long getStartingMillis() {
		return startingMillis;
	}

	// Time granted per XP_REWARD_INTERVAL experience earned.
	long getXpRewardMillis() {
		return xpRewardMillis;
	}

	long getDeathPenaltyMillis() {
		return deathPenaltyMillis;
	}
}