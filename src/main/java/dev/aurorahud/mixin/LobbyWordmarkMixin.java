package dev.aurorahud.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Pseudo
@Mixin(targets = "org.polyfrost.polyplus.client.gui.lobbyshell.MenuChromeKt", remap = false)
public abstract class LobbyWordmarkMixin {
    @ModifyConstant(method = "Wordmark", constant = @Constant(stringValue = "ONECLIENT"), require = 0, remap = false)
    private static String oneclientXmeteor$wordmark(String original) {
        return "ONECLIENT X METEOR";
    }

    @ModifyConstant(method = "Wordmark", constant = @Constant(stringValue = "logo"), require = 0, remap = false)
    private static String oneclientXmeteor$logo(String original) {
        return "oneclient-x-meteor";
    }
}
