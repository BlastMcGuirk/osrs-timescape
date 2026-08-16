package com.timescape;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class CountdownTimerTest
{
	@Test
	public void countsDownOnlyWhileRunning()
	{
		CountdownTimer timer = new CountdownTimer(10_000L);
		timer.start(1_000L);
		assertEquals(7_500L, timer.getRemainingMillis(3_500L));
		timer.pause(3_500L);
		assertEquals(7_500L, timer.getRemainingMillis(20_000L));
	}

	@Test
	public void resetUsesModeStartingTime()
	{
		CountdownTimer timer = new CountdownTimer(1_000L);
		timer.start(0L);
		timer.reset(TimeScapeMode.IMPOSSIBLE.getStartingMillis(), 500L);
		assertEquals(TimeScapeMode.IMPOSSIBLE.getStartingMillis(), timer.getRemainingMillis(500L));
	}

	@Test
	public void rewardsCanExceedStartingTimeWhileRunning()
	{
		CountdownTimer timer = new CountdownTimer(TimeScapeMode.NORMAL.getStartingMillis());
		timer.start(1_000L);
		timer.add(TimeScapeMode.NORMAL.getLevelRewardMillis(), 2_000L);
		assertEquals(
			TimeScapeMode.NORMAL.getStartingMillis() + TimeScapeMode.NORMAL.getLevelRewardMillis() - 1_000L,
			timer.getRemainingMillis(2_000L));
	}

	@Test
	public void penaltiesSaturateAtZero()
	{
		CountdownTimer timer = new CountdownTimer(1_000L);
		timer.subtract(2_000L, 0L);
		assertEquals(0L, timer.getRemainingMillis(0L));
	}

	@Test
	public void rewardsSaturateWithoutExpiringTimer()
	{
		CountdownTimer timer = new CountdownTimer(Long.MAX_VALUE);
		timer.start(1_000L);
		assertEquals(Long.MAX_VALUE - 1_000L, timer.getRemainingMillis(1_000L));
	}

	@Test
	public void neverReturnsNegativeTime()
	{
		CountdownTimer timer = new CountdownTimer(1_000L);
		timer.start(0L);
		assertEquals(0L, timer.getRemainingMillis(2_000L));
	}
}