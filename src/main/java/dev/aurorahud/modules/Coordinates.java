package dev.aurorahud.modules;

import dev.aurorahud.AuroraAddon;
import java.util.Locale;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.systems.modules.Module;
import net.minecraft.client.Minecraft;

public final class Coordinates extends Module {
    private final Setting<Boolean> decimals = settings.getDefaultGroup().add(new BoolSetting.Builder()
        .name("decimals").description("Show one decimal place.").defaultValue(false).build());

    public Coordinates() {
        super(AuroraAddon.UTILITIES, "coordinates", "Shows your current position in the module list.");
    }

    @Override
    public String getInfoString() {
        var player = Minecraft.getInstance().player;
        if (player == null) return "—";
        if (decimals.get()) return String.format(Locale.ROOT, "%.1f, %.1f, %.1f", player.getX(), player.getY(), player.getZ());
        return player.getBlockX() + ", " + player.getBlockY() + ", " + player.getBlockZ();
    }
}
