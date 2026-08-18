package com.timescape.account;

import net.runelite.api.Skill;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class SkillExperienceTrackerTest {
    @Test
    public void firstStatUpdateAfterLoginEstablishesBaseline() {
        SkillExperienceTracker tracker = new SkillExperienceTracker();

        assertEquals(0, tracker.record(Skill.WOODCUTTING, 5_000_000));
        assertEquals(1_250, tracker.record(Skill.WOODCUTTING, 5_001_250));
    }

    @Test
    public void resetRequiresNewBaselineForEverySkill() {
        SkillExperienceTracker tracker = new SkillExperienceTracker();
        tracker.record(Skill.WOODCUTTING, 1_000);
        tracker.record(Skill.MINING, 2_000);

        tracker.reset();

        assertEquals(0, tracker.record(Skill.WOODCUTTING, 9_000_000));
        assertEquals(0, tracker.record(Skill.MINING, 8_000_000));
    }

    @Test
    public void decreasesRebaseWithoutAwardingXp() {
        SkillExperienceTracker tracker = new SkillExperienceTracker();
        tracker.record(Skill.WOODCUTTING, 10_000);

        assertEquals(0, tracker.record(Skill.WOODCUTTING, 9_000));
        assertEquals(500, tracker.record(Skill.WOODCUTTING, 9_500));
    }
}