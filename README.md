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
- **Cosmetic Carousel** cycles owned cosmetics in alphabetical order per slot, locally. Set Interval Ms to 0 to advance once per tick. Disabling it restores the local view.
- **Cosmetic Favorites** lets you check favorite items in its settings. When enabled, the swapper, preview and carousel only select favorites. The swapper's exclusions still apply.

Run only one outfit-changing module at a time. Disable the swapper, preview and carousel before applying or capturing a preset. Online updates can take time to confirm and retry with a cooldown after errors.
## OneClient Utilities

These modules work without PolyPlus.

- **Session Timer** tracks time in a world while enabled. Toggle off and on to reset.
- **Travel Meter** measures distance traveled while enabled. Large position jumps over 10 blocks are skipped.
- **Session Clock** displays local time with a 12-hour or 24-hour setting.

Add **OneClient Utilities** in the OneConfig HUD editor to display enabled readouts. Without OneConfig, the same HUD is available in Meteor.

## Build

Run `gradlew.bat build` on Windows or `./gradlew build` on macOS/Linux with JDK 25. The JAR appears in `build/libs`.
## Contributors

- Codex — AI-assisted development and build verification.
