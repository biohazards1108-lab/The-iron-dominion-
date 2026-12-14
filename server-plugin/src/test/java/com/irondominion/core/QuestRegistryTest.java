package com.irondominion.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class QuestRegistryTest {
    @Test
    void publicQuestCatalogueContainsOneHundredFiftyQuests() {
        assertEquals(150, QuestRegistry.visible().size());
        assertEquals(151, QuestRegistry.all().size());
    }

    @Test
    void sixthSaintSeatQuestIsHiddenAndWorldChanging() {
        QuestRegistry.QuestDefinition quest = QuestRegistry.get("five_exception");
        assertNotNull(quest);
        assertTrue(quest.hidden());
        assertEquals(QuestRegistry.Objective.WORLD_CHANGING_EVENT, quest.objective());
        assertEquals(5, quest.target());
        assertEquals(0, quest.rewardXp());
    }

    @Test
    void allQuestIdentifiersAreUnique() {
        assertEquals(QuestRegistry.all().size(),
            QuestRegistry.all().stream().map(QuestRegistry.QuestDefinition::id).distinct().count());
    }
}
