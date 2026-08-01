package com.neccl.tfc_furniture.registry;

import com.neccl.tfc_furniture.TfcFurniture;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class CreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TfcFurniture.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> FURNITURE_TAB =
            CREATIVE_MODE_TABS.register("furniture_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.tfc_furniture"))
                    .icon(() -> new ItemStack(Items.CHAIR_ITEMS.get("oak").get()))
                    .displayItems((parameters, output) -> {
                        // 1. Выводим все стулья
                        for (String wood : Blocks.WOOD_TYPES) {
                            output.accept(Items.CHAIR_ITEMS.get(wood).get());
                        }

                        // 2. Выводим все столы
                        for (String wood : Blocks.WOOD_TYPES) {
                            output.accept(Items.TABLE_ITEMS.get(wood).get());
                        }

                        // 3. Теперь этот цикл сработает идеально и без ошибок!
                        for (String wood : Blocks.WOOD_TYPES) {
                            output.accept(Items.CARPENTRY_BENCH_ITEMS.get(wood).get());
                        }

                    }).build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}