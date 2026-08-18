package com.timescape.account;

/**
 * Tracks remaining play time against caller-supplied timestamps.
 *
 * <p>
 * The timer stores a fixed balance while paused and an absolute deadline while
 * running.
 * Mutating operations are synchronized because updates can originate from
 * RuneLite and Swing
 * callbacks.
 * </p>
 */
public final class CountdownTimer {
	static final long STARTING_MILLIS = 2L * 60L * 60L * 1000L;

	private long remainingMillis;
	private long deadlineMillis;
	private boolean running;

	public CountdownTimer(long remainingMillis) {
		this.remainingMillis = Math.max(0L, remainingMillis);
	}

	/** Starts counting down without changing an already-running deadline. */
	public synchronized void start(long nowMillis) {
		if (!running) {
			deadlineMillis = saturatedAdd(nowMillis, remainingMillis);
			running = true;
		}
	}

	public synchronized void pause(long nowMillis) {
		remainingMillis = getRemainingMillis(nowMillis);
		running = false;
	}

	synchronized void reset(long startingMillis, long nowMillis) {
		remainingMillis = Math.max(0L, startingMillis);
		if (running) {
			deadlineMillis = saturatedAdd(nowMillis, remainingMillis);
		}
	}

	synchronized void reset(long nowMillis) {
		reset(STARTING_MILLIS, nowMillis);
	}

	public synchronized void add(long amountMillis, long nowMillis) {
		long currentMillis = getRemainingMillis(nowMillis);
		remainingMillis = saturatedAdd(currentMillis, Math.max(0L, amountMillis));
		if (running) {
			deadlineMillis = saturatedAdd(nowMillis, remainingMillis);
		}
	}

	public synchronized void subtract(long amountMillis, long nowMillis) {
		long currentMillis = getRemainingMillis(nowMillis);
		remainingMillis = Math.max(0L, currentMillis - Math.max(0L, amountMillis));
		if (running) {
			deadlineMillis = saturatedAdd(nowMillis, remainingMillis);
		}
	}

	public synchronized long getRemainingMillis(long nowMillis) {
		return running ? Math.max(0L, deadlineMillis - nowMillis) : remainingMillis;
	}

	private static long saturatedAdd(long left, long right) {
		return Long.MAX_VALUE - left < right ? Long.MAX_VALUE : left + right;
	}
}