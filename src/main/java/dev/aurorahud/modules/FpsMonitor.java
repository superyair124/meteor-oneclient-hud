package dev.aurorahud.modules;

import dev.aurorahud.AuroraAddon;
import meteordevelopment.meteorclient.systems.modules.Module;
import net.minecraft.client.Minecraft;

public final class FpsMonitor extends Module {
    public FpsMonitor() {
        super(AuroraAddon.UTILITIES, "fps-monitor", "Shows the current game frame rate in the module list.");
    }

    @Override
    public String getInfoString() { return Minecraft.getInstance().getFps() + " FPS"; }
}
