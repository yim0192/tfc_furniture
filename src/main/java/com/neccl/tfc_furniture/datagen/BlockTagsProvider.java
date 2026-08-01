package com.neccl.tfc_furniture.datagen;

import com.neccl.tfc_furniture.TfcFurniture;
import com.neccl.tfc_furniture.registry.Blocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class BlockTagsProvider extends net.neoforged.neoforge.common.data.BlockTagsProvider {

    // Оставляем ТОЛЬКО теги БЛОКОВ
    public static final TagKey<Block> CHAIRS_BLOCKS = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(TfcFurniture.MOD_ID, "chairs"));
    public static final TagKey<Block> TABLES_BLOCKS = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(TfcFurniture.MOD_ID, "tables"));

    public BlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, TfcFurniture.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        // Заполняем стулья
        var chairsBlocksTag = tag(CHAIRS_BLOCKS);
        Blocks.CHAIRS.values().forEach(deferredBlock -> chairsBlocksTag.add(deferredBlock.get()));

        // Заполняем столы
        var tablesBlocksTag = tag(TABLES_BLOCKS);
        Blocks.TABLES.values().forEach(deferredBlock -> tablesBlocksTag.add(deferredBlock.get()));

        // Добавляем всё в топор
        tag(BlockTags.MINEABLE_WITH_AXE).addTag(CHAIRS_BLOCKS).addTag(TABLES_BLOCKS);
    }
}