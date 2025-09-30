package net.daplumer.fermenters_delight.cocktail_shaker

import net.daplumer.fermenters_delight.initializers.FermentersDelightComponentTypes
import net.minecraft.item.ItemStack
import net.minecraft.item.tooltip.TooltipData
import net.minecraft.text.MutableText
import net.minecraft.text.Text

class CocktailShakerTooltipData(stack:ItemStack):TooltipData {
    val texts:ArrayList<Text> = ArrayList()
    init {
        if(stack.contains(FermentersDelightComponentTypes.HELD_DRINKS) && stack.contains(
                FermentersDelightComponentTypes.HELD_RECIPE)){
            texts.add(Text.translatable("tooltip.fermenters_delight.cocktail_shaker_result", stack.get(
                FermentersDelightComponentTypes.HELD_DRINKS)
            ).append(Text.translatable(stack.get(
                FermentersDelightComponentTypes.HELD_RECIPE
            )!!.result().toTranslationKey("item"))))
        }
        if(stack.contains(FermentersDelightComponentTypes.INVENTORY)){
            val inventory = stack.get(FermentersDelightComponentTypes.INVENTORY)!!
            if(inventory.toppings.any{!it.isEmpty}){
                texts.add(Text.translatable("tooltip.fermenters_delight.cocktail_shaker_toppings"))
                inventory.toppings.filter { !it.isEmpty }.forEach{texts.add(it.itemName.prependTab().append(Text.translatable("tooltip.fermenters_delight.cocktail_shaker_count", it.count)))}
            }
            if(inventory.drinks.any{!it.isEmpty}) {
                texts.add(Text.translatable("tooltip.fermenters_delight.cocktail_shaker_drinks"))
                inventory.drinks.filter { !it.isEmpty }.forEach { texts.add(it.itemName.prependTab().append(Text.translatable("tooltip.fermenters_delight.cocktail_shaker_count", it.count))) }
            }

        }

    }
    fun Text.prependTab():MutableText =Text.literal("    ").append(this)
}