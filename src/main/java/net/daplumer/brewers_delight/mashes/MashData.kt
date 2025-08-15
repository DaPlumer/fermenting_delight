package net.daplumer.brewers_delight.mashes

import com.mojang.serialization.Codec
import com.mojang.serialization.DataResult
import net.daplumer.brewers_delight.recipe.ingredient.MashIngredient
import net.minecraft.item.ItemStack
import net.minecraft.network.RegistryByteBuf
import net.minecraft.network.codec.PacketCodec
import net.minecraft.recipe.Ingredient
import net.minecraft.util.Identifier

@JvmRecord
data class MashData(@JvmField val id: Identifier) {
    fun toMash(): ItemStack = Mash.ofData(this)
    fun toIngredient(): Ingredient = MashIngredient(this.id).toVanilla()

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
    }
}
