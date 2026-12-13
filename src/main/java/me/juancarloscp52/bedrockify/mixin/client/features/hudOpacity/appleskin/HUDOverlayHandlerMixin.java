package me.juancarloscp52.bedrockify.mixin.client.features.hudOpacity.appleskin;

import me.juancarloscp52.bedrockify.client.BedrockifyClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

// Deferred until AppleSkin publishes a 26.4 build. Check both descriptors before registering again.
@Pseudo
@Mixin(targets = "squeek.appleskin.client.HUDOverlayHandler")
public class HUDOverlayHandlerMixin {
    @ModifyVariable(method = "drawHungerOverlay(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IILnet/minecraft/client/Minecraft;IIFZI)V", at = @At("HEAD"),ordinal = 0)
    public float clampAlphaHungerOverlay(float alpha){
        return BedrockifyClient.getInstance().hudOpacity.getHudOpacity(false)*alpha;
    }
    @ModifyVariable(method = "drawHealthOverlay(Lnet/minecraft/client/gui/GuiGraphicsExtractor;FFLnet/minecraft/client/Minecraft;IIFI)V", at = @At("HEAD"),ordinal = 2)
    public float clampAlphaHealthOverlay(float alpha){
        return BedrockifyClient.getInstance().hudOpacity.getHudOpacity(false)*alpha;
    }

}
