package com.neccl.tfc_furniture.event;

import com.neccl.tfc_furniture.TfcFurniture;
import net.dries007.tfc.common.component.TFCComponents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = TfcFurniture.MOD_ID)
public class Events {

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getTarget() instanceof ItemFrame frame && frame.isInvisible()) {
            Player player = event.getEntity();
            ItemStack foodOnTable = frame.getItem();

            boolean isFood = foodOnTable.has(TFCComponents.FOOD) || foodOnTable.has(net.minecraft.core.component.DataComponents.FOOD);

            if (isFood && !foodOnTable.isEmpty()) {

                // Получаем ID ресурса через правильный ванильный реестр
                ResourceLocation itemKey = BuiltInRegistries.ITEM.getKey(foodOnTable.getItem());
                String itemRegistryName = itemKey.toString();

                // Проверка банок (Варенье, пасты и т.д.) по тегу из TFC
                TagKey<Item> jarTag = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("tfc", "foods/jars"));

                if (foodOnTable.is(jarTag)) {
                    if (player.isShiftKeyDown()) {
                        if (!player.getInventory().add(foodOnTable.copy())) {
                            player.drop(foodOnTable.copy(), false);
                        }
                        event.getLevel().playSound(null, frame.getX(), frame.getY(), frame.getZ(),
                                net.minecraft.sounds.SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.5F, 1.9F);
                        frame.discard();
                    } else {
                        event.setCanceled(true);
                        event.setCancellationResult(InteractionResult.SUCCESS);
                    }
                    return;
                }

                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);

                if (!event.getLevel().isClientSide) {
                    // СЛУЧАЙ 1: Игрок жмет Shift + ПКМ -> Забирает еду
                    if (player.isShiftKeyDown()) {
                        if (!player.getInventory().add(foodOnTable.copy())) {
                            player.drop(foodOnTable.copy(), false);
                        }
                        event.getLevel().playSound(null, frame.getX(), frame.getY(), frame.getZ(),
                                net.minecraft.sounds.SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.5F, 1.9F);
                        frame.discard();
                        return;
                    }

                    // СЛУЧАЙ 2: Обычный ПКМ -> Игрок ест со стола
                    if (player.canEat(false)) {
                        event.getLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                                player.getEatingSound(foodOnTable), SoundSource.PLAYERS, 1.0F, 1.0F);

                        int foodBefore = player.getFoodData().getFoodLevel();
                        float satBefore = player.getFoodData().getSaturationLevel();

                        // ИСПРАВЛЕННАЯ ЛОГИКА ОПРЕДЕЛЕНИЯ МИСКИ
                        boolean isSoup = itemRegistryName.contains("soup") || itemRegistryName.contains("stew");
                        String componentsStr = foodOnTable.getComponents().toString();
                        boolean isCeramic = itemRegistryName.contains("ceramic") || componentsStr.contains("tfc:ceramic/bowl");

                        // Нативное поедание
                        foodOnTable.getItem().finishUsingItem(foodOnTable.copy(), event.getLevel(), player);

                        int foodAfter = player.getFoodData().getFoodLevel();
                        float satAfter = player.getFoodData().getSaturationLevel();

                        int gainedFood = foodAfter - foodBefore;
                        float gainedSat = satAfter - satBefore;

                        int bonusFood = gainedFood > 0 ? Math.max(1, (int)(gainedFood * 0.25f)) : 0;
                        if (gainedSat > 0) {
                            float modifier = (gainedSat * 0.25f) / 2.0F;
                            player.getFoodData().eat(1, modifier);
                        }
                        player.getFoodData().setFoodLevel(Math.min(20, foodAfter + bonusFood));

                        // ВЫДАЧА ПРАВИЛЬНОЙ ПОСУДЫ
                        if (!player.getAbilities().instabuild && isSoup) {
                            ItemStack containerStack;

                            if (isCeramic) {
                                Item ceramicBowl = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("tfc", "ceramic/bowl"));
                                containerStack = new ItemStack(ceramicBowl != null ? ceramicBowl : net.minecraft.world.item.Items.BOWL);
                            } else {
                                containerStack = new ItemStack(net.minecraft.world.item.Items.BOWL);
                            }

                            if (!player.getInventory().add(containerStack)) {
                                player.drop(containerStack, false);
                            }
                        }

                        frame.discard();
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onEntityAttack(AttackEntityEvent event) {
        if (event.getTarget() instanceof ItemFrame frame && frame.isInvisible()) {
            ItemStack foodOnTable = frame.getItem();
            boolean isFood = foodOnTable.has(TFCComponents.FOOD) || foodOnTable.has(net.minecraft.core.component.DataComponents.FOOD);

            if (isFood && !foodOnTable.isEmpty()) {
                event.setCanceled(true); // Отменяем стандартный слом рамки

                if (!event.getEntity().level().isClientSide) {
                    // Проигрываем звук "пьтюм" при выбивании еды на пол
                    event.getEntity().level().playSound(
                            null,
                            frame.getX(), frame.getY(), frame.getZ(),
                            net.minecraft.sounds.SoundEvents.ITEM_PICKUP,
                            SoundSource.PLAYERS,
                            0.7F,
                            1.4F
                    );

                    // Дропаем еду прямо над столом
                    frame.spawnAtLocation(foodOnTable.copy(), 0.1F);
                    // Уничтожаем невидимую рамку
                    frame.discard();
                }
            }
        }
    }
}