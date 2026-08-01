package com.neccl.tfc_furniture.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.resources.ResourceLocation;

public class CarpentryRecipeSerializer implements RecipeSerializer<CarpentryRecipe> {
    public static final MapCodec<CarpentryRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            Ingredient.CODEC_NONEMPTY.optionalFieldOf("lumber", Ingredient.EMPTY).forGetter(CarpentryRecipe::getLumber),
            Codec.INT.optionalFieldOf("lumber_count", 0).forGetter(CarpentryRecipe::getLumberCount),
            Ingredient.CODEC_NONEMPTY.optionalFieldOf("secondary_blocks", Ingredient.EMPTY).forGetter(CarpentryRecipe::getSecondaryBlocks),
            Codec.INT.optionalFieldOf("secondary_blocks_count", 0).forGetter(CarpentryRecipe::getSecondaryBlocksCount),
            Ingredient.CODEC_NONEMPTY.optionalFieldOf("sticks", Ingredient.EMPTY).forGetter(CarpentryRecipe::getSticks),
            Codec.INT.optionalFieldOf("sticks_count", 0).forGetter(CarpentryRecipe::getSticksCount),
            Ingredient.CODEC_NONEMPTY.optionalFieldOf("glue", Ingredient.EMPTY).forGetter(CarpentryRecipe::getGlue),
            Codec.INT.optionalFieldOf("glue_count", 0).forGetter(CarpentryRecipe::getGlueCount),
            ResourceLocation.CODEC.fieldOf("result").forGetter(CarpentryRecipe::getResultResource)
    ).apply(inst, CarpentryRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, CarpentryRecipe> STREAM_CODEC = StreamCodec.of(
            CarpentryRecipeSerializer::toNetwork, CarpentryRecipeSerializer::fromNetwork
    );

    private static CarpentryRecipe fromNetwork(RegistryFriendlyByteBuf buffer) {
        Ingredient lumber = Ingredient.CONTENTS_STREAM_CODEC.decode(buffer);
        int lumberCount = buffer.readInt();
        Ingredient secondaryBlocks = Ingredient.CONTENTS_STREAM_CODEC.decode(buffer);
        int secondaryBlocksCount = buffer.readInt();
        Ingredient sticks = Ingredient.CONTENTS_STREAM_CODEC.decode(buffer);
        int sticksCount = buffer.readInt();
        Ingredient glue = Ingredient.CONTENTS_STREAM_CODEC.decode(buffer);
        int glueCount = buffer.readInt();
        ResourceLocation result = ResourceLocation.STREAM_CODEC.decode(buffer);
        return new CarpentryRecipe(lumber, lumberCount, secondaryBlocks, secondaryBlocksCount, sticks, sticksCount, glue, glueCount, result);
    }

    private static void toNetwork(RegistryFriendlyByteBuf buffer, CarpentryRecipe recipe) {
        Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.getLumber());
        buffer.writeInt(recipe.getLumberCount());
        Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.getSecondaryBlocks());
        buffer.writeInt(recipe.getSecondaryBlocksCount());
        Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.getSticks());
        buffer.writeInt(recipe.getSticksCount());
        Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.getGlue());
        buffer.writeInt(recipe.getGlueCount());
        ResourceLocation.STREAM_CODEC.encode(buffer, recipe.getResultResource());
    }

    @Override
    public MapCodec<CarpentryRecipe> codec() {
        return CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, CarpentryRecipe> streamCodec() {
        return STREAM_CODEC;
    }
}
