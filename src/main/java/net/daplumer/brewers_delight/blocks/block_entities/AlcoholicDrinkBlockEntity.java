package net.daplumer.brewers_delight.blocks.block_entities;

import net.daplumer.brewers_delight.BrewersDelight;
import net.daplumer.brewers_delight.alcohol.AlcoholDynamicRegistry;
import net.daplumer.brewers_delight.alcohol.AlcoholicDrinkData;
import net.daplumer.brewers_delight.blocks.custom.AlcoholicDrinkBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class AlcoholicDrinkBlockEntity extends BlockEntity {
	public VoxelShape shape;

	@Nullable
	@Override
	public Packet<ClientPlayPacketListener> toUpdatePacket() {
		return BlockEntityUpdateS2CPacket.create(this);
	}


	@Override
	public NbtCompound toInitialChunkDataNbt(RegistryWrapper.WrapperLookup registries) {
		return createNbt(registries);
	}

	public AlcoholicDrinkData drinkData = AlcoholicDrinkData.EMPTY;
	public Identifier drinkId;
	public AlcoholicDrinkBlockEntity(BlockPos pos, BlockState state) {
		super(BrewersDelight.ALCOHOL_DRINK_BLOCK_ENTITY_TYPE, pos, state);
	}

	@Override
	protected void readData(ReadView view) {
		super.readData(view);
		setData(view.read("drink_data", AlcoholicDrinkData.CODEC.codec()).orElse(AlcoholicDrinkData.EMPTY));
	}

	@Override
	protected void writeData(WriteView view) {
		super.writeData(view);
		view.put("drink_data",AlcoholicDrinkData.CODEC.codec(), drinkData);
	}

	public Identifier getId(){
		return drinkId;
	}
	public void setData(AlcoholicDrinkData data){
		drinkData = data;
		drinkId = drinkData.modelId();
		shape = AlcoholicDrinkBlock.createFromImage(drinkId);

	}
}
