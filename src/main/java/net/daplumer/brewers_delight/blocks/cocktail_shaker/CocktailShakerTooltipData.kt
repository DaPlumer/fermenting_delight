package net.daplumer.brewers_delight.blocks.cocktail_shaker

import net.daplumer.brewers_delight.ModDataComponentTypes
import net.minecraft.item.ItemStack
import net.minecraft.item.tooltip.TooltipData
import net.minecraft.text.Text

class CocktailShakerTooltipData(stack:ItemStack):TooltipData {
    val texts:ArrayList<Text> = ArrayList()
    init {
        if(stack.contains(ModDataComponentTypes.HELD_DRINKS) && stack.contains(ModDataComponentTypes.HELD_RECIPE)){
            texts.add(Text.translatable("tooltip.brewers_delight.cocktail_shaker_result", stack.get(ModDataComponentTypes.HELD_DRINKS)).append(Text.translatable(stack.get(
                ModDataComponentTypes.HELD_RECIPE
            )!!.result().id.toTranslationKey("item"))))
        }
        if(stack.contains(ModDataComponentTypes.INVENTORY)){
            val inventory = stack.get(ModDataComponentTypes.INVENTORY)!!
            if(inventory.toppings.isNotEmpty()){
                texts.add(Text.translatable("tooltip.brewers_delight.cocktail_shaker_toppings"))
                inventory.toppings.filter { !it.isEmpty }.forEach{texts.add(it.itemName.appendTab())}
            }
            if(inventory.drinks.isNotEmpty()) {
                texts.add(Text.translatable("tooltip.brewers_delight.cocktail_shaker_drinks"))
                inventory.drinks.filter { !it.isEmpty }.forEach { texts.add(it.itemName.appendTab()) }
            }

        }

    }
    fun Text.appendTab():Text =Text.literal("    ").append(this)
}