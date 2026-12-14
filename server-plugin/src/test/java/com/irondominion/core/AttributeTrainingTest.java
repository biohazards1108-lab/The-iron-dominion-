package com.irondominion.core;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AttributeTrainingTest {
    @Test
    void eachPlayerLevelAwardsOneAttributePoint() {
        PlayerProfile profile = new PlayerProfile(UUID.randomUUID(), "Tester");
        profile.addExperience(100);
        assertEquals(2, profile.level());
        assertEquals(1, profile.unspentAttributePoints());
    }

    @Test
    void attributeTrainingConsumesOnePointAndIncreasesOnlyChosenAttribute() {
        PlayerProfile profile = new PlayerProfile(UUID.randomUUID(), "Tester");
        profile.addExperience(100);
        assertTrue(profile.trainAttribute("Strength"));
        assertEquals(2, profile.attributes().get("Strength"));
        assertEquals(1, profile.attributes().get("Vitality"));
        assertEquals(0, profile.unspentAttributePoints());
    }

    @Test
    void trainingCannotBeUsedWithoutPointsOrPastCap() {
        PlayerProfile profile = new PlayerProfile(UUID.randomUUID(), "Tester");
        assertFalse(profile.trainAttribute("Strength"));
        profile.unspentAttributePoints(2);
        profile.attributes().put("Strength", 100);
        assertFalse(profile.trainAttribute("Strength"));
        assertEquals(2, profile.unspentAttributePoints());
    }

    @Test
    void unknownAttributesCannotBeTrained() {
        PlayerProfile profile = new PlayerProfile(UUID.randomUUID(), "Tester");
        profile.unspentAttributePoints(1);
        assertFalse(profile.trainAttribute("Godhood"));
    }
}
