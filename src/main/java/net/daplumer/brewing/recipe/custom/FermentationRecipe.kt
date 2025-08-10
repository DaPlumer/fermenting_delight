package net.daplumer.brewing.recipe.custom

import net.daplumer.brewing.recipe.ModRecipeTypes
import net.daplumer.brewing.recipe.ModRecipeSerializers
import net.daplumer.brewing.recipe.ModRecipeCategories
import net.minecraft.item.ItemStack
import net.minecraft.recipe.Ingredient
import net.minecraft.recipe.IngredientPlacement
import net.minecraft.recipe.RecipeSerializer
import net.minecraft.recipe.SingleStackRecipe

class FermentationRecipe(group: String, ingredient: Ingredient, result: ItemStack) :
    SingleStackRecipe(group, ingredient, result) {
        private val placement:IngredientPlacement by lazy { IngredientPlacement.forSingleSlot(ingredient) }
        override fun getSerializer(): RecipeSerializer<out SingleStackRecipe?>? = ModRecipeSerializers.FERMENTATION
        override fun getType() = ModRecipeTypes.FERMENTING
        override fun getRecipeBookCategory() = ModRecipeCategories.FERMENTING
}