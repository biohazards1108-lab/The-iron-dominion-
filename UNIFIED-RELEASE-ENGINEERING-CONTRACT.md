# Iron Dominion Unified Release — Engineering Contract

Status: implementation plan / release gate. This document does not claim the systems below are implemented.

## Runtime target

The active server target recorded for Iron Dominion is Paper 26.3 on Java 25, with Geyser and Floodgate for Bedrock cross-play. The existing minecraft-plugin and npc-plugin Maven projects target CraftBukkit/Cauldron 1.6.4 (Java 6/8-era APIs). They are legacy integrations and must not be copied into the modern server release or treated as compatible with Paper 26.3.

The unified release must be built against the exact Paper API for the target server and Java 25 toolchain. The build must fail on compilation errors; no local Bukkit stubs or placeholder APIs may be used.

## Packaging boundary

Deliver one installable Paper plugin JAR for server-side gameplay, plus one companion ZIP containing:
- the exact source tree and reproducible build instructions;
- generated Java resource pack and pack metadata;
- Bedrock resource/behavior pack files and Geyser mapping/delivery configuration;
- default configuration, migration notes, checksums, and QA reports.

A .mcpack is not a Paper plugin. Bedrock pack delivery and custom item/block mappings must be explicitly configured and tested through Geyser/Floodgate; they must not be represented as automatically installed by dropping a file in plugins/.

## Integrated gameplay acceptance scope

### Soul Book
- One central interface item; no Soul Phone.
- Mobile/touch-safe interaction path that does not depend on right-click alone.
- Menus for character, quests, disciplines, inventory/codex, and progression.
- Every menu action has a server-side permission/state check; no client-only authority.
- Reopen, close, back, pagination, and reconnect behavior tested.

### Quest engine
- 150 uniquely identified quest definitions loaded and schema-validated at startup.
- Quest lifecycle: available, accepted, active, completed, claimed; prerequisites and chapter ordering enforced.
- Objectives driven by actual server events, not manual fake counters.
- Player progress persisted by UUID and safely migrated between plugin versions.
- Rewards granted exactly once, with idempotent claim handling.
- Admin inspection/reset tools and diagnostics.

### Character progression
- One main class plus supported sub-disciplines, each with explicit rank progression.
- Randomized stat assignment generated server-side and persisted.
- Five server-wide Saint seats with atomic claim/transfer rules and audit history.
- Hidden sixth-seat content remains secret in player-facing UI until its conditions are met.

### Content systems
- Weapon/armor/ore catalogues with validated identifiers, recipes, stats, and resource references.
- Machines with placement identity, inventories, processing state, chunk-unload/restart persistence, and protection checks.
- Four dimensions: Ashen, Void, Celestial, Wraithlands; world creation, spawn safety, portal access, and recovery paths.
- Boss/NPC encounters with phase state, rewards, respawn policy, and exploit-resistant damage handling.
- Rift Generator and portal progression gated by endgame requirements.

## Release gates (all required)

1. Build: clean reproducible build on Java 25 against the target Paper API; dependency and shading checks pass.
2. Static validation: every content ID unique; all referenced textures/models/sounds exist; all recipes resolve; all quest prerequisites form an acyclic graph.
3. Server integration: plugin enables on a clean Paper 26.3 test server with no severe warnings/errors; reload/restart and data migration pass.
4. Gameplay: quest lifecycle, reward idempotency, progression, class/saint constraints, machines, bosses, dimensions, and portal are exercised in automated or repeatable test scenarios.
5. Java client: item visuals, menus, recipes, and interaction flows verified in-game.
6. Bedrock client: Geyser pack delivery, mappings, item visuals, touch navigation, and reconnect tested on Minecraft for Windows and mobile.
7. Packaging: one final JAR and one complete source/assets ZIP; SHA-256 manifest; install/rollback guide; test report listing passed, failed, and not-tested items.

No feature may be marked complete merely because its configuration or content definition exists. No release may be labelled ready while any release gate is untested or failing.

## Known integration risk

The legacy shop/rank bridge and NPC project are pinned to CraftBukkit 1.6.4. They require deliberate porting or replacement. The legacy code may be mined for business rules, but it is not a compatible runtime dependency for the modern unified plugin.

## Current status

This is an engineering contract only. It does not claim that the Soul Book UI, quest runtime, class/Saint engine, machine engine, dimensions, bosses, or Geyser pack delivery have been implemented or tested.