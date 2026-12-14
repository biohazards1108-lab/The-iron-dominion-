package com.irondominion.core;

import org.bukkit.entity.EntityType;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class SpellDiscoveryTest {
    @Test
    void bossVictorySpellMappingsResolveToRegisteredSpells() {
        assertNotNull(SpellRegistry.get("night_veil"));
        assertNotNull(SpellRegistry.get("menders_light"));
        assertNotNull(SpellRegistry.get("iron_ward"));
        assertNotNull(SpellRegistry.get("gale_step"));
        assertNotNull(SpellRegistry.get("artificers_focus"));
        assertNotNull(SpellRegistry.get("emberheart"));
    }

    @Test
    void discoveredSpellSetPreventsDuplicateRewards() {
        PlayerProfile profile = new PlayerProfile(UUID.randomUUID(), "Tester");
        assertTrue(profile.discoveredSpells().add("night_veil"));
        assertFalse(profile.discoveredSpells().add("night_veil"));
        assertEquals(1, profile.discoveredSpells().size());
    }

    @Test
    void everyDiscoveryHasAValidRewardDefinition() {
        for (String id : new String[]{"night_veil","menders_light","iron_ward","gale_step","artificers_focus","emberheart"}) {
            assertNotNull(SpellRegistry.get(id), "Missing spell definition: " + id);
        }
    }
}
