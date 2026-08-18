package com.timescape.account;

import java.util.EnumMap;
import java.util.Map;
import net.runelite.api.Skill;

/**
 * Maintains per-skill XP baselines and reports only newly earned experience.
 */
public final class SkillExperienceTracker {
    private final Map<Skill, Integer> skillXp = new EnumMap<>(Skill.class);

    public SkillExperienceTracker() {
    }

    public void reset() {
        skillXp.clear();
    }

    /**
     * Records a skill's current XP and returns its positive increase since the
     * previous update.
     * A first observation or an XP decrease establishes a new baseline without
     * awarding XP.
     */
    public int record(Skill skill, int xp) {
        Integer previousXp = skillXp.put(skill, xp);
        return previousXp == null || xp <= previousXp ? 0 : xp - previousXp;
    }
}