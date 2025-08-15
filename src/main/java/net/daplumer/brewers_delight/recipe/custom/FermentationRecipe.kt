package net.daplumer.brewers_delight.recipe.custom

import net.daplumer.brewers_delight.recipe.ModRecipeSerializers
import net.daplumer.brewers_delight.recipe.ModRecipeTypes
import net.daplumer.brewers_delight.recipe.RecipeCategoryType
import net.minecraft.item.ItemStack
import net.minecraft.recipe.Ingredient
import net.minecraft.recipe.RecipeSerializer
import net.minecraft.recipe.SingleStackRecipe

class FermentationRecipe(group: String, ingredient: Ingredient, val result: ItemStack,val category: RecipeCategoryType.RecipeCategory) :
    SingleStackRecipe(group, ingredient, result) {
        override fun getSerializer(): RecipeSerializer<out SingleStackRecipe?>? = ModRecipeSerializers.FERMENTATION
        override fun getType() = ModRecipeTypes.FERMENTING
        override fun getRecipeBookCategory() = category.category
}