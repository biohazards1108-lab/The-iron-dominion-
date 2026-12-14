package com.irondominion.core;

import java.util.List;

public final class SpellRegistry {
    public enum Effect { HEAL, STRENGTH, RESISTANCE, SPEED, INVISIBILITY, HASTE }
    public record SpellDefinition(String id, String name, String school, String description,
                                  int manaCost, int cooldownSeconds, int durationSeconds,
                                  int amplifier, Effect effect) {}

    private static final List<SpellDefinition> SPELLS = List.of(
        new SpellDefinition("menders_light","Mender's Light","Sacred",
            "Restore a portion of your health through controlled restorative magic.",25,25,0,0,Effect.HEAL),
        new SpellDefinition("emberheart","Emberheart","Elemental · Fire",
            "Kindle a measured flame within your spirit, increasing strength.",35,45,18,1,Effect.STRENGTH),
        new SpellDefinition("iron_ward","Iron Ward","Warding",
            "Harden your body against incoming harm for a short time.",40,55,15,0,Effect.RESISTANCE),
        new SpellDefinition("gale_step","Gale Step","Elemental · Wind",
            "Borrow the speed of a passing storm.",25,30,14,1,Effect.SPEED),
        new SpellDefinition("night_veil","Night Veil","Shadow",
            "Fold your outline into the dark for a brief escape.",45,65,8,0,Effect.INVISIBILITY),
        new SpellDefinition("artificers_focus","Artificer's Focus","Arcane",
            "Sharpen your hands and mind for precise work.",30,40,22,1,Effect.HASTE)
    );

    private SpellRegistry() {}
    public static List<SpellDefinition> all() { return SPELLS; }
    public static SpellDefinition get(String id) {
        return SPELLS.stream().filter(spell -> spell.id().equalsIgnoreCase(id)).findFirst().orElse(null);
    }
}
