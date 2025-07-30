package net.daplumer.brewing.recipe.custom

import net.daplumer.brewing.recipe.CustomRecipeTypes
import net.daplumer.brewing.recipe.CustomSerializer
import net.daplumer.brewing.recipe.RecipeCategories
import net.daplumer.brewing.recipe.custom.CocktailRecipe.Serializer
import net.minecraft.item.ItemStack
import net.minecraft.recipe.Ingredient
import net.minecraft.recipe.IngredientPlacement
import net.minecraft.recipe.RecipeSerializer
import net.minecraft.recipe.RecipeType
import net.minecraft.recipe.SingleStackRecipe
import net.minecraft.recipe.book.RecipeBookCategory

class FermentationRecipe(group: String, ingredient: Ingredient, result: ItemStack) :
    SingleStackRecipe(group, ingredient, result) {
        private val placement:IngredientPlacement by lazy { IngredientPlacement.forSingleSlot(ingredient) }
        override fun getSerializer(): RecipeSerializer<out SingleStackRecipe?>? = CustomSerializer.FERMENTATION
        override fun getType() = CustomRecipeTypes.FERMENTING
        override fun getRecipeBookCategory() = RecipeCategories.FERMENTING


}