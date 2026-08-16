package com.timescape;

import java.util.EnumMap;
import java.util.Map;
import net.runelite.api.Skill;

final class TimeScapeAccountState
{
	private final TimeScapeMode mode;
	private final EnumMap<Skill, Integer> skillLevels;
	private int questPoints;
	private int collectionCount;

	private TimeScapeAccountState(
		TimeScapeMode mode,
		Map<Skill, Integer> skillLevels,
		int questPoints,
		int collectionCount)
	{
		this.mode = mode;
		this.skillLevels = new EnumMap<>(Skill.class);
		this.skillLevels.putAll(skillLevels);
		this.questPoints = Math.max(0, questPoints);
		this.collectionCount = Math.max(0, collectionCount);
	}

	static TimeScapeAccountState uninitialized()
	{
		return new TimeScapeAccountState(null, new EnumMap<>(Skill.class), 0, 0);
	}

	static TimeScapeAccountState active(
		TimeScapeMode mode,
		Map<Skill, Integer> skillLevels,
		int questPoints,
		int collectionCount)
	{
		if (mode == null)
		{
			throw new IllegalArgumentException("mode is required");
		}
		return new TimeScapeAccountState(mode, skillLevels, questPoints, collectionCount);
	}

	TimeScapeStatus getStatus(long remainingMillis)
	{
		if (mode == null)
		{
			return TimeScapeStatus.UNINITIALIZED;
		}
		return remainingMillis == 0L ? TimeScapeStatus.EXPIRED : TimeScapeStatus.ACTIVE;
	}

	TimeScapeMode getMode()
	{
		return mode;
	}

	Map<Skill, Integer> getSkillLevels()
	{
		return new EnumMap<>(skillLevels);
	}

	int getQuestPoints()
	{
		return questPoints;
	}

	int getCollectionCount()
	{
		return collectionCount;
	}

	int recordSkillLevel(Skill skill, int level)
	{
		int sanitizedLevel = Math.max(0, level);
		Integer previousLevel = skillLevels.put(skill, sanitizedLevel);
		return previousLevel == null ? 0 : Math.max(0, sanitizedLevel - previousLevel);
	}

	int recordQuestPoints(int value)
	{
		int sanitizedValue = Math.max(0, value);
		int delta = Math.max(0, sanitizedValue - questPoints);
		questPoints = sanitizedValue;
		return delta;
	}

	int recordCollectionCount(int value)
	{
		int sanitizedValue = Math.max(0, value);
		int delta = Math.max(0, sanitizedValue - collectionCount);
		collectionCount = sanitizedValue;
		return delta;
	}
}