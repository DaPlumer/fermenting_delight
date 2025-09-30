package net.daplumer.fermenters_delight.alcohol.ordering

import net.daplumer.fermenters_delight.FermentersDelight
import net.daplumer.fermenters_delight.alcohol.AlcoholicDrinkData
import net.daplumer.fermenters_delight.alcohol.serialization.AlcoholDynamicRegistry
import net.daplumer.fermenters_delight.alcohol.serialization.AlcoholicDrinkDataSerialization
import net.minecraft.item.ItemGroup.DisplayContext
import net.minecraft.item.ItemGroup.Entries
import net.minecraft.registry.RegistryWrapper
import net.minecraft.util.Identifier
import java.util.stream.Collectors

class DataOrderingTreeNode(val data:AlcoholicDrinkData) {
    val drinkThisComesBefore:Identifier? = data.order.goesBefore.orElse(null)
    val drinkThisComesAfter:Identifier? = data.order.goesAfter.orElse(null)
    var drinkBeforeThis:DataOrderingTreeNode? = null
    var drinkAfterThis:DataOrderingTreeNode? = null
    fun addDrinkBeforeThis(value: DataOrderingTreeNode){
        if(drinkBeforeThis == null){drinkBeforeThis = value;return}
        var currentNode:DataOrderingTreeNode = drinkBeforeThis!!
        while(currentNode.drinkAfterThis != null) currentNode = currentNode.drinkAfterThis!!
        currentNode.drinkAfterThis = value
    }
    fun addDrinkAfterThis(value: DataOrderingTreeNode){
        if(drinkAfterThis == null){drinkAfterThis = value;return}
        var currentNode:DataOrderingTreeNode = drinkAfterThis!!
        while(currentNode.drinkBeforeThis != null) currentNode = currentNode.drinkBeforeThis!!
        currentNode.drinkBeforeThis = value
    }

    fun registerEntries(entries: Entries) {
        drinkBeforeThis?.registerEntries(entries)
        entries.add(data.toItem())
        drinkAfterThis?.registerEntries(entries)
    }

}
lateinit var registryWrapper: RegistryWrapper<AlcoholicDrinkData>
lateinit var drinksToRegister:MutableMap<Identifier, AlcoholicDrinkData>
val treeNodes:MutableMap<Identifier, DataOrderingTreeNode> = HashMap()
val treeRoots:ArrayList<DataOrderingTreeNode> = ArrayList()
fun registerAllDrinks(context:DisplayContext, entries: Entries){
    treeRoots.clear()
    treeNodes.clear()
    registryWrapper = context.lookup.getOrThrow(AlcoholDynamicRegistry.REGISTRY_KEY)
    drinksToRegister = AlcoholicDrinkDataSerialization.MAP.entries.stream().filter{it?.let{true}?:false}.collect(Collectors.toMap<Map.Entry<Identifier, AlcoholicDrinkDataSerialization.DataWithoutId>,Identifier,AlcoholicDrinkData>({it.key},{it.value.build(it.key)}))
        .toSortedMap(Comparator.comparingInt<Identifier?>({ if (it.namespace != FermentersDelight.MOD_ID) 1 else 0 }).thenComparator{a,b -> a.namespace.compareTo(b.namespace)}.thenComparator {a, b -> a.compareTo(b)})
    drinksToRegister.remove(AlcoholicDrinkData.EMPTY.id)
    AlcoholicDrinkDataSerialization.HIDDEN_ALCOHOLS.forEach{ drinksToRegister.remove(it.id)}
    while (drinksToRegister.isNotEmpty()) drinksToRegister.keys.first().let {getOrCreateOrderingNode(it)}
    treeRoots.forEach{it.registerEntries(entries)}
}
fun getOrCreateOrderingNode(id:Identifier):DataOrderingTreeNode{
    return treeNodes[id]?: run{
        val node = DataOrderingTreeNode(drinksToRegister[id]!!)
        drinksToRegister.remove(id)
        treeNodes[id] = node
        node.drinkThisComesBefore?.let {getOrCreateOrderingNode(it).addDrinkBeforeThis(node); return node}
        node.drinkThisComesAfter?.let {getOrCreateOrderingNode(it).addDrinkAfterThis(node); return node}
        treeRoots.add(node)
        return node
    }
}