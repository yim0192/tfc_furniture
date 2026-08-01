package com.neccl.tfc_furniture.registry;

import com.neccl.tfc_furniture.TfcFurniture;
import com.neccl.tfc_furniture.block.entity.CarpentryWorkbenchBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.function.Supplier;

public class BlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, TfcFurniture.MOD_ID);

    public static final Supplier<BlockEntityType<CarpentryWorkbenchBlockEntity>> CARPENTRY_WORKBENCH =
            BLOCK_ENTITIES.register("carpentry_workbench", () ->
                    BlockEntityType.Builder.of(CarpentryWorkbenchBlockEntity::new,
                            // ИСПРАВЛЕНО: Передаем ВСЕ блоки верстаков из карты в Block Entity
                            Blocks.CARPENTRY_BENCHES.values().stream().map(Supplier::get).toArray(net.minecraft.world.level.block.Block[]::new)
                    ).build(null)
            );

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}