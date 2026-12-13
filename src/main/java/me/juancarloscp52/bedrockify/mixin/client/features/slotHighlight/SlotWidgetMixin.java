package me.juancarloscp52.bedrockify.mixin.client.features.slotHighlight;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import me.juancarloscp52.bedrockify.client.BedrockifyClient;
import me.juancarloscp52.bedrockify.client.BedrockifyClientSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractFurnaceScreen;
import net.minecraft.client.gui.screens.inventory.CartographyTableScreen;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.client.gui.screens.inventory.LoomScreen;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.client.gui.screens.inventory.StonecutterScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

// Screen events cannot replace the individual highlight sprites. Keep vanilla hover and keyboard focus checks.
@Mixin(SlotWidget.class)
public abstract class SlotWidgetMixin {
    @Shadow @Final protected static Identifier SLOT_HIGHLIGHT_BACK_SPRITE;
    @Shadow @Final protected Minecraft minecraft;
    @Shadow @Final private Slot slot;

    @WrapWithCondition(method = "extractSlotHighlight", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean bedrockify$drawHighlight(GuiGraphicsExtractor graphics, GuiPipeline pipeline, Identifier sprite, int x, int y, int width, int height) {
        BedrockifyClientSettings settings = BedrockifyClient.getInstance().settings;
        if (!settings.isSlotHighlightEnabled()) {
            return true;
        }
        if (sprite.equals(SLOT_HIGHLIGHT_BACK_SPRITE)) {
            Screen screen = minecraft.gui.screen();
            boolean large = (screen instanceof AbstractFurnaceScreen && slot.index == 2)
                    || (screen instanceof CraftingScreen && slot.index == 0)
                    || (screen instanceof StonecutterScreen && slot.index == 1)
                    || (screen instanceof CartographyTableScreen && slot.index == 2)
                    || (screen instanceof LoomScreen && slot.index == 3)
                    || (screen instanceof MerchantScreen && slot.index == 2);
            int size = large ? 24 : 16;
            int left = x + (width - size) / 2;
            int top = y + (height - size) / 2;
            graphics.outline(left - 1, top - 1, size + 2, size + 2, settings.getHighLightColor1());
            graphics.fill(left, top, left + size, top + size, settings.getHighLightColor2());
        }
        return false;
    }
}
