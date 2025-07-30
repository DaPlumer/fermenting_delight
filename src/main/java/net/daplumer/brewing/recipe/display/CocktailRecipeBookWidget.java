package net.daplumer.brewing.recipe.display;

import net.daplumer.brewing.Brewing;
import net.daplumer.brewing.blocks.screens.CocktailShakerScreenHandler;
import net.daplumer.brewing.mixin.GhostRecipeInvoker;
import net.daplumer.brewing.recipe.RecipeCategories;
import net.minecraft.client.gui.screen.recipebook.GhostRecipe;
import net.minecraft.client.gui.screen.recipebook.RecipeBookWidget;
import net.minecraft.item.Items;
import net.minecraft.recipe.display.RecipeDisplay;
import net.minecraft.screen.slot.Slot;
import net.minecraft.util.Identifier;
import net.minecraft.util.context.ContextParameterMap;

import java.util.List;

public class CocktailRecipeBookWidget extends CustomWidget<CocktailShakerScreenHandler> {
    private static final List<RecipeBookWidget.Tab> TABS = List.of(
            new RecipeBookWidget.Tab(Brewing.COCKTAIL_SHAKER.asItem(), RecipeCategories.COCKTAILS)
    );

    public CocktailRecipeBookWidget(CocktailShakerScreenHandler craftingScreenHandler) {
        super(craftingScreenHandler, TABS,Identifier.of(
                Brewing.MOD_ID, "recipe_book/cocktail_shaker_recipe_widget"
        ));
    }
    @Override
    protected boolean isValid(Slot slot) {
        return craftingScreenHandler.getOutputSlot() == slot || craftingScreenHandler.getInputSlots().contains(slot);
    }

    @Override
    protected void showGhostRecipe(GhostRecipe ghostRecipe, RecipeDisplay display, ContextParameterMap context) {
        GhostRecipeInvoker ghostRecipeInvoker = (GhostRecipeInvoker) ghostRecipe;
        ghostRecipeInvoker.addResultsInvoker(this.craftingScreenHandler.getOutputSlot(), context, display.result());
        if (display instanceof CocktailRecipeDisplay recipeDisplay) {
            List<Slot> list2 = this.craftingScreenHandler.getInputSlots().subList(0, 2);
            int i = Math.min(recipeDisplay.toppings().size(), list2.size());

            for (int j = 0; j < i; j++) {
                ghostRecipeInvoker.addInputsInvoker(list2.get(j), context, recipeDisplay.toppings().get(j));
            }
            list2 = this.craftingScreenHandler.getInputSlots().subList(2, 8);
            i = Math.min(recipeDisplay.drinks().size(), list2.size());

            for (int j = 0; j < i; j++) {
                ghostRecipeInvoker.addInputsInvoker(list2.get(j), context, recipeDisplay.drinks().get(j));
            }
        }
    }
}
