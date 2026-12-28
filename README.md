<img src="src/main/resources/assets/gravemark/icon.png" width="96" align="right" alt="">

# Gravemark

Points you back to where you died and counts down the time your items have left.

![Screenshot](docs/screenshot.png)

## What it does

- An arrow, the distance and a countdown on screen after you die.
- The countdown only runs while you are close enough for the game to age your items, so it does not lie when you respawn far away.
- Remembers your last 20 deaths per world or server, with the cause and coordinates.
- Goes away by itself when you reach the spot, and does not bother you when you kept your inventory or carried nothing.
- Tells you when you fell into the void and there is nothing to collect.

## Keys

| Key | What it does |
|---|---|
| J | Open the list of deaths |

Every key can be changed in Options > Controls.

## Good to know

- Client side only: works on any server, and only uses what your own client already knows.
- The time is an estimate. Lava, cacti, other players and server plugins can take items sooner, and chunk loaders can make them vanish while you are away.
- English and Turkish.

## Install

1. Install [Fabric Loader](https://fabricmc.net/use/) for Minecraft 1.21.11.
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) and the jar from [Releases](https://github.com/wKerem-tech/gravemark/releases) in your `mods` folder.

## Build

`./gradlew build` needs Java 25 for Gradle and Java 21 for the mod, and puts the jar in `build/libs`. `./gradlew runClientGameTest` starts the real game and plays through the mod; the same test runs on every push.

## License

[MIT](LICENSE). The code was written with [Claude Code](https://claude.com/claude-code).
