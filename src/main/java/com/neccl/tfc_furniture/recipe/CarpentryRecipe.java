package com.neccl.tfc_furniture.recipe;

import com.neccl.tfc_furniture.registry.Recipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceLocation;

public class CarpentryRecipe implements Recipe<CarpentryRecipeInput> {
    private final Ingredient lumber;
    private final int lumberCount;
    private final Ingredient secondaryBlocks;
    private final int secondaryBlocksCount;
    private final Ingredient sticks;
    private final int sticksCount;
    private final Ingredient glue;
    private final int glueCount;
    private final ResourceLocation resultItem; // Store as ResourceLocation to combine with wood types later

    public CarpentryRecipe(Ingredient lumber, int lumberCount, Ingredient secondaryBlocks, int secondaryBlocksCount,
                           Ingredient sticks, int sticksCount, Ingredient glue, int glueCount, ResourceLocation resultItem) {
        this.lumber = lumber;
        this.lumberCount = lumberCount;
        this.secondaryBlocks = secondaryBlocks;
        this.secondaryBlocksCount = secondaryBlocksCount;
        this.sticks = sticks;
        this.sticksCount = sticksCount;
        this.glue = glue;
        this.glueCount = glueCount;
        this.resultItem = resultItem;
    }

    @Override
    public boolean matches(CarpentryRecipeInput input, Level level) {
        // Check lumber
        ItemStack inputLumber = input.getItem(0);
        if (!this.lumber.isEmpty() && (!this.lumber.test(inputLumber) || inputLumber.getCount() < this.lumberCount)) {
            return false;
        }

        // Check sticks
        ItemStack inputSticks = input.getItem(3);
        if (!this.sticks.isEmpty() && (!this.sticks.test(inputSticks) || inputSticks.getCount() < this.sticksCount)) {
            return false;
        }

        // Check glue
        ItemStack inputGlue = input.getItem(4);
        if (!this.glue.isEmpty() && (!this.glue.test(inputGlue) || inputGlue.getCount() < this.glueCount)) {
            return false;
        }

        // Check secondary blocks (pool from slot 1 and 2)
        if (!this.secondaryBlocks.isEmpty()) {
            ItemStack block1 = input.getItem(1);
            ItemStack block2 = input.getItem(2);
            int totalBlocks = 0;

            if (this.secondaryBlocks.test(block1)) {
                totalBlocks += block1.getCount();
            }
            if (this.secondaryBlocks.test(block2)) {
                totalBlocks += block2.getCount();
            }

            if (totalBlocks < this.secondaryBlocksCount) {
                return false;
            }
        }

        return true;
    }

    @Override
    public ItemStack assemble(CarpentryRecipeInput input, HolderLookup.Provider registries) {
        // Normally this would return the actual item. For now we will return a generic dummy item since
        // the real item is dynamically crafted based on the wood type. This might need adjustments.
        // Actually, recipes usually return a specific item. Since the request says "result (ItemStack or ResourceLocation)",
        // maybe we return a dummy item here and the GUI handles the actual crafting later.
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return ItemStack.EMPTY; // Dynamically created based on wood type
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Recipes.CARPENTRY_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return Recipes.CARPENTRY_TYPE.get();
    }

    public Ingredient getLumber() { return lumber; }
    public int getLumberCount() { return lumberCount; }
    public Ingredient getSecondaryBlocks() { return secondaryBlocks; }
    public int getSecondaryBlocksCount() { return secondaryBlocksCount; }
    public Ingredient getSticks() { return sticks; }
    public int getSticksCount() { return sticksCount; }
    public Ingredient getGlue() { return glue; }
    public int getGlueCount() { return glueCount; }
    public ResourceLocation getResultResource() { return resultItem; }
}
