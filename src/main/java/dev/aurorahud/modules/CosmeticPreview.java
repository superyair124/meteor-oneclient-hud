package dev.aurorahud.modules;

import dev.aurorahud.AuroraAddon;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.orbit.EventHandler;
import net.fabricmc.loader.api.FabricLoader;

public final class CosmeticPreview extends Module {
    private final Setting<Integer> interval = settings.getDefaultGroup().add(new IntSetting.Builder()
        .name("interval-ms").description("Local preview delay. 0 updates once per game tick.")
        .defaultValue(250).range(0, 10000).sliderRange(0, 2000).build());
    private PolyPlusCosmetics.PreviewSession session;
    private long nextChange;

    public CosmeticPreview() {
        super(AuroraAddon.ONECLIENT, "cosmetic-preview", "Cycles owned cosmetics locally without saving them online.");
    }

    @Override
    public void onActivate() {
        nextChange = 0;
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        if (!FabricLoader.getInstance().isModLoaded("polyplus")) {
            warning("PolyPlus is required.");
            disable();
            return;
        }
        CosmeticSwapper swapper = Modules.get().get(CosmeticSwapper.class);
        if (swapper.isActive() || swapper.isSyncPending() || Modules.get().isActive(OutfitPresets.class)
            || Modules.get().get(OutfitPresets.class).isSyncPending()) {
            warning("Disable the online swapper and presets before previewing.");
            disable();
            return;
        }
        long now = System.nanoTime();
        if (now < nextChange) return;
        try {
            if (session == null) session = new PolyPlusCosmetics.PreviewSession();
            session.shuffle(swapper.excludedIds());
            nextChange = now + interval.get() * 1_000_000L;
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            warning("Local preview stopped. Close other wardrobe previews and ensure PolyPlus is loaded.");
            disable();
        }
    }

    @Override
    public void onDeactivate() {
        if (session != null) {
            try { session.close(); }
            catch (ReflectiveOperationException | RuntimeException e) { warning("Could not fully restore the local preview."); }
            session = null;
        }
    }
}