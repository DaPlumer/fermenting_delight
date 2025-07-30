package net.daplumer.brewing.datagen.json;

import net.daplumer.brewing.recipe.custom.CocktailRecipe;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementCriterion;
import net.minecraft.advancement.AdvancementRequirements;
import net.minecraft.advancement.AdvancementRewards;
import net.minecraft.advancement.criterion.RecipeUnlockedCriterion;
import net.minecraft.data.recipe.RecipeExporter;
import net.minecraft.data.recipe.SmithingTrimRecipeJsonBuilder;
import net.minecraft.item.Item;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.SmithingTrimRecipe;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

import javax.naming.SizeLimitExceededException;
import java.util.*;

public class CocktailRecipeJsonBuilder {
    private final List<Ingredient> toppings = new ArrayList<>();
    private final List<Ingredient> drinks = new ArrayList<>();
    private final Item output;
    private final Map<String, AdvancementCriterion<?>> criteria = new LinkedHashMap();

    public CocktailRecipeJsonBuilder(Item output) {
        this.output = output;
    }

    private void validate(RegistryKey<Recipe<?>> recipeKey) {
        if (this.criteria.isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + recipeKey.getValue());
        }
        if(drinks.isEmpty()) throw new IllegalStateException("At least 1 drink is required for recipe generation");
    }
    public CocktailRecipeJsonBuilder toppings(Ingredient... ingredients){
        if(ingredients.length + toppings.size() > 2) throw new RuntimeException( new SizeLimitExceededException("Maximum number of toppings exceeded. Maximum was 2, " + ingredients.length + toppings.size() + " were supplied"));
        toppings.addAll(List.of(ingredients));
        return this;
    }
    public CocktailRecipeJsonBuilder drinks(Ingredient... ingredients){
        if(ingredients.length + drinks.size() > 6) throw new RuntimeException( new SizeLimitExceededException("Maximum number of toppings exceeded. Maximum was 6, " + ingredients.length + drinks.size() + " were supplied"));
        drinks.addAll(List.of(ingredients));
        return this;
    }
    public CocktailRecipeJsonBuilder toppings(Item... ingredients){
        return toppings(Arrays.stream(ingredients).map(Ingredient::ofItem).toArray(Ingredient[]::new));
    }
    public CocktailRecipeJsonBuilder drinks(Item... ingredients) {
        return drinks(Arrays.stream(ingredients).map(Ingredient::ofItem).toArray(Ingredient[]::new));
    }

    public CocktailRecipeJsonBuilder criterion(String name, AdvancementCriterion<?> criterion) {
        this.criteria.put(name, criterion);
        return this;
    }

    public void offerTo(RecipeExporter exporter, Identifier identifier) {
        RegistryKey<Recipe<?>> recipeKey = RegistryKey.of(RegistryKeys.RECIPE, identifier.withSuffixedPath("_cocktail"));
        this.validate(recipeKey);
        Advancement.Builder builder = exporter.getAdvancementBuilder()
                .criterion("has_the_recipe", RecipeUnlockedCriterion.create(recipeKey))
                .rewards(AdvancementRewards.Builder.recipe(recipeKey))
                .criteriaMerger(AdvancementRequirements.CriterionMerger.OR);
        this.criteria.forEach(builder::criterion);
        CocktailRecipe cocktailRecipe = new CocktailRecipe(output, toppings, drinks);
        exporter.accept(recipeKey, cocktailRecipe, builder.build(recipeKey.getValue().withPrefixedPath("recipes/drinks/")));
    }
    public void offerTo(RecipeExporter exporter){
        offerTo(exporter, Registries.ITEM.getId(output));
    }
}
