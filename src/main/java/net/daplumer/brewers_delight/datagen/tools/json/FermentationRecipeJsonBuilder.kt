package net.daplumer.brewers_delight.datagen.tools.json

import net.daplumer.brewers_delight.recipe.RecipeCategoryType
import net.daplumer.brewers_delight.recipe.custom.CocktailRecipe
import net.daplumer.brewers_delight.recipe.custom.FermentationRecipe
import net.minecraft.advancement.AdvancementCriterion
import net.minecraft.advancement.AdvancementRequirements
import net.minecraft.advancement.AdvancementRewards
import net.minecraft.advancement.criterion.RecipeUnlockedCriterion
import net.minecraft.data.recipe.RecipeExporter
import net.minecraft.item.ItemStack
import net.minecraft.recipe.Ingredient
import net.minecraft.registry.Registries
import net.minecraft.registry.RegistryKey
import net.minecraft.registry.RegistryKeys
import net.minecraft.util.Identifier

class FermentationRecipeJsonBuilder(private val ingredient: Ingredient, private val output:ItemStack) {
    private val criteria: MutableMap<String, AdvancementCriterion<*>> = LinkedHashMap()
    private var category:RecipeCategoryType.RecipeCategory? = null
    fun category(category:RecipeCategoryType.RecipeCategory){
        if(!RecipeCategoryType.FERMENTING.registry.contains(category)) throw RuntimeException(IllegalArgumentException("category predicate supported"))
        this.category = category;
    }

    fun criterion(name: String, criterion: AdvancementCriterion<*>): FermentationRecipeJsonBuilder {
        criteria[name] = criterion
        return this
    }
    fun offerTo(exporter: RecipeExporter, identifier: Identifier = Registries.ITEM.getId(output.item)) {
        val recipeKey = RegistryKey.of(RegistryKeys.RECIPE, identifier.withSuffixedPath("_fermenting"))
        val builder = exporter.advancementBuilder
            .criterion("has_the_recipe", RecipeUnlockedCriterion.create(recipeKey))
            .rewards(AdvancementRewards.Builder.recipe(recipeKey))
            .criteriaMerger(AdvancementRequirements.CriterionMerger.OR)
        criteria.forEach { (name: String?, criterion: AdvancementCriterion<*>?) -> builder.criterion(name, criterion) }
        val recipe = FermentationRecipe("",ingredient, output,category?:RecipeCategoryType.FERMENTING.misc)
        exporter.accept(recipeKey, recipe, builder.build(recipeKey.value.withPrefixedPath("recipes/drinks/")))
    }
}
