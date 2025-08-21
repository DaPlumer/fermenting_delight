package net.daplumer.brewers_delight.utils;

import net.daplumer.brewers_delight.recipe.clone.RecipeFinderClone;
import net.minecraft.recipe.display.RecipeDisplay;

import java.util.function.Predicate;

public interface RecipePopulatable {
	void populateRecipes(RecipeFinderClone finder, Predicate<RecipeDisplay> displayPredicate);
}
