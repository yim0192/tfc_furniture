package com.neccl.tfc_furniture.registry;

import com.neccl.tfc_furniture.TfcFurniture;
import com.neccl.tfc_furniture.recipe.CarpentryRecipe;
import com.neccl.tfc_furniture.recipe.CarpentryRecipeSerializer;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.function.Supplier;

public class Recipes {
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, TfcFurniture.MOD_ID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, TfcFurniture.MOD_ID);

    public static final Supplier<RecipeType<CarpentryRecipe>> CARPENTRY_TYPE = RECIPE_TYPES.register("carpentry", () -> new RecipeType<CarpentryRecipe>() {
        @Override
        public String toString() {
            return "carpentry";
        }
    });

    public static final Supplier<RecipeSerializer<CarpentryRecipe>> CARPENTRY_SERIALIZER = RECIPE_SERIALIZERS.register("carpentry", CarpentryRecipeSerializer::new);

    public static void register(IEventBus eventBus) {
        RECIPE_TYPES.register(eventBus);
        RECIPE_SERIALIZERS.register(eventBus);
    }
}
