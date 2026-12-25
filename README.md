<img src="src/main/resources/assets/shared-health/icon.png" width="128" align="right" alt="Logo: a heart split in two">

# Shared Health

Three challenges about hearts. Try to beat Minecraft anyway.

A Fabric mod for Minecraft 26.3 and newer. Only the server needs it, together with [Fabric API](https://modrinth.com/mod/fabric-api). It also works in singleplayer. Players who have a challenge mod installed see at the top right that it is on.

## The three challenges

| Challenge | What happens |
|---|---|
| Shared Health `shared-health` | One health bar for everyone. Every hit counts for all, and if one dies, all die |
| Health Swap `health-swap` | Every 60 seconds the health bars change owners. Nobody keeps their own |
| No Natural Regen `no-natural-regen` | Food no longer heals you. Potions, golden apples and beacons still do |

- With Shared Health, natural healing counts once and not once per player. Armor protects only the player who wears it.
- A full stomach is not used up while No Natural Regen is on, because there is nothing to heal. It counts on Peaceful too.
- Creative and spectator players are left out of Shared Health and Health Swap.
- They can run together.

## Commands

All are off until an operator starts them.

| Command | What it does |
|---|---|
| `/challenge start shared-health` | On for everyone. The other two work the same way |
| `/challenge start shared-health <players>` | For these players only |
| `/challenge set health-swap <5-3600>` | The seconds between two swaps |
| `/challenge stop shared-health` | Turns it off |

## Build

Needs Java 25. `./gradlew build` puts the mod in `build/libs`.

## More challenges

This mod is part of [Panic's Challenges](https://github.com/navaneethkrishna30/panics-challenges), a modpack with all of them.

## License

[MIT](LICENSE.txt). You can freely use, copy, change and share this mod, also in your own mods, modpacks and videos. In return, credit it with a link to this repository: <https://github.com/navaneethkrishna30/shared-health>. The license text has that link, so keep the text with every copy.
