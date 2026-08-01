package com.neccl.tfc_furniture.block.entity;

import com.neccl.tfc_furniture.registry.BlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

import javax.annotation.Nonnull;

public class CarpentryWorkbenchBlockEntity extends BlockEntity {

    public static final int SLOT_PLANKS = 0;
    public static final int SLOT_BLOCK_1 = 1;
    public static final int SLOT_BLOCK_2 = 2;
    public static final int SLOT_STICK = 3;
    public static final int SLOT_GLUE = 4;
    public static final int SLOT_TOOL_1 = 5;
    public static final int SLOT_TOOL_2 = 6;
    public static final int SLOT_RESULT = 7;

    private final ItemStackHandler inventory = new ItemStackHandler(8) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if (level != null) level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
        }
    };

    private ItemStack selectedRecipe = ItemStack.EMPTY;

    public CarpentryWorkbenchBlockEntity(BlockPos pos, BlockState state) {
        super(BlockEntities.CARPENTRY_WORKBENCH.get(), pos, state);
    }

    public ItemStackHandler getInventory() {
        return this.inventory;
    }

    public ItemStack getSelectedRecipe() { return this.selectedRecipe; }

    public void setSelectedRecipe(ItemStack recipe) {
        this.selectedRecipe = recipe;
        this.setChanged();
        if (level != null) level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
    }

    public boolean statusPlaceTool(ItemStack tool) {
        if (tool.isEmpty()) return false;
        if (this.inventory.getStackInSlot(SLOT_TOOL_1).isEmpty()) {
            this.inventory.setStackInSlot(SLOT_TOOL_1, tool.copyWithCount(1));
            return true;
        }
        if (this.inventory.getStackInSlot(SLOT_TOOL_2).isEmpty()) {
            this.inventory.setStackInSlot(SLOT_TOOL_2, tool.copyWithCount(1));
            return true;
        }
        return false;
    }

    public ItemStack statusTakeTool() {
        if (!this.inventory.getStackInSlot(SLOT_TOOL_2).isEmpty()) {
            ItemStack tool = this.inventory.getStackInSlot(SLOT_TOOL_2).copy();
            this.inventory.setStackInSlot(SLOT_TOOL_2, ItemStack.EMPTY);
            return tool;
        }
        if (!this.inventory.getStackInSlot(SLOT_TOOL_1).isEmpty()) {
            ItemStack tool = this.inventory.getStackInSlot(SLOT_TOOL_1).copy();
            this.inventory.setStackInSlot(SLOT_TOOL_1, ItemStack.EMPTY);
            return tool;
        }
        return ItemStack.EMPTY;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", this.inventory.serializeNBT(registries));
        if (!this.selectedRecipe.isEmpty()) tag.put("SelectedRecipe", this.selectedRecipe.save(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        if (tag.contains("SelectedRecipe", 10)) {
            this.selectedRecipe = ItemStack.parse(registries, tag.getCompound("SelectedRecipe")).orElse(ItemStack.EMPTY);
        }
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }

    @Nonnull
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        saveAdditional(tag, registries);
        return tag;
    }
}