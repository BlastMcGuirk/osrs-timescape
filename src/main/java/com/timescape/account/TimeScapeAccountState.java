package com.timescape.account;

/** Represents whether a profile has selected a TimeScape mode. */
public final class TimeScapeAccountState {
	private final TimeScapeMode mode;

	private TimeScapeAccountState(TimeScapeMode mode) {
		this.mode = mode;
	}

	public static TimeScapeAccountState uninitialized() {
		return new TimeScapeAccountState(null);
	}

	public static TimeScapeAccountState active(TimeScapeMode mode) {
		if (mode == null) {
			throw new IllegalArgumentException("mode is required");
		}
		return new TimeScapeAccountState(mode);
	}

	/**
	 * Derives the current status from mode selection and the remaining time
	 * balance.
	 */
	public TimeScapeStatus getStatus(long remainingMillis) {
		if (mode == null) {
			return TimeScapeStatus.UNINITIALIZED;
		}
		return remainingMillis == 0L ? TimeScapeStatus.EXPIRED : TimeScapeStatus.ACTIVE;
	}

	public TimeScapeMode getMode() {
		return mode;
	}
}