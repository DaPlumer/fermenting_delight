package net.daplumer.brewers_delight.datagen.tools.json;

import net.daplumer.brewers_delight.alcohol.serialization.StackData;
import net.daplumer.brewers_delight.recipe.clone.LazyShapelessRecipe;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementCriterion;
import net.minecraft.advancement.AdvancementRequirements;
import net.minecraft.advancement.AdvancementRewards;
import net.minecraft.advancement.criterion.RecipeUnlockedCriterion;
import net.minecraft.data.recipe.CraftingRecipeJsonBuilder;
import net.minecraft.data.recipe.RecipeExporter;
import net.minecraft.data.recipe.ShapelessRecipeJsonBuilder;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.ShapelessRecipe;
import net.minecraft.recipe.book.RecipeCategory;
import net.minecraft.registry.RegistryEntryLookup;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class LazyRecipeJsonBuilder implements CraftingRecipeJsonBuilder {
	private final RegistryEntryLookup<Item> registryLookup;
	private final RecipeCategory category;
	private final StackData output;
	private final List<Ingredient> inputs = new ArrayList();
	private final Map<String, AdvancementCriterion<?>> advancementBuilder = new LinkedHashMap();
	@Nullable
	private String group;

	private LazyRecipeJsonBuilder(RegistryEntryLookup<Item> registryLookup, RecipeCategory category, StackData output) {
		this.registryLookup = registryLookup;
		this.category = category;
		this.output = output;
	}

	public static LazyRecipeJsonBuilder create(RegistryEntryLookup<Item> registryLookup, RecipeCategory category, StackData output) {
		return new LazyRecipeJsonBuilder(registryLookup, category, output);
	}

	public static LazyRecipeJsonBuilder create(RegistryEntryLookup<Item> registryLookup, RecipeCategory category, ItemConvertible output) {
		return create(registryLookup, category, output, 1);
	}

	public static LazyRecipeJsonBuilder create(RegistryEntryLookup<Item> registryLookup, RecipeCategory category, ItemConvertible output, int count) {
		return new LazyRecipeJsonBuilder(registryLookup, category, StackData.stack(output.asItem().getDefaultStack().copyWithCount(count)));
	}

	public LazyRecipeJsonBuilder input(TagKey<Item> tag) {
		return this.input(Ingredient.ofTag(this.registryLookup.getOrThrow(tag)));
	}

	public LazyRecipeJsonBuilder input(ItemConvertible item) {
		return this.input(item, 1);
	}

	public LazyRecipeJsonBuilder input(ItemConvertible item, int amount) {
		for (int i = 0; i < amount; i++) {
			this.input(Ingredient.ofItem(item));
		}

		return this;
	}

	public LazyRecipeJsonBuilder input(Ingredient ingredient) {
		return this.input(ingredient, 1);
	}

	public LazyRecipeJsonBuilder input(Ingredient ingredient, int amount) {
		for (int i = 0; i < amount; i++) {
			this.inputs.add(ingredient);
		}

		return this;
	}

	public LazyRecipeJsonBuilder criterion(String string, AdvancementCriterion<?> advancementCriterion) {
		this.advancementBuilder.put(string, advancementCriterion);
		return this;
	}

	public LazyRecipeJsonBuilder group(@Nullable String string) {
		this.group = string;
		return this;
	}

	@Override
	public Item getOutputItem() {
		return this.output.asStack().getItem();
	}

	@Override
	public void offerTo(RecipeExporter exporter, RegistryKey<Recipe<?>> recipeKey) {
		this.validate(recipeKey);
		Advancement.Builder builder = exporter.getAdvancementBuilder()
			.criterion("has_the_recipe", RecipeUnlockedCriterion.create(recipeKey))
			.rewards(AdvancementRewards.Builder.recipe(recipeKey))
			.criteriaMerger(AdvancementRequirements.CriterionMerger.OR);
		this.advancementBuilder.forEach(builder::criterion);
		LazyShapelessRecipe shapelessRecipe = new LazyShapelessRecipe(
			Objects.requireNonNullElse(this.group, ""), CraftingRecipeJsonBuilder.toCraftingCategory(this.category), this.output, this.inputs
		);
		exporter.accept(recipeKey, shapelessRecipe, builder.build(recipeKey.getValue().withPrefixedPath("recipes/" + this.category.getName() + "/")));
	}

	private void validate(RegistryKey<Recipe<?>> recipeKey) {
		if (this.advancementBuilder.isEmpty()) {
			throw new IllegalStateException("No way of obtaining recipe " + recipeKey.getValue());
		}
	}

	public void offerTo(RecipeExporter exporter) {
		this.offerTo(exporter, RegistryKey.of(RegistryKeys.RECIPE, output.getId()));
	}

	public void offerTo(RecipeExporter exporter, String recipePath) {
		Identifier identifier = output.getId();
		Identifier identifier2 = Identifier.of(recipePath);
		if (identifier2.equals(identifier)) {
			throw new IllegalStateException("Recipe " + recipePath + " should remove its 'save' argument as it is equal to default one");
		} else {
			this.offerTo(exporter, RegistryKey.of(RegistryKeys.RECIPE, identifier2));
		}
	}

}
