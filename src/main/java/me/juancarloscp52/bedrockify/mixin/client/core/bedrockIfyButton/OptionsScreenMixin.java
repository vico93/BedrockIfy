package me.juancarloscp52.bedrockify.mixin.client.core.bedrockIfyButton;

import com.llamalad7.mixinextras.sugar.Local;
import me.juancarloscp52.bedrockify.client.BedrockifyClient;
import me.juancarloscp52.bedrockify.client.BedrockifyClientSettings.ButtonPosition;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Screen events run outside the construction of the Options grid, where the two inline positions belong.
@Mixin(OptionsScreen.class)
public abstract class OptionsScreenMixin extends Screen {
    @Shadow @Final private HeaderAndFooterLayout layout;
    @Unique private ButtonPosition bedrockify$position;
    @Unique private Button bedrockify$cornerButton;

    protected OptionsScreenMixin(Component title) {
        super(title);
    }

    @Unique
    private Button.Builder<?> bedrockify$settingsButtonBuilder() {
        return Button.builder(Component.translatable("bedrockify.options.settings"), button ->
                minecraft.gui.setScreen(BedrockifyClient.getInstance().settingsGUI.getConfigScreen(this)));
    }

    @Inject(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/layouts/GridLayout$RowHelper;addChild(Lnet/minecraft/client/gui/layouts/LayoutElement;)Lnet/minecraft/client/gui/layouts/LayoutElement;", ordinal = 0))
    private void bedrockify$startGrid(CallbackInfo ci, @Local GridLayout.RowHelper helper) {
        bedrockify$position = BedrockifyClient.getInstance().settings.bedrockIfyButtonPosition;
        bedrockify$cornerButton = null;
        switch (bedrockify$position) {
            case BELOW_SLIDERS -> helper.addChild(bedrockify$settingsButtonBuilder().width(310).build(), 2);
            case TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT ->
                    bedrockify$cornerButton = addRenderableWidget(bedrockify$settingsButtonBuilder().width(150).build());
        }
    }

    @Inject(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/layouts/HeaderAndFooterLayout;addToContents(Lnet/minecraft/client/gui/layouts/LayoutElement;)Lnet/minecraft/client/gui/layouts/LayoutElement;"))
    private void bedrockify$endGrid(CallbackInfo ci, @Local GridLayout.RowHelper helper) {
        if (bedrockify$position == ButtonPosition.IN_GRID) {
            helper.addChild(bedrockify$settingsButtonBuilder().build());
        }
    }

    @Inject(method = "repositionElements", at = @At("RETURN"))
    private void bedrockify$positionButton(CallbackInfo ci) {
        // Returning from the config screen reuses this layout. Rebuild only if the user moved the button.
        if (bedrockify$position != BedrockifyClient.getInstance().settings.bedrockIfyButtonPosition) {
            layout.removeChildren();
            rebuildWidgets();
        } else if (bedrockify$cornerButton != null) {
            boolean right = bedrockify$position == ButtonPosition.TOP_RIGHT || bedrockify$position == ButtonPosition.BOTTOM_RIGHT;
            boolean bottom = bedrockify$position == ButtonPosition.BOTTOM_LEFT || bedrockify$position == ButtonPosition.BOTTOM_RIGHT;
            bedrockify$cornerButton.setPosition(right ? width - bedrockify$cornerButton.getWidth() : 0,
                    bottom ? height - bedrockify$cornerButton.getHeight() : 0);
        }
    }
}
