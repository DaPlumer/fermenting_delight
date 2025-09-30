package net.daplumer.fermenters_delight.datagen.tools;

import net.daplumer.fermenters_delight.alcohol.AlcoholicDrink;
import net.daplumer.fermenters_delight.alcohol.AlcoholicDrinkData;
import net.daplumer.fermenters_delight.alcohol.cups.AlcoholCup;
import net.daplumer.fermenters_delight.alcohol.serialization.AlcoholDynamicRegistry;
import net.daplumer.fermenters_delight.alcohol.serialization.StackData;
import net.daplumer.fermenters_delight.datagen.tools.json.CocktailRecipeJsonBuilder;
import net.daplumer.fermenters_delight.datagen.tools.json.CustomShapedRecipeJsonBuilder;
import net.daplumer.fermenters_delight.datagen.tools.json.LazyCookingPotRecipeBuilder;
import net.daplumer.fermenters_delight.datagen.tools.json.LazyRecipeJsonBuilder;
import net.daplumer.fermenters_delight.initializers.FermentersDelightComponentTypes;
import net.daplumer.fermenters_delight.mashes.Mash;
import net.daplumer.fermenters_delight.mashes.MashData;
import net.daplumer.fermenters_delight.mixin.NamedRegistryEntryListInvoker;
import net.daplumer.fermenters_delight.recipe.RecipeCategoryType;
import net.daplumer.fermenters_delight.recipe.custom.DistillerRecipe;
import net.daplumer.fermenters_delight.recipe.custom.FermentationRecipe;
import net.daplumer.fermenters_delight.recipe.ingredient.AlcoholicDrinkIngredient;
import net.minecraft.advancement.criterion.InventoryChangedCriterion;
import net.minecraft.data.recipe.RecipeExporter;
import net.minecraft.data.recipe.RecipeGenerator;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.predicate.item.ItemPredicate;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.book.RecipeCategory;
import net.minecraft.registry.*;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import vectorwing.farmersdelight.common.crafting.CookingPotBookCategory;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

import static net.daplumer.fermenters_delight.alcohol.serialization.StackData.alcohol;
import static net.daplumer.fermenters_delight.alcohol.serialization.StackData.mash;
import static net.daplumer.fermenters_delight.datagen.tools.AlcoholicDrinkDataProvider.hard;
import static net.daplumer.fermenters_delight.datagen.tools.AlcoholicDrinkDataProvider.virgin;
import static net.daplumer.fermenters_delight.mashes.Mashes.fermented;
import static net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags.GLASS_BLOCKS_COLORLESS;
import static net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags.GLASS_PANES_COLORLESS;
import static vectorwing.farmersdelight.data.recipe.CookingRecipes.*;

@SuppressWarnings({"unused", "SameParameterValue"})
public abstract class FermentingRecipeGenerator extends RecipeGenerator {
	protected final AlcoholicDrinkCollection collection;
	protected final RegistryEntryLookup<AlcoholicDrinkData> drinks = registries.getOrThrow(AlcoholDynamicRegistry.REGISTRY_KEY);
	protected final RegistryEntryLookup<Item> items = registries.getOrThrow(RegistryKeys.ITEM);

	public FermentingRecipeGenerator(RegistryWrapper.WrapperLookup registries, RecipeExporter exporter, AlcoholicDrinkCollection collection) {
		super(registries, exporter);
		this.collection = collection;
	}
	public void offerJuice(Identifier juiceId, ItemConvertible juiceItem){
		LazyRecipeJsonBuilder.create(items,RecipeCategory.FOOD, alcohol(juiceId))
				.criterion("get_item", InventoryChangedCriterion.Conditions.items(juiceItem))
				.input(juiceItem, 4)
				.input(Items.SUGAR)
				.input(collection.getDrink(juiceId).alcoholCup().asIngredient())
				.offerTo(exporter, RegistryKey.of(RegistryKeys.RECIPE, juiceId));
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
		offer(recipe, (recipe.craft(null, null).get(FermentersDelightComponentTypes.CONSUME_DATA).id()));
	}
	protected void offer(DistillerRecipe recipe){
		offer(recipe, (recipe.craft(null, null).get(FermentersDelightComponentTypes.CONSUME_DATA).id()));
	}

