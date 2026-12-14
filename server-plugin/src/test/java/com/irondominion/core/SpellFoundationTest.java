package com.irondominion.core;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class SpellFoundationTest {
    @Test
    void spellLibraryHasUniqueDefinitionsAndSafeCosts() {
        assertEquals(6, SpellRegistry.all().size());
        assertEquals(6, SpellRegistry.all().stream().map(SpellRegistry.SpellDefinition::id).distinct().count());
        assertTrue(SpellRegistry.all().stream().allMatch(spell ->
            spell.manaCost() > 0 && spell.manaCost() <= 100 && spell.cooldownSeconds() >= 20));
    }

    @Test
    void manaIsBoundedAndCanBeSpentAndRestored() {
        PlayerProfile profile = new PlayerProfile(UUID.randomUUID(), "Tester");
        assertEquals(100, profile.mana());
        assertTrue(profile.spendMana(35));
        assertEquals(65, profile.mana());
        assertFalse(profile.spendMana(70));
        profile.restoreMana(20);
        assertEquals(85, profile.mana());
        profile.mana(500);
        assertEquals(100, profile.mana());
    }

    @Test
    void spellsMustBeExplicitlyDiscovered() {
        PlayerProfile profile = new PlayerProfile(UUID.randomUUID(), "Tester");
        assertFalse(profile.discoveredSpells().contains("emberheart"));
        profile.discoveredSpells().add("emberheart");
        assertTrue(profile.discoveredSpells().contains("emberheart"));
    }
}
