# BeaconGrid

![BeaconGrid](docs/thumbnail.png)

**Report issues to:** https://github.com/LeivurGargiulo/BeaconGrid/issues

A small client-side overlay for planning beacon placement for Minecraft 26.3 (Fabric, Java 25).
It draws a grid of beacon cells on the ground, marks where each beacon goes, and tints the cell
you are standing in. The radius is configurable, so it works for non-vanilla ranges.

A beacon with radius `r` covers `2r + 1` blocks per axis, so beacons placed `2r + 1` apart tile
the plane with no gaps and no overlap. Vanilla level 4 is `r = 50`, spacing 101.

**Requires [LeivurUI](https://github.com/LeivurGargiulo/LeivurUI)** (shared GUI library) next to this mod in `mods/`. To build from source, put `leivurui-<version>+26.3.jar` (built from the LeivurUI repo) in `libs/`.

## Use

Open the settings from Mod Menu, or press `K` in game. `J` toggles the overlay.

1. Set the **beacon radius** (vanilla: 20, 30, 40, 50). The spacing is shown next to it.
2. Stand where one beacon goes and press **Beacon at my feet**, or type the X and Z.
3. Follow the markers.

To cover a known rectangle with the fewest beacons, enter two corners and press **Cover this
area**. It centres the grid on the area and shows the beacon count.

The language (English or Spanish) is a button in the top right of the settings. Everything is also in `config/beacongrid.json`. Mod Menu is optional.

## Build

`./gradlew build` with JDK 25. Output is in `build/libs/`.
