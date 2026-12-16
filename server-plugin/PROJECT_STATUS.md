# Iron Dominion Core — development status and handoff

Current source branch: `iron-dominion-server-plugin-v1`
Latest compile-verified source commit: `46a37d31ec084372b6b9115f7bb145b2599dcc1`

## Verified in CI
- Java 25 toolchain provisioned successfully.
- Paper 26.3 API and Floodgate/Cumulus API dependencies resolved.
- Maven `clean verify` completed successfully.
- 24 JUnit tests passed (0 failures, 0 errors, 0 skipped).
- Candidate JAR produced and uploaded:
  - Workflow: https://github.com/biohazards1108-lab/The-iron-dominion-/actions/runs/49349988711
  - Artifact: IronDominionCore-build-46a37d31ec084372b6b9115f7bb145b2599dcc1e
- Downloaded artifact inspected. JAR contains plugin.yml/config.yml and compiled plugin, profile, quest, lore, Java Soul Book and Floodgate form classes.

## Implemented foundation
- Java 25 + Paper 26.3 Maven project and automated CI.
- Persistent UUID-backed profiles with schema versioning, atomic replacement and .bak backups; plugin refuses to overwrite data created by a newer schema.
- Main profile level and XP.
- 100 canonical independent disciplines and 10-rank ladder.
- Player level-ups award one attribute point; eight attributes can be trained through the Java/Bedrock Soul Book UI, capped at 100.
- One permanent Main Class choice from 12 original roles.
- One permanent Apex Specialization per player.
- Five ordinary Saint seats plus separately recorded hidden sixth-seat exception.
- Activity progression for hostile mob kills, mining, ore mining, fishing and crafting with diminishing returns.
- Quest catalogue: 150 public quests plus one hidden sixth-seat exception quest.
- Quest progress persistence, prerequisites, rewards, and admin quest-event trigger.
- Discoverable Creator lore archive with public fragments and locked secrets; lore unlock persistence and admin unlock command.
- Six original spells with mana costs, cooldowns, timed self-effects, gradual mana regeneration, player casting command, and Java/Bedrock Soul Book spellbook.
- Admin-only hidden-class foundations: GLITCH cloak/heal/armor repair and fire/poison/wither immunity; HELLBRINGER timed combat buffs and 240-HP signature sword; THE VOID retaliation, 5-block tagged-weapon area damage, and a 4-block natural-block mining AoE that dispatches protection-aware BlockBreakEvents.
- Reading a lore fragment contributes to Lore Study quests only the first time it is read.
- Arcane Soul Book item and Java inventory UI.
- Floodgate/Cumulus Bedrock touchscreen UI for profile, class, discipline, quest, lore and Saint pages.
- Commands: /soulbook, /dominion status, reload, grantxp, grantdisciplinexp, setapex, questevent, grantlore, disciplines, save.
- First-join Soul Book delivery and autosave.

## Outstanding work — do not mark complete
1. Add real attribute point progression, training costs, and anti-exploit validation.
2. Implement natural spell discovery, spell components, Spell Forge crafting, and a broader balanced spell catalogue; the current six spells are the first safe-casting module.
3. Expand class abilities and connect class selection to skill/attribute bonuses.
4. Add in-game lore-book items, research tables, fragments and legitimate discovery triggers (admin unlock is a QA tool only).
5. Implement boss-specific quest triggers and world-changing events from trusted server events rather than admin-only advancement.
6. Complete hidden admin-only GLITCH, HELLBRINGER and THE VOID classes: custom armor/weapon visuals, THE VOID's 4-block protected mining AoE, final class abilities, and UUID-based admin assignment.
7. Integrate existing RPEngine item/resource pack pipeline without duplicate registrations; validate visuals on Java and Bedrock.
8. Implement machines, recipes, dimensions, rift projector, mobs and bosses as isolated modules.
9. Add automated integration tests and a real Paper 26.3 test-server boot test; test Floodgate forms with Bedrock clients.
10. Build migration tooling from existing RPGskills/RPEngine data after inspecting actual current plugin data files.
11. Produce a release package with rollback, backup and mobile-friendly installation instructions only after the above QA.

## Release safety
- Current JAR is a compile-verified development candidate only.
- It has NOT been installed on Akliz and has NOT been tested on the live server.
- Do not upload this candidate JAR to the production server.
- Do not remove or overwrite existing plugins, worlds, player data or resource packs.
- Keep development isolated on this branch until the replacement has passed full QA.
