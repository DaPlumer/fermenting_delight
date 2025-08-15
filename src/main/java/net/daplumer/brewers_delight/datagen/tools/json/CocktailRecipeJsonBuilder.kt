package net.daplumer.brewers_delight.datagen.tools.json

import net.daplumer.brewers_delight.recipe.RecipeCategoryType
import net.daplumer.brewers_delight.recipe.custom.CocktailRecipe
import net.minecraft.advancement.AdvancementCriterion
import net.minecraft.advancement.AdvancementRequirements
import net.minecraft.advancement.AdvancementRewards
import net.minecraft.advancement.criterion.RecipeUnlockedCriterion
import net.minecraft.data.recipe.RecipeExporter
import net.minecraft.item.Item
import net.minecraft.item.ItemStack
import net.minecraft.recipe.Ingredient
import net.minecraft.recipe.Recipe
import net.minecraft.registry.Registries
import net.minecraft.registry.RegistryKey
import net.minecraft.registry.RegistryKeys
import net.minecraft.util.Identifier
import java.util.*
import java.util.List
import javax.naming.SizeLimitExceededException
import kotlin.collections.ArrayList
import kotlin.collections.LinkedHashMap
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.component1
import kotlin.collections.component2
import kotlin.collections.forEach
import kotlin.collections.set

class CocktailRecipeJsonBuilder(private val output: ItemStack) {
    private val toppings: MutableList<Ingredient> = ArrayList()
    private val drinks: MutableList<Ingredient> = ArrayList()
    private val criteria: MutableMap<String, AdvancementCriterion<*>> = LinkedHashMap()
    private var category: RecipeCategoryType.RecipeCategory? = null

    private fun validate(recipeKey: RegistryKey<Recipe<*>>) {
        check(criteria.isNotEmpty()) { "No way of obtaining recipe " + recipeKey.value }
        check(drinks.isNotEmpty()) { "At least 1 drink is required for recipe generation" }
    }

    fun toppings(vararg ingredients: Ingredient): CocktailRecipeJsonBuilder {
        if (ingredients.size + toppings.size > 2) throw RuntimeException(SizeLimitExceededException("Maximum number of toppings exceeded. Maximum was 2, " + ingredients.size + toppings.size + " were supplied"))
        toppings.addAll(ingredients.toList())
        return this
    }

    fun drinks(vararg ingredients: Ingredient): CocktailRecipeJsonBuilder {
        if (ingredients.size + drinks.size > 6) throw RuntimeException(SizeLimitExceededException("Maximum number of toppings exceeded. Maximum was 6, " + ingredients.size + drinks.size + " were supplied"))
        drinks.addAll(ingredients.toList())
        return this
    }

    fun toppings(vararg ingredients: Item): CocktailRecipeJsonBuilder = toppings(*ingredients.map { Ingredient.ofItem(it) }.toTypedArray())
    fun drinks(vararg ingredients: Item): CocktailRecipeJsonBuilder = drinks(*ingredients.map { Ingredient.ofItem(it) }.toTypedArray())

    fun criterion(name: String, criterion: AdvancementCriterion<*>): CocktailRecipeJsonBuilder {
        criteria[name] = criterion
        return this
    }
    fun category(category:RecipeCategoryType.RecipeCategory){
        if(!RecipeCategoryType.COCKTAIL_SHAKING.registry.contains(category)) throw RuntimeException(IllegalArgumentException("category predicate supported"))
        this.category = category;
    }

    @JvmOverloads
    fun offerTo(exporter: RecipeExporter, identifier: Identifier = Registries.ITEM.getId(output.item)) {
        val recipeKey = RegistryKey.of(RegistryKeys.RECIPE, identifier.withSuffixedPath("_cocktail"))
        this.validate(recipeKey)
        val builder = exporter.advancementBuilder
            .criterion("has_the_recipe", RecipeUnlockedCriterion.create(recipeKey))
            .rewards(AdvancementRewards.Builder.recipe(recipeKey))
            .criteriaMerger(AdvancementRequirements.CriterionMerger.OR)
        criteria.forEach { (name: String?, criterion: AdvancementCriterion<*>?) -> builder.criterion(name, criterion) }
        val cocktailRecipe = CocktailRecipe(output, toppings, drinks, category?: RecipeCategoryType.COCKTAIL_SHAKING.misc)
        exporter.accept(recipeKey, cocktailRecipe, builder.build(recipeKey.value.withPrefixedPath("recipes/drinks/")))
    }
}
