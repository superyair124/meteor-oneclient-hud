package dev.aurorahud.modules;

import dev.aurorahud.AuroraAddon;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.widgets.WWidget;
import meteordevelopment.meteorclient.gui.widgets.containers.WTable;
import meteordevelopment.meteorclient.gui.widgets.containers.WVerticalList;
import meteordevelopment.meteorclient.gui.widgets.pressable.WCheckbox;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.StringSetting;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.fabricmc.loader.api.FabricLoader;

public final class CosmeticSwapper extends Module {
    private final Setting<Integer> interval = settings.getDefaultGroup().add(new IntSetting.Builder()
        .name("interval-ms").description("Delay after each completed outfit change in milliseconds.")
        .defaultValue(10000).range(0, 300000).sliderRange(0, 60000).build());
    private final Setting<String> excluded = settings.getDefaultGroup().add(new StringSetting.Builder()
        .name("excluded-cosmetics").description("Cosmetic IDs excluded from the swapper.")
        .defaultValue("").visible(() -> false).build());
    private long nextChange;
    private CompletableFuture<String> pending;
    private String lastName;
    private int failures;

    public CosmeticSwapper() {
        super(AuroraAddon.ONECLIENT, "cosmetic-swapper", "Randomizes your owned PolyPlus outfit.");
    }

    @Override
    public void onActivate() {
        nextChange = 0;
        lastName = null;
        failures = 0;
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        if (meteordevelopment.meteorclient.systems.modules.Modules.get().isActive(CosmeticPreview.class)
            || meteordevelopment.meteorclient.systems.modules.Modules.get().isActive(OutfitPresets.class)
            || meteordevelopment.meteorclient.systems.modules.Modules.get().get(OutfitPresets.class).isSyncPending()) {
            warning("Disable local preview and presets before syncing outfits.");
            disable();
            return;
        }
        if (!FabricLoader.getInstance().isModLoaded("polyplus")) {
            warning("PolyPlus is required.");
            disable();
            return;
        }
        long now = System.currentTimeMillis();
        if (pending != null) {
            if (!pending.isDone()) return;
            try {
                String summary = pending.join();
                if (summary != null) {
                    lastName = summary;
                    failures = 0;
                    nextChange = now + interval.get();
                } else {
                    nextChange = now + Math.max(1000, interval.get());
                }
            } catch (CompletionException e) {
                failures = Math.min(failures + 1, 3);
                long delay = Math.max(interval.get(), 30_000L << (failures - 1));
                nextChange = now + delay;
                warning("Outfit rejected (%s). Retrying after %d seconds.",
                    PolyPlusCosmetics.reason(e.getCause()), delay / 1000);
            }
            pending = null;
        }
        if (now < nextChange) return;
        try {
            pending = PolyPlusCosmetics.swapOutfit(excludedIds());
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            warning("Could not read the PolyPlus wardrobe (%s). Swapper stopped.", e.getClass().getSimpleName());
            disable();
        }
    }

    boolean isSyncPending() { return pending != null && !pending.isDone(); }

    Set<Integer> excludedIds() {
        Set<Integer> ids = new TreeSet<>();
        for (String part : excluded.get().split(",")) {
            try { ids.add(Integer.parseInt(part.trim())); }
            catch (NumberFormatException ignored) {}
        }
        return ids;
    }

    @Override
    public WWidget getWidget(GuiTheme theme) {
        WVerticalList root = theme.verticalList();
        populateWardrobe(root, theme);
        return root;
    }

    private void populateWardrobe(WVerticalList root, GuiTheme theme) {
        root.clear();
        var refresh = root.add(theme.button("Refresh wardrobe")).widget();
        refresh.action = () -> {
            populateWardrobe(root, theme);
            root.invalidate();
        };
        if (meteordevelopment.meteorclient.systems.modules.Modules.get().isActive(CosmeticPreview.class)
            || meteordevelopment.meteorclient.systems.modules.Modules.get().isActive(OutfitPresets.class)
            || meteordevelopment.meteorclient.systems.modules.Modules.get().get(OutfitPresets.class).isSyncPending()) {
            warning("Disable local preview and presets before syncing outfits.");
            disable();
            return;
        }
        if (!FabricLoader.getInstance().isModLoaded("polyplus")) {
            root.add(theme.label("PolyPlus is required."));
            return;
        }
        try {
            var items = PolyPlusCosmetics.owned();
            if (items.isEmpty()) {
                root.add(theme.label("No owned cosmetics loaded yet."));
                return;
            }
            root.add(theme.label("Uncheck cosmetics you do not want to wear."));
            WTable table = root.add(theme.table()).widget();
            Set<Integer> ids = excludedIds();
            for (var item : items) {
                WCheckbox box = table.add(theme.checkbox(!ids.contains(item.id()))).widget();
                box.action = () -> {
                    Set<Integer> selected = excludedIds();
                    if (box.checked) selected.remove(item.id());
                    else selected.add(item.id());
                    excluded.set(String.join(",", selected.stream().map(String::valueOf).toList()));
                };
                table.add(theme.label(item.name() + " (#" + item.id() + ")"));
                table.row();
            }
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            root.add(theme.label("Could not read the PolyPlus wardrobe."));
        }
    }

    @Override
    public String getInfoString() {
        return lastName == null ? interval.get() + "ms" : lastName;
    }
}