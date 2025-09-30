package net.daplumer.fermenters_delight.alcohol.cups;

import net.daplumer.fermenters_delight.blocks.custom.AlcoholCupBlock;
import net.daplumer.fermenters_delight.initializers.FermentersDelightBlocks;
import net.daplumer.fermenters_delight.initializers.FermentersDelightComponentTypes;
import net.minecraft.block.BlockState;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.util.ActionResult;
import org.jetbrains.annotations.Nullable;

public class AlcoholCupItem extends BlockItem {
	public AlcoholCupItem(Settings settings) {
		super(FermentersDelightBlocks.ALCOHOL_CUP, settings);
	}

	public static void init(){}

	@Override
	protected @Nullable BlockState getPlacementState(ItemPlacementContext context) {
		return FermentersDelightBlocks.ALCOHOL_CUP.getDefaultState().with(AlcoholCupBlock.FACING, context.getHorizontalPlayerFacing().getOpposite()).with(AlcoholCupBlock.CUP_PROPERTY, context.getStack().get(FermentersDelightComponentTypes.CUP));
	}
	@Override
	protected boolean canPlace(ItemPlacementContext context, BlockState state) {
		if(!context.getWorld().isTopSolid(context.getBlockPos().down(), context.getPlayer())) return false;
		return super.canPlace(context, state);
	}

	@Override
	public ActionResult useOnBlock(ItemUsageContext context) {
		if(context.getPlayer() != null)
			if(!context.getPlayer().isSneaking() && context.getStack().getCount() < context.getStack().getMaxCount())
				if(context.getStack().get(FermentersDelightComponentTypes.CUP) == context.getWorld().getBlockState(context.getBlockPos()).getOrEmpty(AlcoholCupBlock.CUP_PROPERTY).orElse(null)) return ActionResult.PASS_TO_DEFAULT_BLOCK_ACTION;
		return super.useOnBlock(context);
	}
}
