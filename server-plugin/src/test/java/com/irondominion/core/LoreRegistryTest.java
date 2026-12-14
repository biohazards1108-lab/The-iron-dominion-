package com.irondominion.core;

import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class LoreRegistryTest {
    @Test
    void loreFragmentIdentifiersAreUnique() {
        assertEquals(LoreRegistry.all().size(),
            new HashSet<>(LoreRegistry.all().stream().map(LoreRegistry.LoreFragment::id).toList()).size());
    }

    @Test
    void secretCreatorFragmentsAreNotPublicByDefault() {
        assertFalse(LoreRegistry.get("the_shaper").publicEntry());
        assertFalse(LoreRegistry.get("makers_fear").publicEntry());
        assertTrue(LoreRegistry.publicFragments().stream().allMatch(LoreRegistry.LoreFragment::publicEntry));
    }

    @Test
    void everyFragmentHasReadableTitleAndText() {
        assertTrue(LoreRegistry.all().stream().allMatch(fragment ->
            !fragment.title().isBlank() && fragment.text().length() > 100));
    }
}
