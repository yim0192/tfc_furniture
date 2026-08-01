package com.neccl.tfc_furniture.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class ChairEntity extends Entity {

    public ChairEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.getPassengers().isEmpty()) {
            this.discard();
        }
    }

    @Override
    protected void positionRider(Entity rider, Entity.MoveFunction moveFunction) {
        if (this.hasPassenger(rider)) {
            // Регулировка высоты
            double yOffset = -0.275;
            moveFunction.accept(rider, this.getX(), this.getY() + yOffset, this.getZ());

            // Ограничение поворота камеры
            if (rider instanceof LivingEntity living) {
                float chairYaw = this.getYRot();

                BlockState state = this.level().getBlockState(this.blockPosition());

                // УНИВЕРСАЛЬНАЯ ПРОВЕРКА (без привязки к названию класса ChairBlock)
                if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
                    chairYaw = state.getValue(BlockStateProperties.HORIZONTAL_FACING).toYRot() + 180.0F;
                }

                float playerYaw = living.getYRot();
                float diff = Mth.wrapDegrees(playerYaw - chairYaw);
                float clampedDiff = Mth.clamp(diff, -90.0F, 90.0F);

                float finalYaw = chairYaw + clampedDiff;
                living.setYRot(finalYaw);
                living.yRotO = finalYaw;
                living.setYHeadRot(finalYaw);
            }
        }
    }
}