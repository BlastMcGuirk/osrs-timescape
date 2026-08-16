package com.timescape;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class TimeScapeModeTest
{
	@Test
	public void exposesApprovedBalanceMatrix()
	{
		assertMode(TimeScapeMode.NORMAL, 120, 5, 15, 5, 30);
		assertMode(TimeScapeMode.HARDMODE, 60, 3, 10, 3, 45);
		assertMode(TimeScapeMode.IMPOSSIBLE, 30, 1, 5, 1, 60);
	}

	private static void assertMode(
		TimeScapeMode mode,
		long startingMinutes,
		long levelMinutes,
		long questMinutes,
		long collectionMinutes,
		long deathMinutes)
	{
		assertEquals(startingMinutes * 60_000L, mode.getStartingMillis());
		assertEquals(levelMinutes * 60_000L, mode.getLevelRewardMillis());
		assertEquals(questMinutes * 60_000L, mode.getQuestPointRewardMillis());
		assertEquals(collectionMinutes * 60_000L, mode.getCollectionRewardMillis());
		assertEquals(deathMinutes * 60_000L, mode.getDeathPenaltyMillis());
	}
}