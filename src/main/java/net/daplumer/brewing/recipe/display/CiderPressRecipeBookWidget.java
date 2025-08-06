package net.daplumer.brewing.recipe.display;

import net.daplumer.brewing.Brewing;
import net.daplumer.brewing.blocks.screens.CiderPressScreenHandler;
import net.daplumer.brewing.blocks.screens.CocktailShakerScreenHandler;
import net.daplumer.brewing.mixin.GhostRecipeInvoker;
import net.daplumer.brewing.recipe.RecipeCategories;
import net.minecraft.client.gui.screen.recipebook.GhostRecipe;
import net.minecraft.client.gui.screen.recipebook.RecipeBookWidget;
import net.minecraft.recipe.display.RecipeDisplay;
import net.minecraft.screen.slot.Slot;
import net.minecraft.util.Identifier;
import net.minecraft.util.context.ContextParameterMap;

import java.util.List;

public class CiderPressRecipeBookWidget extends CustomWidget<CiderPressScreenHandler>{
	private static final List<Tab> TABS = List.of(
			new RecipeBookWidget.Tab(Brewing.CIDER_PRESS.asItem(), RecipeCategories.CIDER_PRESSING)
	);
	@Override
	protected boolean isValid(Slot slot) {
		return false;
	}
	public CiderPressRecipeBookWidget(CiderPressScreenHandler craftingScreenHandler) {
		super(craftingScreenHandler, TABS, Identifier.of(
				Brewing.MOD_ID, "recipe_book/cocktail_shaker_recipe_widget"
		));
	}

	@Override
	protected void showGhostRecipe(GhostRecipe ghostRecipe, RecipeDisplay display, ContextParameterMap context) {
		GhostRecipeInvoker ghostRecipeInvoker = (GhostRecipeInvoker) ghostRecipe;
		ghostRecipeInvoker.addResultsInvoker(this.craftingScreenHandler.getOutputSlot(), context, display.result());
		if (display instanceof CiderPressRecipeDisplay recipeDisplay) {
			ghostRecipeInvoker.addResultsInvoker(craftingScreenHandler.getSlot(1),context,recipeDisplay.ghostItem());

			List<Slot> list = craftingScreenHandler.getInputSlots();
			int i = list.size();
			for (int j = 0; j < i; j++){
				ghostRecipeInvoker.addInputsInvoker(list.get(i),context,recipeDisplay.getInputs().get(j));
			};
		}

	}
}
