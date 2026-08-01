package com.neccl.tfc_furniture.registry;

import com.neccl.tfc_furniture.TfcFurniture;
import com.neccl.tfc_furniture.entity.ChairEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class Entities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, TfcFurniture.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<ChairEntity>> CHAIR_SEAT =
            ENTITY_TYPES.register("chair_seat", () -> EntityType.Builder.<ChairEntity>of(ChairEntity::new, MobCategory.MISC)
                    .noSave()          // <-- Добавляем ТОЛЬКО эту строчку!
                    .sized(0.0F, 0.0F) // У сиденья нулевой хитбокс, оно неосязаемо
                    .build("chair_seat"));

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}