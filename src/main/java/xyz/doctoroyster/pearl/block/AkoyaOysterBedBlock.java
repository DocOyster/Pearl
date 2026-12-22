package xyz.doctoroyster.pearl.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

public final class AkoyaOysterBedBlock extends Block {
    private static final int BUBBLE_HEIGHT = 3;
    private static final int BUBBLE_INTERVAL = 5;

    private static final MapCodec<AkoyaOysterBedBlock> CODEC = simpleCodec(AkoyaOysterBedBlock::new);
    // Generated beds use the position-based model. Manual placement rolls a fresh quarter-turn.
    public static final IntegerProperty ROTATION = IntegerProperty.create("rotation", 0, 4);
    public static final int AUTOMATIC = 4;

    public AkoyaOysterBedBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(ROTATION, AUTOMATIC));
    }

    @Override
    protected MapCodec<AkoyaOysterBedBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ROTATION);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(ROTATION, context.getLevel().getRandom().nextInt(4));
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
        if (level.getBlockState(pos.above()).is(Blocks.WATER)) {
            level.scheduleTick(pos, this, BUBBLE_INTERVAL);
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks,
            BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighbor, RandomSource random) {
        if (direction == Direction.UP && neighbor.is(Blocks.WATER)) {
            ticks.scheduleTick(pos, this, BUBBLE_INTERVAL);
        }
        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighbor, random);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int height = 0;
        while (height < BUBBLE_HEIGHT && level.getBlockState(pos.above(height + 1)).is(Blocks.WATER)) {
            height++;
        }
        if (height == 0) return;

        // Leave the water intact. Vanilla bubble columns would accelerate swimmers.
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(pos.getCenter()) > 32 * 32) continue;
            var eyes = player.getEyePosition();
            double y = eyes.y - pos.getY();
            if (y >= 1 && y < height + 1 && Math.floor(eyes.x) == pos.getX()
                    && Math.floor(eyes.z) == pos.getZ() && !player.isSpectator()) {
                player.setAirSupply(Math.min(player.getMaxAirSupply(), player.getAirSupply() + 25));
            }
            level.sendParticles(player, ParticleTypes.BUBBLE, false, false,
                    pos.getX() + 0.5, pos.getY() + 1.1 + random.nextDouble() * (height - 0.35),
                    pos.getZ() + 0.5, 2, 0.14, 0.06, 0.14, 0.01);
        }
        level.scheduleTick(pos, this, BUBBLE_INTERVAL);
    }
}
