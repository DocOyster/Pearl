package io.github.docoyster.pearl.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.Tags;
import org.jspecify.annotations.Nullable;

public final class AkoyaColonyBlock extends Block implements SimpleWaterloggedBlock {
    private static final MapCodec<AkoyaColonyBlock> CODEC = simpleCodec(AkoyaColonyBlock::new);
    public static final IntegerProperty AGE = BlockStateProperties.AGE_2;
    public static final IntegerProperty ROTATION = IntegerProperty.create("rotation", 0, 3);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final int MATURE = 2;
    private static final VoxelShape OPEN = Block.column(16, 0, 4);
    private static final VoxelShape LOW = Block.column(16, 0, 3);
    // Three samples per 4096-block section per tick at default speed. Average 20 minutes per stage.
    private static final float GROWTH_CHANCE = 4096.0F / (3 * 20 * 60 * 20);

    public AkoyaColonyBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(AGE, 0).setValue(ROTATION, 0).setValue(WATERLOGGED, true));
    }

    @Override
    protected MapCodec<AkoyaColonyBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE, ROTATION, WATERLOGGED);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        var level = context.getLevel();
        var pos = context.getClickedPos();
        var water = level.getBlockState(pos);
        if (context.getPlayer() == null || !water.is(Blocks.WATER) || !water.getFluidState().isSource()
                || !canSurvive(defaultBlockState(), level, pos)) return null;
        return defaultBlockState().setValue(ROTATION, level.getRandom().nextInt(4));
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        var support = level.getBlockState(pos.below());
        return support.is(Tags.Blocks.SANDS) || support.is(Tags.Blocks.GRAVELS);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
                                     Direction direction, BlockPos neighbor, BlockState neighborState, RandomSource random) {
        if (state.getValue(WATERLOGGED)) ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        if (direction == Direction.DOWN && !canSurvive(state, level, pos)) return Blocks.AIR.defaultBlockState();
        return state;
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(AGE) == 0 ? OPEN : LOW;
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return state.getValue(WATERLOGGED) && state.getValue(AGE) < MATURE;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (isRandomlyTicking(state) && random.nextFloat() < GROWTH_CHANCE) {
            level.setBlockAndUpdate(pos, state.cycle(AGE));
        }
    }

    public static boolean isMature(BlockState state) {
        return state.is(ModBlocks.AKOYA_SHELL_CLUSTER.get()) && state.getValue(AGE) == MATURE;
    }

    public static boolean suppliesAir(BlockState state) {
        return isMature(state) && state.getValue(WATERLOGGED);
    }

    @Override
    public void onBlockStateChange(LevelReader level, BlockPos pos, BlockState oldState, BlockState newState) {
        if (level.isClientSide() && suppliesAir(newState) && !suppliesAir(oldState)) {
            io.github.docoyster.pearl.client.AkoyaBubbles.placed(level, pos);
        }
    }
}