	protected Ingredient tagItemIngredient(TagKey<Item> tag){
		return Ingredient.ofTag(Registries.ITEM.getOptional(tag).orElseGet(() -> NamedRegistryEntryListInvoker.initInvoker(Registries.ITEM, tag))
		);
	}
	protected ItemStack getDrink(Identifier id){return AlcoholicDrink.ofData(collection.getDrink(id));}
	protected Ingredient ofDrink(Identifier id){return new AlcoholicDrinkIngredient(id, Optional.of(collection.getDrink(id).modelId()).filter(Predicate.isEqual(id).negate())).toVanilla();}

	protected ItemStack getMash(Identifier id) { return Mash.ofData(new MashData(id));}
	protected Ingredient ofMash(Identifier id) { return new MashData(id).toIngredient();}



	protected void offerAlcoholTransformation(String group, Identifier ingredientId, Identifier resultId, RecipeCategoryType.RecipeCategory category){
		offer(new FermentationRecipe(group, ofDrink(ingredientId), alcohol(resultId), category));
	}
	protected void offerCiderFermenting(Identifier cider){
		offerAlcoholTransformation("cider", cider, hard(cider),RecipeCategoryType.FERMENTING.INSTANCE.getCiders());
	}

	protected void offerWineFermenting(Identifier wineId, ItemConvertible itemConvertible){
		offerWineFermenting(wineId, Ingredient.ofItem(itemConvertible));
	}
	protected void offerWineFermenting(Identifier wineId, Identifier drinkId){
		offerWineFermenting(wineId, ofDrink(drinkId));
	}
	protected void offerWineFermenting(Identifier wineId, Ingredient ingredient){
		offer(new FermentationRecipe("wine", ingredient, alcohol(wineId), RecipeCategoryType.FERMENTING.INSTANCE.getWines()));
	}

	protected void offerMashFermenting(Identifier mash){
		offer(new FermentationRecipe("mash_fermenting",ofMash(mash), mash(fermented(mash)), RecipeCategoryType.FERMENTING.INSTANCE.getMashes()), mash);
	}
	protected void offerMashToAlcoholFermenting(Identifier mashId, Identifier drinkId){
		offer(new FermentationRecipe("mash_to_alcohol_fermenting", ofMash(mashId), alcohol(drinkId), RecipeCategoryType.FERMENTING.INSTANCE.getMisc()));
	}

	protected void offerDrinkDistilling(Ingredient ingredient, Identifier drink){
		if(!collection.contains(drink)) throw new NoSuchElementException("Alcohol Drink " + drink + " Is unavailable");
		new DistillerRecipe("",ingredient, drink, Time.MINECRAFT_DAY, RecipeCategoryType.DISTILLATION.INSTANCE.getMisc()).export(exporter);
	}

	protected void offerFermentedMashDistilling(Identifier mash, Identifier alcohol){
		offerDrinkDistilling(ofMash(fermented(mash)), alcohol);
	}


