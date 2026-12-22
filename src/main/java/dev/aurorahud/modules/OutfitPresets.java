package dev.aurorahud.modules;

import dev.aurorahud.AuroraAddon;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.widgets.WWidget;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.StringSetting;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.orbit.EventHandler;
import net.fabricmc.loader.api.FabricLoader;

public final class OutfitPresets extends Module {
    private enum Slot { ONE, TWO, THREE }
    private final Setting<Slot> slot = settings.getDefaultGroup().add(new EnumSetting.Builder<Slot>()
        .name("preset").description("Preset to apply or capture.").defaultValue(Slot.ONE).build());
    private final List<Setting<String>> presets = List.of(
        preset("outfit-one"), preset("outfit-two"), preset("outfit-three"));
    private CompletableFuture<String> pending;
    private boolean submitted;

    private Setting<String> preset(String name) {
        return settings.getDefaultGroup().add(new StringSetting.Builder().name(name)
            .defaultValue("").visible(() -> false).build());
    }

    public OutfitPresets() {
        super(AuroraAddon.ONECLIENT, "outfit-presets", "Save three outfits and toggle to apply the selected one.");
    }

    boolean isSyncPending() { return pending != null && !pending.isDone(); }

    @Override
    public void onActivate() { submitted = false; }

    private boolean wardrobeBusy() {
        CosmeticSwapper swapper = Modules.get().get(CosmeticSwapper.class);
        return Modules.get().isActive(CosmeticPreview.class) || swapper.isActive() || swapper.isSyncPending();
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        if (pending != null) {
            if (!pending.isDone()) return;
            try {
                pending.join();
                info("Preset applied.");
            } catch (CompletionException e) {
                warning("Preset rejected (%s).", PolyPlusCosmetics.reason(e.getCause()));
            }
            pending = null;
            disable();
            return;
        }
        if (submitted) return;
        submitted = true;
        if (!FabricLoader.getInstance().isModLoaded("polyplus") || wardrobeBusy()) {
            warning("Install PolyPlus and disable the swapper and preview first.");
            disable();
            return;
        }
        try {
            Set<Integer> ids = readPreset();
            if (ids.isEmpty()) {
                warning("Capture this preset in module settings first.");
                disable();
                return;
            }
            pending = PolyPlusCosmetics.applyPreset(ids);
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            warning("Preset unavailable. Check your owned wardrobe.");
            disable();
        }
    }

    private Set<Integer> readPreset() {
        Set<Integer> ids = new TreeSet<>();
        for (String part : presets.get(slot.get().ordinal()).get().split(",")) {
            try { ids.add(Integer.parseInt(part.trim())); }
            catch (NumberFormatException ignored) {}
        }
        return ids;
    }

    @Override
    public WWidget getWidget(GuiTheme theme) {
        var root = theme.verticalList();
        root.add(theme.label("Select a preset, then capture your current outfit."));
        var capture = root.add(theme.button("Capture current outfit")).widget();
        capture.action = () -> {
            if (!FabricLoader.getInstance().isModLoaded("polyplus") || wardrobeBusy() || isSyncPending()) {
                warning("Disable the swapper and preview before capturing.");
                return;
            }
            try {
                Set<Integer> ids = PolyPlusCosmetics.snapshot();
                if (ids.isEmpty()) { warning("No owned cosmetics are equipped."); return; }
                presets.get(slot.get().ordinal()).set(String.join(",", ids.stream().map(String::valueOf).toList()));
                info("Outfit %s captured.", slot.get());
            } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
                warning("Could not capture the current outfit.");
            }
        };
        return root;
    }
}