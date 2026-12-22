# Meteor OneClient HUD

A Minecraft 26.3 Meteor addon for OneConfig HUDs and OneClient cosmetics.

## Installation

Install Java 25, Fabric, Meteor Client 26.3 and OneConfig with its dependencies. Place the addon JAR in your instance's mods folder.

In the OneConfig HUD editor, add **Meteor Active Modules** from the HUD library. The list updates automatically and sorts alphabetically.

## Cosmetic Swapper

With PolyPlus 2.6.2 installed and your wardrobe loaded, open Meteor's **OneClient** category and enable **Cosmetic Swapper**.

- **Interval Ms** controls the delay after each outfit update completes. The default is 10,000 ms. At 0 ms, the next batch starts as soon as the previous batch finishes.
- Open the module settings and uncheck any owned cosmetics you want to exclude. Use **Refresh wardrobe** if the list has not loaded yet.
- Each batch randomizes available cosmetic slots together. Excluded cosmetics currently worn are removed or replaced on the next batch.

PolyPlus must confirm changes before another batch starts. Failed batches retry with a cooldown. Changes remain equipped when the module is disabled.
## Build

Run `gradlew.bat build` on Windows or `./gradlew build` on macOS/Linux with JDK 25. The JAR appears in `build/libs`.
## Contributors

- Codex — AI-assisted development and build verification.
