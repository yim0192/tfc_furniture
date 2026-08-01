package com.neccl.tfc_furniture.network;

import com.neccl.tfc_furniture.TfcFurniture;
import com.neccl.tfc_furniture.block.gui.CarpentryWorkbenchGui;
import com.neccl.tfc_furniture.block.entity.CarpentryWorkbenchBlockEntity;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SelectRecipePayload(ItemStack recipe) implements CustomPacketPayload {

    public static final Type<SelectRecipePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TfcFurniture.MOD_ID, "select_recipe"));

    // Кодек для автоматической упаковки предмета в байты и распаковки обратно
    public static final StreamCodec<RegistryFriendlyByteBuf, SelectRecipePayload> CODEC = StreamCodec.composite(
            ItemStack.OPTIONAL_STREAM_CODEC, SelectRecipePayload::recipe,
            SelectRecipePayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    // Этот метод выполняется на сервере, когда пакет прилетает от клиента
    public static void handleServer(final SelectRecipePayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            // Проверяем, что у игрока открыто именно наше меню верстака
            if (player.containerMenu instanceof CarpentryWorkbenchGui gui) {
                // Получаем Block Entity через геттер и записываем выбранный рецепт
                if (gui.getBlockEntity() instanceof CarpentryWorkbenchBlockEntity workbench) {
                    workbench.setSelectedRecipe(payload.recipe());
                }
            }
        });
    }
}