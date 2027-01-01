package io.github.docoyster.pearl.client;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import io.github.docoyster.pearl.Pearl;
import io.github.docoyster.pearl.block.AkoyaOysterBedBlock;
import io.github.docoyster.pearl.block.ModBlocks;
import io.github.docoyster.pearl.block.AkoyaColonyBlock;

@EventBusSubscriber(modid = Pearl.MODID, value = Dist.CLIENT)
public final class AkoyaBubbles {
    // Only index chunks in viewing range. Values never retain their chunk or world.
    private static final Map<LevelChunk, Map<BlockPos, Pulse>> BEDS = new WeakHashMap<>();
    private static final RandomSource RANDOM = RandomSource.create();

    @SubscribeEvent
    public static void reloaded(ChunkEvent.Load event) {
        if (event.getLevel().isClientSide()) BEDS.remove(event.getChunk());
    }

    public static void placed(LevelReader level, BlockPos pos) {
        var beds = BEDS.get(level.getChunk(pos));
        if (beds != null) beds.put(pos.immutable(), new Pulse());
    }

    private static Map<BlockPos, Pulse> findBeds(LevelChunk chunk) {
        Map<BlockPos, Pulse> beds = new HashMap<>();
        chunk.findBlocks(state -> state.is(ModBlocks.AKOYA_OYSTER_BED.get()) || AkoyaColonyBlock.suppliesAir(state),
                (pos, state) -> beds.put(pos.immutable(), new Pulse()));
        return beds;
    }

    @SubscribeEvent
    public static void animate(ClientTickEvent.Post event) {
        var minecraft = Minecraft.getInstance();
        var level = minecraft.level;
        var player = minecraft.player;
        if (level == null || player == null || minecraft.isPaused() || !level.tickRateManager().runsNormally()
                || player.tickCount % AkoyaOysterBedBlock.BUBBLE_INTERVAL != 0) return;
        var center = player.chunkPosition();
        for (int x = center.x - 2; x <= center.x + 2; x++) {
            for (int z = center.z - 2; z <= center.z + 2; z++) {
                var chunk = level.getChunkSource().getChunkNow(x, z);
                if (chunk == null) continue;
                var beds = BEDS.computeIfAbsent(chunk, AkoyaBubbles::findBeds);
                if (beds.isEmpty()) continue;
                beds.entrySet().removeIf(entry -> {
                    var pos = entry.getKey();
                    var state = chunk.getBlockState(pos);
                    boolean colony = AkoyaColonyBlock.suppliesAir(state);
                    if (!colony && !state.is(ModBlocks.AKOYA_OYSTER_BED.get())) return true;
                    if (pos.closerToCenterThan(player.position(), 32)) entry.getValue().tick(level, pos, colony);
                    return false;
                });
            }
        }
    }

    private static final class Pulse {
        private int rest = RANDOM.nextInt(10);
        private int remaining;

        void tick(ClientLevel level, BlockPos pos, boolean colony) {
            if (rest > 0) {
                rest--;
                return;
            }
            if (remaining == 0) remaining = RANDOM.nextIntBetweenInclusive(2, 4);
            if (--remaining == 0) rest = RANDOM.nextIntBetweenInclusive(4, 10);

            int height = colony ? 1 : 0;
            while (height < AkoyaOysterBedBlock.BUBBLE_HEIGHT
                    && level.getBlockState(pos.above(colony ? height : height + 1)).is(Blocks.WATER)) height++;
            if (height == 0) return;
            // Vanilla bubbles damp initial velocity by 0.2 and lose 15% per tick.
            for (int i = 0; i < 2; i++) {
                level.addParticle(ParticleTypes.BUBBLE, pos.getX() + 0.35 + RANDOM.nextDouble() * 0.3,
                        pos.getY() + (colony ? 0.25 : 1.08), pos.getZ() + 0.35 + RANDOM.nextDouble() * 0.3,
                        0, Math.max(0.15, (height - 0.65) * 0.75), 0);
            }
        }
    }
}
