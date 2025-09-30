package net.daplumer.fermenters_delight.recipe.custom

import net.daplumer.fermenters_delight.alcohol.AlcoholicDrinkData
import net.daplumer.fermenters_delight.alcohol.serialization.AlcoholicDrinkDataSerialization
import net.daplumer.fermenters_delight.recipe.ModRecipeSerializers
import net.daplumer.fermenters_delight.recipe.ModRecipeTypes
import net.daplumer.fermenters_delight.recipe.RecipeCategoryType
import net.minecraft.advancement.AdvancementRequirements
import net.minecraft.advancement.AdvancementRewards
import net.minecraft.advancement.criterion.RecipeUnlockedCriterion
import net.minecraft.data.recipe.RecipeExporter
import net.minecraft.item.ItemStack
import net.minecraft.recipe.Ingredient
import net.minecraft.recipe.RecipeSerializer
import net.minecraft.recipe.RecipeType
import net.minecraft.recipe.SingleStackRecipe
import net.minecraft.recipe.book.RecipeBookCategory
import net.minecraft.recipe.input.SingleStackRecipeInput
import net.minecraft.registry.RegistryKey
import net.minecraft.registry.RegistryKeys
import net.minecraft.registry.RegistryWrapper
import net.minecraft.util.Identifier

class DistillerRecipe(
    group:String,
    val ingredient:Ingredient,
    val result: Identifier,
    val time:Int,
    val category: RecipeCategoryType.RecipeCategory
):SingleStackRecipe(group, ingredient, null) {
    val resultData:AlcoholicDrinkData by lazy {AlcoholicDrinkDataSerialization.getData(result)}
    override fun getSerializer(): RecipeSerializer<out SingleStackRecipe> = ModRecipeSerializers.DISTILLING
    override fun getType(): RecipeType<out SingleStackRecipe> = ModRecipeTypes.DISTILLING
    override fun getRecipeBookCategory(): RecipeBookCategory = category.category
    fun export(exporter: RecipeExporter){
        val recipeKey = RegistryKey.of(RegistryKeys.RECIPE,result.withPrefixedPath("distilling/"))
        val builder = exporter.advancementBuilder
            .criterion("has_the_recipe", RecipeUnlockedCriterion.create(recipeKey))
            .rewards(AdvancementRewards.Builder.recipe(recipeKey))
            .criteriaMerger(AdvancementRequirements.CriterionMerger.OR)
        exporter.accept(recipeKey,this, builder.build(recipeKey.value.withPrefixedPath("recipes/drinks/")))
    }
    override fun craft(singleStackRecipeInput: SingleStackRecipeInput?, wrapperLookup: RegistryWrapper.WrapperLookup?): ItemStack = resultData.toItem()
}