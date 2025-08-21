package net.daplumer.brewers_delight.blocks.block_entities;

import net.daplumer.brewers_delight.BrewersDelight;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;

public class AlcoholCupBlockEntity extends BlockEntity {
	public AlcoholCupBlockEntity(BlockPos pos, BlockState state) {
		super(BrewersDelight.CUP_BLOCK_ENTITY_TYPE, pos, state);
	}
}
