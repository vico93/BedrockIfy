package me.juancarloscp52.bedrockify.mixin.common.features.fernBonemeal;

import me.juancarloscp52.bedrockify.Bedrockify;
import me.juancarloscp52.bedrockify.common.features.fernBonemeal.FernBonemeal;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.world.level.block.GrassBlock;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

// Vanilla selects the grass feature separately for each spread position. There is no event for that lookup.
@Mixin(GrassBlock.class)
public class GrassBlockMixin {
    @ModifyExpressionValue(method = "placeBonemealEffect", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/Registry;get(Lnet/minecraft/resources/ResourceKey;)Ljava/util/Optional;"))
    private static Optional<Holder.Reference<PlacedFeature>> bedrockify$addFern(Optional<Holder.Reference<PlacedFeature>> grassFeature, ServerLevel world, RandomSource random, BlockPos pos) {

        if(!Bedrockify.getInstance().settings.fernBonemeal)
            return grassFeature;

        if (grassFeature.isPresent() && grassFeature.get().is(VegetationPlacements.GRASS_BONEMEAL)) {
            ResourceKey<Biome> biome = world.getBiome(pos).unwrapKey().orElseThrow();
            if(biome.equals(Biomes.TAIGA) || biome.equals(Biomes.OLD_GROWTH_SPRUCE_TAIGA) || biome.equals(Biomes.SNOWY_TAIGA) || biome.equals(Biomes.OLD_GROWTH_PINE_TAIGA) || biome.equals(Biomes.JUNGLE) || biome.equals(Biomes.BAMBOO_JUNGLE) || biome.equals(Biomes.SPARSE_JUNGLE)) {
                if (random.nextInt(4) == 0) {
                    return world.registryAccess().lookupOrThrow(Registries.PLACED_FEATURE).get(FernBonemeal.SINGLE_PIECE_OF_FERN_PLACED);
                }
            }
        }

        return grassFeature;
    }

}
