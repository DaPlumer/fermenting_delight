package net.daplumer.brewers_delight.blocks.screens;

import net.daplumer.brewers_delight.BrewersDelight;
import net.daplumer.brewers_delight.recipe.display.CocktailRecipeBookWidget;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.ScreenPos;
import net.minecraft.client.gui.screen.ingame.RecipeBookScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class CocktailShakerScreen extends RecipeBookScreen<CocktailShakerScreenHandler> {
    public static final Identifier TEXTURE = Identifier.of(BrewersDelight.MOD_ID, "textures/gui/container/cocktail_shaker.png");
    public CocktailShakerScreen(CocktailShakerScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, new CocktailRecipeBookWidget(handler), inventory, title);
        backgroundHeight = 215;
        titleX = 63;
        titleY = 26;
        playerInventoryTitleX = 73;
        playerInventoryTitleY = 124;
    }

    @Override
    protected ScreenPos getRecipeBookButtonPos() {
        return new ScreenPos(x + 8, y + 9);
    }

    @Override
    protected void drawBackground(DrawContext context, float deltaTicks, int mouseX, int mouseY) {
        context.drawTexture(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0,0,backgroundWidth, backgroundHeight, 256, 256);
    }
}
