package com.neccl.tfc_furniture.datagen;

import com.neccl.tfc_furniture.TfcFurniture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class ItemTagsProvider extends net.minecraft.data.tags.ItemTagsProvider {

    // Теги ПРЕДМЕТОВ теперь живут здесь
    public static final TagKey<Item> CHAIRS_ITEMS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(TfcFurniture.MOD_ID, "chairs"));
    public static final TagKey<Item> TABLES_ITEMS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(TfcFurniture.MOD_ID, "tables"));

    public ItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, CompletableFuture<TagLookup<net.minecraft.world.level.block.Block>> blockTags, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, blockTags, TfcFurniture.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        // Используем встроенный метод .copy(), чтобы перенести всё из блок-тегов в предмет-теги!
        // Это официально поддерживаемый и самый безопасный способ
        copy(BlockTagsProvider.CHAIRS_BLOCKS, CHAIRS_ITEMS);
        copy(BlockTagsProvider.TABLES_BLOCKS, TABLES_ITEMS);
    }
}