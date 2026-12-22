package dev.aurorahud;

import dev.aurorahud.meteor.ActiveModulesMeteorHud;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.hud.Hud;
import meteordevelopment.meteorclient.systems.hud.HudGroup;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AuroraAddon extends MeteorAddon {
    public static final HudGroup HUD_GROUP = new HudGroup("Meteor OneClient HUD");
    private static final Logger LOG = LoggerFactory.getLogger("Aurora HUD");

    @Override
    public void onInitialize() {
        if (FabricLoader.getInstance().isModLoaded("oneconfig")) {
            try {
                dev.aurorahud.oneconfig.OneConfigBridge.register();
                LOG.info("Registered Active Modules with OneConfig");
                return;
            } catch (LinkageError | RuntimeException e) {
                LOG.warn("OneConfig HUD registration failed. Using Meteor HUD.", e);
            }
        }
        Hud.get().register(ActiveModulesMeteorHud.INFO);
    }

    @Override
    public String getPackage() {
        return "dev.aurorahud";
    }
}
