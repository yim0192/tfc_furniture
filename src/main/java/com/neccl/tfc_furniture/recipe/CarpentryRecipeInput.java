package com.neccl.tfc_furniture.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

public class CarpentryRecipeInput implements RecipeInput {
    private final ItemStack lumber;
    private final ItemStack block1;
    private final ItemStack block2;
    private final ItemStack stick;
    private final ItemStack glue;

    public CarpentryRecipeInput(ItemStack lumber, ItemStack block1, ItemStack block2, ItemStack stick, ItemStack glue) {
        this.lumber = lumber;
        this.block1 = block1;
        this.block2 = block2;
        this.stick = stick;
        this.glue = glue;
    }

    @Override
    public ItemStack getItem(int index) {
        return switch (index) {
            case 0 -> this.lumber;
            case 1 -> this.block1;
            case 2 -> this.block2;
            case 3 -> this.stick;
            case 4 -> this.glue;
            default -> ItemStack.EMPTY;
        };
    }

    @Override
    public int size() {
        return 5;
    }

    @Override
    public boolean isEmpty() {
        return lumber.isEmpty() && block1.isEmpty() && block2.isEmpty() && stick.isEmpty() && glue.isEmpty();
    }
}
