package com.timescape;

import java.util.EnumMap;
import java.util.Map;
import net.runelite.api.Skill;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class TimeScapeAccountStateTest
{
	@Test
	public void rewardsOnlyPositiveProgressDeltas()
	{
		Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
		levels.put(Skill.ATTACK, 10);
		TimeScapeAccountState state = TimeScapeAccountState.active(TimeScapeMode.NORMAL, levels, 20, 30);

		assertEquals(1, state.recordSkillLevel(Skill.ATTACK, 11));
		assertEquals(0, state.recordSkillLevel(Skill.ATTACK, 11));
		assertEquals(0, state.recordSkillLevel(Skill.ATTACK, 9));
		assertEquals(2, state.recordSkillLevel(Skill.ATTACK, 11));
		assertEquals(2, state.recordQuestPoints(22));
		assertEquals(0, state.recordQuestPoints(21));
		assertEquals(3, state.recordCollectionCount(33));
		assertEquals(0, state.recordCollectionCount(33));
	}

	@Test
	public void derivesRunStatusFromModeAndTime()
	{
		TimeScapeAccountState uninitialized = TimeScapeAccountState.uninitialized();
		assertEquals(TimeScapeStatus.UNINITIALIZED, uninitialized.getStatus(0L));

		TimeScapeAccountState active = TimeScapeAccountState.active(
			TimeScapeMode.HARDMODE,
			new EnumMap<>(Skill.class),
			0,
			0);
		assertEquals(TimeScapeStatus.ACTIVE, active.getStatus(1L));
		assertEquals(TimeScapeStatus.EXPIRED, active.getStatus(0L));
	}
}