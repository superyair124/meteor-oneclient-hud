package dev.aurorahud;

import dev.aurorahud.meteor.ActiveModulesMeteorHud;
import dev.aurorahud.modules.CosmeticSwapper;
import dev.aurorahud.modules.CosmeticPreview;
import dev.aurorahud.modules.ActiveHudFilter;
import dev.aurorahud.modules.ModuleActivity;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.hud.Hud;
import meteordevelopment.meteorclient.systems.hud.HudGroup;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AuroraAddon extends MeteorAddon {
    public static final HudGroup HUD_GROUP = new HudGroup("Meteor OneClient HUD");
    public static final Category ONECLIENT = new Category("OneClient Cosmetics");
    public static final Category INTEGRATION = new Category("Meteor Integration");
    private static final Logger LOG = LoggerFactory.getLogger("Meteor OneClient HUD");

    @Override
    public void onRegisterCategories() {
        Modules.registerCategory(ONECLIENT);
        Modules.registerCategory(INTEGRATION);
    }

    @Override
    public void onInitialize() {
        Modules.get().add(new CosmeticSwapper());
        Modules.get().add(new CosmeticPreview());
        Modules.get().add(new ActiveHudFilter());
        Modules.get().add(new ModuleActivity());
        if (FabricLoader.getInstance().isModLoaded("oneconfig")) {
            try {
                dev.aurorahud.oneconfig.OneConfigBridge.register();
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
