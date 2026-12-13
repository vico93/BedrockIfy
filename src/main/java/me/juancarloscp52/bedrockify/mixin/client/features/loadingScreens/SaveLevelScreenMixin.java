package me.juancarloscp52.bedrockify.mixin.client.features.loadingScreens;

import me.juancarloscp52.bedrockify.client.BedrockifyClient;
import me.juancarloscp52.bedrockify.client.features.loadingScreens.LoadingScreenWidget;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GenericMessageScreen.class)
public abstract class SaveLevelScreenMixin extends ExtendScreenMixin {
    /**
     * Renders the loading screen widget.
     */
    @Override
    protected void bedrockify$screenRender_AfterRenderBG(GuiGraphicsExtractor context, CallbackInfo ci) {
        super.bedrockify$screenRender_AfterRenderBG(context, ci);
        if(BedrockifyClient.getInstance().settings.isLoadingScreenEnabled()){
            LoadingScreenWidget.getInstance().render(context, width / 2, height / 2, getTitle(), null, -1);
            ci.cancel();
        }
    }
}
