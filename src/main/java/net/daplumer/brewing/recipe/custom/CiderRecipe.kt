package net.daplumer.brewing.recipe.custom

import com.mojang.datafixers.util.Function3
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.daplumer.brewing.recipe.CustomRecipeTypes
import net.daplumer.brewing.recipe.CustomSerializer
import net.daplumer.brewing.recipe.RecipeCategories
import net.minecraft.item.Item
import net.minecraft.item.ItemStack
import net.minecraft.item.Items
import net.minecraft.network.RegistryByteBuf
import net.minecraft.network.codec.PacketCodec
import net.minecraft.network.codec.PacketCodecs
import net.minecraft.recipe.*
import net.minecraft.recipe.book.RecipeBookCategory
import net.minecraft.registry.RegistryWrapper.WrapperLookup
import net.minecraft.registry.entry.RegistryEntry
import net.minecraft.world.World

data class CiderRecipe(val pressIngredients: List<Ingredient>, val resultContainer: Ingredient = Ingredient.ofItem(Items.GLASS_BOTTLE), val result:ItemStack,val recipeCount:Int = 1, val recipeTime:Long = 600) :

    Recipe<CiderRecipeInput?> {
    private val ingredientPlacement_:IngredientPlacement by lazy{ IngredientPlacement.forShapeless(pressIngredients) }
    override fun matches(input: CiderRecipeInput?, world: World) = input?.takeIf {it.size() == pressIngredients.size}?.run { input.finder.isCraftable(pressIngredients, null) }?:false
    override fun craft(input: CiderRecipeInput?, registries: WrapperLookup) = result.copy()
    override fun getSerializer() = CustomSerializer.CIDER_PRESSING
    override fun getType() = CustomRecipeTypes.CIDER_PRESSING
    override fun getIngredientPlacement() = ingredientPlacement_
    override fun getRecipeBookCategory() = RecipeCategories.CIDER_PRESSING
}
