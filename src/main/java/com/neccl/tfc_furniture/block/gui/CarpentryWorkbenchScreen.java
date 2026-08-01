package com.neccl.tfc_furniture.block.gui;

import com.neccl.tfc_furniture.block.entity.CarpentryWorkbenchBlockEntity;
import com.neccl.tfc_furniture.network.SelectRecipePayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items; // Для теста, потом заменишь на свои предметы
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

import com.neccl.tfc_furniture.recipe.CarpentryRecipe;
import com.neccl.tfc_furniture.registry.Recipes;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockState;


public class CarpentryWorkbenchScreen extends AbstractContainerScreen<CarpentryWorkbenchGui> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("tfc_furniture", "textures/gui/container/carpentry_workbench.png");

    // Состояние меню: true - выбор чертежей, false - обычный верстак
    private boolean isSelectingRecipe = false;
    private boolean isCraftingStarted = false; // На будущее: блокировка при начале крафта
    private Button scrollButton;

    // Переменная, которая хранит выбранный игроком предмет (EMPTY по умолчанию)
    private ItemStack selectedRecipe = ItemStack.EMPTY;

    // Список для автоматических кнопок мебели
    private final List<Button> recipeButtons = new ArrayList<>();

    // Динамический список доступных крафтов
    private final List<ItemStack> availableCrafts = new ArrayList<>();



    public CarpentryWorkbenchScreen(CarpentryWorkbenchGui menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;

        // 1. Наша главная кнопка-свиток по твоим точным координатам (151, 19)
        int realButtonX = this.leftPos + 151;
        int realButtonY = this.topPos + 19;

        this.scrollButton = Button.builder(Component.empty(), button -> {
                    if (this.isCraftingStarted) return; // Если крафт начат — кнопка заблокирована

                    // Клик по свитку открывает меню чертежей
                    this.isSelectingRecipe = true;
                    this.updateInterfaceState();
                })
                .bounds(realButtonX, realButtonY, 18, 18)
                .build();

        this.scrollButton.setAlpha(0.0F); // Делаем невидимым ванильный серый бокс
        this.addRenderableWidget(this.scrollButton);


        // ИСПРАВЛЕНО: При открытии экрана подгружаем рецепт, который уже сохранен на сервере в Block Entity
        if (this.menu.getBlockEntity() instanceof CarpentryWorkbenchBlockEntity workbench) {
            this.selectedRecipe = workbench.getSelectedRecipe();
        }

        // 2. Генерируем динамическую сетку кнопок для мебели
        this.rebuildRecipeButtons();

    }


    // МЕТОД СБОРКИ СЕТКИ (Уплотненный вариант)
    private void rebuildRecipeButtons() {
        for (Button btn : this.recipeButtons) {
            this.removeWidget(btn);
        }
        this.recipeButtons.clear();

        this.availableCrafts.clear();

        if (this.menu.getBlockEntity() instanceof CarpentryWorkbenchBlockEntity workbench && Minecraft.getInstance().level != null) {
            BlockState state = workbench.getBlockState();
            ResourceLocation blockLoc = BuiltInRegistries.BLOCK.getKey(state.getBlock());
            String woodType = blockLoc.getPath().replace("_carpentry_bench", "");

            List<RecipeHolder<CarpentryRecipe>> recipes = Minecraft.getInstance().level.getRecipeManager()
                .getAllRecipesFor(Recipes.CARPENTRY_TYPE.get());

            for (RecipeHolder<CarpentryRecipe> recipeHolder : recipes) {
                ResourceLocation resultBase = recipeHolder.value().getResultResource();
                ResourceLocation actualResult = ResourceLocation.fromNamespaceAndPath(resultBase.getNamespace(), woodType + "_" + resultBase.getPath());
                Item item = BuiltInRegistries.ITEM.get(actualResult);
                if (item != net.minecraft.world.item.Items.AIR) {
                    this.availableCrafts.add(new ItemStack(item));
                }
            }
        }

        int startX = 12;     // Отступ слева внутри окна чертежей
        int startY = 18;     // Отступ сверху
        int columns = 7;     // Теперь влезает 7 кнопок в ряд вместо 6!
        int buttonSize = 20; // Шаг уменьшен с 22 до 20 пикселей (кнопки стоят ближе)

        for (int i = 0; i < this.availableCrafts.size(); i++) {
            ItemStack item = this.availableCrafts.get(i);

            int row = i / columns;
            int col = i % columns;

            int xPos = this.leftPos + startX + (col * buttonSize);
            int yPos = this.topPos + startY + (row * buttonSize);

            Button itemButton = Button.builder(Component.empty(), button -> {
                        // КЛИК ПО МЕБЕЛИ: Сохраняем выбранный предмет локально
                        this.selectedRecipe = item.copy();

                        // ИСПРАВЛЕНО: Отправляем сетевой пакет, чтобы сервер тоже запомнил выбор!
                        PacketDistributor.sendToServer(new SelectRecipePayload(item));

                        this.isSelectingRecipe = false;
                        this.updateInterfaceState();
                    })
                    .bounds(xPos, yPos, 18, 18) // Сама кликабельная рамка остается 18х18
                    .build();

            itemButton.setAlpha(0.0F);
            itemButton.visible = false;

            this.recipeButtons.add(itemButton);
            this.addRenderableWidget(itemButton);
        }
    }


    // Переключает видимость кнопок в зависимости от режима
    private void updateInterfaceState() {
        for (Button btn : this.recipeButtons) {
            btn.visible = this.isSelectingRecipe;
        }
        this.scrollButton.visible = !this.isSelectingRecipe;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        this.renderTooltip(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;

        if (this.isSelectingRecipe) {
            // Рисуем плашку выбора чертежей
            guiGraphics.blit(TEXTURE, x, y, 0, 166, 176, 80);
            guiGraphics.blit(TEXTURE, x, y + 80, 0, 80, this.imageWidth, 86);

            // ОТРИСОВКА ИКОНОК С УМЕНЬШЕННЫМ МАСШТАБОМ
            for (int i = 0; i < recipeButtons.size(); i++) {
                Button btn = recipeButtons.get(i);
                ItemStack item = this.availableCrafts.get(i);

                // Рисуем подложку-рамку (она стандартного размера 18х18)
                guiGraphics.blit(TEXTURE, btn.getX(), btn.getY(), 176, 0, 18, 18);

                guiGraphics.pose().pushPose(); // Запоминаем старую позицию камеры
                guiGraphics.pose().translate(btn.getX() + 9, btn.getY() + 9, 0); // Сдвигаем к центру кнопки
                guiGraphics.pose().scale(0.9F, 0.9F, 1.0F); // Твой масштаб 90%
                guiGraphics.pose().translate(-8, -8, 0);

                guiGraphics.renderFakeItem(item, 0, 0); // Рендерим уменьшенный предмет
                guiGraphics.pose().popPose(); // Восстанавливаем камеру обратно
            }

        } else {
            // Обычный режим верстака
            guiGraphics.blit(TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight);
            int btnX = x + 151;
            int btnY = y + 19;

            // Если крафт начат — рисуем ТЁМНУЮ кнопку из (176, 18), иначе СВЕТЛУЮ из (176, 0)
            if (this.isCraftingStarted) {
                guiGraphics.blit(TEXTURE, btnX, btnY, 176, 18, 18, 18);
            } else {
                guiGraphics.blit(TEXTURE, btnX, btnY, 176, 0, 18, 18);
            }

            // ОТРИСОВКА ИКОНКИ ВНУТРИ КНОПКИ
            if (this.selectedRecipe.isEmpty()) {
                // Если рецепт не выбран — рисуем стандартный свиток (195, 1)
                guiGraphics.blit(TEXTURE, btnX + 2, btnY + 2, 195, 1, 14, 14);
            } else {
                // Если мебель ВЫБРАНА — рисуем её красивую уменьшенную 3D иконку вместо свитка!
                guiGraphics.pose().pushPose();
                guiGraphics.pose().translate(btnX + 9, btnY + 9, 0);
                guiGraphics.pose().scale(0.9F, 0.9F, 1.0F);
                guiGraphics.pose().translate(-8, -8, 0);

                guiGraphics.renderFakeItem(this.selectedRecipe, 0, 0);
                guiGraphics.pose().popPose();
            }
        }
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (!this.isSelectingRecipe) {
            super.renderLabels(guiGraphics, mouseX, mouseY);
        }

        // ИСПОЛЬЗУЕМ КЛЮЧИ ПЕРЕВОДА: Майнкрафт сам подставит нужный текст из json файла
        Component tipComponent;
        if (this.isSelectingRecipe) {
            tipComponent = Component.translatable("gui.tfc_furniture.carpentry_workbench.select_furniture");
        } else {
            tipComponent = Component.translatable("gui.tfc_furniture.carpentry_workbench.select_blueprint");
        }

        guiGraphics.drawString(this.font, tipComponent, 8, 57, 0x404040, false);
    }

    // БЕЗОПАСНОЕ СКРЫТИЕ СЛОТОВ (Без использования ломающегося .x или setX)
    @Override
    protected void renderSlot(GuiGraphics guiGraphics, Slot slot) {
        if (this.isSelectingRecipe && slot.index < 8) {
            return; // Не рисуем предметы верстака, когда открыты чертежи
        }
        super.renderSlot(guiGraphics, slot);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.isSelectingRecipe) {
            int yTopInvy = this.topPos + 80; // Начало инвентаря игрока по Y
            if (mouseY >= yTopInvy) {
                return super.mouseClicked(mouseX, mouseY, button);
            }
            return super.mouseClicked(mouseX, mouseY, button);
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    // Этот метод проверяет, можно ли вообще взаимодействовать со слотом в данный момент
    public boolean isSelectingRecipe() {
        return this.isSelectingRecipe;
    }
}