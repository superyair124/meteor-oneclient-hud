package dev.aurorahud.oneconfig;

import dev.aurorahud.ActiveModules;
import dev.aurorahud.UtilityReadouts;
import java.util.List;
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch;
import org.polyfrost.oneconfig.api.hud.v1.Hud;
import org.polyfrost.oneconfig.api.hud.v1.HudManager;
import org.polyfrost.oneconfig.api.hud.v1.TextHud;
import org.polyfrost.oneconfig.api.hud.v1.TextRun;

public final class OneConfigBridge {
    private OneConfigBridge() {}

    public static void register() {
        HudManager.register(new ActiveModulesHud(), "aurora-hud", "assets/aurora-hud/hud-icon.png");
        HudManager.register(new UtilitiesHud(), "aurora-hud", "assets/aurora-hud/hud-icon.png");
    }

    public static final class UtilitiesHud extends TextHud {
        public UtilitiesHud() {
            super("oneclient_utilities", "OneClient Utilities", Hud.Category.getINFO(), "", "");
        }

        @Override
        protected String getText() { return UtilityReadouts.text(); }

        @Override
        protected List<TextRun> getTextRuns() {
            return List.of(new TextRun(getText(), null, false, false, false));
        }

        @Override
        public long updateFrequency() { return 100_000_000L; }
    }

    public static final class ActiveModulesHud extends TextHud {
        @Switch(title = "Show module info")
        public boolean showModuleInfo = false;

        public ActiveModulesHud() {
            super("aurora_active_modules", "Meteor Active Modules", Hud.Category.getINFO(), "", "");
        }

        @Override
        protected String getText() {
            return ActiveModules.text(showModuleInfo);
        }

        @Override
        protected List<TextRun> getTextRuns() {
            return List.of(new TextRun(getText(), null, false, false, false));
        }

        @Override
        public long updateFrequency() {
            return 100_000_000L;
        }
    }
}
