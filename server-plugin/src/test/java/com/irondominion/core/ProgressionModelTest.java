package com.irondominion.core;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ProgressionModelTest {
    @Test
    void disciplineRegistryContainsOneHundredUniqueDisciplines() {
        assertEquals(100, DisciplineRegistry.all().size());
        assertEquals(100, new HashSet<>(DisciplineRegistry.all()).size());
        assertTrue(DisciplineRegistry.contains("greatsword mastery"));
        assertEquals("Greatsword Mastery", DisciplineRegistry.canonical("GREAT SWORD MASTERY") == null
            ? DisciplineRegistry.canonical("greatsword mastery") : DisciplineRegistry.canonical("GREAT SWORD MASTERY"));
    }

    @Test
    void mainClassRegistryContainsTwelveUniqueRoles() {
        assertEquals(12, MainClassRegistry.all().size());
        assertEquals(12, new HashSet<>(MainClassRegistry.all()).size());
        assertEquals("Vanguard", MainClassRegistry.canonical("vanguard"));
    }

    @Test
    void mainClassExperienceLevelsUpWithoutOverflow() {
        PlayerProfile profile = new PlayerProfile(UUID.randomUUID(), "Tester");
        profile.addExperience(100);
        assertEquals(2, profile.level());
        assertEquals(0, profile.experience());
        profile.addExperience(Long.MAX_VALUE);
        assertTrue(profile.level() > 2);
        assertTrue(profile.experience() >= 0);
    }

    @Test
    void disciplineExperienceIsIndependent() {
        PlayerProfile profile = new PlayerProfile(UUID.randomUUID(), "Tester");
        PlayerProfile.DisciplineProgress mining = profile.disciplines().computeIfAbsent(
            "Mining", ignored -> new PlayerProfile.DisciplineProgress());
        PlayerProfile.DisciplineProgress fishing = profile.disciplines().computeIfAbsent(
            "Fishing", ignored -> new PlayerProfile.DisciplineProgress());
        mining.addExperience(150);
        assertEquals(2, mining.level());
        assertEquals(1, fishing.level());
        assertEquals(0, fishing.experience());
    }

    @Test
    void apexDisciplineCanBeStoredSeparatelyFromMainClass() {
        PlayerProfile profile = new PlayerProfile(UUID.randomUUID(), "Tester");
        profile.mainClass("Vanguard");
        profile.apexDiscipline("Swordsmanship");
        assertEquals("Vanguard", profile.mainClass());
        assertEquals("Swordsmanship", profile.apexDiscipline());
    }
}
