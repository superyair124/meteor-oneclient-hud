package dev.aurorahud.modules;

import dev.aurorahud.AuroraAddon;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.widgets.WWidget;
import meteordevelopment.meteorclient.gui.widgets.containers.WVerticalList;
import meteordevelopment.meteorclient.gui.widgets.pressable.WCheckbox;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.StringSetting;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;

public final class ActiveHudFilter extends Module {
    private final Setting<String> hidden = settings.getDefaultGroup().add(new StringSetting.Builder()
        .name("hidden-modules").defaultValue("").visible(() -> false).build());

    public ActiveHudFilter() {
        super(AuroraAddon.CATEGORY, "active-hud-filter", "Hides selected modules from the addon’s Active Modules HUD.");
    }

    private Set<String> names() {
        return new HashSet<>(Arrays.asList(hidden.get().split(",")));
    }

    public Set<String> hiddenNames() { return names(); }

    @Override
    public WWidget getWidget(GuiTheme theme) {
        WVerticalList root = theme.verticalList();
        root.add(theme.label("Check modules to hide from Active Modules."));
        var search = root.add(theme.textBox("", "Search modules...")).minWidth(theme.scale(220)).expandX().widget();
        WVerticalList results = root.add(theme.verticalList()).widget();
        search.action = () -> { populate(results, theme, search.get()); results.invalidate(); };
        var refresh = root.add(theme.button("Refresh modules")).widget();
        refresh.action = () -> { populate(results, theme, search.get()); results.invalidate(); };
        populate(results, theme, "");
        return root;
    }

    private void populate(WVerticalList root, GuiTheme theme, String query) {
        root.clear();
        String filter = normalize(query);
        var modules = Modules.get().getAll().stream()
            .filter(m -> filter.isEmpty() || normalize(m.title).contains(filter) || normalize(m.name).contains(filter))
            .sorted(Comparator.comparing(m -> m.title, String.CASE_INSENSITIVE_ORDER)).toList();
        if (modules.isEmpty()) {
            root.add(theme.label("No matching modules."));
            return;
        }
        var table = root.add(theme.table()).widget();
        Set<String> selected = names();
        for (Module module : modules) {
            WCheckbox box = table.add(theme.checkbox(selected.contains(module.name))).widget();
            box.action = () -> {
                Set<String> current = names();
                if (box.checked) current.add(module.name); else current.remove(module.name);
                current.remove("");
                hidden.set(current.stream().sorted().collect(Collectors.joining(",")));
            };
            table.add(theme.label(module.title));
            table.row();
        }
    }

    private static String normalize(String text) {
        return text.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }
}
