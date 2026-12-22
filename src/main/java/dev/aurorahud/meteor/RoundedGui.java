package dev.aurorahud.meteor;

import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.utils.render.color.Color;

final class RoundedGui {
    private RoundedGui() {}

    static void panel(GuiRenderer r, double x, double y, double w, double h,
                      double radius, boolean top, boolean bottom, Color color) {
        if (w <= 0 || h <= 0) return;
        double t = top ? Math.min(radius, Math.min(w / 2, h / 2)) : 0;
        double b = bottom ? Math.min(radius, Math.min(w / 2, h / 2)) : 0;
        double inset = Math.max(t, b);
        if (inset == 0) {
            r.quad(x, y, w, h, color);
            return;
        }
        r.quad(x + inset, y, w - 2 * inset, h, color);
        if (h > t + b) {
            r.quad(x, y + t, inset, h - t - b, color);
            r.quad(x + w - inset, y + t, inset, h - t - b, color);
        }
        if (t == 0) {
            // The side strips already cover the top edge.
        } else {
            corner(r, x + t, y + t, t, Math.PI, 1.5 * Math.PI, color);
            corner(r, x + w - t, y + t, t, 1.5 * Math.PI, 2 * Math.PI, color);
        }
        if (b > 0) {
            corner(r, x + w - b, y + h - b, b, 0, 0.5 * Math.PI, color);
            corner(r, x + b, y + h - b, b, 0.5 * Math.PI, Math.PI, color);
        }
    }

    private static void corner(GuiRenderer r, double x, double y, double radius,
                               double start, double end, Color color) {
        for (int i = 0; i < 8; i++) {
            double a = start + (end - start) * i / 8;
            double b = start + (end - start) * (i + 1) / 8;
            r.triangle(x, y, x + Math.cos(a) * radius, y + Math.sin(a) * radius,
                x + Math.cos(b) * radius, y + Math.sin(b) * radius, color);
        }
    }
}
