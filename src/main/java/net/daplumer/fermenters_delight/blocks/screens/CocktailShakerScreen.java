package net.daplumer.fermenters_delight.blocks.screens;

import net.daplumer.fermenters_delight.FermentersDelight;
import net.daplumer.fermenters_delight.recipe.display.CocktailRecipeBookWidget;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.ScreenPos;
import net.minecraft.client.gui.screen.ingame.RecipeBookScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class CocktailShakerScreen extends RecipeBookScreen<CocktailShakerScreenHandler> {
    public static final Identifier TEXTURE = FermentersDelight.id("textures/gui/container/cocktail_shaker.png");
    public CocktailShakerScreen(CocktailShakerScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, new CocktailRecipeBookWidget(handler), inventory, title);
        backgroundHeight = 198;
        playerInventoryTitleY += 32;
    }

    @Override
    protected ScreenPos getRecipeBookButtonPos() {
        return new ScreenPos(x + 100, y + 9);
    }

    @Override
    protected void drawBackground(DrawContext context, float deltaTicks, int mouseX, int mouseY) {
        context.drawTexture(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0,0,backgroundWidth, backgroundHeight, 256, 256);
    }
}
