package dev.aurorahud.modules;

import dev.aurorahud.AuroraAddon;
import meteordevelopment.meteorclient.systems.modules.Module;
import net.fabricmc.loader.api.FabricLoader;

public final class OneClientThemeSync extends Module {
    public OneClientThemeSync() {
        super(AuroraAddon.CATEGORY, "oneclient-theme-sync", "Uses the current OneConfig accent for this addon's HUD text.");
    }

    @Override
    public void onActivate() {
        ThemeAccent.reset();
        if (!FabricLoader.getInstance().isModLoaded("oneconfig")) {
            warning("OneConfig is required for theme sync.");
            disable();
        }
    }
}
