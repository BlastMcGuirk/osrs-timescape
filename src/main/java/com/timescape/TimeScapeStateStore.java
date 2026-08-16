package com.timescape;

import java.util.EnumMap;
import java.util.Map;
import net.runelite.api.Skill;
import net.runelite.client.config.ConfigManager;

final class TimeScapeStateStore
{
	static final String CONFIG_GROUP = "timescape";
	static final String LEGACY_REMAINING_KEY = "remainingMillis";

	private static final String MODE_KEY = "mode";
	private static final String REMAINING_KEY = "accountRemainingMillis";
	private static final String QUEST_POINTS_KEY = "questPoints";
	private static final String COLLECTION_COUNT_KEY = "collectionCount";
	private static final String LEVEL_PREFIX = "level.";

	private final ConfigManager configManager;

	TimeScapeStateStore(ConfigManager configManager)
	{
		this.configManager = configManager;
	}

	StoredState load(String profileKey)
	{
		TimeScapeMode mode = configManager.getConfiguration(CONFIG_GROUP, profileKey, MODE_KEY, TimeScapeMode.class);
		if (mode == null)
		{
			return new StoredState(TimeScapeAccountState.uninitialized(), 0L);
		}

		Long remainingMillis = configManager.getConfiguration(CONFIG_GROUP, profileKey, REMAINING_KEY, Long.class);
		Integer questPoints = configManager.getConfiguration(CONFIG_GROUP, profileKey, QUEST_POINTS_KEY, Integer.class);
		Integer collectionCount = configManager.getConfiguration(CONFIG_GROUP, profileKey, COLLECTION_COUNT_KEY, Integer.class);
		Map<Skill, Integer> skillLevels = new EnumMap<>(Skill.class);
		for (Skill skill : Skill.values())
		{
			Integer level = configManager.getConfiguration(CONFIG_GROUP, profileKey, levelKey(skill), Integer.class);
			if (level != null)
			{
				skillLevels.put(skill, level);
			}
		}

		TimeScapeAccountState accountState = TimeScapeAccountState.active(
			mode,
			skillLevels,
			questPoints == null ? 0 : questPoints,
			collectionCount == null ? 0 : collectionCount);
		return new StoredState(accountState, remainingMillis == null ? mode.getStartingMillis() : remainingMillis);
	}

	void save(String profileKey, TimeScapeAccountState state, long remainingMillis)
	{
		if (state.getMode() == null)
		{
			clear(profileKey);
			return;
		}

		configManager.setConfiguration(CONFIG_GROUP, profileKey, MODE_KEY, state.getMode());
		configManager.setConfiguration(CONFIG_GROUP, profileKey, REMAINING_KEY, Math.max(0L, remainingMillis));
		configManager.setConfiguration(CONFIG_GROUP, profileKey, QUEST_POINTS_KEY, state.getQuestPoints());
		configManager.setConfiguration(CONFIG_GROUP, profileKey, COLLECTION_COUNT_KEY, state.getCollectionCount());
		for (Map.Entry<Skill, Integer> entry : state.getSkillLevels().entrySet())
		{
			configManager.setConfiguration(CONFIG_GROUP, profileKey, levelKey(entry.getKey()), entry.getValue());
		}
	}

	void clear(String profileKey)
	{
		configManager.unsetConfiguration(CONFIG_GROUP, profileKey, MODE_KEY);
		configManager.unsetConfiguration(CONFIG_GROUP, profileKey, REMAINING_KEY);
		configManager.unsetConfiguration(CONFIG_GROUP, profileKey, QUEST_POINTS_KEY);
		configManager.unsetConfiguration(CONFIG_GROUP, profileKey, COLLECTION_COUNT_KEY);
		for (Skill skill : Skill.values())
		{
			configManager.unsetConfiguration(CONFIG_GROUP, profileKey, levelKey(skill));
		}
	}

	Long getLegacyRemainingMillis()
	{
		return configManager.getConfiguration(CONFIG_GROUP, LEGACY_REMAINING_KEY, Long.class);
	}

	void clearLegacyRemainingMillis()
	{
		configManager.unsetConfiguration(CONFIG_GROUP, LEGACY_REMAINING_KEY);
	}

	private static String levelKey(Skill skill)
	{
		return LEVEL_PREFIX + skill.name();
	}

	static final class StoredState
	{
		private final TimeScapeAccountState accountState;
		private final long remainingMillis;

		StoredState(TimeScapeAccountState accountState, long remainingMillis)
		{
			this.accountState = accountState;
			this.remainingMillis = Math.max(0L, remainingMillis);
		}

		TimeScapeAccountState getAccountState()
		{
			return accountState;
		}

		long getRemainingMillis()
		{
			return remainingMillis;
		}
	}
}