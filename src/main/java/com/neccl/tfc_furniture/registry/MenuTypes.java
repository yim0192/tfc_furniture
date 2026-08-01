package com.neccl.tfc_furniture.registry;

import com.neccl.tfc_furniture.TfcFurniture;
import com.neccl.tfc_furniture.block.gui.CarpentryWorkbenchGui; // Поменяли путь к пакету
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class MenuTypes {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, TfcFurniture.MOD_ID);

    // Регистрируем логику GUI под красивым именем
    public static final DeferredHolder<MenuType<?>, MenuType<CarpentryWorkbenchGui>> CARPENTRY_WORKBENCH_GUI =
            MENUS.register("carpentry_workbench_gui", () ->
                    IMenuTypeExtension.create(CarpentryWorkbenchGui::new));

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}