	protected void offerCiderCooking(Identifier ciderId, ItemConvertible fruit){
		offerCiderCooking(ciderId, Ingredient.ofItem(fruit));
	}
	protected void offerCiderCooking(Identifier ciderId, Ingredient fruitIngredient){
		//noinspection deprecation
		cupped(alcohol(ciderId), NORMAL_COOKING, MEDIUM_EXP, AlcoholCup.CIDER_CUP)
				.addIngredient(fruitIngredient, 2)
				.addIngredient(Items.SUGAR)
				.unlockedByAnyIngredient(fruitIngredient.getMatchingItems().map(RegistryEntry::value).toArray(ItemConvertible[]::new))
				.setRecipeBookCategory(CookingPotBookCategory.DRINKS)
				.build(exporter, ciderId.getPath());
	}
	protected LazyCookingPotRecipeBuilder forMashCooking(Identifier mashId, AlcoholCup cup){
		return cupped(mash(mashId),FAST_COOKING, SMALL_EXP, cup).setRecipeBookCategory(CookingPotBookCategory.MISC);
	}
	protected LazyCookingPotRecipeBuilder forMashCooking(Identifier mashId){
		return new LazyCookingPotRecipeBuilder(items, mash(mashId),FAST_COOKING, SMALL_EXP, Items.GLASS_BOTTLE.getDefaultStack()).setRecipeBookCategory(CookingPotBookCategory.MISC);
	}
	protected CustomShapedRecipeJsonBuilder forAlcoholCup(AlcoholCup cup, int count){
		return CustomShapedRecipeJsonBuilder.create(items, RecipeCategory.TOOLS,cup.asItem(), count )
				.criterion("get_glass",InventoryChangedCriterion.Conditions.items(ItemPredicate.Builder.create().tag(items, GLASS_PANES_COLORLESS).tag(items, GLASS_BLOCKS_COLORLESS)))
				.group("alcohol_cup")
				.input('P', GLASS_PANES_COLORLESS)
				.input('B', GLASS_BLOCKS_COLORLESS);
	}
	protected CustomShapedRecipeJsonBuilder forPanedAlcoholCup(AlcoholCup cup, int count){
		return CustomShapedRecipeJsonBuilder.create(items, RecipeCategory.TOOLS,cup.asItem(), count )
				.criterion("get_glass",InventoryChangedCriterion.Conditions.items(ItemPredicate.Builder.create().tag(items, GLASS_PANES_COLORLESS)))
				.group("alcohol_cup")
				.input('P', GLASS_PANES_COLORLESS);
	}
	protected void registerAlcoholCup(AlcoholCup cup, int count, String... inputs){
		CustomShapedRecipeJsonBuilder builder = forAlcoholCup(cup, count);
		for(String s:inputs) builder.pattern(s);
		builder.offerTo(exporter, cup.asString());
	}
	protected void registerPanedAlcoholCup(AlcoholCup cup, int count, String... inputs){
		CustomShapedRecipeJsonBuilder builder = forPanedAlcoholCup(cup, count);
		for(String s:inputs) builder.pattern(s);
		builder.offerTo(exporter, cup.asString());
	}
	protected LazyCookingPotRecipeBuilder cupped(StackData data, int cookingTime, float exp, AlcoholCup cup){
		return new LazyCookingPotRecipeBuilder(items, data,cookingTime, exp, cup.asItem());
	}
	protected CocktailRecipeJsonBuilder alcoholicDrink(Identifier drinkId, ItemConvertible... toppings){
		return new CocktailRecipeJsonBuilder(Objects.requireNonNull(collection.getDrink(drinkId)))
				.category(RecipeCategoryType.COCKTAIL_SHAKING.INSTANCE.getAlcoholic())
				.itemCriterion("get_toppings", toppings)
				.toppings(toppings);
	}
	protected CocktailRecipeJsonBuilder virginDrink(Identifier drinkId, ItemConvertible... toppings){
		return new CocktailRecipeJsonBuilder(Objects.requireNonNull(collection.getDrink(virgin(drinkId))))
				.category(RecipeCategoryType.COCKTAIL_SHAKING.INSTANCE.getVirgin())
				.itemCriterion("get_toppings", toppings)
				.toppings(toppings);
	}
	@SafeVarargs
	protected final CocktailRecipeJsonBuilder alcoholicDrink(Identifier drinkId, TagKey<Item>... toppings){
		return new CocktailRecipeJsonBuilder(Objects.requireNonNull(collection.getDrink(drinkId)))
				.category(RecipeCategoryType.COCKTAIL_SHAKING.INSTANCE.getAlcoholic())
				.criterion("get_toppings", InventoryChangedCriterion.Conditions.items( Arrays.stream(toppings).map(key -> ItemPredicate.Builder.create().tag(items, key)).toArray(ItemPredicate.Builder[]::new)))
				.toppings(Arrays.stream(toppings).map(this::ingredientFromTag).toArray(Ingredient[]::new));
	}
	@SafeVarargs
	protected final CocktailRecipeJsonBuilder virginDrink(Identifier drinkId, TagKey<Item>... toppings){
		return new CocktailRecipeJsonBuilder(Objects.requireNonNull(collection.getDrink(virgin(drinkId))))
				.category(RecipeCategoryType.COCKTAIL_SHAKING.INSTANCE.getVirgin())
				.criterion("get_toppings", InventoryChangedCriterion.Conditions.items( Arrays.stream(toppings).map(key -> ItemPredicate.Builder.create().tag(items, key)).toArray(ItemPredicate.Builder[]::new)))
				.toppings(Arrays.stream(toppings).map(this::ingredientFromTag).toArray(Ingredient[]::new));
	}
	protected CocktailRecipePairExporter pair(Identifier drinkId, ItemConvertible... toppings){
		return new CocktailRecipePairExporter(drinkId, toppings);
	}
	protected CocktailRecipePairExporter pair(Identifier drinkId){
		return new CocktailRecipePairExporter(drinkId);
	}
	@SafeVarargs
	protected final CocktailRecipePairExporter pair(Identifier drinkId, TagKey<Item>... toppings){
		return new CocktailRecipePairExporter(drinkId, toppings);
	}
	protected final class CocktailRecipePairExporter{
		private final CocktailRecipeJsonBuilder alcoholicRecipe;
		private final CocktailRecipeJsonBuilder virginRecipe;
		public CocktailRecipePairExporter alcoholicToppings(Ingredient... toppings){
			alcoholicRecipe.toppings(toppings);
			return this;
		}
		public CocktailRecipePairExporter virginToppings(Ingredient... toppings){
			virginRecipe.toppings(toppings);
			return this;
		}
		public CocktailRecipePairExporter alcoholicToppings(ItemConvertible... toppings){
			alcoholicRecipe.toppings(toppings);
			return this;
		}
		public CocktailRecipePairExporter virginToppings(ItemConvertible... toppings){
			virginRecipe.toppings(toppings);
			return this;
		}

