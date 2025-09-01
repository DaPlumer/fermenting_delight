package net.daplumer.brewers_delight.datagen

import com.fasterxml.jackson.annotation.JsonTypeInfo.Id
import net.daplumer.brewers_delight.BrewersDelight
import net.daplumer.brewers_delight.datagen.tools.AlcoholicDrinkCollection
import net.daplumer.brewers_delight.initializers.BrewersDelightItems
import net.daplumer.brewers_delight.mashes.Mash
import net.daplumer.brewers_delight.mashes.MashData
import net.daplumer.brewers_delight.mashes.Mashes
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput
import net.fabricmc.fabric.api.datagen.v1.provider.FabricAdvancementProvider
import net.minecraft.advancement.Advancement
import net.minecraft.advancement.AdvancementEntry
import net.minecraft.advancement.AdvancementFrame
import net.minecraft.advancement.criterion.InventoryChangedCriterion
import net.minecraft.registry.Registries
import net.minecraft.registry.RegistryEntryLookup
import net.minecraft.registry.RegistryKey
import net.minecraft.registry.RegistryKeys
import net.minecraft.registry.RegistryWrapper.WrapperLookup
import net.minecraft.text.MutableText
import net.minecraft.text.Text
import net.minecraft.util.Identifier
import vectorwing.farmersdelight.FarmersDelight
import java.util.concurrent.CompletableFuture
import java.util.function.Consumer

class BrewingAdvancementProvider(
    output: FabricDataOutput,
    registryLookup: CompletableFuture<WrapperLookup?>?,
) :
    FabricAdvancementProvider(output, registryLookup) {
    override fun generateAdvancement(registryLookup: WrapperLookup, consumer: Consumer<AdvancementEntry>) {
        val getMash:AdvancementEntry = Advancement.Builder.create()
            .parent(getFDAdvancement("place_cooking_pot"))
            .display(
                Mash.ofData(Mashes.PINE_MASH),
                titleText(GET_MASH),
                descriptionText(GET_MASH),
                null,
                AdvancementFrame.TASK,
                true,
                true,
                false
            )
            .criterion("get_mash", InventoryChangedCriterion.Conditions.items(BrewersDelightItems.ALCOHOL_MASH))
            .build(consumer, GET_MASH.toString())
    }
    fun getFDAdvancement(id:String) = Identifier.of(FarmersDelight.MODID, "main/$id").let{AdvancementEntry(it, null)}
    companion object {
        val GET_MASH: Identifier = BrewersDelight.id("get_mash")
        fun titleText(id: Identifier): MutableText {
            return Text.translatable("advancements.farmersdelight." + id.path + ".title")
        }

        fun descriptionText(id: Identifier): MutableText {
            return Text.translatable("advancements.farmersdelight." + id.path + ".description")
        }
    }
}
