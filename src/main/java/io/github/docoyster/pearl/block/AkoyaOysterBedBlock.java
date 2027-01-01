package io.github.docoyster.pearl.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.TriState;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

public final class AkoyaOysterBedBlock extends Block {
    public static final int BUBBLE_HEIGHT = 3;
    public static final int BUBBLE_INTERVAL = 5;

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

    // Seagrass features can extend into a neighboring chunk after its beds have generated.
    @Override
    public TriState canSustainPlant(BlockState state, BlockGetter level, BlockPos pos, Direction face, BlockState plant) {
        if (level instanceof WorldGenRegion && face == Direction.UP
                && (plant.is(Blocks.SEAGRASS) || plant.is(Blocks.TALL_SEAGRASS))) return TriState.FALSE;
        return TriState.DEFAULT;
    }

    @Override
    public void onBlockStateChange(LevelReader level, BlockPos pos, BlockState oldState, BlockState newState) {
        if (level.isClientSide() && !oldState.is(this)) {
            io.github.docoyster.pearl.client.AkoyaBubbles.placed(level, pos);
        }
    }
}
