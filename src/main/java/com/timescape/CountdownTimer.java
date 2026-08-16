package com.timescape;

final class CountdownTimer
{
	static final long STARTING_MILLIS = 2L * 60L * 60L * 1000L;

	private long remainingMillis;
	private long deadlineMillis;
	private boolean running;

	CountdownTimer(long remainingMillis)
	{
		this.remainingMillis = Math.max(0L, Math.min(STARTING_MILLIS, remainingMillis));
	}

	synchronized void start(long nowMillis)
	{
		if (!running)
		{
			deadlineMillis = nowMillis + remainingMillis;
			running = true;
		}
	}

	synchronized void pause(long nowMillis)
	{
		remainingMillis = getRemainingMillis(nowMillis);
		running = false;
	}

	synchronized void reset(long nowMillis)
	{
		remainingMillis = STARTING_MILLIS;
		if (running)
		{
			deadlineMillis = nowMillis + STARTING_MILLIS;
		}
	}

	synchronized long getRemainingMillis(long nowMillis)
	{
		return running ? Math.max(0L, deadlineMillis - nowMillis) : remainingMillis;
	}
}