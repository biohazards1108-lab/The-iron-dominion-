# Iron Dominion Classes — Soul Book Candidate 0.2.0

Paper 26.3 / Java 25 class-system module.

## Included
- 100 discipline entries (10 archetypes × 10 aspects), each with its own codex entry and unique icon model ID.
- Main class and independent sub-class selection.
- Randomized starting attributes, persisted player profiles, XP/rank progression, and the Five Saint seat limit.
- Touch-friendly 54-slot Soul Book menu, detailed class pages, and player Soul summary.
- Soul Book item is issued once per player and can be recovered/opened with `/soulbook`.

## Required visual resource pack
The Soul Book and the 100 class crests use Minecraft custom model data:
- Soul Book: `12002`
- Disciplines: `13001–13100` in codex order.

Install the matching **IronDominion-SoulBook-Art-Pack-1.2.0.zip** as the server resource pack. Host the ZIP at a direct HTTPS URL, set `resource-pack=<URL>` in `server.properties`, and restart. Set `require-resource-pack=true` if all Java players must accept it. The pack is separate from the plugin JAR.

The included art pack contains one texture/model per discipline. Bedrock clients using Geyser need a separately mapped Bedrock resource pack for the same art; the Java pack alone does not provide Bedrock item textures.

## Commands
- `/soulbook` — ensure the Soul Book exists and open the codex.
- `/class list [page]`
- `/class choose <id>`
- `/class sub <id>`
- `/class stats`
- `/class progress`
- `/class saint`

## QA status
The Paper/Java compile workflow is the build gate. A successful compile does not certify resource-pack delivery or live Java/Bedrock visual behavior. The active server owner has confirmed the previous class-plugin build is green in-game; this custom-crest revision requires a new install and client-pack verification before it is considered fully validated.
