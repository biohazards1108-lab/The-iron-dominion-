# Iron Dominion Next Integrated Plugin — Engineering Plan

## Scope
The next integrated server plugin is to extend the already green-lighted Soul Book/classes module with:
- 35 armor sets / 140 individually identified armor pieces.
- Five equipment tiers: Medium, High, Mythic, Legendary, God.
- Four custom dimensions: Ashen Dominion, Void Expanse, Celestial Reach, Wraithlands.
- Rift Projector endgame portal progression.
- Java + Geyser Bedrock item identity and visual parity.

## Carried-forward source of truth
- `src/main/resources/armor-sets.json` is copied from the prior 35-set registry. It contains 35 unique set names, four slots each, custom model data ranges beginning at 3001, and the recorded full-set bonus labels.
- `src/main/resources/dimensions.json` preserves the four realm identities and their environment, hazards, landmarks, and encounter direction.

## Armor implementation gates
1. Preserve all existing item IDs and custom model data; validate every one of the 140 piece IDs is unique.
2. Use PDC/namespaced item identity; never trust display names alone.
3. Correct helmet/chestplate/leggings/boots equip slots and prevent invalid-slot placement.
4. Persist durability, repair identity, and ownership only where explicitly configured.
5. Recalculate set bonuses on join, respawn, inventory changes, world change, item break, and reload.
6. Track and remove only modifiers/effects owned by this plugin.
7. A full-set passive activates only when all four valid pieces share the same set ID.
8. Implement all 35 passives as data-driven mechanics with trigger, cooldown, duration, PvP/boss rules, and feedback.
9. Provide recipes and item models without colliding with the existing Soul Book or weapon model IDs.
10. Verify Java and Bedrock rendering and equip behavior separately.

## Dimension implementation gates
1. Create/validate world folders and world UUID records without overwriting existing player builds.
2. Implement deterministic world seeds and bounded chunk generation.
3. Ashen: central fortress, volcanic basalt/lava terrain, ash storms, fire tornado hazards.
4. Void: isolated single-block arrival, dark castle, floating islands, perpetual night, monochrome palette, violet lightning.
5. Celestial: radiant crystal forests, high sanctuaries, floating terraces, astral hazards.
6. Wraithlands: haunted forests, gothic ruins, cursed swamps, spectral fog and soul-light encounters.
7. Build the Rift Projector as the progression-gated portal activator; validate materials, ownership, cooldown, destination, and safe arrival.
8. Provide safe return anchors, world-border handling, death/respawn routing, and unload/restart persistence.
9. No dimension is marked complete until terrain, structures, hazards, portal travel, return travel, and Geyser client visibility pass in-game tests.

## Current status
- Soul Book/class icon revision 0.2.0: Java 25 / Paper 26.3 compile passed; custom icon packs assembled. Client-side Java and Bedrock rendering still needs live validation.
- Armor registry: carried forward as data; not yet wired into the current class plugin.
- Dimension registry: design data carried forward; no new world generator or portal runtime has been compiled in this next module yet.

## Compatibility rule
Do not replace the green-lighted class plugin in-place with an incomplete armor/dimension build. Ship the next integrated plugin as a separately versioned candidate, preserve the working class JAR, and validate on a staging world before production.
