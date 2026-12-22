package dev.aurorahud.modules;

import dev.aurorahud.AuroraAddon;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.fabricmc.loader.api.FabricLoader;

public final class CosmeticSwapper extends Module {
    private final Setting<Integer> interval = settings.getDefaultGroup().add(new IntSetting.Builder()
        .name("interval-ms").description("Time between cosmetic changes in milliseconds.")
        .defaultValue(10000).range(5000, 300000).sliderRange(5000, 60000).build());
    private final Map<Integer, Long> skippedUntil = new HashMap<>();
    private long nextChange;
    private CompletableFuture<String> pending;
    private String lastName;
    private int failures;

    public CosmeticSwapper() {
        super(AuroraAddon.ONECLIENT, "cosmetic-swapper", "Randomly equips one of your owned PolyPlus cosmetics.");
    }

    @Override
    public void onActivate() {
        nextChange = 0;
        lastName = null;
        failures = 0;
        skippedUntil.clear();
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        if (!FabricLoader.getInstance().isModLoaded("polyplus")) {
            warning("PolyPlus is required.");
            disable();
            return;
        }
        long now = System.currentTimeMillis();
        if (pending != null) {
            if (!pending.isDone()) return;
            try {
                String name = pending.join();
                if (name != null) {
                    lastName = name;
                    failures = 0;
                }
                nextChange = now + interval.get();
            } catch (CompletionException e) {
                Throwable cause = e.getCause();
                if (cause instanceof PolyPlusCosmetics.SwapFailure failure) {
                    skippedUntil.put(failure.id, now + 300_000);
                    failures = Math.min(failures + 1, 3);
                    long delay = Math.max(interval.get(), 30_000L << (failures - 1));
                    nextChange = now + delay;
                    warning("Cosmetic rejected (%s). Retrying after %d seconds.",
                        failure.reason(), delay / 1000);
                } else {
                    warning("PolyPlus integration failed. Swapper stopped.");
                    pending = null;
                    disable();
                    return;
                }
            }
            pending = null;
        }
        if (now < nextChange) return;
        try {
            skippedUntil.values().removeIf(until -> until <= now);
            pending = PolyPlusCosmetics.swapRandomOwned(skippedUntil.keySet());
            nextChange = now + interval.get();
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            warning("Could not read the PolyPlus wardrobe (%s). Swapper stopped.", e.getClass().getSimpleName());
            disable();
        }
    }

    @Override
    public String getInfoString() {
        return lastName == null ? interval.get() + "ms" : lastName;
    }
}