package com.irondominion.core;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ProgressionFoundationTest {
    @Test
    void disciplineRegistryContainsOneHundredUniqueDisciplines() {
        assertEquals(100, DisciplineRegistry.all().size());
        assertEquals(100, new HashSet<>(DisciplineRegistry.all()).size());
        assertTrue(DisciplineRegistry.contains("swordsmanship"));
        assertEquals("Swordsmanship", DisciplineRegistry.canonical("SWORDSMANSHIP"));
        assertNull(DisciplineRegistry.canonical("not a discipline"));
    }

    @Test
    void mainClassRegistryHasDistinctOriginalRoles() {
        assertEquals(12, MainClassRegistry.all().size());
        assertEquals(12, new HashSet<>(MainClassRegistry.all()).size());
        assertEquals("Arcanist", MainClassRegistry.canonical("arcanist"));
    }

    @Test
    void playerLevelUsesCumulativeExperienceThresholds() {
        PlayerProfile profile = new PlayerProfile(UUID.randomUUID(), "Tester");
        assertEquals(1, profile.level());
        profile.addExperience(99);
        assertEquals(1, profile.level());
        profile.addExperience(1);
        assertEquals(2, profile.level());
        assertEquals(0, profile.experience());
    }

    @Test
    void disciplineProgressLevelsIndependentlyFromPlayerLevel() {
        PlayerProfile profile = new PlayerProfile(UUID.randomUUID(), "Tester");
        PlayerProfile.DisciplineProgress mining = new PlayerProfile.DisciplineProgress();
        mining.addExperience(150);
        profile.disciplines().put("Mining", mining);
        assertEquals(2, mining.level());
        assertEquals(1, profile.level());
        assertEquals(0, mining.experience());
    }

    @Test
    void rankLadderContainsTenDefinedRanks() {
        assertEquals(10, ProgressionService.RANKS.length);
        assertEquals("Novice", ProgressionService.RANKS[0]);
        assertEquals("Saint", ProgressionService.RANKS[9]);
    }

    @Test
    void disciplineProgressNeverFallsBelowRankOneOrExceedsTen() {
        PlayerProfile.DisciplineProgress progress = new PlayerProfile.DisciplineProgress();
        progress.rank(0);
        assertEquals(1, progress.rank());
        progress.rank(99);
        assertEquals(10, progress.rank());
    }
}
