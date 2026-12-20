# Anti Ghost Totem

Fabric client mod for **Minecraft 1.21.8** that fixes the "ghost totem" problem:
your client shows a totem in the offhand, but the server has none there.

## What it does
- Tracks the offhand totem state the server last confirmed (slot updates, full inventory syncs, totem pop events).
- If your client disagrees for 2+ ticks, it shows `GHOST TOTEM - resyncing` and asks the server to resend your inventory (a stale-revision click outside the window; the server performs no action, it only re-syncs).

## What it does NOT do
- No auto totem, no auto equip or swap, no clicking or item use for you. It only corrects the display state.

## Install
1. Install [Fabric Loader](https://fabricmc.net/use/) 0.16+ for 1.21.8.
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) and `anti-ghost-totem-x.y.z.jar` in `.minecraft/mods`.

## Build
```
gradle build        # or ./gradlew build if you add the wrapper
```
Output: `build/libs/anti-ghost-totem-1.0.0.jar`. Requires Java 21.

Tip: run `gradle wrapper --gradle-version 8.12` once and commit the generated `gradlew`, `gradlew.bat` and `gradle/` folder.

## Releases
Push a tag like `v1.0.0`; the GitHub Action builds and attaches the jar to a release.

## Notes
Check the server's rules before using any client mod. Some servers restrict them.

## License
MIT
