package dev.aurorahud;

import dev.aurorahud.modules.SessionTimer;
import dev.aurorahud.modules.TravelMeter;
import dev.aurorahud.modules.SessionClock;
import java.util.ArrayList;
import java.util.List;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;

public final class UtilityReadouts {
    private UtilityReadouts() {}

    public static List<String> lines() {
        List<String> lines = new ArrayList<>();
        add(lines, Modules.get().get(SessionTimer.class), "Session");
        add(lines, Modules.get().get(TravelMeter.class), "Travel");
        add(lines, Modules.get().get(SessionClock.class), "Clock");
        return lines;
    }

    private static void add(List<String> lines, Module module, String label) {
        if (module != null && module.isActive()) lines.add(label + ": " + module.getInfoString());
    }

    public static String text() {
        List<String> lines = lines();
        return lines.isEmpty() ? "No utilities enabled" : String.join("\n", lines);
    }
}
