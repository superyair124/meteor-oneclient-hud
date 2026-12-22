package dev.aurorahud.modules;

import java.lang.reflect.Method;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.fabricmc.loader.api.FabricLoader;

public final class ThemeAccent {
    private static long nextRead;
    private static Integer cached;
    private static Method accentMethod;

    private ThemeAccent() {}

    static void reset() { nextRead = 0; cached = null; }

    public static Integer current() {
        var module = Modules.get().get(OneClientThemeSync.class);
        if (module == null || !module.isActive() || !FabricLoader.getInstance().isModLoaded("oneconfig")) return null;
        long now = System.nanoTime();
        if (now < nextRead) return cached;
        nextRead = now + 250_000_000L;
        try {
            if (accentMethod == null) {
                // OneConfig 1.12 exposes the resolved accent through its theme provider.
                accentMethod = Class.forName("org.polyfrost.design.ui.internal.themes.ProviderKt").getMethod("getAccent");
            }
            long packed = (long) accentMethod.invoke(null);
            if ((packed & 0x3fL) == 0) {
                cached = (int) (packed >>> 32);
            } else {
                Class<?> colors = Class.forName("androidx.compose.ui.graphics.ColorKt");
                cached = (int) colors.getMethod("toArgb-8_81llA", long.class).invoke(null, packed);
            }
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            cached = null;
        }
        return cached;
    }
}
