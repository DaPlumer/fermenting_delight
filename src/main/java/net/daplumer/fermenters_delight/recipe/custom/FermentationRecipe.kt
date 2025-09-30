package net.daplumer.fermenters_delight.recipe.custom

import net.daplumer.fermenters_delight.alcohol.serialization.StackData
import net.daplumer.fermenters_delight.recipe.ModRecipeSerializers
import net.daplumer.fermenters_delight.recipe.ModRecipeTypes
import net.daplumer.fermenters_delight.recipe.RecipeCategoryType
import net.minecraft.item.ItemStack
import net.minecraft.recipe.Ingredient
import net.minecraft.recipe.RecipeSerializer
import net.minecraft.recipe.SingleStackRecipe
import net.minecraft.recipe.input.SingleStackRecipeInput
import net.minecraft.registry.RegistryWrapper

class FermentationRecipe(group: String, ingredient: Ingredient, val result: StackData,val category: RecipeCategoryType.RecipeCategory) :
    SingleStackRecipe(group, ingredient, null) {
        override fun getSerializer(): RecipeSerializer<out SingleStackRecipe?>? = ModRecipeSerializers.FERMENTATION
        override fun getType() = ModRecipeTypes.FERMENTING
        override fun getRecipeBookCategory() = category.category
    override fun craft(
        singleStackRecipeInput: SingleStackRecipeInput?,
        wrapperLookup: RegistryWrapper.WrapperLookup?
    ): ItemStack {
        return result.asStack()
    }

    override fun result(): ItemStack {
        return result.asStack()
    }
}