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
	public void resetRestoresTwoHours()
	{
		CountdownTimer timer = new CountdownTimer(1_000L);
		timer.start(0L);
		timer.reset(500L);
		assertEquals(CountdownTimer.STARTING_MILLIS, timer.getRemainingMillis(500L));
	}

	@Test
	public void neverReturnsNegativeTime()
	{
		CountdownTimer timer = new CountdownTimer(1_000L);
		timer.start(0L);
		assertEquals(0L, timer.getRemainingMillis(2_000L));
	}
}