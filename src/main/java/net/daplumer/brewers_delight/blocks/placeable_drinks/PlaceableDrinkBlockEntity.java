package net.daplumer.brewers_delight.blocks.placeable_drinks;

import com.mojang.serialization.Codec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

public abstract class PlaceableDrinkBlockEntity extends BlockEntity {
	@Nullable
	@Override
	public Packet<ClientPlayPacketListener> toUpdatePacket() {
		return BlockEntityUpdateS2CPacket.create(this);
	}
	public PlaceableDrinkBlockEntity(BlockEntityType<? extends PlaceableDrinkBlockEntity> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}
	public ItemStack heldStack;
	public abstract NbtCompound getNbtForSerialization(ItemStack stack);
	public abstract ItemStack getStackFromNBT(NbtCompound compound);

	@Override
	protected void writeData(WriteView view) {
		super.writeData(view);
		view.put("drink", NbtCompound.CODEC, getNbtForSerialization(heldStack));
	}

	@Override
	protected void readData(ReadView view) {
		super.readData(view);
		heldStack = getStackFromNBT(view.read("drink", NbtCompound.CODEC).orElseThrow());
	}
}
