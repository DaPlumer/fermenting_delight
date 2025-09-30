package net.daplumer.fermenters_delight.alcohol.serialization

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.daplumer.fermenters_delight.alcohol.AlcoholicDrinkData
import net.daplumer.fermenters_delight.mashes.MashData
import net.minecraft.item.Item
import net.minecraft.item.ItemConvertible
import net.minecraft.item.ItemStack
import net.minecraft.network.RegistryByteBuf
import net.minecraft.network.codec.PacketCodec
import net.minecraft.registry.Registries
import net.minecraft.util.Identifier
import java.util.*

interface ItemStackConvertible{
    fun asStack():ItemStack
}
data class StackData private constructor(val item:ItemConvertible? = null, val itemStack: ItemStack? = null, val mashId:Identifier? = null, val alcoholId:Identifier? = null, var count:Int = 1):ItemStackConvertible {
    private fun oneIfNull(zObject:Any?) = zObject?.let{1}?:0
    init {
        val count:Int = oneIfNull(item) + oneIfNull(itemStack) + oneIfNull(mashId) + oneIfNull(alcoholId)
        if(count == 0) throw NullPointerException("All values passed into the AlcoholItemStackData were null!")
        if(count >= 2) throw IllegalStateException("More than one type was passed into the alcoholItemStackData")
    }
    val alcohol:AlcoholicDrinkData? by lazy {alcoholId?.let{ AlcoholicDrinkDataSerialization.getData(it)}}
    val mash:MashData? by lazy { mashId?.let {MashData(it)} }
    fun getId():Identifier = alcoholId?:mashId?:Registries.ITEM.getId (itemStack?.item?:item?.asItem())

    override fun asStack(): ItemStack = (item?.asItem()?.defaultStack?:itemStack?.copy()?:mash?.toMash()?:alcohol?.toItem())!!.copyWithCount(count)
    companion object{
        @JvmField val CODEC:MapCodec<StackData> = RecordCodecBuilder.mapCodec{ instance -> instance.group(
            Registries.ITEM.codec.xmap({it.asItem()}, {it}).optionalFieldOf("item").forGetter{Optional.ofNullable(it.item?.asItem())},
            ItemStack.CODEC.optionalFieldOf("stack").forGetter{Optional.ofNullable(it.itemStack)},
            Identifier.CODEC.optionalFieldOf("mash").forGetter{Optional.ofNullable(it.mashId)},
            Identifier.CODEC.optionalFieldOf("alcoholId").forGetter{Optional.ofNullable(it.alcoholId)},
            Codec.intRange(0, Item.MAX_MAX_COUNT).optionalFieldOf("count", 1).forGetter{it.count}
        ).apply(instance){a,b,c,d,e -> StackData(a.orElse(null),b.orElse(null),c.orElse(null),d.orElse(null),e)}
        }
        @JvmField val PACKET_CODEC:PacketCodec<RegistryByteBuf, StackData> = ItemStack.PACKET_CODEC.xmap(StackData::stack, StackData::itemStack)

        @JvmStatic fun alcohol(id:Identifier) = StackData(alcoholId = id)
        @JvmStatic fun stack(stack: ItemStack) = StackData(itemStack = stack)
        @JvmStatic fun mash(id:Identifier) = StackData(mashId = id)
        @JvmStatic fun stack(item:ItemConvertible) = StackData(item)
    }
    fun count(count: Int):StackData{
        this.count = count;
        return this;
    }


}
