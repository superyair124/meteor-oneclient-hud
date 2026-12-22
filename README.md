# Meteor OneClient HUD

A Minecraft 26.3 Meteor addon for OneConfig HUDs and OneClient cosmetics.

## Installation

Install Java 25, Fabric, Meteor Client 26.3 and OneConfig with its dependencies. Place the addon JAR in your instance's mods folder.

In the OneConfig HUD editor, add **Meteor Active Modules** from the HUD library. The list updates automatically and sorts alphabetically.

## Cosmetic Swapper

With PolyPlus installed and your wardrobe loaded, open Meteor's **OneClient** category and enable **Cosmetic Swapper**. Set **Interval Ms** to control the delay between changes. The default is 10,000 ms and the minimum is 5,000 ms.

The swapper randomly equips one owned cosmetic at a time. It waits for PolyPlus to finish each change before scheduling the next. Changes remain equipped when the module is disabled. PolyPlus 2.6.2 is the integration target. Other versions may require an update.

## Build

Run `gradlew.bat build` on Windows or `./gradlew build` on macOS/Linux with JDK 25. The JAR appears in `build/libs`.
## Contributors

- Codex — AI-assisted development and build verification.
