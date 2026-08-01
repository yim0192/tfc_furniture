package com.neccl.tfc_furniture;

import com.mojang.logging.LogUtils;
import com.neccl.tfc_furniture.datagen.BlockTagsProvider;
import com.neccl.tfc_furniture.datagen.ItemTagsProvider;
import com.neccl.tfc_furniture.datagen.LootTableProvider;
import com.neccl.tfc_furniture.network.SelectRecipePayload;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.slf4j.Logger;

// Импортируем наши новые папки
import com.neccl.tfc_furniture.registry.*;

@Mod(TfcFurniture.MOD_ID)
public class TfcFurniture {
    public static final String MOD_ID = "tfc_furniture";
    private static final Logger LOGGER = LogUtils.getLogger();

    public static final String COMPONENT_ID = "tfc_furniture";

    public TfcFurniture(IEventBus modEventBus) {
        Blocks.register(modEventBus);
        Items.register(modEventBus);
        CreativeTabs.register(modEventBus);
        Entities.register(modEventBus);
        BlockEntities.register(modEventBus);
        MenuTypes.register(modEventBus);
        Recipes.register(modEventBus);

        // НОВОЕ: Вручную привязываем регистрацию экранов к шине событий мода
        modEventBus.addListener(com.neccl.tfc_furniture.event.ClientEvents::registerScreens);

        // ИСПРАВЛЕНО: Добавляем слушатель для регистрации сетевых пакетов мода
        modEventBus.addListener(this::registerPackets);

        modEventBus.addListener(this::gatherData);
        modEventBus.addListener(com.neccl.tfc_furniture.client.ClientEvents::registerBlockEntityRenderers);
    }

    // ИСПРАВЛЕНО: Метод регистрации Custom Packet Payloads для NeoForge
    private void registerPackets(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar(TfcFurniture.MOD_ID).versioned("1.0.0");

        registrar.playToServer(
                SelectRecipePayload.TYPE,
                SelectRecipePayload.CODEC,
                SelectRecipePayload::handleServer
        );
    }

    private void gatherData(GatherDataEvent event) {
        var generator = event.getGenerator();
        var packOutput = generator.getPackOutput();
        var lookupProvider = event.getLookupProvider();
        var existingFileHelper = event.getExistingFileHelper();

        BlockTagsProvider blockTagsProvider = new BlockTagsProvider(packOutput, lookupProvider, existingFileHelper);
        generator.addProvider(event.includeServer(), blockTagsProvider);
        generator.addProvider(event.includeServer(), new ItemTagsProvider(packOutput, lookupProvider, blockTagsProvider.contentsGetter(), existingFileHelper));
        generator.addProvider(event.includeServer(), LootTableProvider.create(packOutput, lookupProvider));
    }
}