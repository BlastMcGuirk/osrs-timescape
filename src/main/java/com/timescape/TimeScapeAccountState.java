package com.timescape;

final class TimeScapeAccountState {
	private final TimeScapeMode mode;

	private TimeScapeAccountState(TimeScapeMode mode) {
		this.mode = mode;
	}

	static TimeScapeAccountState uninitialized() {
		return new TimeScapeAccountState(null);
	}

	static TimeScapeAccountState active(TimeScapeMode mode) {
		if (mode == null) {
			throw new IllegalArgumentException("mode is required");
		}
		return new TimeScapeAccountState(mode);
	}

	TimeScapeStatus getStatus(long remainingMillis) {
		if (mode == null) {
			return TimeScapeStatus.UNINITIALIZED;
		}
		return remainingMillis == 0L ? TimeScapeStatus.EXPIRED : TimeScapeStatus.ACTIVE;
	}

	TimeScapeMode getMode() {
		return mode;
	}
}