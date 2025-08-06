package net.daplumer.brewing.blocks.screens;

import net.daplumer.brewing.Brewing;
import net.daplumer.brewing.recipe.display.CiderPressRecipeBookWidget;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.ScreenPos;
import net.minecraft.client.gui.screen.ingame.RecipeBookScreen;
import net.minecraft.client.gui.screen.recipebook.RecipeBookWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class CiderPressScreen extends RecipeBookScreen<CiderPressScreenHandler> {
	public static final Identifier TEXTURE = Identifier.of(Brewing.MOD_ID, "textures/gui/cider_press.png");

	public CiderPressScreen(CiderPressScreenHandler handler, PlayerInventory inventory, Text title) {
		super(handler, new CiderPressRecipeBookWidget(handler), inventory, title);
		backgroundHeight = 175;
		titleX = 53;
		titleY = 13;
	}

	@Override
	protected ScreenPos getRecipeBookButtonPos() {
		return new ScreenPos(x + 85, y + 54);
	}

	@Override
	protected void drawBackground(DrawContext context, float deltaTicks, int mouseX, int mouseY) {
		context.drawTexture(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0,0,backgroundWidth, backgroundHeight, 256, 256);
	}
}
