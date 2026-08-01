package com.neccl.tfc_furniture.registry;

import com.neccl.tfc_furniture.TfcFurniture;
import com.neccl.tfc_furniture.block.ChairBlock;
import com.neccl.tfc_furniture.block.TableBlock;
import com.neccl.tfc_furniture.block.CarpentryWorkbenchBlock;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock; // ДОБАВИЛИ ЭТОТ ИМПОРТ!
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class Blocks {
    // Наш регистратор блоков с полным путём, чтобы не было конфликтов
    public static final net.neoforged.neoforge.registries.DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(TfcFurniture.MOD_ID);

    // Список всех 20 видов древесины TFC
    public static final String[] WOOD_TYPES = {
            "acacia", "ash", "aspen", "birch", "blackwood", "chestnut", "douglas_fir",
            "hickory", "kapok", "mangrove", "maple", "oak", "palm", "pine",
            "rosewood", "sequoia", "spruce", "sycamore", "white_cedar", "willow"
    };

    // Карты для хранения зарегистрированных блоков мебели
    public static final Map<String, DeferredBlock<TableBlock>> TABLES = new HashMap<>();
    public static final Map<String, DeferredBlock<ChairBlock>> CHAIRS = new HashMap<>();

    // Карта для хранения всех 20 плотницких верстаков
    public static final Map<String, DeferredBlock<CarpentryWorkbenchBlock>> CARPENTRY_BENCHES = new HashMap<>();

    static {
        // Цикл для автоматической регистрации мебели из всех видов дерева
        for (String wood : WOOD_TYPES) {
            // Регистрация столов
            TABLES.put(wood, registerBlock(wood + "_table",
                    () -> new TableBlock(BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.OAK_PLANKS).noOcclusion())));

            // Регистрация стульев
            CHAIRS.put(wood, registerBlock(wood + "_chair",
                    () -> new ChairBlock(BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.OAK_PLANKS).noOcclusion())));

            // Регистрация плотницких верстаков
            CARPENTRY_BENCHES.put(wood, registerBlock(wood + "_carpentry_bench",
                    () -> new CarpentryWorkbenchBlock(BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.OAK_PLANKS).noOcclusion())));
        }
    }

    // Поправили возвращаемый тип на DeferredBlock<T>, теперь метод работает идеально
    private static <T extends Block> DeferredBlock<T> registerBlock(String name, Supplier<T> block) {
        return (DeferredBlock<T>) BLOCKS.register(name, block);
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}