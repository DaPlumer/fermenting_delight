package net.daplumer.brewers_delight.datagen.tools.json

import net.daplumer.brewers_delight.alcohol.AlcoholicDrinkData
import net.daplumer.brewers_delight.alcohol.serialization.AlcoholicDrinkDataSerialization
import net.daplumer.brewers_delight.recipe.RecipeCategoryType
import net.daplumer.brewers_delight.recipe.custom.CocktailRecipe
import net.minecraft.advancement.AdvancementCriterion
import net.minecraft.advancement.AdvancementRequirements
import net.minecraft.advancement.AdvancementRewards
import net.minecraft.advancement.criterion.InventoryChangedCriterion.Conditions
import net.minecraft.advancement.criterion.RecipeUnlockedCriterion
import net.minecraft.data.recipe.RecipeExporter
import net.minecraft.item.ItemConvertible
import net.minecraft.loot.condition.LootCondition
import net.minecraft.predicate.NumberRange
import net.minecraft.predicate.component.ComponentsPredicate
import net.minecraft.predicate.item.ItemPredicate
import net.minecraft.recipe.Ingredient
import net.minecraft.recipe.Recipe
import net.minecraft.registry.Registries
import net.minecraft.registry.RegistryKey
import net.minecraft.registry.RegistryKeys
import net.minecraft.util.Identifier
import java.util.*
import javax.naming.SizeLimitExceededException
import kotlin.collections.ArrayList
import kotlin.collections.LinkedHashMap
import kotlin.collections.component1
import kotlin.collections.component2
import kotlin.collections.set

class CocktailRecipeJsonBuilder(private val output: AlcoholicDrinkData) {
    private val toppings: MutableList<Ingredient> = ArrayList()
    private val drinks: MutableList<Ingredient> = ArrayList()
    private val criteria: MutableMap<String, AdvancementCriterion<*>> = LinkedHashMap()
    private var category: RecipeCategoryType.RecipeCategory? = null
    fun itemCriterion(name: String, vararg items: ItemConvertible):CocktailRecipeJsonBuilder{
        criteria[name] = Conditions.items(ItemPredicate.Builder.create().items(Registries.ITEM, *items))
        return this
    }

    private fun validate(recipeKey: RegistryKey<Recipe<*>>) {
        check(criteria.isNotEmpty()) { "No way of obtaining recipe " + recipeKey.value }
        check(drinks.isNotEmpty()) { "At least 1 drink is required for recipe generation" }
    }

    fun toppings(vararg ingredients: Ingredient): CocktailRecipeJsonBuilder {
        if (ingredients.size + toppings.size > 2) throw RuntimeException(SizeLimitExceededException("Maximum number of toppings exceeded. Maximum was 2, " + ingredients.size + toppings.size + " were supplied"))
        toppings.addAll(ingredients.toList())
        criteria["get_toppings${criteria.size}"] = Conditions.items(
            *ingredients.map {ItemPredicate(Optional.of(it.entries), NumberRange.IntRange.ANY, ComponentsPredicate.EMPTY)}.toTypedArray()
        )

        return this
    }

    fun drinks(vararg ingredients: Ingredient): CocktailRecipeJsonBuilder {
        if (ingredients.size + drinks.size > 6) throw RuntimeException(SizeLimitExceededException("Maximum number of toppings exceeded. Maximum was 6, " + ingredients.size + drinks.size + " were supplied"))
        drinks.addAll(ingredients.toList())
        return this
    }

    fun drinks(vararg ingredients: Identifier): CocktailRecipeJsonBuilder {
        if (ingredients.size + drinks.size > 6) throw RuntimeException(SizeLimitExceededException("Maximum number of toppings exceeded. Maximum was 6, " + ingredients.size + drinks.size + " were supplied"))
        drinks.addAll(ingredients.map {AlcoholicDrinkDataSerialization.getData(it).asIngredient()}.toList())
        return this
    }

    fun toppings(vararg ingredients: ItemConvertible): CocktailRecipeJsonBuilder{
        if (ingredients.size + toppings.size > 2) throw RuntimeException(SizeLimitExceededException("Maximum number of toppings exceeded. Maximum was 2, " + ingredients.size + toppings.size + " were supplied"))
        toppings.addAll(ingredients.map{Ingredient.ofItem(it)})
        criteria["get_toppings${criteria.size}"] = Conditions.items(*ingredients)
        return this
    }
    fun drinks(vararg ingredients: ItemConvertible): CocktailRecipeJsonBuilder = drinks(*ingredients.map { Ingredient.ofItem(it) }.toTypedArray())

    fun criterion(name: String, criterion: AdvancementCriterion<*>): CocktailRecipeJsonBuilder {
        criteria[name] = criterion
        return this
    }
    fun category(category:RecipeCategoryType.RecipeCategory):CocktailRecipeJsonBuilder{
        if(!RecipeCategoryType.COCKTAIL_SHAKING.registry.contains(category)) throw RuntimeException(IllegalArgumentException("category predicate supported"))
        this.category = category
        return this
    }

    @JvmOverloads
    fun offerTo(exporter: RecipeExporter, identifier: Identifier = output.id) {
        val recipeKey = RegistryKey.of(RegistryKeys.RECIPE, identifier.withPrefixedPath("cocktails/"))
        this.validate(recipeKey)
        val builder = exporter.advancementBuilder
            .criterion("has_the_recipe", RecipeUnlockedCriterion.create(recipeKey))
            .rewards(AdvancementRewards.Builder.recipe(recipeKey))
            .criteriaMerger(AdvancementRequirements.CriterionMerger.OR)
        criteria.forEach { (name: String?, criterion: AdvancementCriterion<*>?) -> builder.criterion(name, criterion) }
        val cocktailRecipe = CocktailRecipe(
            output.id,
            toppings,
            drinks,
            category ?: RecipeCategoryType.COCKTAIL_SHAKING.misc
        )
        exporter.accept(recipeKey, cocktailRecipe, builder.build(recipeKey.value.withPrefixedPath("recipes/drinks/")))
    }
}
