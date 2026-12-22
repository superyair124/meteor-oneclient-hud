package dev.aurorahud.modules;

import dev.aurorahud.AuroraAddon;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.systems.modules.Module;

public final class SessionClock extends Module {
    private final Setting<Boolean> twentyFourHour = settings.getDefaultGroup().add(new BoolSetting.Builder()
        .name("24-hour").description("Use a 24-hour clock.").defaultValue(true).build());
    private static final DateTimeFormatter H24 = DateTimeFormatter.ofPattern("HH:mm:ss", java.util.Locale.ROOT);
    private static final DateTimeFormatter H12 = DateTimeFormatter.ofPattern("hh:mm:ss a", java.util.Locale.ENGLISH);

    public SessionClock() {
        super(AuroraAddon.UTILITIES, "session-clock", "Shows your local time in the utilities HUD.");
    }

    @Override
    public String getInfoString() { return LocalTime.now().format(twentyFourHour.get() ? H24 : H12); }
}
