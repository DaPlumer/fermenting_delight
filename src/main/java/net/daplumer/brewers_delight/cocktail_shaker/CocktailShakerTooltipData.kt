package net.daplumer.brewers_delight.cocktail_shaker

import net.daplumer.brewers_delight.initializers.BrewersDelightComponentTypes
import net.minecraft.item.ItemStack
import net.minecraft.item.tooltip.TooltipData
import net.minecraft.text.MutableText
import net.minecraft.text.Text

class CocktailShakerTooltipData(stack:ItemStack):TooltipData {
    val texts:ArrayList<Text> = ArrayList()
    init {
        if(stack.contains(BrewersDelightComponentTypes.HELD_DRINKS) && stack.contains(
                BrewersDelightComponentTypes.HELD_RECIPE)){
            texts.add(Text.translatable("tooltip.brewers_delight.cocktail_shaker_result", stack.get(
                BrewersDelightComponentTypes.HELD_DRINKS)
            ).append(Text.translatable(stack.get(
                BrewersDelightComponentTypes.HELD_RECIPE
            )!!.result().toTranslationKey("item"))))
        }
        if(stack.contains(BrewersDelightComponentTypes.INVENTORY)){
            val inventory = stack.get(BrewersDelightComponentTypes.INVENTORY)!!
            if(inventory.toppings.any{!it.isEmpty}){
                texts.add(Text.translatable("tooltip.brewers_delight.cocktail_shaker_toppings"))
                inventory.toppings.filter { !it.isEmpty }.forEach{texts.add(it.itemName.prependTab().append(Text.translatable("tooltip.brewers_delight.cocktail_shaker_count", it.count)))}
            }
            if(inventory.drinks.any{!it.isEmpty}) {
                texts.add(Text.translatable("tooltip.brewers_delight.cocktail_shaker_drinks"))
                inventory.drinks.filter { !it.isEmpty }.forEach { texts.add(it.itemName.prependTab().append(Text.translatable("tooltip.brewers_delight.cocktail_shaker_count", it.count))) }
            }

        }

    }
    fun Text.prependTab():MutableText =Text.literal("    ").append(this)
}