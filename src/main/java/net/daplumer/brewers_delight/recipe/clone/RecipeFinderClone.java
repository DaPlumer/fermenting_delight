package net.daplumer.brewers_delight.recipe.clone;

import java.util.List;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.IngredientPlacement;
import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.RecipeMatcher;
import net.minecraft.registry.entry.RegistryEntry;
import org.jetbrains.annotations.Nullable;

public class RecipeFinderClone {
	private final RecipeMatcher<ItemStack> recipeMatcher = new RecipeMatcher<>();

	public void addInputIfUsable(ItemStack item) {
		if (PlayerInventory.usableWhenFillingSlot(item)) {
			this.addInput(item);
		}
	}

	public void addInput(ItemStack item) {
		this.addInput(item, item.getMaxCount());
	}

	public void addInput(ItemStack item, int maxCount) {
		if (!item.isEmpty()) {
			int i = Math.min(maxCount, item.getCount());
			this.recipeMatcher.add(item, i);
		}
	}

	public boolean isCraftable(Recipe<?> recipe, RecipeMatcher.ItemCallback<ItemStack> itemCallback) {
		return this.isCraftable(recipe, 1, itemCallback);
	}

	public boolean isCraftable(Recipe<?> recipe, int quantity, RecipeMatcher.ItemCallback<ItemStack> itemCallback) {
		IngredientPlacement ingredientPlacement = recipe.getIngredientPlacement();
		return ingredientPlacement.hasNoPlacement() ? false : this.isCraftable(ingredientPlacement.getIngredients().stream().map(ingredient ->  (RecipeMatcher.RawIngredient<ItemStack>) ingredient::test).toList(), quantity, itemCallback);
	}

	public boolean isCraftable(
			List<RecipeMatcher.RawIngredient<ItemStack>> rawIngredients, RecipeMatcher.ItemCallback<ItemStack> itemCallback
	) {
		return this.isCraftable(rawIngredients, 1, itemCallback);
	}

	private boolean isCraftable(
			List<RecipeMatcher.RawIngredient<ItemStack>> rawIngredients,
			int quantity,
			RecipeMatcher.ItemCallback<ItemStack> itemCallback
	) {
		return this.recipeMatcher.match(rawIngredients, quantity, itemCallback);
	}

	public int countCrafts(Recipe<?> recipe, @Nullable RecipeMatcher.ItemCallback<ItemStack> itemCallback) {
		return this.countCrafts(recipe, Integer.MAX_VALUE, itemCallback);
	}

	public int countCrafts(Recipe<?> recipe, int max, @Nullable RecipeMatcher.ItemCallback<ItemStack> itemCallback) {
		return this.recipeMatcher.countCrafts(recipe.getIngredientPlacement().getIngredients().stream().map(ingredient ->  (RecipeMatcher.RawIngredient<ItemStack>) ingredient::test).toList(), max, itemCallback);
	}

	public void clear() {
		this.recipeMatcher.clear();
	}
}
