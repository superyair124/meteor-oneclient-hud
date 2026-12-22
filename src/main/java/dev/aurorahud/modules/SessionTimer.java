package dev.aurorahud.modules;

import dev.aurorahud.AuroraAddon;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.Minecraft;

public final class SessionTimer extends Module {
    private long elapsed;
    private long lastTick;

    public SessionTimer() {
        super(AuroraAddon.UTILITIES, "session-timer", "Tracks time spent in a world while enabled.");
    }

    @Override
    public void onActivate() { elapsed = 0; lastTick = 0; }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        if (Minecraft.getInstance().player == null) { lastTick = 0; return; }
        long now = System.nanoTime();
        if (lastTick != 0) elapsed += now - lastTick;
        lastTick = now;
    }

    @Override
    public String getInfoString() {
        long seconds = elapsed / 1_000_000_000L;
        return String.format(java.util.Locale.ROOT, "%02d:%02d:%02d", seconds / 3600, seconds / 60 % 60, seconds % 60);
    }
}
