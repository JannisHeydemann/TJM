# Advancements

## Journey tab
The root advancement `tjm:root` ("The Journey Matters", bedrock icon) creates the **Journey** tab. It is granted automatically (tick trigger) with no toast or chat message. All other advancements are children of it.

## Advancements
| Advancement | ID | Icon | How to get it |
|---|---|---|---|
| The Roof Is Lava | `tjm:adventure/nether_roof` | Bedrock | Stand on the bedrock roof in the Nether (feet at Y >= 128, bedrock directly below). Checked every tick. |
| The First of Its Kind | `tjm:adventure/first_of_its_kind` | Bone | Have your tamed wolf kill a mob in the Nether. |
| The Grocer | `tjm:adventure/the_grocer` | Emerald | Trade with a villager of every profession (13 criteria, all required). |

All three use the "goal" frame and grant no rewards. `nether_roof` and `first_of_its_kind` use the `minecraft:impossible` trigger and are awarded from code (see [Code Documentation](../Code-Documentation.md)). `the_grocer` is fully data driven.

## The Grocer: required professions
Trade with a villager of each of these professions:

armorer, butcher, cartographer, cleric, farmer, fisherman, fletcher, leatherworker, librarian, mason, shepherd, toolsmith, weaponsmith.
