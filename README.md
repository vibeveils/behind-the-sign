# Behind the Sign

A client-side Fabric mod for Minecraft 26.4 and 26.4.1. Right-clicking a sign or item frame that is attached to a container opens the container.

## Controls

| Action | Result |
| --- | --- |
| Use (right-click) a sign or item frame on a container | Opens the container |
| Sneak + use | Uses the sign or item frame: edit, dye, wax, insert or rotate an item |

To use a different key, bind **Use Sign/Item Frame** in Options > Controls > Key Binds > Miscellaneous. Hold that key instead of sneaking. While it is unbound, sneak is used.

## What counts as a container

Chests, trapped, copper and ender chests, barrels, shulker boxes, furnaces, smokers, blast furnaces, hoppers, droppers, dispensers, crafters, brewing stands and beacons, plus modded blocks whose block entity provides a menu. Lecterns, shelves, chiseled bookshelves, jukeboxes and decorated pots are left alone.

Wall, standing and both kinds of hanging sign work, as do item frames and glow item frames. Signs and item frames that are not attached to a container behave as normal.

## Building

Needs JDK 25.

    ./gradlew build

The jar is written to `build/libs/`. Use the one without `-sources`. On GitHub, the included workflow builds it on every push.
