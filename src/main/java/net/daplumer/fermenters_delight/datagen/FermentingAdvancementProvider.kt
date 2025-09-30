package net.daplumer.fermenters_delight.datagen

import net.daplumer.fermenters_delight.FermentersDelight
import net.daplumer.fermenters_delight.initializers.FermentersDelightItems
import net.daplumer.fermenters_delight.mashes.Mash
import net.daplumer.fermenters_delight.mashes.Mashes
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput
import net.fabricmc.fabric.api.datagen.v1.provider.FabricAdvancementProvider
import net.minecraft.advancement.Advancement
import net.minecraft.advancement.AdvancementEntry
import net.minecraft.advancement.AdvancementFrame
import net.minecraft.advancement.criterion.InventoryChangedCriterion
import net.minecraft.registry.RegistryWrapper.WrapperLookup
import net.minecraft.text.MutableText
import net.minecraft.text.Text
import net.minecraft.util.Identifier
import vectorwing.farmersdelight.FarmersDelight
import java.util.concurrent.CompletableFuture
import java.util.function.Consumer

@Suppress("UNUSED_VARIABLE")
class FermentingAdvancementProvider(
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
            .criterion("get_mash", InventoryChangedCriterion.Conditions.items(FermentersDelightItems.ALCOHOL_MASH))
            .build(consumer, GET_MASH.toString())
    }
    fun getFDAdvancement(id:String) = Identifier.of(FarmersDelight.MODID, "main/$id").let{AdvancementEntry(it, null)}
    companion object {
        val GET_MASH: Identifier = FermentersDelight.id("get_mash")
        fun titleText(id: Identifier): MutableText {
            return Text.translatable("advancements.farmersdelight." + id.path + ".title")
        }

        fun descriptionText(id: Identifier): MutableText {
            return Text.translatable("advancements.farmersdelight." + id.path + ".description")
        }
    }
}
