package com.gearspinner;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A rail fixed to the side of a wall. It is flat, or climbs at 45 degrees when another rail sits
 * one block along and one block up. Rails stacked straight up never connect, so none are vertical.
 */
public class RailBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<RailBlock> CODEC = simpleCodec(RailBlock::new);

    /** UP_RIGHT climbs towards {@code along(state)}, UP_LEFT climbs the other way. */
    public enum Slope implements StringRepresentable {
        FLAT("flat"), UP_RIGHT("up_right"), UP_LEFT("up_left");

        private final String name;

        Slope(String name) { this.name = name; }

        @Override
        public String getSerializedName() { return name; }
    }

    public static final EnumProperty<Slope> SLOPE = EnumProperty.create("slope", Slope.class);

    public static final BooleanProperty OUTER = BooleanProperty.create("outer");
    public static final BooleanProperty INNER_LEFT = BooleanProperty.create("inner_left");
    public static final BooleanProperty INNER_RIGHT = BooleanProperty.create("inner_right");

    public RailBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(SLOPE, Slope.FLAT)
                .setValue(OUTER, false).setValue(INNER_LEFT, false).setValue(INNER_RIGHT, false));
    }

    /** The horizontal direction the rail runs in. FACING points away from the wall. */
    public static Direction along(BlockState state) {
        return state.getValue(FACING).getClockWise();
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() { return CODEC; }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, SLOPE, OUTER, INNER_LEFT, INNER_RIGHT);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        double top = state.getValue(SLOPE) == Slope.FLAT ? 10 : 16;
        return switch (state.getValue(FACING)) {
            case SOUTH -> Block.box(0, 6, 0, 16, top, 3);
            case EAST -> Block.box(0, 6, 0, 3, top, 16);
            case WEST -> Block.box(13, 6, 0, 16, top, 16);
            default -> Block.box(0, 6, 13, 16, top, 16);
        };
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        BlockPos wall = pos.relative(facing.getOpposite());
        return level.getBlockState(wall).isFaceSturdy(level, wall, facing);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        for (Direction looking : context.getNearestLookingDirections()) {
            if (looking.getAxis().isVertical()) continue;
            BlockState state = defaultBlockState().setValue(FACING, looking.getOpposite());
            if (state.canSurvive(context.getLevel(), context.getClickedPos())) {
                return shaped(state, context.getLevel(), context.getClickedPos());
            }
        }
        return null;
    }

    private BlockState shaped(BlockState state, BlockGetter level, BlockPos pos) {
        Direction right = along(state);
        Direction facing = state.getValue(FACING);
        Slope slope = Slope.FLAT;
        if (matches(level.getBlockState(pos.relative(right).above()), facing)) slope = Slope.UP_RIGHT;
        else if (matches(level.getBlockState(pos.relative(right.getOpposite()).above()), facing)) slope = Slope.UP_LEFT;
        boolean flat = slope == Slope.FLAT;

        // Around the outside of a block: only the rail whose right end is there draws the joining piece.
        boolean outer = flat && !isWall(level, pos.relative(right), right.getOpposite())
                && matches(level.getBlockState(pos.relative(right).relative(facing.getOpposite())), right);
        return state.setValue(SLOPE, slope)
                .setValue(OUTER, outer)
                .setValue(INNER_RIGHT, flat && turnsInside(level, pos, facing, right))
                .setValue(INNER_LEFT, flat && turnsInside(level, pos, facing, right.getOpposite()));
    }

    /** True if the track turns along a side wall at this end of the rail. */
    private boolean turnsInside(BlockGetter level, BlockPos pos, Direction facing, Direction end) {
        return isWall(level, pos.relative(end), end.getOpposite())
                && matches(level.getBlockState(pos.relative(facing)), end.getOpposite());
    }

    public static boolean isWall(BlockGetter level, BlockPos pos, Direction face) {
        return level.getBlockState(pos).isFaceSturdy(level, pos, face);
    }

    private boolean matches(BlockState other, Direction facing) {
        return other.is(this) && other.getValue(FACING) == facing;
    }

    /** Slopes and corners depend on diagonal neighbours, which normal block updates don't reach. */
    private void reshapeAround(Level level, BlockPos pos) {
        for (BlockPos near : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
            BlockState other = level.getBlockState(near);
            if (!other.is(this)) continue;
            BlockState updated = shaped(other, level, near);
            if (updated != other) level.setBlock(near.immutable(), updated, Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        if (!old.is(this)) reshapeAround(level, pos);
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean moved) {
        reshapeAround(level, pos);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
            Direction direction, BlockPos neighborPos, BlockState neighbor, RandomSource random) {
        return state.canSurvive(level, pos) ? shaped(state, level, pos) : Blocks.AIR.defaultBlockState();
    }
}
