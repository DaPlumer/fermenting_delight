package net.daplumer.fermenters_delight.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.daplumer.fermenters_delight.recipe.ModRecipePropertySets;
import net.daplumer.fermenters_delight.recipe.custom.CocktailRecipe;
import net.daplumer.fermenters_delight.recipe.custom.DistillerRecipe;
import net.daplumer.fermenters_delight.recipe.custom.FermentationRecipe;
import net.fabricmc.fabric.api.recipe.v1.ingredient.DefaultCustomIngredients;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.RecipePropertySet;
import net.minecraft.recipe.ServerRecipeManager;
import net.minecraft.registry.RegistryKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Mixin(ServerRecipeManager.class)
public abstract class ServerRecipeManagerMixin {
	@ModifyExpressionValue(method = "initialize", at = @At(value = "INVOKE", target = "Ljava/util/Map;entrySet()Ljava/util/Set;"))
	Set<Map.Entry<RegistryKey<RecipePropertySet>, ServerRecipeManager.SoleIngredientGetter>> aVoid(Set<Map.Entry<RegistryKey<RecipePropertySet>, ServerRecipeManager.SoleIngredientGetter>> original){
		Set<Map.Entry<RegistryKey<RecipePropertySet>, ServerRecipeManager.SoleIngredientGetter>> set = new HashSet<>(original);
		set.add(Map.entry(ModRecipePropertySets.KEG_INGREDIENTS, ((Recipe<?> recipe) -> recipe instanceof FermentationRecipe fermentationRecipe? Optional.of(fermentationRecipe.ingredient()):Optional.empty())));
		set.add(Map.entry(ModRecipePropertySets.DISTILLING, ((Recipe<?> recipe) -> recipe instanceof DistillerRecipe distillerRecipe? Optional.of(distillerRecipe.ingredient()):Optional.empty())));
		set.add(Map.entry(ModRecipePropertySets.COCKTAIL_SHAKER_TOPPINGS, ((Recipe<?> recipe) -> recipe instanceof CocktailRecipe cocktailRecipe? Optional.of(DefaultCustomIngredients.any(cocktailRecipe.toppings().toArray(Ingredient[]::new))):Optional.empty())));
		return set;
	}
}
