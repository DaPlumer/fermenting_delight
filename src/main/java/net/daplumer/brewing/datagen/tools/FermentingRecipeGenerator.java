package net.daplumer.brewing.datagen.tools;

import net.daplumer.brewing.alcohol.AlcoholDynamicRegistry;
import net.daplumer.brewing.alcohol.AlcoholicDrink;
import net.daplumer.brewing.alcohol.AlcoholicDrinkData;
import net.daplumer.brewing.alcohol.AlcoholicDrinkIngredient;
import net.daplumer.brewing.recipe.custom.FermentationRecipe;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementRequirements;
import net.minecraft.advancement.AdvancementRewards;
import net.minecraft.advancement.criterion.RecipeUnlockedCriterion;
import net.minecraft.data.recipe.RecipeExporter;
import net.minecraft.data.recipe.RecipeGenerator;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.Recipe;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

import java.util.Arrays;
import java.util.List;

public abstract class FermentingRecipeGenerator extends RecipeGenerator {
	protected final RegistryWrapper.Impl<AlcoholicDrinkData> DRINKS;
	protected FermentingRecipeGenerator(RegistryWrapper.WrapperLookup registries, RecipeExporter exporter) {
		super(registries, exporter);
		DRINKS = registries.getOrThrow(AlcoholDynamicRegistry.REGISTRY_KEY);
	}
	protected void offer(FermentationRecipe recipe, Identifier id){
		RegistryKey<Recipe<?>> recipeKey = RegistryKey.of(RegistryKeys.RECIPE, id.withSuffixedPath("_fermenting"));
		Advancement.Builder builder = exporter.getAdvancementBuilder()
				.criterion("has_the_recipe", RecipeUnlockedCriterion.create(recipeKey))
				.rewards(AdvancementRewards.Builder.recipe(recipeKey))
				.criteriaMerger(AdvancementRequirements.CriterionMerger.OR);

		exporter.accept(recipeKey,recipe,builder.build(recipeKey.getValue().withPrefixedPath("recipes/fermenting/")));
	}
	protected void offer(FermentationRecipe recipe){
		offer(recipe, (recipe.craft(null, null).getOrDefault(AlcoholicDrink.CONSUME_DATA,AlcoholicDrinkData.DEFAULT).id()));
	}
	protected Ingredient drinkIngredient(Identifier... drinks){
		return new AlcoholicDrinkIngredient(RegistryEntryList.of(Arrays.stream(drinks).map((id -> DRINKS.getOrThrow(RegistryKey.of(AlcoholDynamicRegistry.REGISTRY_KEY, id)))).toList())).toVanilla();
	}
	protected Ingredient ingredientOfEntry(RegistryEntry<AlcoholicDrinkData> entry){
		return new AlcoholicDrinkIngredient(RegistryEntryList.of(List.of(entry))).toVanilla();
	}
	protected Ingredient tagDrinkIngredient(TagKey<AlcoholicDrinkData> key){
		return new AlcoholicDrinkIngredient(DRINKS.getOrThrow(key)).toVanilla();
	}
	protected ItemStack getDrink(Identifier id){
		return AlcoholicDrink.ofData(DRINKS.getOrThrow(RegistryKey.of(AlcoholDynamicRegistry.REGISTRY_KEY, id)).value());
	}




}
