# Configuration

## Mod Menu
Open the config screen via Mod Menu (needs YACL). Category **Nether**:

| Option | Default | Description |
|---|---|---|
| Nether build height | 127 | Maximum allowed build height in the Nether. See [Nether rules](nether-rules.md). |
| Disallowed blocks | ice variants | Blocks that cannot be placed in the Nether. |

## Config file
Settings are stored in `config/tjm.json`:

```json
{
  "maxBuildHeight": 127,
  "disallowedNetherBlocks": [
    "minecraft:ice",
    "minecraft:packed_ice",
    "minecraft:frosted_ice",
    "minecraft:blue_ice"
  ]
}
```

A missing file is created with the defaults. An invalid file (for example a JSON syntax error) is ignored: the defaults are used, a warning is logged, and the file stays on disk until you save from the config screen. A missing field falls back to its default.

## Migrating from `overworldinfrastructure.json`
Before the mod was renamed, the config was called `config/overworldinfrastructure.json`. If `tjm.json` does not exist but the old file does, the old file is moved to `tjm.json` on startup, so your settings are kept. If both exist, `tjm.json` is used and the old file is left alone.
