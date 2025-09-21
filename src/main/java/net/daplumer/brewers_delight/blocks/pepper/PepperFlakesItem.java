package net.daplumer.brewers_delight.blocks.pepper;

import net.daplumer.brewers_delight.initializers.BrewersDelightBlocks;
import net.daplumer.brewers_delight.initializers.BrewersDelightItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import vectorwing.farmersdelight.common.registry.ModBlocks;

public class PepperFlakesItem extends BlockItem {
	public PepperFlakesItem( Settings settings) {
		super(BrewersDelightBlocks.PEPPER_PLANT_END, settings);
	}

	@Override
	protected boolean canPlace(ItemPlacementContext context, BlockState state) {
		return super.canPlace(context, state) && context.getWorld().getBlockState(context.getBlockPos()).isOf(ModBlocks.ROPE.get());
	}
}
