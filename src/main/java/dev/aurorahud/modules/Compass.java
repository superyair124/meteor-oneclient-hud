package dev.aurorahud.modules;

import dev.aurorahud.AuroraAddon;
import java.util.Locale;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.systems.modules.Module;
import net.minecraft.client.Minecraft;

public final class Compass extends Module {
    private final Setting<Boolean> degrees = settings.getDefaultGroup().add(new BoolSetting.Builder()
        .name("show-degrees").description("Include the horizontal bearing.").defaultValue(true).build());

    public Compass() {
        super(AuroraAddon.UTILITIES, "compass", "Shows the direction you are facing.");
    }

    @Override
    public String getInfoString() {
        var player = Minecraft.getInstance().player;
        if (player == null) return "—";
        double bearing = (player.getYRot() + 180.0) % 360.0;
        if (bearing < 0) bearing += 360.0;
        String[] directions = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
        String direction = directions[(int) Math.floor((bearing + 22.5) / 45.0) % 8];
        return degrees.get() ? String.format(Locale.ROOT, "%s %.0f°", direction, bearing) : direction;
    }
}
