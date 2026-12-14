package com.lycoris.loconautics.content.transmission;

import com.lycoris.loconautics.content.frequency.FrequencyBindUtil;
import com.lycoris.loconautics.registry.LoconauticsRegistries;
import com.simibubi.create.content.kinetics.RotationPropagator;
import com.simibubi.create.content.kinetics.base.AbstractEncasedShaftBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.UnaryOperator;

public class TransmissionBlock extends AbstractEncasedShaftBlock
        implements IBE<TransmissionBlockEntity> {

    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    public static final BooleanProperty PLUS_SIDE = BooleanProperty.create("plus_side");

    public TransmissionBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(
                this.defaultBlockState()
                        .setValue(POWERED, false)
                        .setValue(PLUS_SIDE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(POWERED, PLUS_SIDE, PipeBlock.NORTH, PipeBlock.EAST, PipeBlock.SOUTH, PipeBlock.WEST,
                PipeBlock.UP, PipeBlock.DOWN);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState placed = super.getStateForPlacement(context)
                .setValue(POWERED, false)
                .setValue(PLUS_SIDE, false);
        for (Direction side : Direction.values()) {
            if (side.getAxis() == placed.getValue(BlockStateProperties.AXIS)) continue;
            BlockState neighbor = context.getLevel().getBlockState(context.getClickedPos().relative(side));
            placed = placed.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(side), !neighbor.isAir());
        }
        return placed;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                     LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        BlockState updated = super.updateShape(state, direction, neighborState, level, pos, neighborPos);
        if (direction.getAxis() == state.getValue(BlockStateProperties.AXIS)) return updated;
        return updated.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(direction), !neighborState.isAir());
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state,
                            LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide
                || !FrequencyBindUtil.isBound(stack)
                || !(level.getBlockEntity(pos) instanceof TransmissionBlockEntity be)) {
            return;
        }
        var reg = level.registryAccess();
        ItemStack[] speed =
                FrequencyBindUtil.read(stack, reg, "Speed");
        if (speed != null) be.setSpeedFrequency(speed[0], speed[1]);
        ItemStack[] dir =
                FrequencyBindUtil.read(stack, reg, "Direction");
        if (dir != null) be.setDirectionFrequency(dir[0], dir[1]);
    }

    private static final VoxelShape Z_SHAPE = Shapes.or(
            Block.box(0, 0, 9, 16, 16, 16),
            Block.box(1, 1, 2, 15, 15, 9),
            Block.box(0, 0, 0, 16, 16, 2));

    private static final VoxelShape X_SHAPE = Shapes.or(
            Block.box(0, 0, 0, 7, 16, 16),
            Block.box(7, 1, 1, 14, 15, 15),
            Block.box(14, 0, 0, 16, 16, 16));

    private static final VoxelShape Y_SHAPE = Shapes.or(
            Block.box(0, 9, 0, 16, 16, 16),
            Block.box(1, 2, 1, 15, 9, 15),
            Block.box(0, 0, 0, 16, 2, 16));

    private static final VoxelShape Z_SHAPE_TURNED = Shapes.or(
            Block.box(0, 0, 0, 16, 16, 7),
            Block.box(1, 1, 7, 15, 15, 14),
            Block.box(0, 0, 14, 16, 16, 16));

    private static final VoxelShape X_SHAPE_TURNED = Shapes.or(
            Block.box(9, 0, 0, 16, 16, 16),
            Block.box(2, 1, 1, 9, 15, 15),
            Block.box(0, 0, 0, 2, 16, 16));

    private static final VoxelShape Y_SHAPE_TURNED = Shapes.or(
            Block.box(0, 0, 0, 16, 7, 16),
            Block.box(1, 7, 1, 15, 14, 15),
            Block.box(0, 14, 0, 16, 16, 16));

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        boolean turned = state.getValue(PLUS_SIDE);
        return switch (state.getValue(BlockStateProperties.AXIS)) {
            case X -> turned ? X_SHAPE_TURNED : X_SHAPE;
            case Y -> turned ? Y_SHAPE_TURNED : Y_SHAPE;
            case Z -> turned ? Z_SHAPE_TURNED : Z_SHAPE;
        };
    }

    @Override
    protected VoxelShape getBlockSupportShape(BlockState state, BlockGetter level, BlockPos pos) {
        return Shapes.block();
    }

    @Override
    public Class<TransmissionBlockEntity> getBlockEntityClass() {
        return TransmissionBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TransmissionBlockEntity> getBlockEntityType() {
        return LoconauticsRegistries.TRANSMISSION_BE.get();
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level worldIn, BlockPos pos,
                                            Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty() || !player.getOffhandItem().isEmpty()) return InteractionResult.PASS;
        if (worldIn.isClientSide) return InteractionResult.SUCCESS;
        BlockEntity be = worldIn.getBlockEntity(pos);
        if (be instanceof TransmissionBlockEntity tbe) {
            player.openMenu(tbe, tbe::sendToMenu);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void neighborChanged(BlockState state, Level worldIn, BlockPos pos,
                                Block blockIn, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, worldIn, pos, blockIn, fromPos, isMoving);
        if (worldIn.isClientSide) return;

        Direction.Axis axis     = state.getValue(BlockStateProperties.AXIS);
        boolean        plusSide = state.getValue(PLUS_SIDE);
        Direction plusFace  = getPlusFace(axis, plusSide);
        Direction minusFace = plusFace.getOpposite();

        boolean fromPlus  = fromPos.equals(pos.relative(plusFace));
        boolean fromMinus = fromPos.equals(pos.relative(minusFace));
        if (!fromPlus && !fromMinus) return;

        BlockEntity be = worldIn.getBlockEntity(pos);
        if (!(be instanceof TransmissionBlockEntity tbe)) return;

        if (fromPlus) {
            int speedSignal = worldIn.getSignal(pos.relative(plusFace), plusFace.getOpposite());
            tbe.setRedstonePower(speedSignal);
        }
        if (fromMinus) {
            boolean dirSignal = worldIn.getSignal(pos.relative(minusFace), minusFace.getOpposite()) > 0;
            tbe.setDirectionActive(dirSignal);
        }
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return false;
    }

    public static Direction getPlusFace(Direction.Axis axis, boolean plusSide) {
        Direction base = switch (axis) {
            case Z -> Direction.WEST;
            case X -> Direction.NORTH;
            case Y -> Direction.WEST;
        };
        return plusSide ? base.getOpposite() : base;
    }

    public static Direction getPlusFace(BlockState state) {
        return getPlusFace(
                state.getValue(BlockStateProperties.AXIS),
                state.getValue(PLUS_SIDE));
    }

    public static Direction getMinusFace(BlockState state) {
        return getPlusFace(state).getOpposite();
    }

    @Override
    public BlockState getRotatedBlockState(BlockState state, Direction targetedFace) {
        Direction.Axis currentAxis = state.getValue(BlockStateProperties.AXIS);
        if (targetedFace.getAxis() == currentAxis) {
            return state.cycle(PLUS_SIDE);
        }
        return super.getRotatedBlockState(state, targetedFace).setValue(PLUS_SIDE, false);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return turnSides(state, super.rotate(state, rotation), rotation::rotate);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return turnSides(state, state, mirror::mirror);
    }

    private static BlockState turnSides(BlockState from, BlockState to, UnaryOperator<Direction> turn) {
        for (Direction side : Direction.Plane.HORIZONTAL) {
            to = to.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(turn.apply(side)),
                    from.getValue(PipeBlock.PROPERTY_BY_DIRECTION.get(side)));
        }
        Direction plusFace = turn.apply(getPlusFace(from));
        Direction turnedFace = getPlusFace(to.getValue(BlockStateProperties.AXIS), true);
        if (plusFace.getAxis() != turnedFace.getAxis()) return to;
        return to.setValue(PLUS_SIDE, plusFace == turnedFace);
    }

    public void detachKinetics(Level worldIn, BlockPos pos) {
        BlockEntity be = worldIn.getBlockEntity(pos);
        if (!(be instanceof KineticBlockEntity kbe)) return;
        RotationPropagator.handleRemoved(worldIn, pos, kbe);
    }
}
