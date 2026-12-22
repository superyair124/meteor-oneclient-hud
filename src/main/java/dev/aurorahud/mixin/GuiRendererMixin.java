package dev.aurorahud.mixin;

import dev.aurorahud.meteor.RoundedGui;
import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.utils.render.color.Color;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GuiRenderer.class, remap = false)
public abstract class GuiRendererMixin {
    @Inject(method = "quad(DDDDLmeteordevelopment/meteorclient/utils/render/color/Color;Lmeteordevelopment/meteorclient/utils/render/color/Color;Lmeteordevelopment/meteorclient/utils/render/color/Color;Lmeteordevelopment/meteorclient/utils/render/color/Color;)V",
        at = @At("HEAD"), cancellable = true)
    private void meteorOneClientHud$roundQuad(double x, double y, double width, double height,
        Color a, Color b, Color c, Color d, CallbackInfo ci) {
        if (RoundedGui.draw((GuiRenderer) (Object) this, x, y, width, height, a, b, c, d)) ci.cancel();
    }
}
