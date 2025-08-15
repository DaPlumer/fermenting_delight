package net.daplumer.brewers_delight.mixin;

import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.IngredientPlacement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;

@Mixin(IngredientPlacement.class)
public interface IngredientPlacementInvoker {
	@Invoker("<init>")
	static IngredientPlacement constructor (List<Ingredient> ingredients, IntList placementSlots){
		throw new AssertionError();
	}
}