package com.timescape.account;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class TimeScapeModeTest {
	@Test
	public void exposesApprovedBalanceMatrix() {
		assertMode(TimeScapeMode.NORMAL, 120, 60, 30);
		assertMode(TimeScapeMode.HARDMODE, 60, 45, 45);
		assertMode(TimeScapeMode.IMPOSSIBLE, 30, 30, 60);
	}

	private static void assertMode(
			TimeScapeMode mode,
			long startingMinutes,
			long xpRewardSeconds,
			long deathMinutes) {
		assertEquals(startingMinutes * 60_000L, mode.getStartingMillis());
		assertEquals(xpRewardSeconds * 1_000L, mode.getXpRewardMillis());
		assertEquals(deathMinutes * 60_000L, mode.getDeathPenaltyMillis());
	}
}