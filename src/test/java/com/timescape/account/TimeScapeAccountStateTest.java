package com.timescape.account;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class TimeScapeAccountStateTest {
	@Test
	public void derivesRunStatusFromModeAndTime() {
		TimeScapeAccountState uninitialized = TimeScapeAccountState.uninitialized();
		assertEquals(TimeScapeStatus.UNINITIALIZED, uninitialized.getStatus(0L));

		TimeScapeAccountState active = TimeScapeAccountState.active(TimeScapeMode.HARDMODE);
		assertEquals(TimeScapeStatus.ACTIVE, active.getStatus(1L));
		assertEquals(TimeScapeStatus.EXPIRED, active.getStatus(0L));
	}
}