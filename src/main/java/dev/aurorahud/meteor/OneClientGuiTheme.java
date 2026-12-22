package dev.aurorahud.meteor;

import dev.aurorahud.mixin.GuiThemeNameAccessor;
import meteordevelopment.meteorclient.gui.widgets.WWidget;
import meteordevelopment.meteorclient.gui.widgets.containers.WWindow;
import meteordevelopment.meteorclient.gui.themes.meteor.MeteorGuiTheme;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import org.polyfrost.oneconfig.api.notifications.v1.NotificationTheme;

public final class OneClientGuiTheme extends MeteorGuiTheme {
    private int background = 0xd9151b29;
    private int accent = 0xff498fff;
    private int text = 0xffedf4ff;
    private int secondary = 0xff9bacca;
    private int border = 0xff3e5683;
    private float radius = 8;
    private boolean applied;

    public OneClientGuiTheme() {
        ((GuiThemeNameAccessor) (Object) this).meteorOneClientHud$setName("OneClient");
        applyColors();
    }

    @Override
    public void beforeRender() {
        super.beforeRender();
        try {
            int bg = NotificationTheme.INSTANCE.getBackground().getArgb();
            int ac = NotificationTheme.INSTANCE.getAccent().getArgb();
            int fg = NotificationTheme.INSTANCE.getTextPrimary().getArgb();
            int sub = NotificationTheme.INSTANCE.getTextSecondary().getArgb();
            int edge = NotificationTheme.INSTANCE.getBorder().getArgb();
            float corner = NotificationTheme.INSTANCE.getRadiusCard();
            if (bg != background || ac != accent || fg != text || sub != secondary || edge != border) {
                background = bg;
                accent = ac;
                text = fg;
                secondary = sub;
                border = edge;
                applyColors();
            }
            radius = Math.max(0, Math.min(16, corner));
        } catch (LinkageError | RuntimeException ignored) {
            // Keep the fallback palette when OneConfig is unavailable.
        }
    }

    @Override
    public WWindow window(WWidget icon, String title) {
        return new OneClientWindow(icon, title);
    }

    SettingColor panelColor() {
        return fromArgb(background);
    }

    SettingColor headerColor() {
        return fromArgb(mix(background, accent, 0.30f));
    }

    public double cornerRadius() {
        return radius * scale.get();
    }

    private void applyColors() {
        for (SettingGroup group : settings) {
            for (Setting<?> setting : group) {
                if (!(setting instanceof ColorSetting color)) continue;
                String name = setting.name.toLowerCase(java.util.Locale.ROOT);
                Integer argb = colorFor(name);
                if (argb != null) color.set(fromArgb(argb));
            }
        }
        applied = true;
    }

    private Integer colorFor(String name) {
        if (name.startsWith("background")) {
            if (name.contains("pressed")) return mix(background, accent, 0.22f);
            if (name.contains("hover")) return mix(background, accent, 0.12f);
            return background;
        }
        if (name.startsWith("outline")) return border;
        if (name.equals("module-background")) return mix(background, text, 0.04f);
        if (name.equals("accent") || name.equals("checkbox") || name.equals("slider-left")
            || name.equals("text-highlight") || name.startsWith("scrollbar") || name.startsWith("slider-handle")) return accent;
        if (name.equals("title-text") || name.equals("separator-center")) return accent;
        if (name.equals("plus") || name.equals("favorite")) return accent;
        if (name.equals("text")) return text;
        if (name.equals("text-secondary-text") || name.equals("placeholder")) return secondary;
        if (name.startsWith("separator")) return border;
        return null;
    }

    private static SettingColor fromArgb(int c) {
        return new SettingColor((c >> 16) & 255, (c >> 8) & 255, c & 255, (c >>> 24) & 255);
    }

    private static int mix(int a, int b, float t) {
        int out = a & 0xff000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            int x = (a >> shift) & 255;
            int y = (b >> shift) & 255;
            out |= Math.round(x + (y - x) * t) << shift;
        }
        return out;
    }
}

