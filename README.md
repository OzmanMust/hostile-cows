# Angry Cows (Fabric 26.3)

A small Fabric mod that makes every cow hostile to nearby players.

## Behaviour

- Every cow that loads into the world gets a player-hunting AI goal. The goal is added through the public goal-selector accessor, without an access widener.
- Cows detect players within 20 blocks and chase them.
- Cows attack when close enough, dealing 3 health points (1.5 hearts) every second. This is the standard zombie base attack value; the mod currently uses fixed damage rather than vanilla difficulty scaling.
- Cows keep their normal model, texture, sounds, drops, and breeding behaviour.

## Build on GitHub

1. Create a new GitHub repository.
2. Upload the contents of this folder (not the outer `angry-cows` folder itself).
3. Open **Actions** and allow workflows if GitHub asks.
4. Run **Build Angry Cows** or push a commit.
5. Download the `angry-cows-1.0.0` artifact from a successful workflow run. It contains the mod JAR.

## Install

Put `angry-cows-1.0.0.jar` in the Minecraft `mods` folder alongside Fabric API for Minecraft 26.3. The mod is server-side gameplay code, so it must be installed on the logical server (single-player integrated server or multiplayer server).

## Notes

This project targets Minecraft 26.3, Fabric Loader 0.20.1, Fabric API 0.166.0+26.3, Java 25, and Fabric Loom 1.19-SNAPSHOT.


## Verification note

The source was reviewed against the Minecraft 26.3 class package layout. The Cow import uses `net.minecraft.world.entity.animal.cow.Cow`, and the AI goal is registered through `Mob#getGoalSelector()`. A full Gradle compile still needs to run in GitHub Actions with Java 25.
