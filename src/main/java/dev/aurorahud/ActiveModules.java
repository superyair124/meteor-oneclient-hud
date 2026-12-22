package dev.aurorahud;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;

public final class ActiveModules {
    private ActiveModules() {}

    public static List<String> lines(boolean showInfo) {
        List<Module> modules = new ArrayList<>(Modules.get().getActive());
        modules.sort(Comparator.comparing(module -> module.title, String.CASE_INSENSITIVE_ORDER));
        List<String> lines = new ArrayList<>(modules.size());
        for (Module module : modules) {
            String detail = showInfo ? module.getInfoString() : null;
            lines.add(detail == null || detail.isBlank() ? module.title : module.title + " [" + detail + "]");
        }
        return lines;
    }

    public static String text(boolean showInfo) {
        List<String> lines = lines(showInfo);
        return lines.isEmpty() ? "No active modules" : String.join("\n", lines);
    }
}
