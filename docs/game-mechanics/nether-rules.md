# Nether rules

Both rules apply only when placing a block in the Nether. Placement in the Overworld and the End is unaffected. Both can be changed in the [configuration](configuration.md).

## Build height limit
Blocks cannot be placed at or above `maxBuildHeight`. The default is `127`, so **Y=126 is the highest block you can place**. When a placement is blocked, the overlay message "You can't place blocks over Y=127 in the Nether" is shown (with your configured height).

## Disallowed blocks
A list of block IDs that cannot be placed in the Nether. The default is the ice variants:

- `minecraft:ice`
- `minecraft:packed_ice`
- `minecraft:frosted_ice`
- `minecraft:blue_ice`

### How entries are read
- IDs are **case-insensitive** and surrounding spaces are ignored: `Minecraft:ICE` is the same as `minecraft:ice`.
- An entry without a namespace defaults to `minecraft:`, so `ice` means `minecraft:ice`.
- Blank or invalid entries are ignored.
- The namespace still matters: `othermod:ice` is a different block from `minecraft:ice`.
