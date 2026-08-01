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

    public static boolean isPlanks(ItemStack stack) {
        return stack.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("tfc", "lumber")));
    }

    public static boolean isLogs(ItemStack stack) {
        return stack.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("minecraft", "planks"))) ||
               stack.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("minecraft", "logs"))) ||
               stack.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("tfc", "log_pile_logs"))) ||
               stack.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("tfc", "firepit_logs"))) ||
               stack.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("minecraft", "fences"))) ||
               stack.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("minecraft", "wooden_fences"))) ||
               stack.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "fences/wooden")));
    }

    public static boolean isStick(ItemStack stack) {
        return stack.is(net.minecraft.world.item.Items.STICK) ||
               stack.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "rods/wooden"))) ||
               stack.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "rods"))) ||
               stack.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("tfc", "twigs"))) ||
               stack.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("tfc", "firepit_sticks")));
    }

    public static boolean isGlue(ItemStack stack) {
        net.minecraft.resources.ResourceLocation loc = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem());
        return (loc.getNamespace().equals("tfc_furniture") && (loc.getPath().equals("glue") || loc.getPath().equals("epoxy_resin"))) ||
               (loc.getNamespace().equals("tfc") && loc.getPath().equals("glue"));
    }

    public static boolean isTool(ItemStack stack) {
        return stack.getItem() instanceof net.minecraft.world.item.DiggerItem ||
               stack.getItem() instanceof net.minecraft.world.item.AxeItem ||
               stack.has(net.minecraft.core.component.DataComponents.TOOL) ||
               stack.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "tools"))) ||
               stack.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "tools/saw"))) ||
               stack.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "tools/axe"))) ||
               stack.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "tools/hammer"))) ||
               stack.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("minecraft", "axes"))) ||
               stack.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("tfc", "usable_on_tool_rack")));
    }

    private final ItemStackHandler inventory = new ItemStackHandler(8) {
        @Override
        public boolean isItemValid(int slot, @Nonnull ItemStack stack) {
            return switch (slot) {
                case SLOT_PLANKS -> isPlanks(stack);
                case SLOT_BLOCK_1, SLOT_BLOCK_2 -> isLogs(stack);
                case SLOT_STICK -> isStick(stack);
                case SLOT_GLUE -> isGlue(stack);
                case SLOT_TOOL_1, SLOT_TOOL_2 -> isTool(stack);
                case SLOT_RESULT -> false;
                default -> super.isItemValid(slot, stack);
            };
        }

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