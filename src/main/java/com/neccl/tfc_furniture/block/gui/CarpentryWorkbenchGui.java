package com.neccl.tfc_furniture.block.gui;

import com.neccl.tfc_furniture.block.entity.CarpentryWorkbenchBlockEntity;
import com.neccl.tfc_furniture.registry.Blocks;
import com.neccl.tfc_furniture.registry.MenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import net.minecraft.world.SimpleContainer;

public class CarpentryWorkbenchGui extends AbstractContainerMenu {
    private final BlockEntity blockEntity;
    private final Level level;

    // Конструктор для клиента (открытие через сеть)
    public CarpentryWorkbenchGui(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, playerInventory.player.level().getBlockEntity(extraData.readBlockPos()));
    }

    // Конструктор для сервера (управление слотами)
    public CarpentryWorkbenchGui(int containerId, Inventory playerInventory, BlockEntity entity) {
        super(MenuTypes.CARPENTRY_WORKBENCH_GUI.get(), containerId);
        this.blockEntity = entity;
        this.level = playerInventory.player.level();

        if (this.blockEntity instanceof CarpentryWorkbenchBlockEntity workbench) {
            IItemHandler inventory = workbench.getInventory();

            checkContainerSize(new SimpleContainer(inventory.getSlots()), 5);

            // Перегружаем метод isActive() для каждого слота, чтобы они полностью отключались при выборе рецепта
                        this.addSlot(new SlotItemHandler(inventory, 0, 8, 20) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return CarpentryWorkbenchBlockEntity.isPlanks(stack);
                }

                @Override
                public boolean isActive() {
                    if (net.minecraft.client.Minecraft.getInstance().screen instanceof CarpentryWorkbenchScreen screen) {
                        return !screen.isSelectingRecipe(); // Выключен, если открыто меню чертежей
                    }
                    return super.isActive();
                }
            });

            this.addSlot(new SlotItemHandler(inventory, 1, 31, 20) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return CarpentryWorkbenchBlockEntity.isLogs(stack);
                }

                @Override
                public boolean isActive() {
                    if (net.minecraft.client.Minecraft.getInstance().screen instanceof CarpentryWorkbenchScreen screen) {
                        return !screen.isSelectingRecipe();
                    }
                    return super.isActive();
                }
            });

            this.addSlot(new SlotItemHandler(inventory, 2, 54, 20) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return CarpentryWorkbenchBlockEntity.isLogs(stack);
                }

                @Override
                public boolean isActive() {
                    if (net.minecraft.client.Minecraft.getInstance().screen instanceof CarpentryWorkbenchScreen screen) {
                        return !screen.isSelectingRecipe();
                    }
                    return super.isActive();
                }
            });

            this.addSlot(new SlotItemHandler(inventory, 3, 77, 20) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return CarpentryWorkbenchBlockEntity.isStick(stack);
                }

                @Override
                public boolean isActive() {
                    if (net.minecraft.client.Minecraft.getInstance().screen instanceof CarpentryWorkbenchScreen screen) {
                        return !screen.isSelectingRecipe();
                    }
                    return super.isActive();
                }
            });

            this.addSlot(new SlotItemHandler(inventory, 4, 100, 20) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return CarpentryWorkbenchBlockEntity.isGlue(stack);
                }

                @Override
                public boolean isActive() {
                    if (net.minecraft.client.Minecraft.getInstance().screen instanceof CarpentryWorkbenchScreen screen) {
                        return !screen.isSelectingRecipe();
                    }
                    return super.isActive();
                }
            });

            this.addSlot(new SlotItemHandler(inventory, 5, -100, -100) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return CarpentryWorkbenchBlockEntity.isTool(stack);
                }

                @Override
                public boolean isActive() {
                    if (net.minecraft.client.Minecraft.getInstance().screen instanceof CarpentryWorkbenchScreen screen) {
                        return !screen.isSelectingRecipe();
                    }
                    return super.isActive();
                }
            });

            this.addSlot(new SlotItemHandler(inventory, 6, -100, -100) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return CarpentryWorkbenchBlockEntity.isTool(stack);
                }

                @Override
                public boolean isActive() {
                    if (net.minecraft.client.Minecraft.getInstance().screen instanceof CarpentryWorkbenchScreen screen) {
                        return !screen.isSelectingRecipe();
                    }
                    return super.isActive();
                }
            });

            this.addSlot(new SlotItemHandler(inventory, 7, -100, -100) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }

                @Override
                public boolean isActive() {
                    if (net.minecraft.client.Minecraft.getInstance().screen instanceof CarpentryWorkbenchScreen screen) {
                        return !screen.isSelectingRecipe();
                    }
                    return super.isActive();
                }
            });
        }
        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);
    }

    // ИСПРАВЛЕНО: Добавлен геттер для BlockEntity, чтобы пакет SelectRecipePayload не горел красным!
    public BlockEntity getBlockEntity() {
        return this.blockEntity;
    }

    @Override
    public boolean stillValid(Player player) {
        // Проверяем, является ли блок по координатам верстака одним из наших зарегистрированных верстаков
        return this.level.getBlockState(this.blockEntity.getBlockPos()).getBlock() instanceof com.neccl.tfc_furniture.block.CarpentryWorkbenchBlock
                && player.distanceToSqr(this.blockEntity.getBlockPos().getX() + 0.5D,
                this.blockEntity.getBlockPos().getY() + 0.5D,
                this.blockEntity.getBlockPos().getZ() + 0.5D) <= 64.0D;
    }

    // Логика быстрого перемещения предметов (Shift+Клик)
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack itemstack1 = slot.getItem();
            itemstack = itemstack1.copy();
            if (index < 8) { // Если кликаем в слотах верстака — кидаем в инвентарь игрока
                if (!this.moveItemStackTo(itemstack1, 8, 44, true)) {
                    return ItemStack.EMPTY;
                }
            } else { // Если кликаем в инвентаре игрока — пытаемся положить в верстак, если нельзя, то в хотбар/мейн
                boolean moved = false;
                if (CarpentryWorkbenchBlockEntity.isTool(itemstack1)) {
                    moved = this.moveItemStackTo(itemstack1, 5, 7, false); // slots 5 and 6
                } else if (CarpentryWorkbenchBlockEntity.isStick(itemstack1)) {
                    moved = this.moveItemStackTo(itemstack1, 3, 4, false); // slot 3 (Палки)
                } else if (CarpentryWorkbenchBlockEntity.isGlue(itemstack1)) {
                    moved = this.moveItemStackTo(itemstack1, 4, 5, false); // slot 4 (Клей)
                } else if (CarpentryWorkbenchBlockEntity.isLogs(itemstack1)) {
                    moved = this.moveItemStackTo(itemstack1, 1, 3, false); // slots 1 and 2
                } else if (CarpentryWorkbenchBlockEntity.isPlanks(itemstack1)) {
                    moved = this.moveItemStackTo(itemstack1, 0, 1, false); // slot 0
                }

                if (!moved) {
                    // Fallback to player inventory moving (main <-> hotbar)
                    if (index < 35) {
                        if (!this.moveItemStackTo(itemstack1, 35, 44, false)) {
                            return ItemStack.EMPTY;
                        }
                    } else if (index < 44) {
                        if (!this.moveItemStackTo(itemstack1, 8, 35, false)) {
                            return ItemStack.EMPTY;
                        }
                    }
                }
            }

            if (itemstack1.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
            if (itemstack1.getCount() == itemstack.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTake(player, itemstack1);
        }
        return itemstack;
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int i = 0; i < 3; ++i) {
            for (int j = 0; j < 9; ++j) {
                this.addSlot(new Slot(playerInventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int i = 0; i < 9; ++i) {
            this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 142));
        }
    }
}