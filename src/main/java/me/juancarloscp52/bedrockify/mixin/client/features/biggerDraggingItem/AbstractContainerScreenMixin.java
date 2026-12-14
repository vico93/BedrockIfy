package me.juancarloscp52.bedrockify.mixin.client.features.biggerDraggingItem;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import me.juancarloscp52.bedrockify.client.BedrockifyClient;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

// Screen events can't isolate the floating item. Scale it after mods like Inventory Interactions position it.
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {
    @Unique
    private static final float MULTIPLIER = 1.3f;

    @WrapMethod(method = "extractFloatingItem")
    private void bedrockify$drawBiggerItem(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y, Operation<Void> original) {
        if (!BedrockifyClient.getInstance().settings.isBiggerIconsEnabled()) {
            original.call(graphics, stack, x, y);
            return;
        }

        Matrix3x2fStack pose = graphics.pose();
        pose.pushMatrix();
        try {
            pose.scaleAround(MULTIPLIER, x + 8, y + 8);
            original.call(graphics, stack, x, y);
        } finally {
            pose.popMatrix();
        }
    }
}
