package net.daplumer.brewing.datagen.tools

import net.daplumer.brewing.alcohol.AlcoholDynamicRegistry
import net.daplumer.brewing.alcohol.AlcoholicDrinkData
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator
import net.minecraft.registry.RegistryKey
import net.minecraft.registry.RegistryWrapper
import net.minecraft.registry.entry.RegistryEntry
import net.minecraft.registry.entry.RegistryEntryOwner
import net.minecraft.util.Identifier
import java.util.function.Function
import java.util.stream.Collectors

/**
 * A collection to put registered alcoholic drinks for use in other recipe generators
 */
@JvmRecord
data class AlcoholicDrinkCollection(
    val registry: RegistryWrapper<AlcoholicDrinkData>?,
    val set: MutableMap<Identifier, AlcoholicDrinkData>
) :
    RegistryEntryOwner<AlcoholicDrinkData?> {
    fun getDrinkEntry(id: Identifier?): RegistryEntry<AlcoholicDrinkData> {
        return getDrink(id)!!.toRegistryEntry(this)
    }

    fun getDrink(id: Identifier?): AlcoholicDrinkData? {
        return registry?.getOptional(RegistryKey.of(AlcoholDynamicRegistry.REGISTRY_KEY, id))?.orElse(null)?.value()
            ?:set[id]
    }

    fun addEntries(data: Collection<AlcoholicDrinkData>) {
        set.putAll(data.stream().collect(Collectors.toMap({it.id}, Function.identity())))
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
        )?.isPresent?:false || set.containsKey(id)
    }
}
