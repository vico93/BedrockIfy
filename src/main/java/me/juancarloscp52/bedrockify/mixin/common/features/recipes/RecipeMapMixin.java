package me.juancarloscp52.bedrockify.mixin.common.features.recipes;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import me.juancarloscp52.bedrockify.Bedrockify;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

// The recipe API has no event to filter vanilla replacements when building the active recipe map.
@Mixin(RecipeMap.class)
public abstract class RecipeMapMixin {
    @ModifyExpressionValue(method = "create", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/HolderLookup;listElements()Ljava/util/stream/Stream;"))
    private static Stream<Holder.Reference<Recipe<?>>> bedrockify$selectRecipes(Stream<Holder.Reference<Recipe<?>>> original) {
        if (!Bedrockify.getInstance().settings.isBedrockRecipesEnabled()) {
            return original.filter(recipe -> !recipe.key().identifier().getNamespace().equals(Bedrockify.MOD_ID));
        }

        var recipes = original.toList();
        Set<String> replacements = recipes.stream()
                .map(recipe -> recipe.key().identifier())
                .filter(id -> id.getNamespace().equals(Bedrockify.MOD_ID))
                .map(Identifier::getPath)
                .collect(Collectors.toSet());
        return recipes.stream().filter(recipe -> {
            Identifier id = recipe.key().identifier();
            return !id.getNamespace().equals(Identifier.DEFAULT_NAMESPACE) || !replacements.contains(id.getPath());
        });
    }
}
