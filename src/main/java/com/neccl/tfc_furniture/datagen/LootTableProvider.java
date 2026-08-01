package com.neccl.tfc_furniture.datagen;

import com.neccl.tfc_furniture.registry.Blocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class LootTableProvider {
    public static net.minecraft.data.loot.LootTableProvider create(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        return new net.minecraft.data.loot.LootTableProvider(output, Set.of(), List.of(
                new net.minecraft.data.loot.LootTableProvider.SubProviderEntry(ModBlockLoot::new, LootContextParamSets.BLOCK)
        ), lookupProvider);
    }

    // Внутренний класс, который автоматически генерирует дроп самого себя для блоков
    private static class ModBlockLoot extends BlockLootSubProvider {
        protected ModBlockLoot(HolderLookup.Provider provider) {
            super(Set.of(), FeatureFlags.REGISTRY.allFlags(), provider);
        }

        @Override
        protected void generate() {
            // Автоматически пробегаемся по всем зарегистрированным блокам мода
            // и заставляем их дропать самих себя при ломании!
            Blocks.BLOCKS.getEntries().forEach(blockHolder -> {
                this.dropSelf(blockHolder.get());
            });
        }

        @Override
        protected Iterable<Block> getKnownBlocks() {
            // Говорим игре, для каких именно блоков мы создаем лут
            return Blocks.BLOCKS.getEntries().stream().map(blockHolder -> (Block) blockHolder.get())::iterator;
        }
    }
}