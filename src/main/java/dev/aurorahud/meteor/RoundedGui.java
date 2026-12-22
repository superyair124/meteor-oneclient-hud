package dev.aurorahud.meteor;

import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.utils.render.color.Color;

public final class RoundedGui {
    private static final ThreadLocal<Boolean> DRAWING = ThreadLocal.withInitial(() -> false);

    private RoundedGui() {}

    public static boolean draw(GuiRenderer renderer, double x, double y, double w, double h,
                               Color a, Color b, Color c, Color d) {
        if (DRAWING.get() || !(renderer.theme instanceof OneClientGuiTheme theme)
            || w < 8 || h < 8 || a.getPacked() != b.getPacked()
            || a.getPacked() != c.getPacked() || a.getPacked() != d.getPacked()) return false;
        double r = Math.min(theme.cornerRadius(), Math.min(w, h) / 2);
        if (r < 1) return false;
        DRAWING.set(true);
        try {
            if (w > 2 * r) renderer.quad(x + r, y, w - 2 * r, h, a);
            if (h > 2 * r) {
                renderer.quad(x, y + r, r, h - 2 * r, a);
                renderer.quad(x + w - r, y + r, r, h - 2 * r, a);
            }
            corner(renderer, x + r, y + r, r, Math.PI, 1.5 * Math.PI, a);
            corner(renderer, x + w - r, y + r, r, 1.5 * Math.PI, 2 * Math.PI, a);
            corner(renderer, x + w - r, y + h - r, r, 0, 0.5 * Math.PI, a);
            corner(renderer, x + r, y + h - r, r, 0.5 * Math.PI, Math.PI, a);
        } finally {
            DRAWING.set(false);
        }
        return true;
    }

    private static void corner(GuiRenderer renderer, double x, double y, double r,
                               double start, double end, Color color) {
        for (int i = 0; i < 6; i++) {
            double a = start + (end - start) * i / 6;
            double b = start + (end - start) * (i + 1) / 6;
            renderer.triangle(x, y, x + Math.cos(a) * r, y + Math.sin(a) * r,
                x + Math.cos(b) * r, y + Math.sin(b) * r, color);
        }
    }
}
