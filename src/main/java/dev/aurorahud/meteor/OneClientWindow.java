package dev.aurorahud.meteor;

import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.gui.themes.meteor.widgets.WMeteorWindow;
import meteordevelopment.meteorclient.gui.widgets.WWidget;
import meteordevelopment.meteorclient.gui.widgets.containers.WWindow;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;

final class OneClientWindow extends WMeteorWindow {
    OneClientWindow(WWidget icon, String title) {
        super(icon, title);
    }

    @Override
    protected WWindow.WHeader header(WWidget icon) {
        return new Header(icon);
    }

    @Override
    protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
        if ((!expanded && animProgress <= 0) || header == null) return;
        OneClientGuiTheme theme = (OneClientGuiTheme) renderer.theme;
        RoundedGui.panel(renderer, x, y + header.height, width, height - header.height,
            theme.cornerRadius(), false, true, theme.panelColor());
    }

    private final class Header extends WWindow.WHeader {
        Header(WWidget icon) {
            super(icon);
        }

        @Override
        protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
            OneClientGuiTheme theme = (OneClientGuiTheme) renderer.theme;
            SettingColor color = theme.headerColor();
            RoundedGui.panel(renderer, x, y, width, height, theme.cornerRadius(), true, false, color);
        }
    }
}
