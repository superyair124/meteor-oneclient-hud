package dev.aurorahud.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Pseudo
@Mixin(targets = "org.polyfrost.polyplus.client.gui.lobbyshell.LobbyChromeKt", remap = false)
public abstract class LobbyFooterMixin {
    @ModifyArg(method = "Footer", at = @At(value = "INVOKE", target =
        "Lorg/polyfrost/polyplus/client/gui/MenuWidgetsKt;FooterBrandText-yC5ej_8(Ljava/lang/String;JJJLandroidx/compose/runtime/Composer;II)V"),
        index = 0, require = 0, remap = false)
    private static String oneclientXmeteor$footer(String original) {
        return original.replace("PolyPlus ", "OneClient x Meteor · PolyPlus ");
    }
}
