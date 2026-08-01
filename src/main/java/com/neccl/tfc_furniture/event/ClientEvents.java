package com.neccl.tfc_furniture.event;

import com.neccl.tfc_furniture.block.gui.CarpentryWorkbenchScreen;
import com.neccl.tfc_furniture.registry.MenuTypes;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

public class ClientEvents {

    public static void registerScreens(RegisterMenuScreensEvent event) {
        // Связываем логику контейнера с графическим экраном
        event.register(MenuTypes.CARPENTRY_WORKBENCH_GUI.get(), CarpentryWorkbenchScreen::new);
    }
}