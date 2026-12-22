package dev.aurorahud.modules;

import dev.aurorahud.AuroraAddon;
import java.util.Locale;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

public final class TravelMeter extends Module {
    private Vec3 previous;
    private double distance;
    private Object world;

    public TravelMeter() {
        super(AuroraAddon.UTILITIES, "travel-meter", "Measures distance traveled while enabled, skipping large position jumps.");
    }

    @Override
    public void onActivate() { previous = null; world = null; distance = 0; }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null) { previous = null; world = null; return; }
        Vec3 position = client.player.position();
        if (world != client.level) { previous = null; world = client.level; }
        if (previous != null) {
            double step = position.distanceTo(previous);
            if (step <= 10) distance += step;
        }
        previous = position;
    }

    @Override
    public String getInfoString() { return String.format(Locale.ROOT, "%.1f m", distance); }
}
