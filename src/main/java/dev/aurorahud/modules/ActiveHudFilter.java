package dev.aurorahud.modules;

import dev.aurorahud.AuroraAddon;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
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
        super(AuroraAddon.INTEGRATION, "active-hud-filter", "Hides selected modules from the addon’s Active Modules HUD.");
    }

    private Set<String> names() {
        return new HashSet<>(Arrays.asList(hidden.get().split(",")));
    }

    public Set<String> hiddenNames() { return names(); }

    @Override
    public WWidget getWidget(GuiTheme theme) {
        WVerticalList root = theme.verticalList();
        populate(root, theme);
        return root;
    }

    private void populate(WVerticalList root, GuiTheme theme) {
        root.clear();
        root.add(theme.label("Check modules to hide from Active Modules."));
        var refresh = root.add(theme.button("Refresh modules")).widget();
        refresh.action = () -> { populate(root, theme); root.invalidate(); };
        var table = root.add(theme.table()).widget();
        var modules = Modules.get().getAll().stream().sorted(Comparator.comparing(m -> m.title, String.CASE_INSENSITIVE_ORDER)).toList();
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
}
