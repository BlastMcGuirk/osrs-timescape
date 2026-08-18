package com.timescape;

import java.util.EnumMap;
import java.util.Map;
import net.runelite.api.Skill;

final class SkillExperienceTracker {
    private final Map<Skill, Integer> skillXp = new EnumMap<>(Skill.class);

    void reset() {
        skillXp.clear();
    }

    int record(Skill skill, int xp) {
        Integer previousXp = skillXp.put(skill, xp);
        return previousXp == null || xp <= previousXp ? 0 : xp - previousXp;
    }
}