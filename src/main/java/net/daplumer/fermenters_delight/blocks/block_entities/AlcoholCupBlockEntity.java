package net.daplumer.fermenters_delight.blocks.block_entities;

import net.daplumer.fermenters_delight.FermentersDelight;
import net.daplumer.fermenters_delight.blocks.custom.AlcoholCupBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.component.ComponentMap;
import net.minecraft.util.math.BlockPos;

public class AlcoholCupBlockEntity extends BlockEntity {
	public AlcoholCupBlockEntity(BlockPos pos, BlockState state) {
		super(FermentersDelight.CUP_BLOCK_ENTITY_TYPE, pos, state);
	}

	@Override
	protected void addComponents(ComponentMap.Builder builder) {
		super.addComponents(builder);
		builder.addAll(getCachedState().get(AlcoholCupBlock.CUP_PROPERTY).asItem().getComponents());
	}
}
