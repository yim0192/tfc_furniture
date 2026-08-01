package com.neccl.tfc_furniture.block;

import net.dries007.tfc.common.component.TFCComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

public class TableBlock extends Block implements net.dries007.tfc.common.component.size.IItemSize {
    public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
    public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
    public static final BooleanProperty EAST = BlockStateProperties.EAST;
    public static final BooleanProperty WEST = BlockStateProperties.WEST;

    public TableBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.getStateDefinition().any()
                .setValue(NORTH, false)
                .setValue(SOUTH, false)
                .setValue(EAST, false)
                .setValue(WEST, false));
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        AABB searchBox = new AABB(pos).move(0, 0.1, 0).inflate(0.1);
        List<ItemFrame> frames = level.getEntitiesOfClass(ItemFrame.class, searchBox, frame -> frame.getDirection() == Direction.UP);

        ItemFrame existingFrame = frames.isEmpty() ? null : frames.get(0);
        boolean isFood = stack.has(TFCComponents.FOOD) || stack.has(net.minecraft.core.component.DataComponents.FOOD);

        // СЛУЧАЙ 1: На столе ничего нет, ставим еду
        if (existingFrame == null && !stack.isEmpty() && isFood) {
            if (!level.isClientSide) {
                ItemFrame frame = new ItemFrame(level, pos.above(), Direction.UP);
                frame.setInvisible(true);

                float yaw = player.getYRot();
                int rotation = net.minecraft.util.Mth.floor((double)((yaw + 180.0F) * 8.0F / 360.0F) + 0.5) & 7;
                frame.setRotation(rotation);

                ItemStack foodToPlace = stack.copyWithCount(1);
                frame.setItem(foodToPlace);
                level.addFreshEntity(frame);

                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
            }
            return ItemInteractionResult.SUCCESS;
        }

        // Если рамка есть, перенаправляем на стандартное взаимодействие
        if (existingFrame != null) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    // ДОПИСАНО: Взаимодействие со столом БЕЗ предмета в руке (пустой рукой)
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        AABB searchBox = new AABB(pos).move(0, 0.1, 0).inflate(0.1);
        List<ItemFrame> frames = level.getEntitiesOfClass(ItemFrame.class, searchBox, frame -> frame.getDirection() == Direction.UP);

        // Если на столе есть рамка, пропускаем клик сквозь блок к этой рамке, чтобы сработал твой ModEvents!
        if (!frames.isEmpty()) {
            return InteractionResult.PASS;
        }
        return InteractionResult.PASS;
    }

    // ДОПИСАНО: Если стол ломают, а на нём стоит тарелка — рамку надо убрать, чтобы она не зависла в воздухе
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            AABB searchBox = new AABB(pos).move(0, 0.1, 0).inflate(0.1);
            List<ItemFrame> frames = level.getEntitiesOfClass(ItemFrame.class, searchBox, frame -> frame.getDirection() == Direction.UP);

            for (ItemFrame frame : frames) {
                frame.discard(); // Удаляем невидимую рамку, чтобы не засорять мир
            }
            super.onRemove(state, level, pos, newState, isMoving);
        }
    }

    public boolean connectsTo(BlockState state) {
        return state.getBlock() instanceof TableBlock;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        return this.defaultBlockState()
                .setValue(NORTH, this.connectsTo(level.getBlockState(pos.north())))
                .setValue(SOUTH, this.connectsTo(level.getBlockState(pos.south())))
                .setValue(EAST, this.connectsTo(level.getBlockState(pos.east())))
                .setValue(WEST, this.connectsTo(level.getBlockState(pos.west())));
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos currentPos, BlockPos neighborPos) {
        BlockState updatedState = state;
        switch (direction) {
            case NORTH: updatedState = state.setValue(NORTH, this.connectsTo(neighborState)); break;
            case SOUTH: updatedState = state.setValue(SOUTH, this.connectsTo(neighborState)); break;
            case EAST:  updatedState = state.setValue(EAST, this.connectsTo(neighborState)); break;
            case WEST:  updatedState = state.setValue(WEST, this.connectsTo(neighborState)); break;
        }
        return super.updateShape(updatedState, direction, neighborState, level, currentPos, neighborPos);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        boolean n = state.getValue(NORTH);
        boolean s = state.getValue(SOUTH);
        boolean e = state.getValue(EAST);
        boolean w = state.getValue(WEST);

        VoxelShape shape = Block.box(0, 13, 0, 16, 16, 16);
        if (!n && !w) shape = Shapes.or(shape, Block.box(1, 0, 1, 4, 13, 4));
        if (!n && !e) shape = Shapes.or(shape, Block.box(12, 0, 1, 15, 13, 4));
        if (!s && !w) shape = Shapes.or(shape, Block.box(1, 0, 12, 4, 13, 15));
        if (!s && !e) shape = Shapes.or(shape, Block.box(12, 0, 12, 15, 13, 15));

        double minX = w ? 0 : 4;
        double maxX = e ? 16 : 12;
        double minZ = n ? 0 : 4;
        double maxZ = s ? 16 : 12;

        if (!n) {
            shape = Shapes.or(shape, Block.box(minX, 9, 2, maxX, 13, 3));
            shape = Shapes.or(shape, Block.box(minX, 7, 1.5, maxX, 9, 3.5));
        }
        if (!s) {
            shape = Shapes.or(shape, Block.box(minX, 9, 13, maxX, 13, 14));
            shape = Shapes.or(shape, Block.box(minX, 7, 12.5, maxX, 9, 14.5));
        }
        if (!w) {
            shape = Shapes.or(shape, Block.box(2, 9, minZ, 3, 13, maxZ));
            shape = Shapes.or(shape, Block.box(1.5, 7, minZ, 3.5, 9, maxZ));
        }
        if (!e) {
            shape = Shapes.or(shape, Block.box(13, 9, minZ, 14, 13, maxZ));
            shape = Shapes.or(shape, Block.box(12.5, 7, minZ, 14.5, 9, maxZ));
        }
        return shape;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, SOUTH, EAST, WEST);
    }

    @Override
    public net.dries007.tfc.common.component.size.Size getSize(ItemStack stack) {
        return net.dries007.tfc.common.component.size.Size.LARGE;
    }

    @Override
    public net.dries007.tfc.common.component.size.Weight getWeight(ItemStack stack) {
        return net.dries007.tfc.common.component.size.Weight.MEDIUM;
    }
}