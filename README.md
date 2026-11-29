# BeaconGrid

A small client-side overlay for planning beacon placement for Minecraft 26.3 (Fabric, Java 25).
It draws a grid of beacon cells on the ground, marks where each beacon goes, and tints the cell
you are standing in. The radius is configurable, so it works for non-vanilla ranges.

A beacon with radius `r` covers `2r + 1` blocks per axis, so beacons placed `2r + 1` apart tile
the plane with no gaps and no overlap. Vanilla level 4 is `r = 50`, spacing 101.

## Use

1. `/bg radius 50` sets the beacon radius (vanilla: 20, 30, 40, 50).
2. Stand where one beacon goes and run `/bg anchor` (or bind **Put a beacon position at my feet**).
   `/bg anchor <x> <z>` takes coordinates.
3. Follow the markers. `J` toggles the overlay.

To cover a known rectangle with the fewest beacons: `/bg area <x1> <z1> <x2> <z2>`. It centres the
grid on the area and reports the beacon count.

Other commands: `/bg y <level|follow>`, `/bg range <cells>`, `/bg lines|markers|cell|hud|seethrough <true|false>`,
`/bg on|off`. Everything is also in `config/beacongrid.json`.

## Build

`./gradlew build` with JDK 25. Output is in `build/libs/`.
