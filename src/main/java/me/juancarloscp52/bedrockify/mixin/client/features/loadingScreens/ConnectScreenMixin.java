package me.juancarloscp52.bedrockify.mixin.client.features.loadingScreens;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.juancarloscp52.bedrockify.client.BedrockifyClient;
import me.juancarloscp52.bedrockify.client.features.loadingScreens.LoadingScreenWidget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ConnectScreen.class)
public class ConnectScreenMixin {

    /**
     * Draws the loading screen widget.
     */
    @WrapOperation(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;centeredText(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)V"))
    public void drawLoadingScreenWidget(GuiGraphicsExtractor instance, Font textRenderer, Component text, int x, int y, int color, Operation<Void> original) {
        if(BedrockifyClient.getInstance().settings.isLoadingScreenEnabled()){
            LoadingScreenWidget.getInstance().render(instance, Minecraft.getInstance().getWindow().getGuiScaledWidth() / 2, Minecraft.getInstance().getWindow().getGuiScaledHeight() / 2, Component.literal(text.getString()), null, -1);
        }else{
            original.call(instance, textRenderer, text, x, y, color);
        }
    }

    // Keep vanilla cancellation, including the pending connection future, and move only the button.
    @ModifyArg(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/Button$Builder;bounds(IIII)Lnet/minecraft/client/gui/components/Button$Builder;"), index = 1)
    private int bedrockify$cancelButtonY(int original) {
        return BedrockifyClient.getInstance().settings.isLoadingScreenEnabled()
                ? (int) Math.ceil(Minecraft.getInstance().getWindow().getGuiScaledHeight() * 0.75D) : original;
    }
}
