package net.daplumer.brewing.datagen.tools;

import net.daplumer.brewing.alcohol.AlcoholDynamicRegistry;
import net.daplumer.brewing.alcohol.AlcoholicDrink;
import net.daplumer.brewing.alcohol.AlcoholicDrinkData;
import net.daplumer.brewing.alcohol.AlcoholicDrinkIngredient;
import net.daplumer.brewing.recipe.custom.FermentationRecipe;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementRequirements;
import net.minecraft.advancement.AdvancementRewards;
import net.minecraft.advancement.criterion.RecipeUnlockedCriterion;
import net.minecraft.data.recipe.RecipeExporter;
import net.minecraft.data.recipe.RecipeGenerator;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.Recipe;
import net.minecraft.registry.*;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

import java.util.Arrays;
import java.util.List;

import static net.daplumer.brewing.datagen.tools.AlcoholicDrinkDataProvider.hard;

public abstract class FermentingRecipeGenerator extends RecipeGenerator {
	protected final AlcoholicDrinkCollection collection;
	protected final RegistryWrapper.Impl<AlcoholicDrinkData> drinks;
	protected FermentingRecipeGenerator(RegistryWrapper.WrapperLookup registries, RecipeExporter exporter, AlcoholicDrinkCollection collection) {
		super(registries, exporter);
		this.collection = collection;
		this.drinks = registries.getOrThrow(AlcoholDynamicRegistry.REGISTRY_KEY);
	}
	protected void offer(FermentationRecipe recipe, Identifier id){
		RegistryKey<Recipe<?>> recipeKey = RegistryKey.of(RegistryKeys.RECIPE, id.withSuffixedPath("_fermenting"));
		exporter.accept(recipeKey,recipe,null);
	}
	protected void offer(FermentationRecipe recipe){
		offer(recipe, (recipe.craft(null, null).getOrDefault(AlcoholicDrink.CONSUME_DATA,AlcoholicDrinkData.DEFAULT).id()));
	}
	protected Ingredient drinkIngredient(Identifier... drinks){
		return new AlcoholicDrinkIngredient(RegistryEntryList.of(Arrays.stream(drinks).map(collection::getDrinkEntry).toList())).toVanilla();
	}
	protected Ingredient ingredientOfEntry(RegistryEntry<AlcoholicDrinkData> entry){
		return new AlcoholicDrinkIngredient(RegistryEntryList.of(List.of(entry))).toVanilla();
	}
	protected Ingredient ofDrink(Identifier id){
		return ingredientOfEntry(collection.getDrinkEntry(id));
	}
	protected Ingredient tagDrinkIngredient(TagKey<AlcoholicDrinkData> tag){
		return new AlcoholicDrinkIngredient(drinks.getOrThrow(tag)).toVanilla();
	}
	protected Ingredient tagItemIngredient(TagKey<Item> tag){
		return Ingredient.ofTag(((SimpleDefaultedRegistry<Item>)Registries.ITEM).createMutableRegistryLookup().getOrThrow(tag));//the mutable lookup can create empty tags
	}
	protected ItemStack getDrink(Identifier id){
		return AlcoholicDrink.ofData(collection.getDrink(id));
	}
	protected void offerAlcoholTransformation(String group, Identifier ingredientId, Identifier resultId){
		offer(new FermentationRecipe(group, ofDrink(ingredientId), getDrink(resultId)));
	}
	protected void offerCider(Identifier cider){
		offerAlcoholTransformation("cider", cider, hard(cider));
	}
	/**
	 *
	 */
	protected void offerWine(Identifier wineId, String fruitName){
		offer(new FermentationRecipe("wine", tagItemIngredient( TagKey.of(RegistryKeys.ITEM,Identifier.of("c:drinks/"+fruitName+"_juice"))), getDrink(wineId)));
	}




}
