package io.github.docoyster.pearl.worldgen;

import java.util.ArrayList;
import java.util.HashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import io.github.docoyster.pearl.block.ModBlocks;

public final class AkoyaPatchFeature extends Feature<NoneFeatureConfiguration> {
    public AkoyaPatchFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level = context.level();
        var random = context.random();
        var center = context.origin().below();
        int weight = habitat(level, center);
        if (weight == 0 || random.nextInt(200) >= weight) return false;
        // A shelf can be only a few blocks wide. Sample it before accepting a deep site.
        if (center.getY() >= level.getSeaLevel()) return false;
        int depth = depth(level, center);
        var chunk = new ChunkPos(center);
        for (int i = 0; i < 5 && (depth == 0 || depth > 8); i++) {
            var column = chunk.getBlockAt(random.nextInt(16), 0, random.nextInt(16));
            var candidate = floor(level, column);
            int shallow = depth(level, candidate);
            if (shallow > 0 && shallow <= 8 && habitat(level, candidate) == weight) {
                center = candidate;
                depth = shallow;
            }
        }
        if (depth == 0) return false;
        int chance = depth < 4 ? 58 : depth <= 8 ? 100 : depth <= 12 ? 22 : 4;
        if (random.nextInt(100) >= chance || (!nearRock(level, center) && random.nextInt(4) == 0)) return false;

        int target = size(random, depth, weight >= 70);
        var patch = new ArrayList<BlockPos>(target);
        var seen = new HashSet<BlockPos>();
        var edge = new ArrayList<BlockPos>();
        patch.add(center);
        seen.add(center);
        expand(center, center, seen, edge);
        while (patch.size() < target && !edge.isEmpty()) {
            int index = random.nextInt(edge.size());
            var column = edge.get(index);
            edge.set(index, edge.getLast());
            edge.removeLast();
            // Adjacent chunks may still add vegetation, or may already be player terrain.
            if (ChunkPos.asLong(column) != ChunkPos.asLong(center)) continue;
            var floor = floor(level, column);
            if (Math.abs(floor.getY() - center.getY()) > 2 || habitat(level, floor) == 0
                    || depth(level, floor) == 0) continue;
            patch.add(floor);
            expand(center, column, seen, edge);
        }
        // Skip cramped sites rather than leaving isolated beds or cutting a rare colony short.
        if (patch.size() < target) return false;
        var bed = ModBlocks.AKOYA_OYSTER_BED.get().defaultBlockState();
        for (var pos : patch) level.setBlock(pos, bed, Block.UPDATE_CLIENTS);
        return true;
    }

    private static BlockPos floor(WorldGenLevel level, BlockPos column) {
        return level.getHeightmapPos(Heightmap.Types.OCEAN_FLOOR, column).below();
    }

    private static int habitat(WorldGenLevel level, BlockPos pos) {
        return level.getBiome(pos.above()).unwrapKey().map(ModWorldgen.HABITATS::get).orElse(0);
    }

    private static int depth(WorldGenLevel level, BlockPos pos) {
        var ground = level.getBlockState(pos);
        if (!ground.is(Blocks.SAND) && !ground.is(Blocks.GRAVEL)) return 0;
        int depth = level.getSeaLevel() - pos.getY() - 1;
        if (depth < 2 || depth > 16 || level.getHeight(Heightmap.Types.WORLD_SURFACE,
                pos.getX(), pos.getZ()) != level.getSeaLevel()) return 0;
        for (int y = 1; y <= depth; y++) {
            var water = level.getBlockState(pos.above(y));
            if (!water.is(Blocks.WATER) || !water.getFluidState().isSource()) return 0;
        }
        return depth;
    }

    private static boolean nearRock(WorldGenLevel level, BlockPos pos) {
        for (var direction : Direction.Plane.HORIZONTAL) {
            for (int distance = 1; distance <= 3; distance++) {
                var column = pos.relative(direction, distance);
                if (ChunkPos.asLong(column) != ChunkPos.asLong(pos)) break;
                var state = level.getBlockState(floor(level, column));
                if (state.is(Blocks.STONE) || state.is(Blocks.SANDSTONE)) return true;
            }
        }
        return false;
    }

    private static void expand(BlockPos center, BlockPos column, HashSet<BlockPos> seen, ArrayList<BlockPos> edge) {
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                var next = column.offset(x, 0, z);
                if (next.distSqr(center) <= 36 && seen.add(next)) edge.add(next);
            }
        }
    }

    static int size(RandomSource random, int depth, boolean primary) {
        int roll = random.nextInt(100);
        if (roll < (depth <= 8 ? 26 : 21)) return random.nextIntBetweenInclusive(3, 5);
        if (roll < (depth <= 8 ? 84 : 79)) return random.nextIntBetweenInclusive(6, 10);
        if (primary && roll >= 98) return random.nextIntBetweenInclusive(20, 32);
        return random.nextIntBetweenInclusive(11, 16);
    }
}
