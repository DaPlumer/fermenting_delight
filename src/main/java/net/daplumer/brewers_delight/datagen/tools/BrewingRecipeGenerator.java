package net.daplumer.brewers_delight.datagen.tools;

import net.daplumer.brewers_delight.alcohol.AlcoholDynamicRegistry;
import net.daplumer.brewers_delight.alcohol.AlcoholicDrink;
import net.daplumer.brewers_delight.alcohol.AlcoholicDrinkData;
import net.daplumer.brewers_delight.datagen.tools.json.DistillingRecipeJsonBuilder;
import net.daplumer.brewers_delight.mashes.Mash;
import net.daplumer.brewers_delight.mashes.MashData;
import net.daplumer.brewers_delight.mixin.TagRegistryEntryListAccessor;
import net.daplumer.brewers_delight.recipe.ModRecipeCategoriesKt;
import net.daplumer.brewers_delight.recipe.ModRecipeTypes;
import net.daplumer.brewers_delight.recipe.RecipeCategoryType;
import net.daplumer.brewers_delight.recipe.custom.DistillerRecipe;
import net.daplumer.brewers_delight.recipe.custom.FermentationRecipe;
import net.daplumer.brewers_delight.recipe.ingredient.AlcoholicDrinkIngredient;
import net.minecraft.data.recipe.RecipeExporter;
import net.minecraft.data.recipe.RecipeGenerator;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.Recipe;
import net.minecraft.registry.*;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import vectorwing.farmersdelight.common.crafting.CookingPotBookCategory;
import vectorwing.farmersdelight.data.builder.CookingPotRecipeBuilder;

import java.util.Arrays;
import java.util.List;

import static net.daplumer.brewers_delight.datagen.tools.AlcoholicDrinkDataProvider.hard;
import static net.daplumer.brewers_delight.mashes.Mashes.fermented;
import static vectorwing.farmersdelight.data.recipe.CookingRecipes.*;

public abstract class BrewingRecipeGenerator extends RecipeGenerator {
	protected final AlcoholicDrinkCollection collection;
	protected final RegistryEntryLookup<AlcoholicDrinkData> drinks = registries.getOrThrow(AlcoholDynamicRegistry.REGISTRY_KEY);
	protected final RegistryEntryLookup<Item> items = registries.getOrThrow(RegistryKeys.ITEM);

	public BrewingRecipeGenerator(RegistryWrapper.WrapperLookup registries, RecipeExporter exporter, AlcoholicDrinkCollection collection) {
		super(registries, exporter);
		this.collection = collection;
	}


	protected void offer(FermentationRecipe recipe, Identifier id){
		RegistryKey<Recipe<?>> recipeKey = RegistryKey.of(RegistryKeys.RECIPE, id.withSuffixedPath("_fermenting"));
		exporter.accept(recipeKey,recipe,null);
	}
	protected void offer(DistillerRecipe recipe, Identifier id){
		RegistryKey<Recipe<?>> recipeKey = RegistryKey.of(RegistryKeys.RECIPE, id.withSuffixedPath("_distilling"));
		exporter.accept(recipeKey,recipe,null);
	}

	protected void offer(FermentationRecipe recipe){
		offer(recipe, (recipe.craft(null, null).get(AlcoholicDrink.CONSUME_DATA).id()));
	}
	protected void offer(DistillerRecipe recipe){
		offer(recipe, (recipe.craft(null, null).get(AlcoholicDrink.CONSUME_DATA).id()));
	}


	protected Ingredient drinkIngredient(Identifier... drinks){
		return new AlcoholicDrinkIngredient(RegistryEntryList.of(Arrays.stream(drinks).map(collection::getDrinkEntry).toList())).toVanilla();
	}
	protected Ingredient ingredientOfEntry(RegistryEntry<AlcoholicDrinkData> entry){
		return new AlcoholicDrinkIngredient(RegistryEntryList.of(List.of(entry))).toVanilla();
	}
	protected Ingredient tagItemIngredient(TagKey<Item> tag){
		return Ingredient.ofTag((TagRegistryEntryListAccessor.initInvoker(Registries.ITEM, tag)));//the mutable lookup can create empty tags
	}
	protected Ingredient tagDrinkIngredient(TagKey<AlcoholicDrinkData> tag){return new AlcoholicDrinkIngredient(drinks.getOrThrow(tag)).toVanilla();}
	protected ItemStack getDrink(Identifier id){return AlcoholicDrink.ofData(collection.getDrink(id));}
	protected Ingredient ofDrink(Identifier id){return ingredientOfEntry(collection.getDrinkEntry(id));}

	protected ItemStack getMash(Identifier id) { return Mash.ofData(new MashData(id));}
	protected Ingredient ofMash(Identifier id) { return new MashData(id).toIngredient();}



	protected void offerAlcoholTransformation(String group, Identifier ingredientId, Identifier resultId, RecipeCategoryType.RecipeCategory category){
		offer(new FermentationRecipe(group, ofDrink(ingredientId), getDrink(resultId), category));
	}
	protected void offerCiderFermenting(Identifier cider){
		offerAlcoholTransformation("cider", cider, hard(cider),RecipeCategoryType.FERMENTING.INSTANCE.getCiders());
	}

	protected void offerWineFermenting(Identifier wineId, String fruitName){
		offer(new FermentationRecipe("wine", tagItemIngredient( TagKey.of(RegistryKeys.ITEM,Identifier.of("c:drinks/"+fruitName+"_juice"))), getDrink(wineId), RecipeCategoryType.FERMENTING.INSTANCE.getWines()));
	}
	protected void offerMashFermenting(Identifier mash){
		offer(new FermentationRecipe("mash_fermenting",ofMash(mash), getMash(fermented(mash)), RecipeCategoryType.FERMENTING.INSTANCE.getMashes()), mash);
	}


	protected void offerDistilling(Ingredient ingredient, ItemStack result, String id){
		new DistillingRecipeJsonBuilder(ingredient, result)
				.offerTo(exporter,id);
	}
	protected void offerDrinkDistilling(Ingredient ingredient, Identifier drink){
		offerDistilling(ingredient, getDrink(drink), drink.getPath());
	}

	protected void offerFermentedMashDistilling(Identifier mash, Identifier alcohol){
		offerDrinkDistilling(ofMash(fermented(mash)), alcohol);
	}


	protected void offerCiderCooking(Identifier ciderId, ItemConvertible fruit){
		offerCiderCooking(ciderId, Ingredient.ofItem(fruit));
	}
	protected void offerCiderCooking(Identifier ciderId, Ingredient fruitIngredient){
		new CookingPotRecipeBuilder(this.items, getDrink(ciderId), NORMAL_COOKING, MEDIUM_EXP, Items.GLASS_BOTTLE)
				.addIngredient(Items.SUGAR)
				.addIngredient(fruitIngredient)
				.addIngredient(fruitIngredient)
				.unlockedByAnyIngredient(fruitIngredient.getMatchingItems().map(RegistryEntry::value).toArray(ItemConvertible[]::new))
				.setRecipeBookCategory(CookingPotBookCategory.DRINKS)
				.build(exporter, ciderId.getPath());
	}
	protected CookingPotRecipeBuilder forMashCooking(Identifier mashId){
		return new CookingPotRecipeBuilder(Registries.ITEM, getMash(mashId),FAST_COOKING, SMALL_EXP, Items.GLASS_BOTTLE );
	}





}
