package dev.aurorahud;

import dev.aurorahud.meteor.ActiveModulesMeteorHud;
import dev.aurorahud.modules.CosmeticSwapper;
import dev.aurorahud.modules.CosmeticPreview;
import dev.aurorahud.modules.ActiveHudFilter;
import dev.aurorahud.modules.ModuleActivity;
import dev.aurorahud.modules.OneClientThemeSync;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.hud.Hud;
import meteordevelopment.meteorclient.systems.hud.HudGroup;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AuroraAddon extends MeteorAddon {
    public static final HudGroup HUD_GROUP = new HudGroup("OneClient x Meteor");
    public static final Category CATEGORY = new Category("OneClient x Meteor");
    private static final Logger LOG = LoggerFactory.getLogger("OneClient x Meteor");

    @Override
    public void onRegisterCategories() {
        Modules.registerCategory(CATEGORY);
    }

    @Override
    public void onInitialize() {
        Modules.get().add(new CosmeticSwapper());
        Modules.get().add(new CosmeticPreview());
        Modules.get().add(new ActiveHudFilter());
        Modules.get().add(new ModuleActivity());
        Modules.get().add(new OneClientThemeSync());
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
