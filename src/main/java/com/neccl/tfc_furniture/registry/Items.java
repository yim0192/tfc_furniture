package com.neccl.tfc_furniture.registry;

import com.neccl.tfc_furniture.TfcFurniture;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.HashMap;
import java.util.Map;

public class Items {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TfcFurniture.MOD_ID);

    public static final Map<String, DeferredItem<BlockItem>> CHAIR_ITEMS = new HashMap<>();
    static {
        for (String wood : Blocks.WOOD_TYPES) {
            CHAIR_ITEMS.put(wood, ITEMS.register(wood + "_chair",
                    () -> new BlockItem(Blocks.CHAIRS.get(wood).get(), new Item.Properties())));
        }
    }

    public static final Map<String, DeferredItem<BlockItem>> TABLE_ITEMS = new HashMap<>();
    static {
        for (String wood : Blocks.WOOD_TYPES) {
            TABLE_ITEMS.put(wood, ITEMS.register(wood + "_table",
                    () -> new BlockItem(Blocks.TABLES.get(wood).get(), new Item.Properties())));
        }
    }

    // НОВОЕ: Автоматическая регистрация предметов для всех верстаков плотника!
    public static final Map<String, DeferredItem<BlockItem>> CARPENTRY_BENCH_ITEMS = new HashMap<>();
    static {
        for (String wood : Blocks.WOOD_TYPES) {
            CARPENTRY_BENCH_ITEMS.put(wood, ITEMS.register(wood + "_carpentry_bench",
                    () -> new BlockItem(Blocks.CARPENTRY_BENCHES.get(wood).get(), new Item.Properties())));
        }
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}