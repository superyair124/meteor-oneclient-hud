package dev.aurorahud.meteor;

import dev.aurorahud.ActiveModules;
import dev.aurorahud.AuroraAddon;
import dev.aurorahud.modules.ThemeAccent;
import java.util.List;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.systems.hud.HudElement;
import meteordevelopment.meteorclient.systems.hud.HudElementInfo;
import meteordevelopment.meteorclient.systems.hud.HudRenderer;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;

public final class ActiveModulesMeteorHud extends HudElement {
    public static final HudElementInfo<ActiveModulesMeteorHud> INFO = new HudElementInfo<>(
        AuroraAddon.HUD_GROUP, "aurora-active-modules", "OneClient x Meteor Active Modules",
        "Lists currently enabled Meteor modules.", ActiveModulesMeteorHud::new);

    private final Setting<Boolean> showInfo = settings.getDefaultGroup().add(new BoolSetting.Builder()
        .name("show-module-info").description("Show each module's information string.")
        .defaultValue(false).build());
    private final Setting<SettingColor> color = settings.getDefaultGroup().add(new ColorSetting.Builder()
        .name("text-color").description("Text color.").defaultValue(Color.WHITE).build());

    public ActiveModulesMeteorHud() {
        super(INFO);
    }

    @Override
    public void render(HudRenderer renderer) {
        List<String> lines = ActiveModules.lines(showInfo.get());
        if (lines.isEmpty()) lines = List.of("No active modules");
        double width = 0;
        double height = renderer.textHeight(true);
        for (String line : lines) width = Math.max(width, renderer.textWidth(line, true));
        setSize(width, height * lines.size());
        Integer accent = ThemeAccent.current();
        Color textColor = accent == null ? color.get() : new Color((accent >> 16) & 255, (accent >> 8) & 255, accent & 255, (accent >>> 24) & 255);
        for (int i = 0; i < lines.size(); i++) {
            renderer.text(lines.get(i), x, y + i * height, textColor, true);
        }
    }
}
