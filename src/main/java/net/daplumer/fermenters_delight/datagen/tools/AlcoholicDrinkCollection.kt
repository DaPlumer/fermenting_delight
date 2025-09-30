package net.daplumer.fermenters_delight.datagen.tools

import net.daplumer.fermenters_delight.alcohol.AlcoholicDrinkData
import net.daplumer.fermenters_delight.alcohol.serialization.AlcoholDynamicRegistry
import net.daplumer.fermenters_delight.alcohol.serialization.AlcoholicDrinkDataSerialization
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator
import net.minecraft.registry.RegistryKey
import net.minecraft.registry.RegistryWrapper
import net.minecraft.registry.entry.RegistryEntryOwner
import net.minecraft.util.Identifier
import java.util.function.Function
import java.util.stream.Collectors

/**
 * A collection to put registered alcoholic drinks for use in other recipe generators
 */
class AlcoholicDrinkCollection(
    val registry: RegistryWrapper<AlcoholicDrinkData>?,
    val entryMap: MutableMap<Identifier, AlcoholicDrinkData>
) :
    RegistryEntryOwner<AlcoholicDrinkData?> {
    fun getDrink(id: Identifier?): AlcoholicDrinkData? {
        return registry?.getOptional(RegistryKey.of(AlcoholDynamicRegistry.REGISTRY_KEY, id))?.orElse(null)?.value()
            ?:entryMap[id]?:AlcoholicDrinkDataSerialization.HIDDEN_ALCOHOLS.find { it.id == id }
    }
    fun addEntry(data: AlcoholicDrinkData){
        entryMap[data.id] = data
    }
    fun addEntries(data: Collection<AlcoholicDrinkData>) {
        entryMap.putAll(data.stream().collect(Collectors.toMap({it.id}, Function.identity())))
    }

    constructor(generator: FabricDataGenerator) : this(
        generator.registries.getNow(null)?.getOrThrow(
            AlcoholDynamicRegistry.REGISTRY_KEY?:null
        ), HashMap<Identifier, AlcoholicDrinkData>()
    )

    fun contains(id: Identifier?): Boolean {
        return registry?.getOptional(
            RegistryKey.of(
                AlcoholDynamicRegistry.REGISTRY_KEY,
                id
            )
        )?.isPresent?:false || entryMap.containsKey(id)
    }
}
