package net.daplumer.brewing.mashes

import com.mojang.serialization.Codec
import com.mojang.serialization.DataResult
import net.daplumer.brewing.recipe.ingredient.MashIngredient
import net.minecraft.item.ItemStack
import net.minecraft.network.RegistryByteBuf
import net.minecraft.network.codec.PacketCodec
import net.minecraft.util.Identifier
import java.util.function.Function

@JvmRecord
data class MashData(@JvmField val id: Identifier) {
    fun toMash(): ItemStack = Mash.ofData(this)
    fun toIngredient(): MashIngredient = MashIngredient(this)

    companion object {
        @JvmStatic
        fun initialize() {}

        @JvmStatic
		val NULL: MashData = MashData(Identifier.ofVanilla("none"))
        @JvmStatic
		val CODEC: Codec<MashData> = Identifier.CODEC.xmap({ id: Identifier -> MashData(id) }, MashData::id)
        @JvmStatic
		val PACKET_CODEC: PacketCodec<RegistryByteBuf, MashData> = Identifier.PACKET_CODEC.xmap(
            { id: Identifier -> MashData(id) }, MashData::id
        ).cast()
        @JvmStatic
        val ITEM_STACK_CODEC: Codec<ItemStack> = CODEC.flatComapMap(
            MashData::toMash
        ) { stack: ItemStack -> stack.get(Mash.MASH_DATA)?.let { DataResult.success(it) } ?: DataResult.error {""} }
    }
}
