package dev.aurorahud.modules;

import dev.aurorahud.AuroraAddon;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.widgets.WWidget;
import meteordevelopment.meteorclient.gui.widgets.containers.WVerticalList;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.orbit.EventHandler;

public final class ModuleActivity extends Module {
    private final Setting<Integer> limit = settings.getDefaultGroup().add(new IntSetting.Builder()
        .name("history-size").description("Maximum number of changes to keep.").defaultValue(20).range(1, 100).build());
    private final ArrayDeque<String> history = new ArrayDeque<>();
    private Set<String> previous = Set.of();
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    public ModuleActivity() {
        super(AuroraAddon.INTEGRATION, "module-activity", "Records Meteor module changes for review in settings.");
    }

    private Set<String> activeNames() {
        Set<String> names = new HashSet<>();
        for (Module module : Modules.get().getActive()) names.add(module.name);
        return names;
    }

    @Override
    public void onActivate() { history.clear(); previous = activeNames(); }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        Set<String> current = activeNames();
        for (String name : current) if (!previous.contains(name)) record(name, true);
        for (String name : previous) if (!current.contains(name)) record(name, false);
        previous = current;
        while (history.size() > limit.get()) history.removeLast();
    }

    private void record(String name, boolean enabled) {
        Module module = Modules.get().get(name);
        String title = module == null ? name : module.title;
        history.addFirst(LocalTime.now().format(TIME) + "  " + title + (enabled ? "  ON" : "  OFF"));
    }

    @Override
    public String getInfoString() { return history.size() + " changes"; }

    @Override
    public WWidget getWidget(GuiTheme theme) {
        WVerticalList root = theme.verticalList();
        populate(root, theme);
        return root;
    }

    private void populate(WVerticalList root, GuiTheme theme) {
        root.clear();
        var refresh = root.add(theme.button("Refresh history")).widget();
        refresh.action = () -> { populate(root, theme); root.invalidate(); };
        var clear = root.add(theme.button("Clear history")).widget();
        clear.action = () -> { history.clear(); populate(root, theme); root.invalidate(); };
        if (history.isEmpty()) root.add(theme.label("No changes recorded."));
        for (String entry : new ArrayList<>(history)) root.add(theme.label(entry));
    }
}
