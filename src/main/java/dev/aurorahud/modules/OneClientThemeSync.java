package dev.aurorahud.modules;

import dev.aurorahud.AuroraAddon;
import java.util.List;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.gui.GuiThemes;
import meteordevelopment.meteorclient.gui.themes.meteor.MeteorGuiTheme;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.StringSetting;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.fabricmc.loader.api.FabricLoader;

public final class OneClientThemeSync extends Module {
    private final Setting<String> original = settings.getDefaultGroup().add(new StringSetting.Builder()
        .name("original-gui-colors").defaultValue("").visible(() -> false).build());
    private MeteorGuiTheme syncedTheme;

    public OneClientThemeSync() {
        super(AuroraAddon.CATEGORY, "oneclient-theme-sync", "Syncs Meteor GUI accent colors to the current OneConfig theme.");
        runInMainMenu = true;
    }

    @Override
    public void onActivate() {
        ThemeAccent.reset();
        if (!FabricLoader.getInstance().isModLoaded("oneconfig")) {
            warning("OneConfig is required for theme sync.");
            disable();
            return;
        }
        sync();
    }

    @EventHandler
    private void onTick(TickEvent.Post event) { sync(); }

    private List<Setting<SettingColor>> colors(MeteorGuiTheme theme) {
        return List.of(theme.accentColor, theme.checkboxColor, theme.sliderLeft, theme.textHighlightColor);
    }

    private void sync() {
        if (!(GuiThemes.get() instanceof MeteorGuiTheme theme)) {
            if (syncedTheme != null) restore();
            return;
        }
        Integer accent = ThemeAccent.current();
        if (accent == null) return;
        if (syncedTheme != theme) {
            if (syncedTheme != null) restore();
            syncedTheme = theme;
            if (original.get().isEmpty() || decode(original.get()) == null) original.set(encode(theme));
        }
        for (var setting : colors(theme)) {
            SettingColor current = setting.get();
            int r = (accent >> 16) & 255, g = (accent >> 8) & 255, b = accent & 255;
            if (current.r != r || current.g != g || current.b != b || current.rainbow)
                setting.set(new SettingColor(r, g, b, current.a));
        }
    }

    private String encode(MeteorGuiTheme theme) {
        return String.join(";", colors(theme).stream().map(s -> {
            SettingColor c = s.get();
            return c.r + "," + c.g + "," + c.b + "," + c.a + "," + c.rainbow;
        }).toList());
    }

    private List<SettingColor> decode(String value) {
        try {
            String[] entries = value.split(";");
            if (entries.length != 4) return null;
            return java.util.Arrays.stream(entries).map(entry -> {
                String[] p = entry.split(",");
                if (p.length != 5) throw new IllegalArgumentException();
                return new SettingColor(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2]),
                    Integer.parseInt(p[3]), Boolean.parseBoolean(p[4]));
            }).toList();
        } catch (RuntimeException e) { return null; }
    }

    private void restore() {
        if (syncedTheme == null && !original.get().isEmpty() && GuiThemes.get() instanceof MeteorGuiTheme theme)
            syncedTheme = theme;
        if (syncedTheme != null) {
            List<SettingColor> saved = decode(original.get());
            if (saved != null) {
                var settings = colors(syncedTheme);
                for (int i = 0; i < settings.size(); i++) settings.get(i).set(saved.get(i));
            }
        }
        syncedTheme = null;
        original.set("");
    }

    @Override
    public void onDeactivate() {
        restore();
    }
}
