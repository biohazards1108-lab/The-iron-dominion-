# Iron Dominion Core — handoff status

Last verified source commit: 5ef6717c455309a280f619978a6dbff69a0236c7

## Verified in CI
- Java 25 toolchain provisioned successfully.
- Paper 26.3 API dependency resolved from the official PaperMC Maven repository.
- Maven clean verify completed successfully.
- Candidate JAR was produced and uploaded as GitHub Actions artifact:
  - Workflow: https://github.com/biohazards1108-lab/The-iron-dominion-/actions/runs/49214422263
  - Artifact: IronDominionCore-build-5ef6717c455309a280f619978a6dbff69a0236c7
- The artifact ZIP was downloaded and inspected. It contains plugin.yml, config.yml, and compiled classes for the initial core/profile/command/Soul Book modules.

## Implemented foundation (not production-complete)
- Java 25 + Paper 26.3 Maven project and CI build.
- Plugin entry point and plugin.yml.
- YAML-backed player profile persistence.
- Base profile fields: Main Class, level, XP, Apex discipline, eight attributes, per-discipline XP/level/rank.
- Soul Book item marker and Java inventory GUI.
- /soulbook and /dominion status|reload|grantxp commands.
- Autosave and first-join book grant.

## Outstanding work — do not mark complete
1. Fix profile persistence threading and implement atomic/versioned backups and schema migrations.
2. Define and validate the complete 100-discipline registry.
3. Implement main-class selection, independent discipline XP/rank progression, one Apex specialization, five-seat Saint registry and secret sixth-seat exception.
4. Implement robust XP sources, anti-AFK/diminishing returns, training, attribute progression and achievements.
5. Implement the complete Arcane Soul Book page system and mobile-native Floodgate forms; verify behavior on Java and Bedrock clients.
6. Implement discovery-based spell library and Spell Forge.
7. Implement quests, lore, reputation and Saint registry.
8. Implement hidden admin-only GLITCH, HELLBRINGER and THE VOID classes with permissions.
9. Integrate RPEngine/ItemsAdder or chosen resource pipeline without duplicate pack registration; validate Java/Bedrock item visuals.
10. Implement machines, recipes, dimensions, rift projector, mobs and bosses as separate testable modules.
11. Add automated unit/integration tests, profile migration tests, item/recipe validation, and a Paper 26.3 test-server boot test.
12. Create an installation/rollback bundle and only then issue a release JAR.

## Safety / release status
- This is a compile-verified foundation candidate only.
- It has NOT been installed on Akliz or live-tested on the user's server.
- Do not upload this candidate JAR to the production server.
- Do not remove or overwrite any existing plugins, worlds, resource packs, or data.
- Keep all work on branch iron-dominion-server-plugin-v1 until the full plugin is validated.
