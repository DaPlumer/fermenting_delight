package net.daplumer.fermenters_delight.utils;

import net.daplumer.fermenters_delight.recipe.clone.RecipeFinderClone;
import net.minecraft.recipe.display.RecipeDisplay;

import java.util.function.Predicate;

public interface RecipePopulatable {
	void populateRecipes(RecipeFinderClone finder, Predicate<RecipeDisplay> displayPredicate);
}
