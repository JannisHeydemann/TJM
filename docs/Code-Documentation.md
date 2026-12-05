# Code Documentation

Package root: `astro.tjm` (mod id `tjm`). Entrypoints are declared in `fabric.mod.json`.

## Classes
| Class | Role |
|---|---|
| `TheJourneyMatters` | Main entrypoint (`ModInitializer`). Registers end-of-level-tick listeners (Nether roof check, and the elytra listener that drops elytra from the inventory and chest slot) and an after-death listener (wolf kill check). `award(...)` grants a criterion of an `adventure/*` advancement. |
| `TheJourneyMattersModMenu` | Mod Menu entrypoint; returns the config screen factory. |
| `config.TheJourneyMattersConfig` | Config values: `maxBuildHeight`, `disallowedNetherBlocks`. |
| `config.TheJourneyMattersConfigManager` | Loads and saves the config as JSON (Gson) as `config/tjm.json` in the Fabric config dir. `getConfig()` lazy-loads. Moves a legacy `overworldinfrastructure.json` to `tjm.json` if only that exists. The testable logic is in package-private `parse(String)`, `load(Path)` and `save(Path, config)`; the public methods delegate with the Fabric config dir. |
| `rules.NetherRules` | Pure helpers with no Minecraft imports: `normalizeId`, `isDisallowed`, `exceedsBuildHeight`. Used by `BlockItemMixin` and unit tested. |
| `config.TheJourneyMattersConfigScreen` | Builds the YACL config screen. |
| `mixin.BlockItemMixin` | Mixin on `BlockItem#place`, cancelling placement in the Nether for the height limit and disallowed blocks. Registered in `tjm.mixins.json`. |

## Elytra listener
Two end-of-level-tick listeners in `TheJourneyMatters` drop elytra: one scans the player's inventory slots, the other checks the chest equipment slot. Containers such as chests are not scanned. See [Elytra](game-mechanics/elytra.md).

## Resources
- `data/tjm/advancement/root.json` and `adventure/*.json` – advancements.
- `assets/tjm/lang/en_us.json`, `de_de.json` – translations (advancement titles, config labels, messages).
- `assets/tjm/textures/gui/advancements/journey.png` – tab background.

## How to add an advancement
1. Create `data/tjm/advancement/adventure/<name>.json` with `"parent": "tjm:root"`.
2. Add `advancements.tjm.<name>.title` / `.description` to every lang file.
3. Data driven: use a vanilla trigger (see `the_grocer.json`).
   Code driven: use the `minecraft:impossible` trigger and call `award(player, world, "<name>", "<criterion>")` from an event in `TheJourneyMatters`.

## Build
`./gradlew build` (JDK 25). Unit tests: `./gradlew test`. See [Contributing](Contributing.md).
