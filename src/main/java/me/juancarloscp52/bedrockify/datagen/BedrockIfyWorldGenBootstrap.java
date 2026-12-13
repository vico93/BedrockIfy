package me.juancarloscp52.bedrockify.datagen;

import me.juancarloscp52.bedrockify.common.features.fernBonemeal.FernBonemeal;
import me.juancarloscp52.bedrockify.common.features.worldGeneration.DyingTrees;
import me.juancarloscp52.bedrockify.common.features.worldGeneration.FullTrunkVineTreeDecorator;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BlockStateProviders;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.SimpleBlockFeature;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.featuresize.ThreeLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.BlobFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.DarkOakFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.PineFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.SpruceFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.trunkplacers.DarkOakTrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.List;
import java.util.OptionalInt;

public class BedrockIfyWorldGenBootstrap {
    private static TreeFeature dyingTree(TreeFeature.Builder builder) {
        return builder.ignoreVines().decorators(List.of(FullTrunkVineTreeDecorator.INSTANCE)).build();
    }

    private static TreeFeature blobTree(Block log, Block leaves, int height, Holder<BlockStateProvider> soil) {
        return dyingTree(new TreeFeature.Builder(BlockStateProvider.of(log), new StraightTrunkPlacer(height, 2, 0),
                BlockStateProvider.of(leaves), new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 3),
                new TwoLayersFeatureSize(1, 0, 1), soil));
    }

    static void configureFeatures(BootstrapContext<Feature> registry) {
        var soil = registry.lookup(Registries.BLOCK_STATE_PROVIDER).getOrThrow(BlockStateProviders.SOIL_BENEATH_TREE);
        registry.register(DyingTrees.DYING_BIRCH_TREE, blobTree(Blocks.BIRCH_LOG, Blocks.BIRCH_LEAVES, 5, soil));
        registry.register(DyingTrees.DYING_OAK_TREE, blobTree(Blocks.OAK_LOG, Blocks.OAK_LEAVES, 4, soil));
        registry.register(DyingTrees.DYING_SPRUCE_TREE, dyingTree(new TreeFeature.Builder(
                BlockStateProvider.of(Blocks.SPRUCE_LOG), new StraightTrunkPlacer(5, 2, 1),
                BlockStateProvider.of(Blocks.SPRUCE_LEAVES), new SpruceFoliagePlacer(UniformInt.of(2, 3), UniformInt.of(0, 2), UniformInt.of(1, 2)),
                new TwoLayersFeatureSize(2, 0, 2), soil)));
        registry.register(DyingTrees.DYING_PINE_TREE, dyingTree(new TreeFeature.Builder(
                BlockStateProvider.of(Blocks.SPRUCE_LOG), new StraightTrunkPlacer(6, 4, 0),
                BlockStateProvider.of(Blocks.SPRUCE_LEAVES), new PineFoliagePlacer(ConstantInt.of(1), ConstantInt.of(1), UniformInt.of(3, 4)),
                new TwoLayersFeatureSize(2, 0, 2), soil)));
        registry.register(DyingTrees.DYING_DARK_OAK_TREE, dyingTree(new TreeFeature.Builder(
                BlockStateProvider.of(Blocks.DARK_OAK_LOG), new DarkOakTrunkPlacer(6, 2, 1),
                BlockStateProvider.of(Blocks.DARK_OAK_LEAVES), new DarkOakFoliagePlacer(ConstantInt.of(0), ConstantInt.of(0)),
                new ThreeLayersFeatureSize(1, 1, 0, 1, 2, OptionalInt.empty()), soil)));
        registry.register(FernBonemeal.SINGLE_PIECE_OF_FERN, new SimpleBlockFeature(BlockStateProvider.of(Blocks.FERN)));
    }

    static void placedFeatures(BootstrapContext<PlacedFeature> registry) {
        var features = registry.lookup(Registries.FEATURE);
        registry.register(DyingTrees.DYING_BIRCH_TREE_PF, new PlacedFeature(features.getOrThrow(DyingTrees.DYING_BIRCH_TREE),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(0, 0.25f, 2), Blocks.BIRCH_SAPLING)));
        registry.register(DyingTrees.DYING_OAK_TREE_PF, new PlacedFeature(features.getOrThrow(DyingTrees.DYING_OAK_TREE),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(1, 0.1f, 0), Blocks.OAK_SAPLING)));
        registry.register(DyingTrees.DYING_OAK_TREE_PLAINS_PF, new PlacedFeature(features.getOrThrow(DyingTrees.DYING_OAK_TREE),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(0, 0.01f, 1), Blocks.OAK_SAPLING)));
        registry.register(DyingTrees.DYING_SPRUCE_TREE_PF, new PlacedFeature(features.getOrThrow(DyingTrees.DYING_SPRUCE_TREE),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(1, 0.1f, 0), Blocks.SPRUCE_SAPLING)));
        registry.register(DyingTrees.DYING_PINE_TREE_PF, new PlacedFeature(features.getOrThrow(DyingTrees.DYING_PINE_TREE),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(1, 0.1f, 0), Blocks.SPRUCE_SAPLING)));
        registry.register(DyingTrees.DYING_DARK_OAK_TREE_PF, new PlacedFeature(features.getOrThrow(DyingTrees.DYING_DARK_OAK_TREE),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(1, 0.1f, 0), Blocks.DARK_OAK_SAPLING)));
        registry.register(FernBonemeal.SINGLE_PIECE_OF_FERN_PLACED, new PlacedFeature(
                features.getOrThrow(FernBonemeal.SINGLE_PIECE_OF_FERN), List.of(PlacementUtils.isEmpty())));
    }
}
