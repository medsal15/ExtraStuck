package com.medsal15.client.screen.modus;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nonnull;

import com.medsal15.data.ESLangProvider;
import com.medsal15.modus.CraftingModus;
import com.medsal15.modus.CraftingModus.CraftingModusRecipe;
import com.medsal15.network.ESPackets.CraftingModusRecipeMenuOpen;
import com.mraof.minestuck.client.gui.captchalouge.SylladexScreen;
import com.mraof.minestuck.inventory.captchalogue.Modus;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.neoforged.neoforge.client.gui.widget.ExtendedButton;
import net.neoforged.neoforge.network.PacketDistributor;

public class CraftingModusScreen extends BaseModusScreen {
    private final CraftingModus modus;

    protected Button addRecipeButton;

    public CraftingModusScreen(int windowId, Inventory inventory, Modus modus) {
        super(windowId, inventory, modus);
        this.modus = (CraftingModus) modus;
        textureIndex = 11;
    }

    @SuppressWarnings("null")
    @Override
    public void init() {
        super.init();

        addRecipeButton = new ExtendedButton(xOffset + BUTTON_X_OFFSET,
                yOffset + BUTTON_Y_OFFSET + BUTTON_HEIGHT * 2 + 6,
                BUTTON_WIDTH, BUTTON_HEIGHT, Component.translatable(ESLangProvider.CRAFTING_MODUS_ADD_RECIPE),
                button -> {
                    minecraft.player.connection
                            .send(new ServerboundContainerClosePacket(minecraft.player.containerMenu.containerId));
                    PacketDistributor.sendToServer(CraftingModusRecipeMenuOpen.INSTANCE, new CustomPacketPayload[0]);
                });
        addRenderableWidget(addRecipeButton);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        addRecipeButton.active = modus.remainingCards() >= 2;

        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void updateContent() {
        if (super.checkAndReopen())
            return;
        NonNullList<CraftingModusRecipe> recipes = modus.getRecipes();
        this.maxWidth = Math.max(mapWidth, 10 + (recipes.size() * CARD_WIDTH * 5 + (recipes.size() - 1) * 5));
        this.maxHeight = mapHeight;

        cards.clear();
        int start = Math.max(5, (mapWidth - (recipes.size() * CARD_WIDTH * 5 + (recipes.size() - 1) * 5)) / 2);
        int x = 2;
        for (int i = 0; i < recipes.size(); i++) {
            final CraftingModusRecipe recipe = recipes.get(i);
            int y = (mapHeight - CARD_HEIGHT) / 3;
            cards.addAll(getRecipeCards(recipe, i, start + x * CARD_WIDTH + 5, y));
            x += recipe.ingredients.width() + 2;
        }

        if (modus.remainingCards() > 0) {
            cards.add(new ModusSizeCard(this, modus.remainingCards(), 10, 10));
        }
    }

    @Override
    public void updatePosition() {
        updateContent();
    }

    protected List<GuiCard> getRecipeCards(CraftingModusRecipe recipe, int index, int x, int y) {
        List<GuiCard> cards = new ArrayList<>();

        CraftingInput ingredients = recipe.ingredients;
        final int width = ingredients.width(), height = ingredients.height();
        for (int row = 0; row < width; row++)
            for (int col = 0; col < height; col++) {
                int xPos = x + row * CARD_WIDTH;
                int yPos = y + col * CARD_HEIGHT + CARD_HEIGHT / 2 * (3 - height);
                CraftingCardTexture i = CraftingCardTexture.getTexture(row, col, width, height);
                ItemStack item = ItemStack.EMPTY;
                if (row < width && col < height)
                    item = ingredients.getItem(row, col);
                cards.add(new CraftingCard(item, this, index, xPos, yPos, i));
            }

        cards.add(new GuiCard(recipe.result, this, index, x + width * CARD_WIDTH, y + CARD_HEIGHT));

        return cards;
    }

    @Override
    public int getCardTextureX(@Nonnull GuiCard card) {
        if (card instanceof CraftingCard craftingCard) {
            return craftingCard.position.x * CARD_WIDTH;
        }
        if (card instanceof ModusSizeCard) {
            return 3 * CARD_WIDTH;
        }
        return super.getCardTextureX(card);
    }

    @Override
    public int getCardTextureY(@Nonnull GuiCard card) {
        if (card instanceof CraftingCard craftingCard) {
            return craftingCard.position.y * CARD_HEIGHT;
        }
        if (card instanceof ModusSizeCard) {
            return 1 * CARD_HEIGHT;
        }
        return super.getCardTextureY(card);
    }

    public static enum CraftingCardTexture {
        // 3x3 grid
        TOP_LEFT(0, 1),
        TOP_MIDDLE(1, 1),
        TOP_RIGHT(2, 1),
        CENTER_LEFT(0, 2),
        CENTER_MIDDLE(1, 2),
        CENTER_RIGHT(2, 2),
        BOTTOM_LEFT(0, 3),
        BOTTOM_MIDDLE(1, 3),
        BOTTOM_RIGHT(2, 3),
        // Single
        SINGLE(3, 1),
        // Row
        LEFT(3, 2),
        MIDDLE(4, 2),
        RIGHT(5, 2),
        // Column
        TOP(6, 1),
        CENTER(6, 2),
        BOTTOM(6, 3);

        public final int x, y;

        private CraftingCardTexture(int x, int y) {
            this.x = x;
            this.y = y;
        }

        public static CraftingCardTexture getTexture(int row, int col, int width, int height) {
            if (width == 1 && height == 1)
                return SINGLE;
            if (width == 1) {
                if (col == 0)
                    return TOP;
                if (col == height - 1)
                    return BOTTOM;
                return CENTER;
            }
            if (height == 1) {
                if (row == 0)
                    return LEFT;
                if (row == width - 1)
                    return RIGHT;
                return MIDDLE;
            }
            if (row == 0) {
                if (col == 0)
                    return TOP_LEFT;
                if (col == height - 1)
                    return BOTTOM_LEFT;
                return CENTER_LEFT;
            }
            if (row == width - 1) {
                if (col == 0)
                    return TOP_RIGHT;
                if (col == height - 1)
                    return BOTTOM_RIGHT;
                return CENTER_RIGHT;
            }
            if (col == 0)
                return TOP_MIDDLE;
            if (col == height - 1)
                return BOTTOM_MIDDLE;

            return CENTER_MIDDLE;
        }
    }

    public class CraftingCard extends GuiCard {
        /** 0-8 for crafting grid */
        private final CraftingCardTexture position;

        public CraftingCard(ItemStack item, SylladexScreen gui, int index, int x, int y, CraftingCardTexture position) {
            super(item, gui, index, x, y);

            this.position = position;
        }
    }
}
