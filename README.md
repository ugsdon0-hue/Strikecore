# Missile Engineering - Stage 1 (Foundation)

Minecraft 1.21.1 | NeoForge 21.1.79 | Java 21 | working mod id: `missileengineering`

## How to run it
1. Install a JDK 21 if you do not have one (IntelliJ can download it for you).
2. Unzip this folder, then in IntelliJ: File > Open > select `build.gradle` > "Open as Project".
3. Wait until Gradle has finished syncing (first time: several minutes, it downloads Minecraft + NeoForge).
4. Start the game: Gradle panel > Tasks > `neoforge` > `runClient`
   (or in a terminal inside this folder: `gradlew runClient`).
5. In the game: Creative mode > "Missile Engineering" tab > take the Missile Tablet > right-click.
6. To build the finished mod file: `gradlew build` -> `build/libs/missileengineering-0.1.0.jar`.


## Getting a .jar without installing anything (GitHub builds it for you)
A mod .jar must contain compiled code, so renaming this .zip to .jar does NOT work.
Instead, let GitHub compile it for free:
1. Create a free account on github.com and make a new repository (private is fine).
2. Click "uploading an existing file" and drag in the CONTENTS of this folder
   (including the hidden-looking `.github` folder, `src`, `gradle`, `build.gradle` ...), then "Commit changes".
3. Open the "Actions" tab. The "Build mod jar" run takes a few minutes.
4. When it shows a green check, open the run and download "missileengineering-jar" at the bottom.
   Unzip that download: the .jar inside goes into your Minecraft `mods` folder (NeoForge 1.21.1 required).
If the run shows a red X, open it, copy the error text and send it to Claude.

## Stage 1 status
Written, NOT yet compiled or run by anyone (see "Unverified"):
- Project setup, mod registration, config (config/missileengineering-common.toml)
- Config limits (length, diameter, part count, active missiles) - each can be switched off with `enabled = false`
  (the limits are defined, but nothing enforces them yet; that starts in Stage 2)
- Tablet item: no durability, no fuel, stack size 1, creative tab
- Tablet recipe: Create Mechanical Crafter (only when Create is installed) + plain crafting-table recipe
  (only when Create is NOT installed)
- Tablet screen with all 9 apps in the menu. Working: "Parts" and "Diagnostics".
  Not implemented (they say so on screen): Designer, Targets, Launch, Tracking, Map, Database, Telemetry
- Part data system: every part is a JSON file, loaded as a datapack registry and synced to players.
  8 example parts with TEST values (not balanced)

Missing: everything from Stage 2 onward.

## Unverified
- The code was never compiled against NeoForge (no access to its download servers while writing it).
  Only a syntax check was done. Expect to fix a few small errors on the first build.
- The Create item names in `recipe/tablet_mechanical_crafting.json` (iron_sheet, precision_mechanism,
  electron_tube) have to be checked in-game with Create installed.
- `neo_version=21.1.79` in gradle.properties is the version from the official template. Newer 21.1.x versions exist;
  Create integration (Stage 8) will probably need a newer one.

## Adding a part
Create `src/main/resources/data/missileengineering/missileengineering/part/<name>.json`
(copy an existing one) and add the name to `assets/missileengineering/lang/en_us.json`
as `part.missileengineering.<name>`.
