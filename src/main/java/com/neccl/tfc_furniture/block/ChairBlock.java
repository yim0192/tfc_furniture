package com.neccl.tfc_furniture.block;

import com.mojang.serialization.MapCodec;
import com.neccl.tfc_furniture.entity.ChairEntity;
import com.neccl.tfc_furniture.registry.Entities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;

import java.util.List;

public class ChairBlock extends HorizontalDirectionalBlock implements net.dries007.tfc.common.component.size.IItemSize {

    // ИСПРАВЛЕННЫЙ КОДЕК ДЛЯ 1.21.1
    public static final MapCodec<ChairBlock> CODEC = simpleCodec(ChairBlock::new);

    // --- ХИТБОКС СЕВЕР (NORTH) ---
    private static final VoxelShape SEAT_NORTH = Block.box(3.0, 7.0, 3.0, 13.0, 9.0, 14.0);
    private static final VoxelShape SHAPE_NORTH = Shapes.or(SEAT_NORTH,
            Block.box(11.0, 0.0, 11.0, 13.0, 7.0, 13.0),
            Block.box(3.0, 0.0, 3.0, 5.0, 7.0, 5.0),
            Block.box(11.0, 0.0, 3.0, 13.0, 7.0, 5.0),
            Block.box(3.0, 0.0, 11.0, 5.0, 7.0, 13.0),
            Block.box(11.0, 9.0, 3.0, 13.0, 19.0, 5.0),
            Block.box(3.0, 9.0, 3.0, 5.0, 19.0, 5.0),
            Block.box(5.0, 13.0, 3.5, 11.0, 16.0, 4.5),
            Block.box(5.0, 16.0, 3.5, 11.0, 18.0, 4.5),
            Block.box(5.0, 11.0, 3.5, 11.0, 13.0, 4.5)
    );

    // --- ХИТБОКС ВОСТОК (EAST) ---
    private static final VoxelShape SEAT_EAST = Block.box(2.0, 7.0, 3.0, 13.0, 9.0, 13.0);
    private static final VoxelShape SHAPE_EAST = Shapes.or(SEAT_EAST,
            Block.box(3.0, 0.0, 11.0, 5.0, 7.0, 13.0),
            Block.box(11.0, 0.0, 3.0, 13.0, 7.0, 5.0),
            Block.box(11.0, 0.0, 11.0, 13.0, 7.0, 13.0),
            Block.box(3.0, 0.0, 3.0, 5.0, 7.0, 5.0),
            Block.box(11.0, 9.0, 11.0, 13.0, 19.0, 13.0),
            Block.box(11.0, 9.0, 3.0, 13.0, 19.0, 5.0),
            Block.box(11.5, 13.0, 5.0, 12.5, 16.0, 11.0),
            Block.box(11.5, 16.0, 5.0, 12.5, 18.0, 11.0),
            Block.box(11.5, 11.0, 5.0, 12.5, 13.0, 11.0)
    );

    // --- ХИТБОКС ЮГ (SOUTH) ---
    private static final VoxelShape SEAT_SOUTH = Block.box(3.0, 7.0, 2.0, 13.0, 9.0, 13.0);
    private static final VoxelShape SHAPE_SOUTH = Shapes.or(SEAT_SOUTH,
            Block.box(3.0, 0.0, 3.0, 5.0, 7.0, 5.0),
            Block.box(11.0, 0.0, 11.0, 13.0, 7.0, 13.0),
            Block.box(3.0, 0.0, 11.0, 5.0, 7.0, 13.0),
            Block.box(11.0, 0.0, 3.0, 13.0, 7.0, 5.0),
            Block.box(3.0, 9.0, 11.0, 5.0, 19.0, 13.0),
            Block.box(11.0, 9.0, 11.0, 13.0, 19.0, 13.0),
            Block.box(5.0, 13.0, 11.5, 11.0, 16.0, 12.5),
            Block.box(5.0, 16.0, 11.5, 11.0, 18.0, 12.5),
            Block.box(5.0, 11.0, 11.5, 11.0, 13.0, 12.5)
    );

    // --- ХИТБОКС ЗАПАД (WEST) ---
    private static final VoxelShape SEAT_WEST = Block.box(3.0, 7.0, 3.0, 14.0, 9.0, 13.0);
    private static final VoxelShape SHAPE_WEST = Shapes.or(SEAT_WEST,
            Block.box(11.0, 0.0, 3.0, 13.0, 7.0, 5.0),
            Block.box(3.0, 0.0, 11.0, 5.0, 7.0, 13.0),
            Block.box(3.0, 0.0, 3.0, 5.0, 7.0, 5.0),
            Block.box(11.0, 0.0, 11.0, 13.0, 7.0, 13.0),
            Block.box(3.0, 9.0, 3.0, 5.0, 19.0, 5.0),
            Block.box(3.0, 9.0, 11.0, 5.0, 19.0, 13.0),
            Block.box(3.5, 13.0, 5.0, 4.5, 16.0, 11.0),
            Block.box(3.5, 16.0, 5.0, 4.5, 18.0, 11.0),
            Block.box(3.5, 11.0, 5.0, 4.5, 13.0, 11.0)
    );

    public ChairBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case EAST -> SHAPE_EAST;
            case SOUTH -> SHAPE_SOUTH;
            case WEST -> SHAPE_WEST;
            default -> SHAPE_NORTH;
        };
    }

    @Override
    protected VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return this.getShape(state, level, pos, CollisionContext.empty());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide) {
            List<ChairEntity> existingSeats = level.getEntitiesOfClass(ChairEntity.class, new AABB(pos));

            if (!existingSeats.isEmpty()) {
                for (ChairEntity existingSeat : existingSeats) {
                    if (existingSeat.hasPassenger(e -> e instanceof Player)) {
                        return InteractionResult.PASS;
                    } else {
                        existingSeat.discard();
                    }
                }
            }

            ChairEntity seat = new ChairEntity(Entities.CHAIR_SEAT.get(), level);
            float angle = state.getValue(FACING).toYRot() + 180.0F;

            // ВАЖНО: передаем угол блоку!
            seat.setYRot(angle);
            seat.yRotO = angle;

            seat.moveTo(pos.getX() + 0.5, pos.getY() + 0.22, pos.getZ() + 0.5, angle, 0);

            level.addFreshEntity(seat);
            player.startRiding(seat);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            level.getEntitiesOfClass(ChairEntity.class, new AABB(pos)).forEach(ChairEntity::discard);
            super.onRemove(state, level, pos, newState, isMoving);
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    // --- ИНТЕГРАЦИЯ РАЗМЕРОВ И ВЕСА TFC 1.21.x ---
    @Override
    public net.dries007.tfc.common.component.size.Size getSize(ItemStack stack) {
        return net.dries007.tfc.common.component.size.Size.LARGE; // Большой
    }

    @Override
    public net.dries007.tfc.common.component.size.Weight getWeight(ItemStack stack) {
        return net.dries007.tfc.common.component.size.Weight.LIGHT; // Легкий
    }
}