package net.daplumer.fermenters_delight.mixin;

import net.daplumer.fermenters_delight.recipe.clone.RecipeFinderClone;
import net.daplumer.fermenters_delight.utils.RecipePopulatable;
import net.minecraft.client.gui.screen.recipebook.RecipeResultCollection;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.NetworkRecipeId;
import net.minecraft.recipe.RecipeDisplayEntry;
import net.minecraft.recipe.RecipeMatcher;
import net.minecraft.recipe.display.RecipeDisplay;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

@Mixin(RecipeResultCollection.class)
public abstract class RecipeResultCollectionMixin implements RecipePopulatable {
	@Shadow @Final private Set<NetworkRecipeId> displayableRecipes;

	@Shadow @Final private Set<NetworkRecipeId> craftableRecipes;

	@Shadow @Final private List<RecipeDisplayEntry> entries;

	public void populateRecipes(RecipeFinderClone finder, Predicate<RecipeDisplay> displayPredicate){
		for (RecipeDisplayEntry recipeDisplayEntry : this.entries) {
			boolean bl = displayPredicate.test(recipeDisplayEntry.display());
			if (bl) {
				this.displayableRecipes.add(recipeDisplayEntry.id());
			} else {
				this.displayableRecipes.remove(recipeDisplayEntry.id());
			}

			if (bl && finder.isCraftable(recipeDisplayEntry.craftingRequirements().orElse(List.of()).stream().map(ingredient -> (RecipeMatcher.RawIngredient<ItemStack>) ingredient::test).toList(),null)) {
				this.craftableRecipes.add(recipeDisplayEntry.id());
			} else {
				this.craftableRecipes.remove(recipeDisplayEntry.id());
			}
		}

	}
}
