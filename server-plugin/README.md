# Iron Dominion Core — new server plugin

This is a clean, independent replacement project. It does **not** overwrite or depend on the older RPGskills, RPEngine, OreGen, or machine plugins. Install only after a tested release and a server backup.

## Target
- Paper 26.3 API line, Java 25.
- Geyser + Floodgate compatibility is an explicit requirement.
- Player progression is stored server-side; the Soul Book is only the UI/key item.
- Optional integrations must fail safely when a companion plugin is absent.

## Planned system modules
1. Core profiles, autosave, migration/versioned data.
2. Soul Book: profile, one Main Class, 100 independent Disciplines, training, attributes, spells, quests, lore, achievements, reputation, Saint Registry.
3. Rank ladder: Novice → Apprentice → Adept → Journeyman → Expert → Veteran → Master → Grandmaster → Transcendent → Saint. Only one Apex Specialization per player may pass rank 7. Five global Saint seats; the sixth requires the extraordinary secret exception quest.
4. XP event engine with diminishing returns and anti-AFK safeguards.
5. Spell library + discovery-based Spell Forge.
6. Quest and lore engines.
7. Admin-only hidden classes: GLITCH, HELLBRINGER, THE VOID.
8. Items, weapons, armor, machines, rift projector and dimensions as later isolated modules.
9. Bedrock-native touch forms through a guarded Floodgate integration; Java inventory UI remains available.

## Build
Run mvn -B clean verify from this directory with JDK 25 and network access to PaperMC's Maven repository. The JAR is written to target/.

## Release policy
- A green compile is not a live server test.
- Do not deploy to Akliz until Paper 26.3 + Java 25 integration tests pass.
- Preserve the previous plugin set and world backup. Never delete existing data folders during installation.
- Keep release artifacts separate from source archives and label every build with its QA status.
