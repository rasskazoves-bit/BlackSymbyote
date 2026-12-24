package com.example.blacksymbiotes.world;

import com.example.blacksymbiotes.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Places nests only on solid floors that are part of a vanilla mineshaft.
 */
public class SymbioteNestFeature extends Feature<NoneFeatureConfiguration> {
    public SymbioteNestFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos pos = context.origin();

        if (pos.getY() <= level.getMinBuildHeight() || pos.getY() >= level.getMaxBuildHeight()) {
            return false;
        }

        if (!isInsideMineshaft(level, pos)) {
            return false;
        }

        BlockState current = level.getBlockState(pos);
        BlockState floor = level.getBlockState(pos.below());
        if (!current.isAir() || !floor.isFaceSturdy(level, pos.below(), Direction.UP)) {
            return false;
        }

        return level.setBlock(pos, ModBlocks.SYMBIOTE_NEST.get().defaultBlockState(), 2);
    }

    private boolean isInsideMineshaft(WorldGenLevel level, BlockPos pos) {
        var structures = level.getLevel().structureFeatureManager();
        return structures.getStructureWithPieceAt(pos, BuiltinStructures.MINESHAFT).isValid()
            || structures.getStructureWithPieceAt(pos, BuiltinStructures.MINESHAFT_MESA).isValid();
    }
}
