package dev.aurorahud.oneconfig;

import dev.aurorahud.ActiveModules;
import dev.aurorahud.modules.ThemeAccent;
import org.polyfrost.compose.render.PolyColor;
import java.util.List;
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch;
import org.polyfrost.oneconfig.api.hud.v1.Hud;
import org.polyfrost.oneconfig.api.hud.v1.HudManager;
import org.polyfrost.oneconfig.api.hud.v1.TextHud;
import org.polyfrost.oneconfig.api.hud.v1.TextRun;

public final class OneConfigBridge {
    private OneConfigBridge() {}

    public static void register() {
        HudManager.register(new ActiveModulesHud(), "oneclient-x-meteor", "assets/oneclient-x-meteor/hud-icon.png");
    }

    public static final class ActiveModulesHud extends TextHud {
        @Switch(title = "Show module info")
        public boolean showModuleInfo = false;

        public ActiveModulesHud() {
            super("aurora_active_modules", "OneClient x Meteor Active Modules", Hud.Category.getINFO(), "", "");
        }

        @Override
        protected String getText() {
            return ActiveModules.text(showModuleInfo);
        }

        @Override
        protected List<TextRun> getTextRuns() {
            Integer accent = ThemeAccent.current();
            return List.of(new TextRun(getText(), accent == null ? null : new PolyColor(accent), false, false, false));
        }

        @Override
        public long updateFrequency() {
            return 100_000_000L;
        }
    }
}
