package net.daplumer.brewers_delight.recipe.custom

import net.daplumer.brewers_delight.recipe.ModRecipeSerializers
import net.daplumer.brewers_delight.recipe.ModRecipeTypes
import net.daplumer.brewers_delight.recipe.RecipeCategoryType
import net.minecraft.item.ItemStack
import net.minecraft.recipe.Ingredient
import net.minecraft.recipe.RecipeSerializer
import net.minecraft.recipe.RecipeType
import net.minecraft.recipe.SingleStackRecipe
import net.minecraft.recipe.book.RecipeBookCategory

data class DistillerRecipe(
    val _group:String,
    val ingredient:Ingredient,
    val container: Ingredient,
    val result: ItemStack,
    val leftoverItem:ItemStack,
    val time:Int,
    val category: RecipeCategoryType.RecipeCategory
):SingleStackRecipe(_group, ingredient, result) {
    override fun getSerializer(): RecipeSerializer<out SingleStackRecipe> = ModRecipeSerializers.DISTILLING
    override fun getType(): RecipeType<out SingleStackRecipe> = ModRecipeTypes.DISTILLING
    override fun getRecipeBookCategory(): RecipeBookCategory = category.category
}