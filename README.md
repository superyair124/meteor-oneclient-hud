# OneClient x Meteor

A Minecraft 26.3 Meteor addon for OneConfig HUDs and OneClient cosmetics.

## Installation

Install Java 25, Fabric, Meteor Client 26.3 and OneConfig with its dependencies. Place the addon JAR in your instance's mods folder.

The Fabric mod ID is `oneclient-x-meteor`. Remove older versions of the addon before installing this release. Settings stored under the old ID may need to be set up again.

In the OneConfig HUD editor, add **OneClient x Meteor Active Modules** from the HUD library. The list updates automatically and sorts alphabetically.

## OneClient Cosmetics

Open the **OneClient x Meteor** category in Meteor. Cosmetic modules require PolyPlus 2.6.2 and a loaded wardrobe.

- **Cosmetic Swapper** changes your owned outfit in a batch and waits for PolyPlus to confirm each online update. Set Interval Ms to 0 for no added delay. Uncheck unwanted items in its settings.
- **Cosmetic Preview** cycles owned cosmetics locally, using the swapper's exclusions. At 0 ms it updates once per game tick. Other players will not see these temporary previews. Disable it to restore the local wardrobe view. Close other wardrobe previews first.
Disable the swapper before previewing. Online updates can take time to confirm and retry with a cooldown after errors.

## OneClient x Meteor

These modules work without PolyPlus.

- **Active HUD Filter** hides selected Meteor modules from the addon's Active Modules HUD while enabled. Search and select modules in its settings.
- **Module Activity** records observed module toggles while enabled. Open its settings and refresh the history to review changes. The history is kept in memory and clears when enabled again.

## PolyPlus lobby branding

With PolyPlus 2.7.12 for Minecraft 26.3, the lobby wordmark uses the OneClient x Meteor name and comet logo. The footer includes the addon name, and the lobby menu includes a Meteor Modules shortcut. Other PolyPlus versions may use different UI internals. Without PolyPlus, the addon continues to work normally.

## Build

Run `gradlew.bat build` on Windows or `./gradlew build` on macOS/Linux with JDK 25. The JAR appears in `build/libs`.
## Contributors

- Codex — AI-assisted development and build verification.
