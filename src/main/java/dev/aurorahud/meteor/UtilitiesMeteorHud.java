package dev.aurorahud.meteor;

import dev.aurorahud.AuroraAddon;
import dev.aurorahud.UtilityReadouts;
import java.util.List;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.systems.hud.HudElement;
import meteordevelopment.meteorclient.systems.hud.HudElementInfo;
import meteordevelopment.meteorclient.systems.hud.HudRenderer;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;

public final class UtilitiesMeteorHud extends HudElement {
    public static final HudElementInfo<UtilitiesMeteorHud> INFO = new HudElementInfo<>(
        AuroraAddon.HUD_GROUP, "oneclient-utilities", "OneClient Utilities",
        "Shows enabled utility readouts.", UtilitiesMeteorHud::new);
    private final Setting<SettingColor> color = settings.getDefaultGroup().add(new ColorSetting.Builder()
        .name("text-color").defaultValue(Color.WHITE).build());

    public UtilitiesMeteorHud() { super(INFO); }

    @Override
    public void render(HudRenderer renderer) {
        List<String> lines = UtilityReadouts.lines();
        if (lines.isEmpty()) lines = List.of("No utilities enabled");
        double width = 0;
        double height = renderer.textHeight(true);
        for (String line : lines) width = Math.max(width, renderer.textWidth(line, true));
        setSize(width, height * lines.size());
        for (int i = 0; i < lines.size(); i++) renderer.text(lines.get(i), x, y + i * height, color.get(), true);
    }
}
