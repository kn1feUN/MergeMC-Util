# MergeMC Utilities

MergeMC Utilities is a client-side Fabric mod for Minecraft Java 1.21.11. It adds MergeMC price/transaction HUD notifications, optional join automation, explicit-message spectator alerts, Freecam, and an in-game settings screen. It does not modify the server or bypass server rules.

## Build

Minecraft 1.21.11 requires Java 21 to run the mod. Build it with Java 21 or newer and Gradle 9.9.4.

```powershell
.\gradlew.bat clean build
```

The distributable JAR is created at `build\libs\mergemc-utilities-1.1.0.jar`.

## Install

1. Install Minecraft Java 1.21.11 (Java 21), Fabric Loader, and Fabric API for 1.21.11.
2. Copy `mergemc-utilities-1.1.0.jar` into the instance's `mods` folder.
3. Start the Fabric profile. Settings are written to `config\mergemc-utilities.json`.

Sodium, Iris, and Lithium are not required. The mod uses Fabric client APIs and does not replace or patch their rendering/gameplay systems.

## Controls and settings

- **F6** toggles Freecam; rebind it in **Options > Controls > Key Binds > MergeMC Utilities**.
- **"** opens settings (the apostrophe/quote key); rebind it in **Options > Controls > Key Binds > MergeMC Utilities**.
- A **MergeMC Utilities Settings** button is also available on the title and pause menus.
- Configure notification position, lifetime, sound volume, automation, Freecam speed, and other toggles in the four settings categories.
- `/roll` is sent once after joining a multiplayer server whose name or address contains `mergemc`; its default delay is two seconds. It is not sent in single-player or on unrelated servers.
- Edit `config\mergemc-utilities.json` with Minecraft closed if you prefer to configure it directly. Values are validated when loaded.

## Feature notes

- Price parsing recognizes common chat forms such as `You bought 3x Diamond for $1,250`, `You sold Emerald x2 for 240 coins`, and compact amounts such as `$50k`. It supports `k`, `m`, and `b` multipliers. MergeMC transaction wording may differ; unrecognized messages are ignored. A price increase/decrease is shown only after a comparable transaction for the same item and transaction type has been observed in the current session.
- Spectator detection only responds to explicit client-visible text stating that a named player is spectating/watching you or became a spectator. It cannot inspect hidden server-side state. If MergeMC does not broadcast such a message, detection cannot work; it will not infer spectators from unavailable information. `/is` is sent at most once per detected player and is subject to its configurable cooldown.
- Freecam switches the local render camera to a client-only camera entity and suppresses outgoing player position updates while active. The real player remains at their current server position. It does not bypass anti-cheat, server restrictions, or protected-area rules. Turn it off before interacting with the world.

## GitHub builds

The GitHub Actions workflow builds and tests the mod on pushes and manual runs. Download the `mergemc-utilities` artifact from a completed workflow run to get the JAR. Pushing a version tag such as `v1.1.0` also creates a GitHub Release with the JAR attached.

## Configuration

The JSON file is `config\mergemc-utilities.json` under the Minecraft instance directory. Settings can be reset and saved in the in-game GUI. Delete or reset that file only while the game is closed.