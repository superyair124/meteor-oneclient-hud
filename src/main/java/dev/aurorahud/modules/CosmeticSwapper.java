package dev.aurorahud.modules;

import dev.aurorahud.AuroraAddon;
import java.util.concurrent.CompletableFuture;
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
    private long nextChange;
    private CompletableFuture<String> pending;
    private String lastName;

    public CosmeticSwapper() {
        super(AuroraAddon.ONECLIENT, "cosmetic-swapper", "Randomly equips one of your owned PolyPlus cosmetics.");
    }

    @Override
    public void onActivate() {
        nextChange = 0;
        lastName = null;
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        if (!FabricLoader.getInstance().isModLoaded("polyplus")) {
            warning("PolyPlus is required.");
            disable();
            return;
        }
        if (pending != null) {
            if (!pending.isDone()) return;
            try {
                String name = pending.join();
                if (name != null) lastName = name;
            } catch (RuntimeException e) {
                warning("Cosmetic change failed or this PolyPlus version is unsupported. Swapper stopped.");
                pending = null;
                disable();
                return;
            }
            pending = null;
            nextChange = System.currentTimeMillis() + interval.get();
        }
        long now = System.currentTimeMillis();
        if (now < nextChange) return;
        try {
            pending = PolyPlusCosmetics.swapRandomOwned();
            nextChange = now + interval.get();
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            warning("Could not read the PolyPlus wardrobe. Swapper stopped.");
            disable();
        }
    }

    @Override
    public String getInfoString() {
        return lastName == null ? interval.get() + "ms" : lastName;
    }
}