		public CocktailRecipePairExporter(Identifier drinkId, ItemConvertible... toppings) {
			this.alcoholicRecipe = alcoholicDrink(drinkId, toppings);
			this.virginRecipe = virginDrink(drinkId, toppings);
		}
		@SafeVarargs
		public CocktailRecipePairExporter(Identifier drinkId, TagKey<Item>... toppings) {
			this.alcoholicRecipe = alcoholicDrink(drinkId, toppings);
			this.virginRecipe = virginDrink(drinkId, toppings);
		}
		public CocktailRecipePairExporter(Identifier drinkId){
			this.alcoholicRecipe = new CocktailRecipeJsonBuilder(Objects.requireNonNull(collection.getDrink(drinkId)))
				.category(RecipeCategoryType.COCKTAIL_SHAKING.INSTANCE.getAlcoholic());
			this.virginRecipe = new CocktailRecipeJsonBuilder(Objects.requireNonNull(collection.getDrink(AlcoholicDrinkDataProvider.virgin(drinkId))))
				.category(RecipeCategoryType.COCKTAIL_SHAKING.INSTANCE.getVirgin());
		}
		public CocktailRecipePairExporter both(Ingredient... ingredients){
			alcoholicRecipe.drinks(ingredients);
			virginRecipe.drinks(ingredients);
			return this;
		}
		public CocktailRecipePairExporter both(ItemConvertible... items){
			alcoholicRecipe.drinks(items);
			virginRecipe.drinks(items);
			return this;
		}
		public CocktailRecipePairExporter both(Identifier... items){
			alcoholicRecipe.drinks(Arrays.stream(items).map(FermentingRecipeGenerator.this::ofDrink).toArray(Ingredient[]::new));
			virginRecipe.drinks(Arrays.stream(items).map(FermentingRecipeGenerator.this::ofDrink).toArray(Ingredient[]::new));
			return this;
		}
		public CocktailRecipePairExporter ciders(Identifier... ciders){
			return virgin(ciders).alcoholic(Arrays.stream(ciders).map(AlcoholicDrinkDataProvider::hard).toArray(Identifier[]::new));
		}
		public CocktailRecipePairExporter cocktails(Identifier... cocktails){
			return alcoholic(cocktails).virgin(Arrays.stream(cocktails).map(AlcoholicDrinkDataProvider::virgin).toArray(Identifier[]::new));
		}
		public CocktailRecipePairExporter alcoholic(Ingredient... ingredients){
			alcoholicRecipe.drinks(ingredients);
			return this;
		}
		public CocktailRecipePairExporter alcoholic(ItemConvertible... items){
			alcoholicRecipe.drinks(items);
			return this;
		}
		public CocktailRecipePairExporter alcoholic(Identifier... items){
			alcoholicRecipe.drinks(Arrays.stream(items).map(FermentingRecipeGenerator.this::ofDrink).toArray(Ingredient[]::new));
			return this;
		}
		public CocktailRecipePairExporter virgin(Ingredient... ingredients){
			virginRecipe.drinks(ingredients);
			return this;
		}
		public CocktailRecipePairExporter virgin(ItemConvertible... items){
			virginRecipe.drinks(items);
			return this;
		}
		public CocktailRecipePairExporter virgin(Identifier... items){
			virginRecipe.drinks(Arrays.stream(items).map(FermentingRecipeGenerator.this::ofDrink).toArray(Ingredient[]::new));
			return this;
		}
		public void build(){
			alcoholicRecipe.offerTo(exporter);
			virginRecipe.offerTo(exporter);
		}
	}





}
