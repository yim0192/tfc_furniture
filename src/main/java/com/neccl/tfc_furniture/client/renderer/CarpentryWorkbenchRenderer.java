package com.neccl.tfc_furniture.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.neccl.tfc_furniture.block.CarpentryWorkbenchBlock;
import com.neccl.tfc_furniture.block.entity.CarpentryWorkbenchBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class CarpentryWorkbenchRenderer implements BlockEntityRenderer<CarpentryWorkbenchBlockEntity> {
    private final ItemRenderer itemRenderer;

    public CarpentryWorkbenchRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(CarpentryWorkbenchBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int combinedLight, int combinedOverlay) {
        // ПРОВЕРКА БЕЗОПАСНОСТИ: Если мир старый и слотов меньше 8, не рендерим инструменты, чтобы не было вылета
        if (be.getInventory().getSlots() < 8) {
            return;
        }

        var facing = be.getBlockState().getValue(CarpentryWorkbenchBlock.FACING);

        // Рендерим инструменты (слоты 5 и 6)
        renderTool(be.getInventory().getStackInSlot(5), facing, poseStack, bufferSource, combinedLight, combinedOverlay, -0.2F);
        renderTool(be.getInventory().getStackInSlot(6), facing, poseStack, bufferSource, combinedLight, combinedOverlay, 0.2F);
    }

    private void renderTool(ItemStack stack, net.minecraft.core.Direction facing, PoseStack poseStack, MultiBufferSource bufferSource, int combinedLight, int combinedOverlay, float offset) {
        if (stack.isEmpty()) return;

        poseStack.pushPose();
        // Центрируем на блоке и приподнимаем на высоту щита
        poseStack.translate(0.5, 1.4, 0.5);

        // Поворот по направлению блока
        float angle = switch (facing) {
            case EAST -> 90; case SOUTH -> 180; case WEST -> 270; default -> 0;
        };
        poseStack.mulPose(Axis.YP.rotationDegrees(angle));

        // ИСПРАВЛЕНО: Изменили -0.42 на -0.44F, чтобы выдвинуть предмет из глубины щита на пару пикселей вперёд
        poseStack.translate(offset, 0, -0.37F);

        // Масштаб и небольшой наклон, чтобы инструмент красиво висел по диагонали
        poseStack.scale(0.5F, 0.5F, 0.5F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(45));

        this.itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, combinedLight, combinedOverlay, poseStack, bufferSource, null, 0);
        poseStack.popPose();
    }
}