# Meteor OneClient HUD

A Minecraft 26.3 Meteor addon for OneConfig HUDs and OneClient cosmetics.

## Installation

Install Java 25, Fabric, Meteor Client 26.3 and OneConfig with its dependencies. Place the addon JAR in your instance's mods folder.

In the OneConfig HUD editor, add **Meteor Active Modules** from the HUD library. The list updates automatically and sorts alphabetically.

## OneClient Cosmetics

Open the **OneClient Cosmetics** category in Meteor. PolyPlus 2.6.2 and a loaded wardrobe are required.

- **Cosmetic Swapper** changes your owned outfit in a batch and waits for PolyPlus to confirm each online update. Set Interval Ms to 0 for no added delay. Uncheck unwanted items in its settings.
- **Cosmetic Preview** cycles owned cosmetics locally, using the swapper's exclusions. At 0 ms it updates once per game tick. Other players will not see these temporary previews. Disable it to restore the local wardrobe view. Close other wardrobe previews first.
- **Outfit Presets** saves up to three outfits. Select a preset in settings and click Capture current outfit. Toggle the module to apply that preset once.

Disable the swapper and preview before applying or capturing a preset. Online updates can take time to confirm and retry with a cooldown after errors.
## Build

Run `gradlew.bat build` on Windows or `./gradlew build` on macOS/Linux with JDK 25. The JAR appears in `build/libs`.
## Contributors

- Codex — AI-assisted development and build verification.
