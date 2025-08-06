package net.daplumer.brewing.recipe.custom;

import net.minecraft.item.ItemStack;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.RecipeFinder;
import net.minecraft.recipe.input.RecipeInput;

import java.util.List;

public record CiderRecipeInput(List<ItemStack> press_stacks, RecipeFinder finder) implements RecipeInput {
	@Override
	public ItemStack getStackInSlot(int slot) {
		if(press_stacks.size() <= slot) return ItemStack.EMPTY;
		return press_stacks.get(slot);
	}

	@Override
	public int size() {
		return 6;
	}
	public static CiderRecipeInput of(List<ItemStack> stacks){
		RecipeFinder finder = new RecipeFinder();
		stacks.forEach(finder::addInput);
		return new CiderRecipeInput(stacks, finder);
	}
}
