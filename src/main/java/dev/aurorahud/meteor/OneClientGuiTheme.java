package dev.aurorahud.meteor;

import dev.aurorahud.mixin.GuiThemeNameAccessor;
import meteordevelopment.meteorclient.gui.themes.meteor.MeteorGuiTheme;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;

public final class OneClientGuiTheme extends MeteorGuiTheme {
    public OneClientGuiTheme() {
        ((GuiThemeNameAccessor) (Object) this).meteorOneClientHud$setName("OneClient");
        for (SettingGroup group : settings) {
            for (Setting<?> setting : group) {
                if (!(setting instanceof ColorSetting color)) continue;
                String name = setting.name.toLowerCase(java.util.Locale.ROOT);
                SettingColor value = palette(name);
                if (value != null) color.set(value);
            }
        }
    }

    private static SettingColor palette(String name) {
        if (name.startsWith("background")) {
            if (name.contains("pressed")) return new SettingColor(37, 53, 82, 245);
            if (name.contains("hover")) return new SettingColor(32, 44, 67, 245);
            return new SettingColor(21, 27, 41, 240);
        }
        if (name.startsWith("outline")) return new SettingColor(62, 86, 131, 255);
        if (name.equals("module-background")) return new SettingColor(26, 35, 53, 245);
        if (name.equals("accent") || name.equals("checkbox") || name.equals("slider-left")
            || name.equals("text-highlight") || name.startsWith("scrollbar") || name.startsWith("slider-handle"))
            return new SettingColor(73, 143, 255, 255);
        if (name.equals("title-text") || name.equals("separator-center")) return new SettingColor(114, 187, 255, 255);
        if (name.equals("plus") || name.equals("favorite")) return new SettingColor(133, 116, 255, 255);
        if (name.equals("minus")) return new SettingColor(255, 94, 133, 255);
        if (name.equals("text")) return new SettingColor(237, 244, 255, 255);
        if (name.equals("text-secondary-text") || name.equals("placeholder")) return new SettingColor(155, 172, 204, 255);
        if (name.startsWith("separator")) return new SettingColor(57, 78, 116, 255);
        return null;
    }
}
