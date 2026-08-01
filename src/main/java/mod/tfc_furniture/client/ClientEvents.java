package mod.tfc_furniture.client;

import mod.tfc_furniture.TfcFurniture;
import mod.tfc_furniture.client.renderer.CarpentryWorkbenchRenderer;
import mod.tfc_furniture.registry.BlockEntities;
import mod.tfc_furniture.registry.Entities;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = TfcFurniture.MOD_ID, value = Dist.CLIENT)
public class ClientEvents {

    // Этот метод слушает шину FORGE (для сущностей вроде стула-сиденья)
    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Entities.CHAIR_SEAT.get(), NoopRenderer::new);
    }

    /**
     * Этот метод мы вызовем вручную в главном классе,
     * чтобы не мучить IDE скрытыми шинами аннотаций.
     */
    public static void registerBlockEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(BlockEntities.CARPENTRY_WORKBENCH.get(), CarpentryWorkbenchRenderer::new);
    }
}