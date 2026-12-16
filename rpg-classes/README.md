# Iron Dominion Classes — development candidate

This is a dedicated Paper plugin module for the class-system workstream. It does not replace the legacy 1.6.4 bridge.

## Current scope
- Generates 100 distinct disciplines from 10 archetypes × 10 aspects.
- Main class and independent sub-discipline slots.
- Server-side randomized starting stats persisted by UUID.
- Five-rank progression model and a five-seat Saint registry.
- Commands: /class list, /class choose <id>, /class sub <id>, /class stats, /class progress, /class saint, /soulbook.

## Important implementation status
This is an early development candidate, not a release-ready build. XP accrual and tier promotion are not yet connected to a complete progression event/reward loop; Saint petition currently enforces the seat cap but must be tied to a verified Grandmaster progression path. The Soul Book command currently grants the named item; its mobile-safe interactive menu is a later integration task. Do not install on the production server.

## Build
Requires Java 25 and Maven. The Paper API version is pinned in pom.xml. Build with:
```sh
mvn -U clean package
```
Output: target/IronDominionClasses-0.1.0-SNAPSHOT.jar
