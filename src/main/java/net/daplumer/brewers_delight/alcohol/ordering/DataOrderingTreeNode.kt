package net.daplumer.brewers_delight.alcohol.ordering

import net.daplumer.brewers_delight.alcohol.AlcoholDynamicRegistry
import net.daplumer.brewers_delight.alcohol.AlcoholicDrink
import net.daplumer.brewers_delight.alcohol.AlcoholicDrinkData
import net.minecraft.item.ItemGroup.DisplayContext
import net.minecraft.item.ItemGroup.Entries
import net.minecraft.registry.RegistryWrapper
import net.minecraft.registry.entry.RegistryEntry
import net.minecraft.util.Identifier
import java.util.stream.Collectors
import kotlin.system.measureNanoTime

class DataOrderingTreeNode(val data:AlcoholicDrinkData) {
    val drinkThisComesBefore:Identifier? = data.order.goesBefore.orElse(null)
    val drinkThisComesAfter:Identifier? = data.order.goesAfter.orElse(null)
    val drinksThatComeBeforeThis:ArrayList<DataOrderingTreeNode> = ArrayList()
    val drinksThatComeAfterThis:ArrayList<DataOrderingTreeNode> = ArrayList()
    fun registerEntries(entries: Entries){
        drinksThatComeBeforeThis.forEach { it.registerEntries(entries) }
        entries.add(AlcoholicDrink.ofData(data))
        drinksThatComeAfterThis.forEach { it.registerEntries(entries) }
    }
}
lateinit var registryWrapper: RegistryWrapper<AlcoholicDrinkData>
lateinit var drinksToRegister:MutableMap<Identifier, AlcoholicDrinkData>
val treeNodes:HashMap<Identifier, DataOrderingTreeNode> = HashMap()
val treeRoots:ArrayList<DataOrderingTreeNode> = ArrayList()
fun registerAllDrinks(context:DisplayContext, entries: Entries){
    treeRoots.clear()
    treeNodes.clear()
    registryWrapper = context.lookup.getOrThrow(AlcoholDynamicRegistry.REGISTRY_KEY)
    drinksToRegister = registryWrapper.streamEntries().collect(Collectors.toMap<RegistryEntry<AlcoholicDrinkData>,Identifier,AlcoholicDrinkData>({it.key.get().value},{it.value()}))

    while (drinksToRegister.isNotEmpty()){
        drinksToRegister.keys.find{true}?.let { getOrCreateOrderingNode(it) }
    }
    treeRoots.forEach{it.registerEntries(entries)}
}
fun getOrCreateOrderingNode(id:Identifier):DataOrderingTreeNode{
    return treeNodes[id]?: run{
        val node = DataOrderingTreeNode(drinksToRegister[id]!!)
        drinksToRegister.remove(id)
        treeNodes[id] = node
        node.drinkThisComesBefore?.let {getOrCreateOrderingNode(it).drinksThatComeBeforeThis.add(node); return node}
        node.drinkThisComesAfter?.let {getOrCreateOrderingNode(it).drinksThatComeAfterThis.add(node); return node}
        treeRoots.add(node)
        return node
    }
}