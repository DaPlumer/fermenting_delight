package net.daplumer.brewers_delight.datagen.tools.json;

import net.daplumer.brewers_delight.alcohol.serialization.StackData;
import net.daplumer.brewers_delight.recipe.clone.LazyCookingPotRecipe;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementCriterion;
import net.minecraft.advancement.AdvancementRequirements;
import net.minecraft.advancement.criterion.InventoryChangedCriterion;
import net.minecraft.advancement.criterion.RecipeUnlockedCriterion;
import net.minecraft.data.recipe.CraftingRecipeJsonBuilder;
import net.minecraft.data.recipe.RecipeExporter;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.predicate.item.ItemPredicate;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.Recipe;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryEntryLookup;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;
import org.jetbrains.annotations.Nullable;
import vectorwing.farmersdelight.common.crafting.CookingPotBookCategory;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipe;
import vectorwing.farmersdelight.data.builder.CookingPotRecipeBuilder;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public class LazyCookingPotRecipeBuilder implements CraftingRecipeJsonBuilder {
	private final RegistryEntryLookup<Item> items;
	private CookingPotBookCategory category;
	private final DefaultedList<Ingredient> ingredients;
	private final StackData result;
	private final int cookingTime;
	private final float experience;
	private final ItemStack container;
	private final Map<String, AdvancementCriterion<?>> criteria;

	public LazyCookingPotRecipeBuilder(RegistryEntryLookup<Item> items, StackData result, int count, int cookingTime, float experience, @Nullable ItemStack container) {
		this(items, result, cookingTime, experience, container);
	}

	public LazyCookingPotRecipeBuilder(RegistryEntryLookup<Item> items, StackData result, int cookingTime, float experience, @Nullable ItemStack container) {
		this.ingredients = DefaultedList.of();
		this.criteria = new LinkedHashMap();
		this.items = items;
		this.result = result;
		this.cookingTime = cookingTime;
		this.experience = experience;
		this.container = container;
		this.category = null;
	}

	public static LazyCookingPotRecipeBuilder cookingPotRecipe(RegistryEntryLookup<Item> items, StackData result, int count, int cookingTime, float experience) {
		return new LazyCookingPotRecipeBuilder(items, result, count, cookingTime, experience, null);
	}

	public static LazyCookingPotRecipeBuilder cookingPotRecipe(RegistryEntryLookup<Item> items, StackData result, int count, int cookingTime, float experience, ItemStack container) {
		return new LazyCookingPotRecipeBuilder(items, result, count, cookingTime, experience, container);
	}

	public LazyCookingPotRecipeBuilder addIngredient(TagKey<Item> tagIn) {
		return this.addIngredient(Ingredient.ofTag(this.items.getOrThrow(tagIn)));
	}

	public LazyCookingPotRecipeBuilder addIngredient(ItemConvertible itemIn) {
		return this.addIngredient((ItemConvertible)itemIn, 1);
	}

	public LazyCookingPotRecipeBuilder addIngredient(ItemConvertible itemIn, int quantity) {
		for(int i = 0; i < quantity; ++i) {
			this.addIngredient(Ingredient.ofItem(itemIn));
		}

		return this;
	}

	public LazyCookingPotRecipeBuilder addIngredient(Ingredient ingredientIn) {
		return this.addIngredient((Ingredient)ingredientIn, 1);
	}

	public LazyCookingPotRecipeBuilder addIngredient(Ingredient ingredientIn, int quantity) {
		for(int i = 0; i < quantity; ++i) {
			this.ingredients.add(ingredientIn);
		}

		return this;
	}

	@Override
	public LazyCookingPotRecipeBuilder criterion(String name, AdvancementCriterion<?> criterion) {
		criteria.put(name, criterion);
		return this;
	}

	public CraftingRecipeJsonBuilder group(@Nullable String p_176495_) {
		return this;
	}

	public LazyCookingPotRecipeBuilder setRecipeBookCategory(CookingPotBookCategory category) {
		this.category = category;
		return this;
	}

	public Item getOutputItem() {
		return this.result.asStack().getItem();
	}

	public LazyCookingPotRecipeBuilder unlockedBy(String criterionName, AdvancementCriterion<?> criterionTrigger) {
		this.criteria.put(criterionName, criterionTrigger);
		return this;
	}

	public LazyCookingPotRecipeBuilder unlockedByItems(String criterionName, ItemConvertible... items) {
		return this.unlockedBy(criterionName, InventoryChangedCriterion.Conditions.items(items));
	}

	public LazyCookingPotRecipeBuilder unlockedByAnyIngredient(ItemConvertible... itemCollection) {
		this.criteria.put("has_any_ingredient", InventoryChangedCriterion.Conditions.items(new ItemPredicate[]{ItemPredicate.Builder.create().items(this.items, itemCollection).build()}));
		return this;
	}

	public void build(RecipeExporter output) {
		Identifier location = result.getId();
		this.build(output, Identifier.of("farmersdelight", location.getPath()));
	}

	public void build(RecipeExporter outputIn, String save) {
		Identifier resourcelocation = result.getId();
		if (Identifier.of(save).equals(resourcelocation)) {
			throw new IllegalStateException("Cooking Recipe " + save + " should remove its 'save' argument");
		} else {
			this.build(outputIn, Identifier.of(save));
		}
	}

	public void build(RecipeExporter output, Identifier location) {
		this.offerTo(output, RegistryKey.of(RegistryKeys.RECIPE, location.withPrefixedPath("cooking/")));
	}

	public void offerTo(RecipeExporter output, RegistryKey<Recipe<?>> resourceKey) {
		Advancement.Builder advancementBuilder = output.getAdvancementBuilder().criterion("has_the_recipe", RecipeUnlockedCriterion.create(resourceKey)).rewards(net.minecraft.advancement.AdvancementRewards.Builder.recipe(resourceKey)).criteriaMerger(AdvancementRequirements.CriterionMerger.OR);
		Objects.requireNonNull(advancementBuilder);
		this.criteria.forEach(advancementBuilder::criterion);
		LazyCookingPotRecipe recipe = new LazyCookingPotRecipe("", this.category, this.ingredients, this.result, this.container, this.experience, this.cookingTime);
		output.accept(resourceKey, recipe, advancementBuilder.build(resourceKey.getValue().withPrefixedPath("recipes/")));
	}
}
