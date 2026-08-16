package com.timescape;

enum TimeScapeMode
{
	NORMAL("Normal", 120, 5, 15, 5, 30),
	HARDMODE("Hardmode", 60, 3, 10, 3, 45),
	IMPOSSIBLE("Impossible", 30, 1, 5, 1, 60);

	private static final long MILLIS_PER_MINUTE = 60_000L;

	private final String displayName;
	private final long startingMillis;
	private final long levelRewardMillis;
	private final long questPointRewardMillis;
	private final long collectionRewardMillis;
	private final long deathPenaltyMillis;

	TimeScapeMode(
		String displayName,
		long startingMinutes,
		long levelRewardMinutes,
		long questPointRewardMinutes,
		long collectionRewardMinutes,
		long deathPenaltyMinutes)
	{
		this.displayName = displayName;
		this.startingMillis = startingMinutes * MILLIS_PER_MINUTE;
		this.levelRewardMillis = levelRewardMinutes * MILLIS_PER_MINUTE;
		this.questPointRewardMillis = questPointRewardMinutes * MILLIS_PER_MINUTE;
		this.collectionRewardMillis = collectionRewardMinutes * MILLIS_PER_MINUTE;
		this.deathPenaltyMillis = deathPenaltyMinutes * MILLIS_PER_MINUTE;
	}

	String getDisplayName()
	{
		return displayName;
	}

	long getStartingMillis()
	{
		return startingMillis;
	}

	long getLevelRewardMillis()
	{
		return levelRewardMillis;
	}

	long getQuestPointRewardMillis()
	{
		return questPointRewardMillis;
	}

	long getCollectionRewardMillis()
	{
		return collectionRewardMillis;
	}

	long getDeathPenaltyMillis()
	{
		return deathPenaltyMillis;
	}
}