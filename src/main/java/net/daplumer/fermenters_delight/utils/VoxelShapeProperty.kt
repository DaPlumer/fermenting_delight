package net.daplumer.fermenters_delight.utils

import com.mojang.serialization.Codec
import net.minecraft.block.Block
import net.minecraft.network.RegistryByteBuf
import net.minecraft.network.codec.PacketCodec
import net.minecraft.network.codec.PacketCodecs
import net.minecraft.util.math.Box
import net.minecraft.util.shape.VoxelShape
val CODEC:Codec<VoxelShape> = Codec.list(Codec.DOUBLE, 4, 4).xmap(
    {VoxelShapeWrapper(createSouthShape(it[0],it[2],it[3],it[4]))},
    { listOf(it.box.minX,it.box.maxX,it.box.minY,it.box.maxY)}
).xmap({it.shape}, {VoxelShapeWrapper(it)})
val PACKET_CODEC:PacketCodec<RegistryByteBuf ,VoxelShape> = PacketCodec.tuple(
    PacketCodecs.DOUBLE, {it.box.minX},
    PacketCodecs.DOUBLE, {it.box.maxX},
    PacketCodecs.DOUBLE, {it.box.minY},
    PacketCodecs.DOUBLE, {it.box.maxY},
    { minX,maxX,minY,maxY -> VoxelShapeWrapper(Block.createCuboidShape(minX, minY, 8.toDouble(), maxX, maxY, 9.toDouble()))}
).xmap(
    {it.shape},
    {VoxelShapeWrapper(it)}
).cast()
data class VoxelShapeWrapper(val shape: VoxelShape){
    val box: Box = shape.boundingBox
}


fun createSouthShape(minX: Double, maxX: Double, minY: Double, maxY: Double): VoxelShape {
    return Block.createCuboidShape(minX * 16, 0.0, (8 ).toDouble(), maxX * 16, (maxY - minY) * 16, (9 ).toDouble())
}
