package com.neccl.tfc_furniture.block;

import com.mojang.serialization.MapCodec;
import com.neccl.tfc_furniture.block.entity.CarpentryWorkbenchBlockEntity;
import com.neccl.tfc_furniture.registry.BlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;

import javax.annotation.Nullable;

public class CarpentryWorkbenchBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<CarpentryWorkbenchBlock> CODEC = simpleCodec(CarpentryWorkbenchBlock::new);
    public static final EnumProperty<CarpentryHalf> HALF = EnumProperty.create("half", CarpentryHalf.class);

    protected static final VoxelShape UPPER_NORTH = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 8.0D, 2.0D);
    protected static final VoxelShape UPPER_SOUTH = Block.box(0.0D, 0.0D, 14.0D, 16.0D, 8.0D, 16.0D);
    protected static final VoxelShape UPPER_WEST  = Block.box(0.0D, 0.0D, 0.0D, 2.0D, 8.0D, 16.0D);
    protected static final VoxelShape UPPER_EAST  = Block.box(14.0D, 0.0D, 0.0D, 16.0D, 8.0D, 16.0D);

    protected static final VoxelShape LOWER_SHAPE = Shapes.or(
            Block.box(0.0D, 13.0D, 0.0D, 16.0D, 16.0D, 16.0D),
            Block.box(1.0D, 2.0D, 1.0D, 15.0D, 13.0D, 15.0D),
            Block.box(1.0D, 0.0D, 1.0D, 4.0D, 2.0D, 4.0D),
            Block.box(12.0D, 0.0D, 1.0D, 15.0D, 2.0D, 4.0D),
            Block.box(1.0D, 0.0D, 12.0D, 4.0D, 2.0D, 15.0D),
            Block.box(12.0D, 0.0D, 12.0D, 15.0D, 2.0D, 15.0D)
    );

    public CarpentryWorkbenchBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(HALF, CarpentryHalf.LOWER));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() { return CODEC; }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (state.getValue(HALF) == CarpentryHalf.UPPER) {
            return switch (state.getValue(FACING)) {
                case SOUTH -> UPPER_SOUTH;
                case WEST -> UPPER_WEST;
                case EAST -> UPPER_EAST;
                default -> UPPER_NORTH;
            };
        }
        return LOWER_SHAPE;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos blockpos = context.getClickedPos();
        Level level = context.getLevel();
        if (blockpos.getY() < level.getMaxBuildHeight() - 1 && level.getBlockState(blockpos.above()).canBeReplaced(context)) {
            return this.defaultBlockState()
                    .setValue(FACING, context.getHorizontalDirection())
                    .setValue(HALF, CarpentryHalf.LOWER);
        }
        return null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        level.setBlock(pos.above(), state.setValue(HALF, CarpentryHalf.UPPER), 3);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        CarpentryHalf half = state.getValue(HALF);
        if (direction.getAxis() == Direction.Axis.Y) {
            if ((half == CarpentryHalf.LOWER && direction == Direction.UP) || (half == CarpentryHalf.UPPER && direction == Direction.DOWN)) {
                if (neighborState.is(this) && neighborState.getValue(HALF) != half) return state;
                return Blocks.AIR.defaultBlockState();
            }
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        if (state.getValue(HALF) == CarpentryHalf.LOWER) {
            return BlockEntities.CARPENTRY_WORKBENCH.get().create(pos, state);
        }
        return null;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            BlockPos mainBlockPos = state.getValue(HALF) == CarpentryHalf.UPPER ? pos.below() : pos;
            BlockEntity blockEntity = level.getBlockEntity(mainBlockPos);

            if (blockEntity instanceof CarpentryWorkbenchBlockEntity workbench) {
                for (int i = 0; i < workbench.getInventory().getSlots(); i++) {
                    net.minecraft.world.Containers.dropItemStack(level, mainBlockPos.getX(), mainBlockPos.getY(), mainBlockPos.getZ(),
                            workbench.getInventory().getStackInSlot(i));
                }
                level.updateNeighbourForOutputSignal(mainBlockPos, this);
            }
            super.onRemove(state, level, pos, newState, isMoving);
        }
    }

    @Override
    protected net.minecraft.world.ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
        if (player.isSecondaryUseActive()) return net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

        BlockPos mainBlockPos = state.getValue(HALF) == CarpentryHalf.UPPER ? pos.below() : pos;
        BlockEntity blockEntity = level.getBlockEntity(mainBlockPos);

        if (!(blockEntity instanceof CarpentryWorkbenchBlockEntity workbench)) {
            return net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        // --- 1. ЛОГИКА ДЛЯ ВЕРХНЕЙ ЧАСТИ (СТЕНКА ДЛЯ ИНСТРУМЕНТОВ) ---
        if (state.getValue(HALF) == CarpentryHalf.UPPER) {
            if (level.isClientSide) return net.minecraft.world.ItemInteractionResult.SUCCESS;

            ItemStack playerHeldItem = player.getItemInHand(hand);

            if (!playerHeldItem.isEmpty()) {
                if (workbench.statusPlaceTool(playerHeldItem)) {
                    if (!player.getAbilities().instabuild) playerHeldItem.shrink(1);
                    return net.minecraft.world.ItemInteractionResult.SUCCESS;
                }
                player.displayClientMessage(net.minecraft.network.chat.Component.literal("Стенка для инструментов заполнена!"), true);
                return net.minecraft.world.ItemInteractionResult.CONSUME;
            } else {
                ItemStack removedTool = workbench.statusTakeTool();
                if (!removedTool.isEmpty()) {
                    if (!player.getInventory().add(removedTool)) player.drop(removedTool, false);
                    return net.minecraft.world.ItemInteractionResult.SUCCESS;
                }
            }
            return net.minecraft.world.ItemInteractionResult.CONSUME;
        }

        // --- 2. ЛОГИКА ДЛЯ НИЖНЕЙ ЧАСТИ (СТОЛЕШНИЦА) ---
        else {
            ItemStack resultItem = ItemStack.EMPTY;
            if (CarpentryWorkbenchBlockEntity.SLOT_RESULT < workbench.getInventory().getSlots()) {
                resultItem = workbench.getInventory().getStackInSlot(CarpentryWorkbenchBlockEntity.SLOT_RESULT);
            }

            // Забрать готовый результат
            if (!resultItem.isEmpty() && player.getItemInHand(hand).isEmpty()) {
                if (!level.isClientSide) {
                    player.getInventory().add(resultItem.copy());
                    workbench.getInventory().setStackInSlot(CarpentryWorkbenchBlockEntity.SLOT_RESULT, ItemStack.EMPTY);
                }
                return net.minecraft.world.ItemInteractionResult.SUCCESS;
            }

            // Открытие инвентаря
            if (!level.isClientSide) {
                player.openMenu(new net.minecraft.world.SimpleMenuProvider(
                        (containerId, playerInventory, playerEntity) ->
                                new com.neccl.tfc_furniture.block.gui.CarpentryWorkbenchGui(containerId, playerInventory, workbench),
                        net.minecraft.network.chat.Component.translatable("container.tfc_furniture.carpentry_workbench")
                ), buf -> buf.writeBlockPos(mainBlockPos));
            }
            return net.minecraft.world.ItemInteractionResult.SUCCESS;
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HALF);
    }

    public enum CarpentryHalf implements StringRepresentable {
        UPPER("upper"),
        LOWER("lower");

        private final String name;

        CarpentryHalf(String name) { this.name = name; }

        @Override
        public String getSerializedName() { return this.name; }
    }
}