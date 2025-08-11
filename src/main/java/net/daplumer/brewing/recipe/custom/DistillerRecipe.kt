package net.daplumer.brewing.recipe.custom

import net.daplumer.brewing.recipe.ModRecipeCategories
import net.daplumer.brewing.recipe.ModRecipeSerializers
import net.daplumer.brewing.recipe.ModRecipeTypes
import net.minecraft.item.ItemStack
import net.minecraft.recipe.Ingredient
import net.minecraft.recipe.RecipeSerializer
import net.minecraft.recipe.RecipeType
import net.minecraft.recipe.SingleStackRecipe
import net.minecraft.recipe.book.RecipeBookCategory

class DistillerRecipe(group:String, ingredient:Ingredient, result: ItemStack):SingleStackRecipe(group, ingredient, result) {
    override fun getSerializer(): RecipeSerializer<out SingleStackRecipe> = ModRecipeSerializers.DISTILLING
    override fun getType(): RecipeType<out SingleStackRecipe> = ModRecipeTypes.DISTILLING
    override fun getRecipeBookCategory(): RecipeBookCategory = ModRecipeCategories.DISTILLING
}