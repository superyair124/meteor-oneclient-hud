package dev.aurorahud.lobby;

import java.util.function.Function;
import meteordevelopment.meteorclient.gui.GuiThemes;
import net.minecraft.client.gui.screens.Screen;

public final class MeteorMenuShortcut implements Function<Screen, Screen> {
    @Override
    public Screen apply(Screen parent) {
        return GuiThemes.get().modulesScreen();
    }
}
