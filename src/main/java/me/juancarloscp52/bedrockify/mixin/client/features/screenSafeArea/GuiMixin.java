package me.juancarloscp52.bedrockify.mixin.client.features.screenSafeArea;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.juancarloscp52.bedrockify.client.BedrockifyClient;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(value = Hud.class, priority = 500)
public abstract class GuiMixin {
    @Shadow @Final private static Identifier HOTBAR_SELECTION_SPRITE;

    @Unique
    private int screenBorder;

    /**
     * Set the screenBorder area before anything renders.
     */
    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void setScreenBorder(CallbackInfo info) {
        this.screenBorder = BedrockifyClient.getInstance().settings.getScreenSafeArea();
    }

    // All hotbar positions, including items and the attack indicator, use this bottom edge.
    @ModifyExpressionValue(method = "extractItemHotbar", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;guiHeight()I"))
    private int bedrockify$hotbarBottom(int height) {
        return height - screenBorder;
    }

    @WrapOperation(method = "extractItemHotbar", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private void drawTextureHotbar(GuiGraphicsExtractor drawContext, GuiPipeline pipeline, Identifier texture, int x, int y, int width, int height, Operation<Void> original) {
        original.call(drawContext, pipeline, texture, x, y, width, height);
        if (HOTBAR_SELECTION_SPRITE.equals(texture) && BedrockifyClient.getInstance().settings.hotBarOverhang) {
            drawContext.fill(x, y + height, x + width, y + height + 1, ARGB.black(BedrockifyClient.getInstance().hudOpacity.getHudOpacity(false)));
        }
    }

    /**
     * Apply screen border offset to mount health bars.
     */
    @ModifyArg(method = "extractVehicleHealth", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V"), index = 3)
    public int modifyTextureMountHealth(int y) {
        return y - screenBorder;
    }

    /**
     * Apply screen border offset to health bars.
     */
    @ModifyArg(method = "extractPlayerHealth", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Hud;extractHearts(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/entity/player/Player;IIIIFIIIZ)V"), index = 3)
    private int modifyTextureStatusBarsHearts(int y) {
        return y - screenBorder;
    }

    /**
     * Apply screen border offset to armor bars.
     */
    @ModifyArg(method = "extractPlayerHealth", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Hud;extractArmor(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/entity/player/Player;IIII)V"), index = 2)
    private int modifyTextureStatusBarsArmor(int i) {
        return i - screenBorder;
    }

    /**
     * Apply screen border offset to food bars.
     */
    @ModifyArg(method = "extractPlayerHealth", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Hud;extractFood(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/entity/player/Player;II)V"), index = 2)
    private int modifyTextureStatusBarsFood(int y) {
        return y - screenBorder;
    }

    /**
     * Render the status effect overlay with the screen border distance applied.
     */
    @ModifyVariable(method = "extractEffects", at = @At("STORE"), ordinal = 2)
    public int modifyStatusEffectOverlayX(int x) {
        return x - screenBorder;
    }

    @ModifyVariable(method = "extractEffects", at = @At("STORE"), ordinal = 3)
    public int modifyStatusEffectOverlayY(int y) {
        return y + screenBorder;
    }

    // Apply screen borders to Titles, subtitles and other messages.
    @ModifyArg(method = "extractTitle", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;textWithBackdrop(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIII)V", ordinal = 0), index = 3)
    public int modifyOverlayMessage(int y) {
        return y - screenBorder;
    }

    @ModifyExpressionValue(method = "extractAirBubbles", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Hud;getAirBubbleYLine(II)I"))
    private int bedrockify$modifyTextureStatusBarsBubbleY(int original) {
        return original - screenBorder;
    }
}
